package com.arenakampus.service;

import com.arenakampus.config.AppConstants;
import com.arenakampus.dao.DosenPembimbingDao;
import com.arenakampus.dao.KompetisiDao;
import com.arenakampus.dao.PendaftaranTimDAO;
import com.arenakampus.exception.ArenaKampusException;
import com.arenakampus.exception.KuotaPenuhException;
import com.arenakampus.exception.ValidasiBisnisException;
import com.arenakampus.model.AnggotaTim;
import com.arenakampus.model.DosenPembimbing;
import com.arenakampus.model.Kompetisi;
import com.arenakampus.model.PendaftaranTim;
import com.arenakampus.model.User;
import com.arenakampus.util.FormatUtil;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PendaftaranService {

    private final PendaftaranTimDAO pendaftaranDao;
    private final KompetisiDao kompetisiDao;
    private final DosenPembimbingDao dosenDao;

    public PendaftaranService() {
        this.pendaftaranDao = new PendaftaranTimDAO();
        this.kompetisiDao = new KompetisiDao();
        this.dosenDao = new DosenPembimbingDao();
    }

    public List<PendaftaranTim> getAllPendaftaran() throws ArenaKampusException {
        try {
            return pendaftaranDao.findAll();
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal memuat data pendaftaran tim: " + e.getMessage(), e);
        }
    }

    public List<PendaftaranTim> cariPendaftaran(String keyword) throws ArenaKampusException {
        try {
            String clean = FormatUtil.sanitize(keyword);
            return clean.isEmpty() ? pendaftaranDao.findAll() : pendaftaranDao.searchByKeyword(clean);
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal mencari pendaftaran: " + e.getMessage(), e);
        }
    }

    public List<PendaftaranTim> cariPendaftaran(String status, String tingkat,
                                                LocalDate dari, LocalDate sampai) throws ArenaKampusException {
        if (dari != null && sampai != null && dari.isAfter(sampai)) {
            throw new ValidasiBisnisException("Tanggal 'Dari' tidak boleh lebih besar dari tanggal 'Sampai'.");
        }
        try {
            return pendaftaranDao.filterLaporan(status, tingkat, dari, sampai);
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal memfilter laporan pendaftaran: " + e.getMessage(), e);
        }
    }

    public List<AnggotaTim> getAnggotaTim(int idPendaftaran) throws ArenaKampusException {
        try {
            return pendaftaranDao.findAnggotaByPendaftaran(idPendaftaran);
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal memuat anggota tim: " + e.getMessage(), e);
        }
    }

    public double[] hitungEstimasiBiaya(Kompetisi kompetisi) {
        SubsidiPolicy policy = SubsidiPolicyFactory.getPolicy(kompetisi.getTingkat());
        double total = kompetisi.getBiayaDaftar();
        double subsidi = policy.hitungSubsidi(total);
        double mandiri = Math.max(0, total - subsidi);
        return new double[]{total, subsidi, mandiri};
    }

    public PendaftaranTim daftarkanTim(String namaTim, int idKompetisi, int idDosen,
                                       List<AnggotaTim> anggotaList, User operator) throws ArenaKampusException {
        // Aturan 1: Nama tim wajib diisi
        String cleanNamaTim = FormatUtil.sanitize(namaTim);
        if (cleanNamaTim.isEmpty()) {
            throw new ValidasiBisnisException("Nama tim wajib diisi.");
        }

        try {
            // Aturan 2: Kompetisi harus tersedia, berstatus BUKA, dan memiliki kuota > 0
            Kompetisi kompetisi = kompetisiDao.findById(idKompetisi);
            if (kompetisi == null) {
                throw new ValidasiBisnisException("Kompetisi yang dipilih tidak ditemukan.");
            }
            if (!AppConstants.STATUS_KOMPETISI_BUKA.equalsIgnoreCase(kompetisi.getStatus())
                    || kompetisi.getKuotaTim() <= 0) {
                throw new KuotaPenuhException(kompetisi.getNamaKompetisi());
            }

            // Aturan 3, 4, 5: Validasi jumlah anggota, ketua unik, duplikasi anggota, & tidak terdaftar ganda
            validasiAnggotaTim(kompetisi, anggotaList);

            // Aturan 6: Kuota bimbingan dosen pembimbing belum penuh
            DosenPembimbing dosen = dosenDao.findById(idDosen);
            if (dosen == null) {
                throw new ValidasiBisnisException("Dosen pembimbing tidak ditemukan.");
            }
            int aktifBimbingan = pendaftaranDao.countBimbinganAktifDosen(idDosen);
            if (aktifBimbingan >= dosen.getKuotaBimbingan()) {
                throw new ValidasiBisnisException("Kuota bimbingan " + dosen.getNamaLengkap()
                        + " sudah penuh (" + aktifBimbingan + "/" + dosen.getKuotaBimbingan() + " tim aktif).");
            }

            double[] biaya = hitungEstimasiBiaya(kompetisi);
            int seq = pendaftaranDao.getNextSequenceNumber();
            LocalDate today = LocalDate.now();
            String kodeReg = FormatUtil.buatKodeRegistrasi(today.getYear(), seq);

            PendaftaranTim header = new PendaftaranTim();
            header.setKodeRegistrasi(kodeReg);
            header.setIdKompetisi(idKompetisi);
            header.setIdDosen(idDosen);
            header.setIdUser(operator.getId());
            header.setNamaTim(cleanNamaTim);
            header.setTanggalDaftar(today);
            header.setTotalBiaya(biaya[0]);
            header.setSubsidiKampus(biaya[1]);
            header.setBiayaMandiri(biaya[2]);
            header.setStatus(AppConstants.STATUS_MENUNGGU);
            header.setDaftarAnggota(anggotaList);

            int newId = pendaftaranDao.insertWithTransaction(header, anggotaList);
            header.setId(newId);
            return header;
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal menyimpan pendaftaran tim ke database: " + e.getMessage(), e);
        }
    }

    private void validasiAnggotaTim(Kompetisi kompetisi, List<AnggotaTim> anggotaList)
            throws ArenaKampusException, SQLException {
        if (anggotaList == null || anggotaList.isEmpty()) {
            throw new ValidasiBisnisException("Minimal harus ada 1 mahasiswa sebagai anggota tim.");
        }
        int maks = kompetisi.getMaksAnggotaKategori();
        if (anggotaList.size() > maks) {
            throw new ValidasiBisnisException("Jumlah anggota (" + anggotaList.size()
                    + ") melebihi batas maksimal kategori " + kompetisi.getNamaKategori()
                    + " (" + maks + " orang).");
        }

        int jumlahKetua = 0;
        Set<Integer> uniqueMhs = new HashSet<>();
        for (AnggotaTim a : anggotaList) {
            if (!uniqueMhs.add(a.getIdMahasiswa())) {
                throw new ValidasiBisnisException("Mahasiswa " + a.getNamaMahasiswa()
                        + " dimasukkan lebih dari satu kali dalam tim yang sama.");
            }
            if (AppConstants.PERAN_KETUA.equalsIgnoreCase(a.getPeranTim())) {
                jumlahKetua++;
            }
            if (pendaftaranDao.isMahasiswaSudahTerdaftar(kompetisi.getId(), a.getIdMahasiswa())) {
                throw new ValidasiBisnisException("Mahasiswa " + a.getNamaMahasiswa()
                        + " sudah terdaftar pada tim lain di kompetisi '" + kompetisi.getNamaKompetisi() + "'.");
            }
        }
        if (jumlahKetua != 1) {
            throw new ValidasiBisnisException("Setiap tim wajib memiliki tepat 1 orang KETUA.");
        }
    }

    public void ubahStatusPendaftaran(int idPendaftaran, String statusBaru, User user) throws ArenaKampusException {
        if (!user.isAdmin()) {
            throw new ValidasiBisnisException("Hanya pengguna dengan role ADMIN yang dapat mengubah status persetujuan.");
        }
        try {
            pendaftaranDao.updateStatus(idPendaftaran, statusBaru);
        } catch (KuotaPenuhException e) {
            throw e;
        } catch (SQLException e) {
            if ("Pendaftaran tidak ditemukan.".equals(e.getMessage())) {
                throw new ValidasiBisnisException("Data pendaftaran tidak ditemukan.");
            }
            throw new ArenaKampusException("Gagal memperbarui status pendaftaran: " + e.getMessage(), e);
        }
    }

    public double getTotalSubsidiDisetujui() throws ArenaKampusException {
        try {
            return pendaftaranDao.sumTotalSubsidiDisetujui();
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal menghitung total subsidi: " + e.getMessage(), e);
        }
    }
}
