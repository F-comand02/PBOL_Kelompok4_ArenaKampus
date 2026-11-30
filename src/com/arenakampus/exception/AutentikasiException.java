package com.arenakampus.exception;

/**
 * Dilempar saat proses autentikasi login gagal (username/password tidak cocok).
 */
public class AutentikasiException extends ArenaKampusException {

    public AutentikasiException(String message) {
        super(message);
    }
}
