package com.arenakampus.model;

/**
 * Data Transaksi 2 (Detail): Anggota Tim Delegasi.
 * Menghubungkan tabel pendaftaran_tim dengan tabel mahasiswa beserta perannya (KETUA/ANGGOTA).
 */
public class AnggotaTim extends BaseEntity {

    private int idPendaftaran;
    private int idMahasiswa;
    private String nimMahasiswa;
    private String namaMahasiswa;
    private String prodiMahasiswa;
    private String peranTim;

    public AnggotaTim() {
        super();
    }

    public AnggotaTim(int idMahasiswa, String nimMahasiswa, String namaMahasiswa,
                      String prodiMahasiswa, String peranTim) {
        super(0);
        this.idMahasiswa = idMahasiswa;
        this.nimMahasiswa = nimMahasiswa;
        this.namaMahasiswa = namaMahasiswa;
        this.prodiMahasiswa = prodiMahasiswa;
        this.peranTim = peranTim;
    }

    public int getIdPendaftaran() {
        return idPendaftaran;
    }

    public void setIdPendaftaran(int idPendaftaran) {
        this.idPendaftaran = idPendaftaran;
    }

    public int getIdMahasiswa() {
        return idMahasiswa;
    }

    public void setIdMahasiswa(int idMahasiswa) {
        this.idMahasiswa = idMahasiswa;
    }

    public String getNimMahasiswa() {
        return nimMahasiswa;
    }

    public void setNimMahasiswa(String nimMahasiswa) {
        this.nimMahasiswa = nimMahasiswa;
    }

    public String getNamaMahasiswa() {
        return namaMahasiswa;
    }

    public void setNamaMahasiswa(String namaMahasiswa) {
        this.namaMahasiswa = namaMahasiswa;
    }

    public String getProdiMahasiswa() {
        return prodiMahasiswa;
    }

    public void setProdiMahasiswa(String prodiMahasiswa) {
        this.prodiMahasiswa = prodiMahasiswa;
    }

    public String getPeranTim() {
        return peranTim;
    }

    public void setPeranTim(String peranTim) {
        this.peranTim = peranTim;
    }

    @Override
    public String getRingkasan() {
        return peranTim + ": " + nimMahasiswa + " - " + namaMahasiswa;
    }
}
