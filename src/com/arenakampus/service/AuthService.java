package com.arenakampus.service;

import com.arenakampus.dao.UserDao;
import com.arenakampus.exception.AutentikasiException;
import com.arenakampus.exception.ArenaKampusException;
import com.arenakampus.model.User;
import com.arenakampus.util.FormatUtil;

import java.sql.SQLException;

public class AuthService {

    private final UserDao userDao;

    public AuthService() {
        this.userDao = new UserDao();
    }

    public User login(String username, String password) throws ArenaKampusException {
        String cleanUser = FormatUtil.sanitize(username);
        String cleanPass = FormatUtil.sanitize(password);

        if (cleanUser.isEmpty() || cleanPass.isEmpty()) {
            throw new AutentikasiException("Username dan password wajib diisi.");
        }

        try {
            User user = userDao.findByUsernameAndPassword(cleanUser, cleanPass);
            if (user == null) {
                throw new AutentikasiException("Username atau password salah. Silakan periksa kembali.");
            }
            return user;
        } catch (SQLException e) {
            throw new ArenaKampusException("Gagal terhubung ke database saat login: " + e.getMessage(), e);
        }
    }
}
