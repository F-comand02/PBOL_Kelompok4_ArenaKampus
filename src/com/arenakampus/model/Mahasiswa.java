package com.arenakampus.model;

/**
 * Data Master 3: Mahasiswa (mewarisi abstract class Person).
 * Menerapkan extends, super, @Override, dan copy constructor (Pertemuan 02 & 05).
 */
public class Mahasiswa extends Person {

    private String nim;
    private String prodi;
    private int angkatan;
    private String noHp;
    private boolean statusAktif;

    public Mahasiswa() {
        super();
        this.statusAktif = true;
    }

    public Mahasiswa(String nim, String namaLengkap, String prodi, int angkatan, String noHp) {
        this(0, nim, namaLengkap, prodi, angkatan, noHp, true);
    }

    public Mahasiswa(int id, String nim, String namaLengkap, String prodi,
                     int angkatan, String noHp, boolean statusAktif) {
        super(id, namaLengkap);
        this.nim = nim;
        this.prodi = prodi;
        this.angkatan = angkatan;
        this.noHp = noHp;
        this.statusAktif = statusAktif;
    }

    /**
     * Copy constructor (Pertemuan 02).
     */
    public Mahasiswa(Mahasiswa other) {
        this(other.id, other.nim, other.namaLengkap, other.prodi,
                other.angkatan, other.noHp, other.statusAktif);
    }

    @Override
    public String getIdentitasUnik() {
        return nim;
    }

    @Override
    public String getPeranAkademik() {
        return "Mahasiswa (" + prodi + " " + angkatan + ")";
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }

    public String getProdi() {
        return prodi;
    }

    public void setProdi(String prodi) {
        this.prodi = prodi;
    }

    public int getAngkatan() {
        return angkatan;
    }

    public void setAngkatan(int angkatan) {
        this.angkatan = angkatan;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public boolean isStatusAktif() {
        return statusAktif;
    }

    public void setStatusAktif(boolean statusAktif) {
        this.statusAktif = statusAktif;
    }

    @Override
    public String toString() {
        return nim + " - " + namaLengkap + " (" + prodi + ")";
    }
}
