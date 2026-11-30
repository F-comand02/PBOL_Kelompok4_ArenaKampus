package com.arenakampus.exception;

public class ArenaKampusException extends Exception {

    public ArenaKampusException(String message) {
        super(message);
    }

    public ArenaKampusException(String message, Throwable cause) {
        super(message, cause);
    }
}
