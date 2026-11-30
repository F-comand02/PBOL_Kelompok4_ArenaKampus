package com.arenakampus.exception;

/**
 * Dilempar saat input pengguna atau operasi transaksi melanggar aturan bisnis
 * (misalnya jumlah anggota melebihi batas kategori atau mahasiswa sudah terdaftar).
 */
public class ValidasiBisnisException extends ArenaKampusException {

    public ValidasiBisnisException(String message) {
        super(message);
    }
}
