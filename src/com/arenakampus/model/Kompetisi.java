package com.arenakampus.model;

import java.time.LocalDate;

/**
 * Data Master 2: Kompetisi / Perlombaan Mahasiswa.
 * Menyertakan constructor overloading, this(...), dan copy constructor (Pertemuan 02).
 */
public class Kompetisi extends BaseEntity {

    private int idKategori;
    private String namaKategori;
    private int maksAnggotaKategori;
    private String namaKompetisi;
    private String penyelenggara;
    private String tingkat;
    private double biayaDaftar;
    private LocalDate tanggalTutup;
    private int kuotaTim;
    private String status;

    public Kompetisi() {
        super();
        this.status = "BUKA";
    }

    public Kompetisi(int id, int idKategori, String namaKompetisi, String penyelenggara,
                     String tingkat, double biayaDaftar, LocalDate tanggalTutup,
                     int kuotaTim, String status) {
        super(id);
        this.idKategori = idKategori;
        this.namaKompetisi = namaKompetisi;
        this.penyelenggara = penyelenggara;
        this.tingkat = tingkat;
        this.biayaDaftar = biayaDaftar;
        this.tanggalTutup = tanggalTutup;
        this.kuotaTim = kuotaTim;
        this.status = status;
    }

    /**
     * Copy constructor untuk membuat salinan aman objek Kompetisi (Pertemuan 02).
     */
    public Kompetisi(Kompetisi other) {
        this(other.id, other.idKategori, other.namaKompetisi, other.penyelenggara,
                other.tingkat, other.biayaDaftar, other.tanggalTutup,
                other.kuotaTim, other.status);
        this.namaKategori = other.namaKategori;
        this.maksAnggotaKategori = other.maksAnggotaKategori;
    }

    public int getIdKategori() {
        return idKategori;
    }

    public void setIdKategori(int idKategori) {
        this.idKategori = idKategori;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public int getMaksAnggotaKategori() {
        return maksAnggotaKategori;
    }

    public void setMaksAnggotaKategori(int maksAnggotaKategori) {
        this.maksAnggotaKategori = maksAnggotaKategori;
    }

    public String getNamaKompetisi() {
        return namaKompetisi;
    }

    public void setNamaKompetisi(String namaKompetisi) {
        this.namaKompetisi = namaKompetisi;
    }

    public String getPenyelenggara() {
        return penyelenggara;
    }

    public void setPenyelenggara(String penyelenggara) {
        this.penyelenggara = penyelenggara;
    }

    public String getTingkat() {
        return tingkat;
    }

    public void setTingkat(String tingkat) {
        this.tingkat = tingkat;
    }

    public double getBiayaDaftar() {
        return biayaDaftar;
    }

    public void setBiayaDaftar(double biayaDaftar) {
        this.biayaDaftar = biayaDaftar;
    }

    public LocalDate getTanggalTutup() {
        return tanggalTutup;
    }

    public void setTanggalTutup(LocalDate tanggalTutup) {
        this.tanggalTutup = tanggalTutup;
    }

    public int getKuotaTim() {
        return kuotaTim;
    }

    public void setKuotaTim(int kuotaTim) {
        this.kuotaTim = kuotaTim;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String getRingkasan() {
        return namaKompetisi + " [" + tingkat + "] - Sisa kuota: " + kuotaTim;
    }

    @Override
    public String toString() {
        return namaKompetisi + " (" + tingkat + " | Kuota: " + kuotaTim + ")";
    }
}
