package com.arenakampus.dao;

import com.arenakampus.config.AppConstants;
import com.arenakampus.config.DatabaseConnection;
import com.arenakampus.exception.KuotaPenuhException;
import com.arenakampus.model.AnggotaTim;
import com.arenakampus.model.PendaftaranTim;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PendaftaranTimDAO {

    private static final String BASE_SELECT =
            "SELECT p.id_pendaftaran, p.kode_registrasi, p.id_kompetisi, k.nama_kompetisi, "
                    + "k.tingkat AS tingkat_kompetisi, kat.nama_kategori, p.id_dosen, "
                    + "d.nama_dosen, p.id_user, u.nama_lengkap AS nama_operator, "
                    + "p.nama_tim, p.tanggal_daftar, p.total_biaya, p.subsidi_kampus, "
                    + "p.biaya_mandiri, p.status "
                    + "FROM pendaftaran_tim p "
                    + "JOIN kompetisi k ON p.id_kompetisi = k.id_kompetisi "
                    + "JOIN kategori_lomba kat ON k.id_kategori = kat.id_kategori "
                    + "JOIN dosen_pembimbing d ON p.id_dosen = d.id_dosen "
                    + "JOIN users u ON p.id_user = u.id_user ";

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

    public List<PendaftaranTim> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY p.id_pendaftaran DESC";
        List<PendaftaranTim> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapPendaftaranRow(rs));
            }
        }
        return list;
    }

    public List<PendaftaranTim> searchByKeyword(String keyword) throws SQLException {
        String sql = BASE_SELECT
                + "WHERE LOWER(p.kode_registrasi) LIKE ? "
                + "OR LOWER(p.nama_tim) LIKE ? "
                + "OR LOWER(k.nama_kompetisi) LIKE ? "
                + "OR LOWER(d.nama_dosen) LIKE ? "
                + "ORDER BY p.id_pendaftaran DESC";
        List<PendaftaranTim> list = new ArrayList<>();
        String pattern = "%" + keyword.toLowerCase() + "%";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPendaftaranRow(rs));
                }
            }
        }
        return list;
    }

    public List<PendaftaranTim> filterLaporan(String status, String tingkat,
                                              LocalDate dari, LocalDate sampai) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (status != null && !status.trim().isEmpty() && !"SEMUA".equalsIgnoreCase(status.trim())) {
            sql.append("AND p.status = ? ");
            params.add(status.trim());
        }
        if (tingkat != null && !tingkat.trim().isEmpty() && !"SEMUA".equalsIgnoreCase(tingkat.trim())) {
            sql.append("AND k.tingkat = ? ");
            params.add(tingkat.trim());
        }
        if (dari != null) {
            sql.append("AND p.tanggal_daftar >= ? ");
            params.add(Date.valueOf(dari));
        }
        if (sampai != null) {
            sql.append("AND p.tanggal_daftar <= ? ");
            params.add(Date.valueOf(sampai));
        }
        sql.append("ORDER BY p.tanggal_daftar DESC, p.id_pendaftaran DESC");

        List<PendaftaranTim> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPendaftaranRow(rs));
                }
            }
        }
        return list;
    }

    public List<AnggotaTim> findAnggotaByPendaftaran(int idPendaftaran) throws SQLException {
        String sql = "SELECT a.id_anggota, a.id_pendaftaran, a.id_mahasiswa, "
                + "m.nim, m.nama_lengkap, m.prodi, a.peran_tim "
                + "FROM anggota_tim a "
                + "JOIN mahasiswa m ON a.id_mahasiswa = m.id_mahasiswa "
                + "WHERE a.id_pendaftaran = ? "
                + "ORDER BY CASE WHEN a.peran_tim = 'KETUA' THEN 0 ELSE 1 END, m.nama_lengkap ASC";
        List<AnggotaTim> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPendaftaran);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AnggotaTim a = new AnggotaTim();
                    a.setId(rs.getInt("id_anggota"));
                    a.setIdPendaftaran(rs.getInt("id_pendaftaran"));
                    a.setIdMahasiswa(rs.getInt("id_mahasiswa"));
                    a.setNimMahasiswa(rs.getString("nim"));
                    a.setNamaMahasiswa(rs.getString("nama_lengkap"));
                    a.setProdiMahasiswa(rs.getString("prodi"));
                    a.setPeranTim(rs.getString("peran_tim"));
                    list.add(a);
                }
            }
        }
        return list;
    }

    public int countBimbinganAktifDosen(int idDosen) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pendaftaran_tim "
                + "WHERE id_dosen = ? AND status IN (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDosen);
            ps.setString(2, AppConstants.STATUS_MENUNGGU);
            ps.setString(3, AppConstants.STATUS_DISETUJUI);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public int getNextSequenceNumber() throws SQLException {
        String sql = "SELECT COALESCE(MAX(id_pendaftaran), 0) + 1 FROM pendaftaran_tim";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public double sumTotalSubsidiDisetujui() throws SQLException {
        String sql = "SELECT COALESCE(SUM(subsidi_kampus), 0) FROM pendaftaran_tim WHERE status = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, AppConstants.STATUS_DISETUJUI);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getDouble(1);
            }
        }
    }

    private PendaftaranTim mapPendaftaranRow(ResultSet rs) throws SQLException {
        PendaftaranTim p = new PendaftaranTim();
        p.setId(rs.getInt("id_pendaftaran"));
        p.setKodeRegistrasi(rs.getString("kode_registrasi"));
        p.setIdKompetisi(rs.getInt("id_kompetisi"));
        p.setNamaKompetisi(rs.getString("nama_kompetisi"));
        p.setTingkatKompetisi(rs.getString("tingkat_kompetisi"));
        p.setNamaKategori(rs.getString("nama_kategori"));
        p.setIdDosen(rs.getInt("id_dosen"));
        p.setNamaDosen(rs.getString("nama_dosen"));
        p.setIdUser(rs.getInt("id_user"));
        p.setNamaOperator(rs.getString("nama_operator"));
        p.setNamaTim(rs.getString("nama_tim"));
        Date tgl = rs.getDate("tanggal_daftar");
        if (tgl != null) {
            p.setTanggalDaftar(tgl.toLocalDate());
        }
        p.setTotalBiaya(rs.getDouble("total_biaya"));
        p.setSubsidiKampus(rs.getDouble("subsidi_kampus"));
        p.setBiayaMandiri(rs.getDouble("biaya_mandiri"));
        p.setStatus(rs.getString("status"));
        return p;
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