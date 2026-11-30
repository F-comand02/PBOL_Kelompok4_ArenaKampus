package com.arenakampus.util;

import com.arenakampus.model.PendaftaranTim;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Implementasi Exportable untuk mengekspor rekap pendaftaran tim ke format .csv dan .txt.
 * Menerapkan StringBuilder (Pertemuan 03), try-with-resources (Pertemuan 04),
 * dan implementasi Interface (Pertemuan 06).
 */
public class ReportExporter implements Exportable<PendaftaranTim> {

    @Override
    public void exportToCsv(List<PendaftaranTim> data, File targetFile) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("Kode Registrasi,Tanggal,Nama Tim,Kompetisi,Tingkat,Kategori,Dosen Pembimbing,Total Biaya,Subsidi Kampus,Biaya Mandiri,Status\n");

        for (PendaftaranTim item : data) {
            sb.append(escapeCsv(item.getKodeRegistrasi())).append(",");
            sb.append(escapeCsv(FormatUtil.formatTanggalIso(item.getTanggalDaftar()))).append(",");
            sb.append(escapeCsv(item.getNamaTim())).append(",");
            sb.append(escapeCsv(item.getNamaKompetisi())).append(",");
            sb.append(escapeCsv(item.getTingkatKompetisi())).append(",");
            sb.append(escapeCsv(item.getNamaKategori())).append(",");
            sb.append(escapeCsv(item.getNamaDosen())).append(",");
            sb.append(Math.round(item.getTotalBiaya())).append(",");
            sb.append(Math.round(item.getSubsidiKampus())).append(",");
            sb.append(Math.round(item.getBiayaMandiri())).append(",");
            sb.append(escapeCsv(item.getStatus())).append("\n");
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(targetFile, StandardCharsets.UTF_8))) {
            writer.write(sb.toString());
        }
    }

    @Override
    public void exportToTxt(List<PendaftaranTim> data, String ringkasanHeader, File targetFile) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("====================================================================================\n");
        sb.append("             LAPORAN REKAP DELEGASI KOMPETISI MAHASISWA (ArenaKampus)                    \n");
        sb.append("====================================================================================\n");
        sb.append(ringkasanHeader).append("\n");
        sb.append("------------------------------------------------------------------------------------\n");

        double totalSubsidi = 0;
        double totalMandiri = 0;
        int nomor = 1;
        for (PendaftaranTim item : data) {
            sb.append(String.format("%2d. [%s] Tim %-22s | %-28s | %s%n",
                    nomor++,
                    item.getKodeRegistrasi(),
                    item.getNamaTim(),
                    item.getNamaKompetisi(),
                    item.getStatus()));
            sb.append(String.format("    Tanggal: %s | Tingkat: %-13s | Pembimbing: %s%n",
                    FormatUtil.formatTanggal(item.getTanggalDaftar()),
                    item.getTingkatKompetisi(),
                    item.getNamaDosen()));
            sb.append(String.format("    Biaya: %s | Subsidi Kampus: %s | Mandiri: %s%n%n",
                    FormatUtil.formatRupiah(item.getTotalBiaya()),
                    FormatUtil.formatRupiah(item.getSubsidiKampus()),
                    FormatUtil.formatRupiah(item.getBiayaMandiri())));
            totalSubsidi += item.getSubsidiKampus();
            totalMandiri += item.getBiayaMandiri();
        }

        sb.append("------------------------------------------------------------------------------------\n");
        sb.append("Total Tim Tercatat   : ").append(data.size()).append(" tim\n");
        sb.append("Total Subsidi Kampus : ").append(FormatUtil.formatRupiah(totalSubsidi)).append("\n");
        sb.append("Total Biaya Mandiri  : ").append(FormatUtil.formatRupiah(totalMandiri)).append("\n");
        sb.append("====================================================================================\n");

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(targetFile, StandardCharsets.UTF_8))) {
            writer.write(sb.toString());
        }
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}
