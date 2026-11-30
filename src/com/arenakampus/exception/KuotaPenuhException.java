package com.arenakampus.exception;

/**
 * Dilempar saat tim mencoba mendaftar pada kompetisi yang kuotanya sudah habis
 * atau status kompetisinya sudah TUTUP.
 */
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
