package com.arenakampus.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class FormatUtil {

    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter DATE_DISPLAY_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy", LOCALE_ID);
    private static final DateTimeFormatter DATE_ISO_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private FormatUtil() {
    }

    public static String formatRupiah(double nilai) {
        return formatRupiah(Math.round(nilai));
    }

    public static String formatRupiah(long nilai) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(LOCALE_ID);
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat formatter = new DecimalFormat("#,##0", symbols);
        return "Rp" + formatter.format(nilai);
    }

    public static String formatTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            return "-";
        }
        return tanggal.format(DATE_DISPLAY_FORMAT);
    }

    public static String formatTanggalIso(LocalDate tanggal) {
        if (tanggal == null) {
            return "";
        }
        return tanggal.format(DATE_ISO_FORMAT);
    }

    public static LocalDate parseTanggalIso(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        return LocalDate.parse(text.trim(), DATE_ISO_FORMAT);
    }

    public static String buatKodeRegistrasi(int tahun, int nomorUrut) {
        StringBuilder sb = new StringBuilder();
        sb.append("REG-");
        sb.append(tahun);
        sb.append("-");
        sb.append(String.format("%04d", nomorUrut));
        return sb.toString();
    }

    public static String sanitize(String input) {
        return input == null ? "" : input.trim();
    }
}
