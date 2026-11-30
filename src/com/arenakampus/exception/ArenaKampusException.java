package com.arenakampus.exception;

/**
 * Base custom checked exception untuk seluruh kesalahan domain pada aplikasi ArenaKampus
 * (Penerapan Materi Pertemuan 04: Custom Exception).
 */
public class ArenaKampusException extends Exception {

    public ArenaKampusException(String message) {
        super(message);
    }

    public ArenaKampusException(String message, Throwable cause) {
        super(message, cause);
    }
}
