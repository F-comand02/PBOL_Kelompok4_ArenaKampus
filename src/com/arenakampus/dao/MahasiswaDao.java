package com.arenakampus.dao;

import com.arenakampus.config.DatabaseConnection;
import com.arenakampus.model.Mahasiswa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk Data Master 3: mahasiswa.
 */
public class MahasiswaDao implements CrudDao<Mahasiswa> {

    @Override
    public List<Mahasiswa> findAll() throws SQLException {
        String sql = "SELECT id_mahasiswa, nim, nama_lengkap, prodi, angkatan, no_hp, status_aktif "
                + "FROM mahasiswa ORDER BY id_mahasiswa ASC";
        List<Mahasiswa> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Mahasiswa> findAktif() throws SQLException {
        String sql = "SELECT id_mahasiswa, nim, nama_lengkap, prodi, angkatan, no_hp, status_aktif "
                + "FROM mahasiswa WHERE status_aktif = TRUE ORDER BY nama_lengkap ASC";
        List<Mahasiswa> list = new ArrayList<>();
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
    public Mahasiswa findById(int id) throws SQLException {
        String sql = "SELECT id_mahasiswa, nim, nama_lengkap, prodi, angkatan, no_hp, status_aktif "
                + "FROM mahasiswa WHERE id_mahasiswa = ?";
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
    public List<Mahasiswa> search(String keyword) throws SQLException {
        String sql = "SELECT id_mahasiswa, nim, nama_lengkap, prodi, angkatan, no_hp, status_aktif "
                + "FROM mahasiswa "
                + "WHERE LOWER(nim) LIKE ? OR LOWER(nama_lengkap) LIKE ? OR LOWER(prodi) LIKE ? "
                + "ORDER BY id_mahasiswa ASC";
        List<Mahasiswa> list = new ArrayList<>();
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
    public int insert(Mahasiswa entity) throws SQLException {
        String sql = "INSERT INTO mahasiswa (nim, nama_lengkap, prodi, angkatan, no_hp, status_aktif) "
                + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id_mahasiswa";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getNim());
            ps.setString(2, entity.getNamaLengkap());
            ps.setString(3, entity.getProdi());
            ps.setInt(4, entity.getAngkatan());
            ps.setString(5, entity.getNoHp());
            ps.setBoolean(6, entity.isStatusAktif());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    @Override
    public boolean update(Mahasiswa entity) throws SQLException {
        String sql = "UPDATE mahasiswa SET nim = ?, nama_lengkap = ?, prodi = ?, "
                + "angkatan = ?, no_hp = ?, status_aktif = ? WHERE id_mahasiswa = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getNim());
            ps.setString(2, entity.getNamaLengkap());
            ps.setString(3, entity.getProdi());
            ps.setInt(4, entity.getAngkatan());
            ps.setString(5, entity.getNoHp());
            ps.setBoolean(6, entity.isStatusAktif());
            ps.setInt(7, entity.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM mahasiswa WHERE id_mahasiswa = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Mahasiswa mapRow(ResultSet rs) throws SQLException {
        return new Mahasiswa(
                rs.getInt("id_mahasiswa"),
                rs.getString("nim"),
                rs.getString("nama_lengkap"),
                rs.getString("prodi"),
                rs.getInt("angkatan"),
                rs.getString("no_hp"),
                rs.getBoolean("status_aktif")
        );
    }
}
