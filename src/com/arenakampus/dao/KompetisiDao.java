package com.arenakampus.dao;

import com.arenakampus.config.DatabaseConnection;
import com.arenakampus.model.Kompetisi;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk Data Master 2: kompetisi (berelasi JOIN dengan kategori_lomba).
 */
public class KompetisiDao implements CrudDao<Kompetisi> {

    private static final String BASE_SELECT =
            "SELECT k.id_kompetisi, k.id_kategori, kat.nama_kategori, kat.maks_anggota, "
                    + "k.nama_kompetisi, k.penyelenggara, k.tingkat, k.biaya_daftar, "
                    + "k.tanggal_tutup, k.kuota_tim, k.status "
                    + "FROM kompetisi k "
                    + "JOIN kategori_lomba kat ON k.id_kategori = kat.id_kategori ";

    @Override
    public List<Kompetisi> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY k.id_kompetisi ASC";
        List<Kompetisi> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Kompetisi> findKompetisiAktif() throws SQLException {
        String sql = BASE_SELECT + "WHERE k.status = 'BUKA' ORDER BY k.tanggal_tutup ASC";
        List<Kompetisi> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public Kompetisi findById(int id) throws SQLException {
        String sql = BASE_SELECT + "WHERE k.id_kompetisi = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Kompetisi> search(String keyword) throws SQLException {
        String sql = BASE_SELECT
                + "WHERE LOWER(k.nama_kompetisi) LIKE ? OR LOWER(k.penyelenggara) LIKE ? "
                + "OR LOWER(kat.nama_kategori) LIKE ? OR LOWER(k.tingkat) LIKE ? "
                + "ORDER BY k.id_kompetisi ASC";
        List<Kompetisi> list = new ArrayList<>();
        String pattern = "%" + keyword.toLowerCase() + "%";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public int insert(Kompetisi entity) throws SQLException {
        String sql = "INSERT INTO kompetisi (id_kategori, nama_kompetisi, penyelenggara, tingkat, "
                + "biaya_daftar, tanggal_tutup, kuota_tim, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id_kompetisi";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            fillStatement(ps, entity);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    @Override
    public boolean update(Kompetisi entity) throws SQLException {
        String sql = "UPDATE kompetisi SET id_kategori = ?, nama_kompetisi = ?, penyelenggara = ?, "
                + "tingkat = ?, biaya_daftar = ?, tanggal_tutup = ?, kuota_tim = ?, status = ? "
                + "WHERE id_kompetisi = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            fillStatement(ps, entity);
            ps.setInt(9, entity.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM kompetisi WHERE id_kompetisi = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int countKuotaMenipis(int batas) throws SQLException {
        String sql = "SELECT COUNT(*) FROM kompetisi WHERE status = 'BUKA' AND kuota_tim <= ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, batas);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private void fillStatement(PreparedStatement ps, Kompetisi k) throws SQLException {
        ps.setInt(1, k.getIdKategori());
        ps.setString(2, k.getNamaKompetisi());
        ps.setString(3, k.getPenyelenggara());
        ps.setString(4, k.getTingkat());
        ps.setDouble(5, k.getBiayaDaftar());
        ps.setDate(6, Date.valueOf(k.getTanggalTutup()));
        ps.setInt(7, k.getKuotaTim());
        ps.setString(8, k.getStatus());
    }

    private Kompetisi mapRow(ResultSet rs) throws SQLException {
        Kompetisi k = new Kompetisi(
                rs.getInt("id_kompetisi"),
                rs.getInt("id_kategori"),
                rs.getString("nama_kompetisi"),
                rs.getString("penyelenggara"),
                rs.getString("tingkat"),
                rs.getDouble("biaya_daftar"),
                rs.getDate("tanggal_tutup").toLocalDate(),
                rs.getInt("kuota_tim"),
                rs.getString("status")
        );
        k.setNamaKategori(rs.getString("nama_kategori"));
        k.setMaksAnggotaKategori(rs.getInt("maks_anggota"));
        return k;
    }
}
