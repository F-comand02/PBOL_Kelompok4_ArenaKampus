package com.arenakampus.config;


// Menyimpan seluruh konstanta sistem agar tidak ada "magic numbers" atau string mentah
// Ini yang tersebar di banyak class

public final class AppConstants {

    // Informasi Aplikasi
    public static final String APP_NAME = "ArenaKampus";
    public static final String APP_FULL_TITLE = "ArenaKampus - Sistem Manajemen Kompetisi & Delegasi Mahasiswa";
    public static final String APP_VERSION = "1.0.0";

    // Role Pengguna (RBAC)
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_OPERATOR = "OPERATOR";

    // Tingkat Kompetisi
    public static final String[] DAFTAR_TINGKAT = {
            "KAMPUS", "REGIONAL", "NASIONAL", "INTERNASIONAL"
    };

    // Tingkat Kesulitan Kategori
    public static final String[] DAFTAR_KESULITAN = {
            "PEMULA", "MENENGAH", "LANJUT"
    };

    // Status Kompetisi
    public static final String STATUS_KOMPETISI_BUKA = "BUKA";
    public static final String STATUS_KOMPETISI_TUTUP = "TUTUP";
    public static final String[] DAFTAR_STATUS_KOMPETISI = {
            STATUS_KOMPETISI_BUKA, STATUS_KOMPETISI_TUTUP
    };

    // Status Pendaftaran Tim
    public static final String STATUS_MENUNGGU = "MENUNGGU";
    public static final String STATUS_DISETUJUI = "DISETUJUI";
    public static final String STATUS_DITOLAK = "DITOLAK";
    public static final String STATUS_SELESAI = "SELESAI";
    public static final String[] DAFTAR_STATUS_PENDAFTARAN = {
            STATUS_MENUNGGU, STATUS_DISETUJUI, STATUS_DITOLAK, STATUS_SELESAI
    };

    // Peran Anggota Tim
    public static final String PERAN_KETUA = "KETUA";
    public static final String PERAN_ANGGOTA = "ANGGOTA";

    // Konstanta Aturan Bisnis
    public static final int BATAS_KUOTA_MENIPIS = 2;
    public static final int MIN_ANGGOTA_TIM = 1;
    public static final int MAX_ANGGOTA_KATEGORI = 10;
    public static final int MIN_ANGKATAN = 2018;
    public static final int MAX_ANGKATAN = 2030;
    public static final double PERSEN_SUBSIDI_KAMPUS = 0.25;
    public static final double PERSEN_SUBSIDI_REGIONAL = 0.40;
    public static final double PERSEN_SUBSIDI_NASIONAL = 0.70;
    public static final double PERSEN_SUBSIDI_INTERNASIONAL = 0.80;

    // Konstanta Transaksi Pendaftaran
    public static final int KUOTA_PER_PENDAFTARAN = 1;
    public static final int MIN_KETUA = 1;
    public static final int MAX_KETUA = 1;
    public static final int BARIS_TERUPDATE_MIN = 1;
    public static final String PREFIX_KODE_REGISTRASI = "REG-";

    // Nama Kartu CardLayout pada MainFrame
    public static final String CARD_DASHBOARD = "DASHBOARD";
    public static final String CARD_KATEGORI = "KATEGORI";
    public static final String CARD_KOMPETISI = "KOMPETISI";
    public static final String CARD_MAHASISWA = "MAHASISWA";
    public static final String CARD_DOSEN = "DOSEN";
    public static final String CARD_PENDAFTARAN = "PENDAFTARAN";
    public static final String CARD_LAPORAN = "LAPORAN";

    private AppConstants() {
        // Mencegah instansiasi class konstanta
    }
}