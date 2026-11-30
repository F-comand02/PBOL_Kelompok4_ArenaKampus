package com.arenakampus.model;

/**
 * Abstract class turunan BaseEntity untuk entitas civitas akademika (Mahasiswa & Dosen).
 * Digunakan untuk mendemonstrasikan Inheritance, super(), dan Polymorphism (Upcasting).
 */
public abstract class Person extends BaseEntity {

    protected String namaLengkap;

    protected Person() {
        super();
    }

    protected Person(int id, String namaLengkap) {
        super(id);
        this.namaLengkap = namaLengkap;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    /**
     * Mengembalikan nomor identitas unik (NIM untuk Mahasiswa, NIDN untuk Dosen).
     */
    public abstract String getIdentitasUnik();

    /**
     * Mengembalikan peran civitas di dalam ekosistem kompetisi kampus.
     */
    public abstract String getPeranAkademik();

    @Override
    public String getRingkasan() {
        return getPeranAkademik() + " - " + namaLengkap + " (" + getIdentitasUnik() + ")";
    }
}
