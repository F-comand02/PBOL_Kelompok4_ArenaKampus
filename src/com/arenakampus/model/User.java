package com.arenakampus.model;

import com.arenakampus.config.AppConstants;

/**
 * Model pengguna untuk autentikasi login dan hak akses (ADMIN / OPERATOR).
 */
public class User extends BaseEntity {

    private String username;
    private String password;
    private String namaLengkap;
    private String role;

    public User() {
        super();
    }

    public User(int id, String username, String password, String namaLengkap, String role) {
        super(id);
        this.username = username;
        this.password = password;
        this.namaLengkap = namaLengkap;
        this.role = role;
    }

    public boolean isAdmin() {
        return AppConstants.ROLE_ADMIN.equalsIgnoreCase(this.role);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String getRingkasan() {
        return namaLengkap + " [" + role + "]";
    }

    @Override
    public String toString() {
        return getRingkasan();
    }
}
