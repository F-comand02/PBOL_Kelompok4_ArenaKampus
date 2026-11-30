package com.arenakampus.dao;

import com.arenakampus.config.DatabaseConnection;
import com.arenakampus.model.KategoriLomba;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk Data Master 1: kategori_lomba.
 */
public class KategoriLombaDao implements CrudDao<KategoriLomba> {

    @Override
    public List<KategoriLomba> findAll() throws SQLException {
        String sql = "SELECT id_kategori, kode_kategori, nama_kategori, tingkat_kesulitan, maks_anggota, keterangan "
                + "FROM kategori_lomba ORDER BY id_kategori ASC";
        List<KategoriLomba> list = new ArrayList<>();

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
    public KategoriLomba findById(int id) throws SQLException {
        String sql = "SELECT id_kategori, kode_kategori, nama_kategori, tingkat_kesulitan, maks_anggota, keterangan "
                + "FROM kategori_lomba WHERE id_kategori = ?";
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
    public List<KategoriLomba> search(String keyword) throws SQLException {
        String sql = "SELECT id_kategori, kode_kategori, nama_kategori, tingkat_kesulitan, maks_anggota, keterangan "
                + "FROM kategori_lomba "
                + "WHERE LOWER(kode_kategori) LIKE ? OR LOWER(nama_kategori) LIKE ? OR LOWER(tingkat_kesulitan) LIKE ? "
                + "ORDER BY id_kategori ASC";
        List<KategoriLomba> list = new ArrayList<>();
        String pattern = "%" + keyword.toLowerCase() + "%";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public int insert(KategoriLomba entity) throws SQLException {
        String sql = "INSERT INTO kategori_lomba (kode_kategori, nama_kategori, tingkat_kesulitan, maks_anggota, keterangan) "
                + "VALUES (?, ?, ?, ?, ?) RETURNING id_kategori";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getKodeKategori());
            ps.setString(2, entity.getNamaKategori());
            ps.setString(3, entity.getTingkatKesulitan());
            ps.setInt(4, entity.getMaksAnggota());
            ps.setString(5, entity.getKeterangan());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    @Override
    public boolean update(KategoriLomba entity) throws SQLException {
        String sql = "UPDATE kategori_lomba SET kode_kategori = ?, nama_kategori = ?, tingkat_kesulitan = ?, "
                + "maks_anggota = ?, keterangan = ? WHERE id_kategori = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getKodeKategori());
            ps.setString(2, entity.getNamaKategori());
            ps.setString(3, entity.getTingkatKesulitan());
            ps.setInt(4, entity.getMaksAnggota());
            ps.setString(5, entity.getKeterangan());
            ps.setInt(6, entity.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM kategori_lomba WHERE id_kategori = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private KategoriLomba mapRow(ResultSet rs) throws SQLException {
        return new KategoriLomba(
                rs.getInt("id_kategori"),
                rs.getString("kode_kategori"),
                rs.getString("nama_kategori"),
                rs.getString("tingkat_kesulitan"),
                rs.getInt("maks_anggota"),
                rs.getString("keterangan")
        );
    }
}
