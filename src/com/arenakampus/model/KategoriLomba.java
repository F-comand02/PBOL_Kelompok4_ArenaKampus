package com.arenakampus.model;

/**
 * Data Master 1: Kategori Lomba (misal Competitive Programming, AI & ML, UI/UX).
 * Menerapkan constructor overloading dengan this(...) dan encapsulation.
 */
public class KategoriLomba extends BaseEntity {

    private String kodeKategori;
    private String namaKategori;
    private String tingkatKesulitan;
    private int maksAnggota;
    private String keterangan;

    public KategoriLomba() {
        this(0, "", "", "MENENGAH", 3, "");
    }

    public KategoriLomba(String kodeKategori, String namaKategori, String tingkatKesulitan,
                         int maksAnggota, String keterangan) {
        this(0, kodeKategori, namaKategori, tingkatKesulitan, maksAnggota, keterangan);
    }

    public KategoriLomba(int id, String kodeKategori, String namaKategori,
                         String tingkatKesulitan, int maksAnggota, String keterangan) {
        super(id);
        this.kodeKategori = kodeKategori;
        this.namaKategori = namaKategori;
        this.tingkatKesulitan = tingkatKesulitan;
        this.maksAnggota = maksAnggota;
        this.keterangan = keterangan;
    }

    public String getKodeKategori() {
        return kodeKategori;
    }

    public void setKodeKategori(String kodeKategori) {
        this.kodeKategori = kodeKategori;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public String getTingkatKesulitan() {
        return tingkatKesulitan;
    }

    public void setTingkatKesulitan(String tingkatKesulitan) {
        this.tingkatKesulitan = tingkatKesulitan;
    }

    public int getMaksAnggota() {
        return maksAnggota;
    }

    public void setMaksAnggota(int maksAnggota) {
        this.maksAnggota = maksAnggota;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    @Override
    public String getRingkasan() {
        return kodeKategori + " - " + namaKategori + " (Maks " + maksAnggota + " orang)";
    }

    @Override
    public String toString() {
        return kodeKategori + " - " + namaKategori;
    }
}
