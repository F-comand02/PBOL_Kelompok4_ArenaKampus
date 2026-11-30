package com.arenakampus.dao;

import java.sql.SQLException;
import java.util.List;

/**
 * Generic Interface kontrak operasi CRUD untuk seluruh DAO Data Master
 * (Penerapan Pertemuan 06: Interface & Standar Kode Scalable).
 */
public interface CrudDao<T> {

    List<T> findAll() throws SQLException;

    T findById(int id) throws SQLException;

    List<T> search(String keyword) throws SQLException;

    int insert(T entity) throws SQLException;

    boolean update(T entity) throws SQLException;

    boolean delete(int id) throws SQLException;
}
