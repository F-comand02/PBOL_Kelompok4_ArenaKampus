package com.arenakampus.dao;

import com.arenakampus.config.AppConstants;
import com.arenakampus.config.DatabaseConnection;
import com.arenakampus.exception.KuotaPenuhException;
import com.arenakampus.model.AnggotaTim;
import com.arenakampus.model.PendaftaranTim;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class PendaftaranTimDAO {

    private static final String SQL_KURANGI_KUOTA =
            "UPDATE kompetisi SET kuota_tim = kuota_tim - ? "
                    + "WHERE id_kompetisi = ? AND kuota_tim >= ?";

    private static final String SQL_TAMBAH_KUOTA =
            "UPDATE kompetisi SET kuota_tim = kuota_tim + ? WHERE id_kompetisi = ?";

    private static final String SQL_INSERT_HEADER =
            "INSERT INTO pendaftaran_tim (kode_registrasi, id_kompetisi, id_dosen, id_user, "
                    + "nama_tim, tanggal_daftar, total_biaya, subsidi_kampus, biaya_mandiri, status) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id_pendaftaran";

    private static final String SQL_INSERT_DETAIL =
            "INSERT INTO anggota_tim (id_pendaftaran, id_mahasiswa, peran_tim) VALUES (?, ?, ?)";

    private static final String SQL_LOCK_PENDAFTARAN =
            "SELECT id_kompetisi, status FROM pendaftaran_tim WHERE id_pendaftaran = ? FOR UPDATE";

    private static final String SQL_UPDATE_STATUS =
            "UPDATE pendaftaran_tim SET status = ? WHERE id_pendaftaran = ?";

    private static final String SQL_MAKS_ANGGOTA =
            "SELECT kl.maks_anggota FROM kompetisi k "
                    + "JOIN kategori_lomba kl ON kl.id_kategori = k.id_kategori "
                    + "WHERE k.id_kompetisi = ?";

    private static final String SQL_MAHASISWA_SUDAH_TERDAFTAR =
            "SELECT COUNT(*) FROM anggota_tim a "
                    + "JOIN pendaftaran_tim p ON p.id_pendaftaran = a.id_pendaftaran "
                    + "WHERE p.id_kompetisi = ? AND a.id_mahasiswa = ? AND p.status <> ?";

    /** Header + batch detail + kurangi kuota dalam satu transaksi. Return id_pendaftaran baru. */
    public int insertWithTransaction(PendaftaranTim p, List<AnggotaTim> anggota)
            throws SQLException, KuotaPenuhException {

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Kurangi kuota (bersyarat). 0 baris terupdate = kuota habis.
            try (PreparedStatement ps = conn.prepareStatement(SQL_KURANGI_KUOTA)) {
                int i = 1;
                ps.setInt(i++, AppConstants.KUOTA_PER_PENDAFTARAN);
                ps.setInt(i++, p.getIdKompetisi());
                ps.setInt(i++, AppConstants.KUOTA_PER_PENDAFTARAN);
                if (ps.executeUpdate() < AppConstants.BARIS_TERUPDATE_MIN) {
                    throw new KuotaPenuhException(
                            "Kuota kompetisi sudah penuh, pendaftaran tidak dapat diproses.");
                }
            }

            // 2. Insert header
            int idPendaftaran;
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_HEADER)) {
                int i = 1;
                ps.setString(i++, p.getKodeRegistrasi());
                ps.setInt(i++, p.getIdKompetisi());
                ps.setInt(i++, p.getIdDosen());
                ps.setInt(i++, p.getIdUser());
                ps.setString(i++, p.getNamaTim());
                ps.setDate(i++, java.sql.Date.valueOf(p.getTanggalDaftar()));
                ps.setDouble(i++, p.getTotalBiaya());
                ps.setDouble(i++, p.getSubsidiKampus());
                ps.setDouble(i++, p.getBiayaMandiri());
                ps.setString(i++, AppConstants.STATUS_MENUNGGU);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    idPendaftaran = rs.getInt("id_pendaftaran");
                }
            }

            // 3. Batch insert detail anggota
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_DETAIL)) {
                for (AnggotaTim a : anggota) {
                    int i = 1;
                    ps.setInt(i++, idPendaftaran);
                    ps.setInt(i++, a.getIdMahasiswa());
                    ps.setString(i++, a.getPeranTim());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            conn.commit();
            return idPendaftaran;

        } catch (SQLException | KuotaPenuhException e) {
            rollbackDiam(conn);
            throw e;
        } finally {
            tutupDiam(conn);
        }
    }

    /**
     * Ubah status. Ke DITOLAK => kuota dikembalikan.
     * Dari DITOLAK ke status lain => kuota diambil lagi (bisa KuotaPenuhException).
     */
    public void updateStatus(int idPendaftaran, String statusBaru)
            throws SQLException, KuotaPenuhException {

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            int idKompetisi;
            String statusLama;
            try (PreparedStatement ps = conn.prepareStatement(SQL_LOCK_PENDAFTARAN)) {
                ps.setInt(1, idPendaftaran);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Pendaftaran tidak ditemukan.");
                    }
                    idKompetisi = rs.getInt("id_kompetisi");
                    statusLama = rs.getString("status");
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_STATUS)) {
                int i = 1;
                ps.setString(i++, statusBaru);
                ps.setInt(i++, idPendaftaran);
                ps.executeUpdate();
            }

            boolean baruDitolak = AppConstants.STATUS_DITOLAK.equals(statusBaru)
                    && !AppConstants.STATUS_DITOLAK.equals(statusLama);
            boolean batalDitolak = AppConstants.STATUS_DITOLAK.equals(statusLama)
                    && !AppConstants.STATUS_DITOLAK.equals(statusBaru);

            if (baruDitolak) {
                try (PreparedStatement ps = conn.prepareStatement(SQL_TAMBAH_KUOTA)) {
                    int i = 1;
                    ps.setInt(i++, AppConstants.KUOTA_PER_PENDAFTARAN);
                    ps.setInt(i++, idKompetisi);
                    ps.executeUpdate();
                }
            } else if (batalDitolak) {
                try (PreparedStatement ps = conn.prepareStatement(SQL_KURANGI_KUOTA)) {
                    int i = 1;
                    ps.setInt(i++, AppConstants.KUOTA_PER_PENDAFTARAN);
                    ps.setInt(i++, idKompetisi);
                    ps.setInt(i++, AppConstants.KUOTA_PER_PENDAFTARAN);
                    if (ps.executeUpdate() < AppConstants.BARIS_TERUPDATE_MIN) {
                        throw new KuotaPenuhException(
                                "Kuota sudah penuh, status tidak dapat dikembalikan.");
                    }
                }
            }

            conn.commit();
        } catch (SQLException | KuotaPenuhException e) {
            rollbackDiam(conn);
            throw e;
        } finally {
            tutupDiam(conn);
        }
    }

    /** Dipakai Service untuk validasi batas anggota. */
    public int getMaksAnggota(int idKompetisi) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_MAKS_ANGGOTA)) {
            ps.setInt(1, idKompetisi);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("maks_anggota");
                }
                throw new SQLException("Kompetisi tidak ditemukan.");
            }
        }
    }

    /** True jika mahasiswa sudah ada di tim lain (non-DITOLAK) pada kompetisi yang sama. */
    public boolean isMahasiswaSudahTerdaftar(int idKompetisi, int idMahasiswa) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_MAHASISWA_SUDAH_TERDAFTAR)) {
            int i = 1;
            ps.setInt(i++, idKompetisi);
            ps.setInt(i++, idMahasiswa);
            ps.setString(i++, AppConstants.STATUS_DITOLAK);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private void rollbackDiam(Connection conn) {
        if (conn != null) {
            try { conn.rollback(); } catch (SQLException ignored) { }
        }
    }

    private void tutupDiam(Connection conn) {
        if (conn != null) {
            try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) { }
        }
    }
}