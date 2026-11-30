package com.arenakampus.service;

import com.arenakampus.config.AppConstants;
import com.arenakampus.dao.DosenPembimbingDao;
import com.arenakampus.dao.KategoriLombaDao;
import com.arenakampus.dao.KompetisiDao;
import com.arenakampus.dao.MahasiswaDao;
import com.arenakampus.exception.ArenaKampusException;
import com.arenakampus.exception.ValidasiBisnisException;
import com.arenakampus.model.DosenPembimbing;
import com.arenakampus.model.KategoriLomba;
import com.arenakampus.model.Kompetisi;
import com.arenakampus.model.Mahasiswa;
import com.arenakampus.model.Person;
import com.arenakampus.util.FormatUtil;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MasterDataService {

    private final KategoriLombaDao kategoriDao;
    private final KompetisiDao kompetisiDao;
    private final MahasiswaDao mahasiswaDao;
    private final DosenPembimbingDao dosenDao;

    public MasterDataService() {
        this.kategoriDao = new KategoriLombaDao();
        this.kompetisiDao = new KompetisiDao();
        this.mahasiswaDao = new MahasiswaDao();
        this.dosenDao = new DosenPembimbingDao();
    }

    public List<KategoriLomba> getAllKategori() throws ArenaKampusException {
        try {
            return kategoriDao.findAll();
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal memuat data kategori lomba: " + e.getMessage(), e);
        }
    }

    public List<KategoriLomba> searchKategori(String keyword) throws ArenaKampusException {
        try {
            String clean = FormatUtil.sanitize(keyword);
            return clean.isEmpty() ? kategoriDao.findAll() : kategoriDao.search(clean);
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal mencari kategori lomba: " + e.getMessage(), e);
        }
    }

    public void saveKategori(KategoriLomba k, boolean isUpdate) throws ArenaKampusException {
        validateKategori(k);
        try {
            if (isUpdate) {
                kategoriDao.update(k);
            } else {
                kategoriDao.insert(k);
            }
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal menyimpan kategori (kode mungkin sudah dipakai): " + e.getMessage(), e);
        }
    }

    public void deleteKategori(int id) throws ArenaKampusException {
        try {
            kategoriDao.delete(id);
        } catch (SQLException e) {
            throw new ArenaKampusException("Kategori tidak dapat dihapus karena masih digunakan oleh data kompetisi.", e);
        }
    }

    private void validateKategori(KategoriLomba k) throws ValidasiBisnisException {
        if (FormatUtil.sanitize(k.getKodeKategori()).isEmpty()) {
            throw new ValidasiBisnisException("Kode kategori tidak boleh kosong.");
        }
        if (FormatUtil.sanitize(k.getNamaKategori()).isEmpty()) {
            throw new ValidasiBisnisException("Nama kategori tidak boleh kosong.");
        }
        if (k.getMaksAnggota() < AppConstants.MIN_ANGGOTA_TIM
                || k.getMaksAnggota() > AppConstants.MAX_ANGGOTA_KATEGORI) {
            throw new ValidasiBisnisException("Maksimal anggota harus antara "
                    + AppConstants.MIN_ANGGOTA_TIM + " sampai " + AppConstants.MAX_ANGGOTA_KATEGORI + ".");
        }
    }

    public List<Kompetisi> getAllKompetisi() throws ArenaKampusException {
        try {
            return kompetisiDao.findAll();
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal memuat data kompetisi: " + e.getMessage(), e);
        }
    }

    public List<Kompetisi> getKompetisiAktif() throws ArenaKampusException {
        try {
            return kompetisiDao.findKompetisiAktif();
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal memuat kompetisi aktif: " + e.getMessage(), e);
        }
    }

    public List<Kompetisi> searchKompetisi(String keyword) throws ArenaKampusException {
        try {
            String clean = FormatUtil.sanitize(keyword);
            return clean.isEmpty() ? kompetisiDao.findAll() : kompetisiDao.search(clean);
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal mencari kompetisi: " + e.getMessage(), e);
        }
    }

    public void saveKompetisi(Kompetisi k, boolean isUpdate) throws ArenaKampusException {
        validateKompetisi(k);
        try {
            if (isUpdate) {
                kompetisiDao.update(k);
            } else {
                kompetisiDao.insert(k);
            }
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal menyimpan data kompetisi: " + e.getMessage(), e);
        }
    }

    public void deleteKompetisi(int id) throws ArenaKampusException {
        try {
            kompetisiDao.delete(id);
        } catch (SQLException e) {
            throw new ArenaKampusException("Kompetisi tidak dapat dihapus karena sudah memiliki data pendaftaran tim.", e);
        }
    }

    public int countKompetisiKuotaMenipis() throws ArenaKampusException {
        try {
            return kompetisiDao.countKuotaMenipis(AppConstants.BATAS_KUOTA_MENIPIS);
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal menghitung kompetisi kuota menipis: " + e.getMessage(), e);
        }
    }

    private void validateKompetisi(Kompetisi k) throws ValidasiBisnisException {
        if (k.getIdKategori() <= 0) {
            throw new ValidasiBisnisException("Kategori lomba wajib dipilih.");
        }
        if (FormatUtil.sanitize(k.getNamaKompetisi()).isEmpty()) {
            throw new ValidasiBisnisException("Nama kompetisi tidak boleh kosong.");
        }
        if (FormatUtil.sanitize(k.getPenyelenggara()).isEmpty()) {
            throw new ValidasiBisnisException("Penyelenggara tidak boleh kosong.");
        }
        if (k.getBiayaDaftar() < 0) {
            throw new ValidasiBisnisException("Biaya pendaftaran tidak boleh bernilai negatif.");
        }
        if (k.getKuotaTim() < 0) {
            throw new ValidasiBisnisException("Kuota tim tidak boleh bernilai negatif.");
        }
        if (k.getTanggalTutup() == null) {
            throw new ValidasiBisnisException("Tanggal penutupan kompetisi wajib diisi (format yyyy-MM-dd).");
        }
    }

    public List<Mahasiswa> getAllMahasiswa() throws ArenaKampusException {
        try {
            return mahasiswaDao.findAll();
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal memuat data mahasiswa: " + e.getMessage(), e);
        }
    }

    public List<Mahasiswa> getMahasiswaAktif() throws ArenaKampusException {
        try {
            return mahasiswaDao.findAktif();
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal memuat mahasiswa aktif: " + e.getMessage(), e);
        }
    }

    public List<Mahasiswa> searchMahasiswa(String keyword) throws ArenaKampusException {
        try {
            String clean = FormatUtil.sanitize(keyword);
            return clean.isEmpty() ? mahasiswaDao.findAll() : mahasiswaDao.search(clean);
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal mencari data mahasiswa: " + e.getMessage(), e);
        }
    }

    public void saveMahasiswa(Mahasiswa m, boolean isUpdate) throws ArenaKampusException {
        validateMahasiswa(m);
        try {
            if (isUpdate) {
                mahasiswaDao.update(m);
            } else {
                mahasiswaDao.insert(m);
            }
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal menyimpan mahasiswa (NIM mungkin sudah terdaftar): " + e.getMessage(), e);
        }
    }

    public void deleteMahasiswa(int id) throws ArenaKampusException {
        try {
            mahasiswaDao.delete(id);
        } catch (SQLException e) {
            throw new ArenaKampusException("Mahasiswa tidak dapat dihapus karena tercatat dalam riwayat tim delegasi.", e);
        }
    }

    private void validateMahasiswa(Mahasiswa m) throws ValidasiBisnisException {
        if (FormatUtil.sanitize(m.getNim()).isEmpty()) {
            throw new ValidasiBisnisException("NIM mahasiswa wajib diisi.");
        }
        if (FormatUtil.sanitize(m.getNamaLengkap()).isEmpty()) {
            throw new ValidasiBisnisException("Nama lengkap mahasiswa wajib diisi.");
        }
        if (FormatUtil.sanitize(m.getProdi()).isEmpty()) {
            throw new ValidasiBisnisException("Program studi wajib diisi.");
        }
        if (m.getAngkatan() < AppConstants.MIN_ANGKATAN || m.getAngkatan() > AppConstants.MAX_ANGKATAN) {
            throw new ValidasiBisnisException("Angkatan harus di antara "
                    + AppConstants.MIN_ANGKATAN + " dan " + AppConstants.MAX_ANGKATAN + ".");
        }
    }

    public List<DosenPembimbing> getAllDosen() throws ArenaKampusException {
        try {
            return dosenDao.findAll();
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal memuat data dosen pembimbing: " + e.getMessage(), e);
        }
    }

    public List<DosenPembimbing> searchDosen(String keyword) throws ArenaKampusException {
        try {
            String clean = FormatUtil.sanitize(keyword);
            return clean.isEmpty() ? dosenDao.findAll() : dosenDao.search(clean);
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal mencari data dosen: " + e.getMessage(), e);
        }
    }

    public void saveDosen(DosenPembimbing d, boolean isUpdate) throws ArenaKampusException {
        validateDosen(d);
        try {
            if (isUpdate) {
                dosenDao.update(d);
            } else {
                dosenDao.insert(d);
            }
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal menyimpan dosen (NIDN mungkin sudah terdaftar): " + e.getMessage(), e);
        }
    }

    public void deleteDosen(int id) throws ArenaKampusException {
        try {
            dosenDao.delete(id);
        } catch (SQLException e) {
            throw new ArenaKampusException("Dosen tidak dapat dihapus karena masih membimbing tim delegasi.", e);
        }
    }

    private void validateDosen(DosenPembimbing d) throws ValidasiBisnisException {
        if (FormatUtil.sanitize(d.getNidn()).isEmpty()) {
            throw new ValidasiBisnisException("NIDN dosen wajib diisi.");
        }
        if (FormatUtil.sanitize(d.getNamaLengkap()).isEmpty()) {
            throw new ValidasiBisnisException("Nama dosen wajib diisi.");
        }
        if (FormatUtil.sanitize(d.getBidangKeahlian()).isEmpty()) {
            throw new ValidasiBisnisException("Bidang keahlian dosen wajib diisi.");
        }
        if (d.getKuotaBimbingan() < 1 || d.getKuotaBimbingan() > 20) {
            throw new ValidasiBisnisException("Kuota bimbingan dosen harus antara 1 sampai 20 tim.");
        }
    }

    public List<Person> getDaftarCivitasPolimorfik() throws ArenaKampusException {
        List<Person> civitas = new ArrayList<>();
        civitas.addAll(getAllDosen());
        civitas.addAll(getAllMahasiswa());
        return civitas;
    }
}
