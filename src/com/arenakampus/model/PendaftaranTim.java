package com.arenakampus.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Transaksi 1 (Header): Pendaftaran Tim Delegasi Kompetisi.
 * Merujuk ke Kompetisi, DosenPembimbing, User, dan memiliki daftar AnggotaTim (Detail).
 */
public class PendaftaranTim extends BaseEntity {

    private String kodeRegistrasi;
    private int idKompetisi;
    private String namaKompetisi;
    private String tingkatKompetisi;
    private String namaKategori;
    private int idDosen;
    private String namaDosen;
    private int idUser;
    private String namaOperator;
    private String namaTim;
    private LocalDate tanggalDaftar;
    private double totalBiaya;
    private double subsidiKampus;
    private double biayaMandiri;
    private String status;
    private List<AnggotaTim> daftarAnggota;

    public PendaftaranTim() {
        super();
        this.tanggalDaftar = LocalDate.now();
        this.status = "MENUNGGU";
        this.daftarAnggota = new ArrayList<>();
    }

    public String getKodeRegistrasi() {
        return kodeRegistrasi;
    }

    public void setKodeRegistrasi(String kodeRegistrasi) {
        this.kodeRegistrasi = kodeRegistrasi;
    }

    public int getIdKompetisi() {
        return idKompetisi;
    }

    public void setIdKompetisi(int idKompetisi) {
        this.idKompetisi = idKompetisi;
    }

    public String getNamaKompetisi() {
        return namaKompetisi;
    }

    public void setNamaKompetisi(String namaKompetisi) {
        this.namaKompetisi = namaKompetisi;
    }

    public String getTingkatKompetisi() {
        return tingkatKompetisi;
    }

    public void setTingkatKompetisi(String tingkatKompetisi) {
        this.tingkatKompetisi = tingkatKompetisi;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public int getIdDosen() {
        return idDosen;
    }

    public void setIdDosen(int idDosen) {
        this.idDosen = idDosen;
    }

    public String getNamaDosen() {
        return namaDosen;
    }

    public void setNamaDosen(String namaDosen) {
        this.namaDosen = namaDosen;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getNamaOperator() {
        return namaOperator;
    }

    public void setNamaOperator(String namaOperator) {
        this.namaOperator = namaOperator;
    }

    public String getNamaTim() {
        return namaTim;
    }

    public void setNamaTim(String namaTim) {
        this.namaTim = namaTim;
    }

    public LocalDate getTanggalDaftar() {
        return tanggalDaftar;
    }

    public void setTanggalDaftar(LocalDate tanggalDaftar) {
        this.tanggalDaftar = tanggalDaftar;
    }

    public double getTotalBiaya() {
        return totalBiaya;
    }

    public void setTotalBiaya(double totalBiaya) {
        this.totalBiaya = totalBiaya;
    }

    public double getSubsidiKampus() {
        return subsidiKampus;
    }

    public void setSubsidiKampus(double subsidiKampus) {
        this.subsidiKampus = subsidiKampus;
    }

    public double getBiayaMandiri() {
        return biayaMandiri;
    }

    public void setBiayaMandiri(double biayaMandiri) {
        this.biayaMandiri = biayaMandiri;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<AnggotaTim> getDaftarAnggota() {
        return daftarAnggota;
    }

    public void setDaftarAnggota(List<AnggotaTim> daftarAnggota) {
        this.daftarAnggota = daftarAnggota != null ? daftarAnggota : new ArrayList<>();
    }

    @Override
    public String getRingkasan() {
        return kodeRegistrasi + " | Tim " + namaTim + " (" + status + ")";
    }
}
