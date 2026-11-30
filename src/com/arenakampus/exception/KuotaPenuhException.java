package com.arenakampus.exception;

public class KuotaPenuhException extends Exception {
    public KuotaPenuhException(String message) {
        super(message);
    }
}
public class KuotaPenuhException extends ArenaKampusException {

    private final String namaKompetisi;

    public KuotaPenuhException(String namaKompetisi) {
        super("Pendaftaran ditolak: Kuota tim untuk kompetisi '" + namaKompetisi + "' sudah penuh atau ditutup.");
        this.namaKompetisi = namaKompetisi;
    }

    public String getNamaKompetisi() {
        return namaKompetisi;
    }
}
