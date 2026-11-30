package com.arenakampus.model;

/**
 * Data Master 4: Dosen Pembimbing (mewarisi abstract class Person).
 * Menerapkan Inheritance, super(), dan Method Overriding (Pertemuan 05 & 06).
 */
public class DosenPembimbing extends Person {

    private String nidn;
    private String bidangKeahlian;
    private int kuotaBimbingan;

    public DosenPembimbing() {
        super();
        this.kuotaBimbingan = 3;
    }

    public DosenPembimbing(String nidn, String namaLengkap, String bidangKeahlian, int kuotaBimbingan) {
        this(0, nidn, namaLengkap, bidangKeahlian, kuotaBimbingan);
    }

    public DosenPembimbing(int id, String nidn, String namaLengkap,
                           String bidangKeahlian, int kuotaBimbingan) {
        super(id, namaLengkap);
        this.nidn = nidn;
        this.bidangKeahlian = bidangKeahlian;
        this.kuotaBimbingan = kuotaBimbingan;
    }

    @Override
    public String getIdentitasUnik() {
        return nidn;
    }

    @Override
    public String getPeranAkademik() {
        return "Dosen Pembimbing (" + bidangKeahlian + ")";
    }

    public String getNidn() {
        return nidn;
    }

    public void setNidn(String nidn) {
        this.nidn = nidn;
    }

    public String getBidangKeahlian() {
        return bidangKeahlian;
    }

    public void setBidangKeahlian(String bidangKeahlian) {
        this.bidangKeahlian = bidangKeahlian;
    }

    public int getKuotaBimbingan() {
        return kuotaBimbingan;
    }

    public void setKuotaBimbingan(int kuotaBimbingan) {
        this.kuotaBimbingan = kuotaBimbingan;
    }

    @Override
    public String toString() {
        return namaLengkap + " (" + bidangKeahlian + ")";
    }
}
