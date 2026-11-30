package com.arenakampus.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Helper terpusat untuk pemformatan mata uang Rupiah, tanggal, dan pengolahan String.
 * Menerapkan Method Overloading (Pertemuan 05) dan StringBuilder (Pertemuan 03),
 * serta mencegah duplikasi kode di berbagai panel (Standar Kode Rapi - Bagian 5).
 */
public final class FormatUtil {

    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter DATE_DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", LOCALE_ID);
    private static final DateTimeFormatter DATE_ISO_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private FormatUtil() {
    }

    /**
     * Memformat angka desimal menjadi format Rupiah rapi (contoh: Rp1.250.000).
     */
    public static String formatRupiah(double nilai) {
        return formatRupiah(Math.round(nilai));
    }

    /**
     * Method Overloading: memformat bilangan bulat long menjadi format Rupiah.
     */
    public static String formatRupiah(long nilai) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(LOCALE_ID);
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat formatter = new DecimalFormat("#,##0", symbols);
        return "Rp" + formatter.format(nilai);
    }

    /**
     * Memformat LocalDate menjadi format keterbacaan tinggi (contoh: 24 Nov 2026).
     */
    public static String formatTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            return "-";
        }
        return tanggal.format(DATE_DISPLAY_FORMAT);
    }

    /**
     * Memformat LocalDate menjadi ISO (yyyy-MM-dd) untuk input teks atau CSV.
     */
    public static String formatTanggalIso(LocalDate tanggal) {
        if (tanggal == null) {
            return "";
        }
        return tanggal.format(DATE_ISO_FORMAT);
    }

    /**
     * Mengubah teks yyyy-MM-dd menjadi LocalDate secara aman.
     */
    public static LocalDate parseTanggalIso(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        return LocalDate.parse(text.trim(), DATE_ISO_FORMAT);
    }

    /**
     * Membentuk kode registrasi unik menggunakan StringBuilder (Pertemuan 03).
     * Contoh hasil: REG-2026-0005
     */
    public static String buatKodeRegistrasi(int tahun, int nomorUrut) {
        StringBuilder sb = new StringBuilder();
        sb.append("REG-");
        sb.append(tahun);
        sb.append("-");
        sb.append(String.format("%04d", nomorUrut));
        return sb.toString();
    }

    /**
     * Menormalkan teks input (trim & null-safe).
     */
    public static String sanitize(String input) {
        return input == null ? "" : input.trim();
    }
}
