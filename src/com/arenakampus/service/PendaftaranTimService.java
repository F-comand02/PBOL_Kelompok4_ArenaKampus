package com.arenakampus.service;

import com.arenakampus.config.AppConstants;
import com.arenakampus.dao.PendaftaranTimDAO;
import com.arenakampus.exception.KuotaPenuhException;
import com.arenakampus.exception.ValidasiBisnisException;
import com.arenakampus.model.AnggotaTim;
import com.arenakampus.model.PendaftaranTim;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PendaftaranTimService {

    private final PendaftaranTimDAO dao = new PendaftaranTimDAO();

    public int simpan(PendaftaranTim p, List<AnggotaTim> anggota)
            throws ValidasiBisnisException, KuotaPenuhException, SQLException {

        if (anggota.size() < AppConstants.MIN_ANGGOTA_TIM) {
            throw new ValidasiBisnisException("Tim harus memiliki minimal "
                    + AppConstants.MIN_ANGGOTA_TIM + " anggota.");
        }

        int maks = dao.getMaksAnggota(p.getIdKompetisi());
        if (anggota.size() > maks) {
            throw new ValidasiBisnisException("Jumlah anggota (" + anggota.size()
                    + ") melebihi batas kategori lomba (" + maks + ").");
        }

        long jumlahKetua = anggota.stream()
                .filter(a -> AppConstants.PERAN_KETUA.equals(a.getPeranTim()))
                .count();
        if (jumlahKetua < AppConstants.MIN_KETUA) {
            throw new ValidasiBisnisException("Tim harus memiliki seorang ketua.");
        }
        if (jumlahKetua > AppConstants.MAX_KETUA) {
            throw new ValidasiBisnisException("Ketua tim hanya boleh satu orang.");
        }

        Set<Integer> unik = new HashSet<>();
        for (AnggotaTim a : anggota) {
            if (!unik.add(a.getIdMahasiswa())) {
                throw new ValidasiBisnisException("Mahasiswa " + a.getNamaMahasiswa()
                        + " dipilih lebih dari satu kali.");
            }
            if (dao.isMahasiswaSudahTerdaftar(p.getIdKompetisi(), a.getIdMahasiswa())) {
                throw new ValidasiBisnisException("Mahasiswa " + a.getNamaMahasiswa()
                        + " sudah terdaftar di tim lain pada kompetisi ini.");
            }
        }

        if (p.getKodeRegistrasi() == null || p.getKodeRegistrasi().isBlank()) {
            p.setKodeRegistrasi(AppConstants.PREFIX_KODE_REGISTRASI + System.currentTimeMillis());
        }
        return dao.insertWithTransaction(p, anggota);
    }

    public void ubahStatus(int idPendaftaran, String statusBaru)
            throws KuotaPenuhException, SQLException {
        dao.updateStatus(idPendaftaran, statusBaru);
    }
}