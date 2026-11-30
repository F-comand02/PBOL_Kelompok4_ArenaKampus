package com.arenakampus.dao;

import com.arenakampus.config.DatabaseConnection;
import com.arenakampus.model.DosenPembimbing;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk Data Master 4: dosen_pembimbing.
 */
public class DosenPembimbingDao implements CrudDao<DosenPembimbing> {

    @Override
    public List<DosenPembimbing> findAll() throws SQLException {
        String sql = "SELECT id_dosen, nidn, nama_dosen, bidang_keahlian, kuota_bimbingan "
                + "FROM dosen_pembimbing ORDER BY id_dosen ASC";
        List<DosenPembimbing> list = new ArrayList<>();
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
    public DosenPembimbing findById(int id) throws SQLException {
        String sql = "SELECT id_dosen, nidn, nama_dosen, bidang_keahlian, kuota_bimbingan "
                + "FROM dosen_pembimbing WHERE id_dosen = ?";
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
    public List<DosenPembimbing> search(String keyword) throws SQLException {
        String sql = "SELECT id_dosen, nidn, nama_dosen, bidang_keahlian, kuota_bimbingan "
                + "FROM dosen_pembimbing "
                + "WHERE LOWER(nidn) LIKE ? OR LOWER(nama_dosen) LIKE ? OR LOWER(bidang_keahlian) LIKE ? "
                + "ORDER BY id_dosen ASC";
        List<DosenPembimbing> list = new ArrayList<>();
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
    public int insert(DosenPembimbing entity) throws SQLException {
        String sql = "INSERT INTO dosen_pembimbing (nidn, nama_dosen, bidang_keahlian, kuota_bimbingan) "
                + "VALUES (?, ?, ?, ?) RETURNING id_dosen";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getNidn());
            ps.setString(2, entity.getNamaLengkap());
            ps.setString(3, entity.getBidangKeahlian());
            ps.setInt(4, entity.getKuotaBimbingan());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    @Override
    public boolean update(DosenPembimbing entity) throws SQLException {
        String sql = "UPDATE dosen_pembimbing SET nidn = ?, nama_dosen = ?, bidang_keahlian = ?, "
                + "kuota_bimbingan = ? WHERE id_dosen = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getNidn());
            ps.setString(2, entity.getNamaLengkap());
            ps.setString(3, entity.getBidangKeahlian());
            ps.setInt(4, entity.getKuotaBimbingan());
            ps.setInt(5, entity.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM dosen_pembimbing WHERE id_dosen = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private DosenPembimbing mapRow(ResultSet rs) throws SQLException {
        return new DosenPembimbing(
                rs.getInt("id_dosen"),
                rs.getString("nidn"),
                rs.getString("nama_dosen"),
                rs.getString("bidang_keahlian"),
                rs.getInt("kuota_bimbingan")
        );
    }
}
