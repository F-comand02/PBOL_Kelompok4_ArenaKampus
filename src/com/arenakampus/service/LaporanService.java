package com.arenakampus.service;

import com.arenakampus.config.AppConstants;
import com.arenakampus.exception.ArenaKampusException;
import com.arenakampus.model.PendaftaranTim;
import com.arenakampus.util.Exportable;
import com.arenakampus.util.ReportExporter;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class LaporanService {

    private final Exportable<PendaftaranTim> exporter;

    public LaporanService() {
        this.exporter = new ReportExporter();
    }

    public int[][] hitungMatriksDistribusi(List<PendaftaranTim> data) {
        String[] tingkatList = AppConstants.DAFTAR_TINGKAT;
        String[] statusList = AppConstants.DAFTAR_STATUS_PENDAFTARAN;
        int[][] matriks = new int[tingkatList.length][statusList.length];

        for (PendaftaranTim item : data) {
            int rowIdx = indexOf(tingkatList, item.getTingkatKompetisi());
            int colIdx = indexOf(statusList, item.getStatus());
            if (rowIdx >= 0 && colIdx >= 0) {
                matriks[rowIdx][colIdx]++;
            }
        }
        return matriks;
    }

    public String formatRingkasanMatriks(int[][] matriks) {
        StringBuilder sb = new StringBuilder();
        String[] tingkatList = AppConstants.DAFTAR_TINGKAT;
        String[] statusList = AppConstants.DAFTAR_STATUS_PENDAFTARAN;

        sb.append(String.format("%-15s", "TINGKAT"));
        for (String st : statusList) {
            sb.append(String.format("%12s", st));
        }
        sb.append(String.format("%10s%n", "TOTAL"));

        for (int i = 0; i < tingkatList.length; i++) {
            sb.append(String.format("%-15s", tingkatList[i]));
            int rowTotal = 0;
            for (int j = 0; j < statusList.length; j++) {
                sb.append(String.format("%12d", matriks[i][j]));
                rowTotal += matriks[i][j];
            }
            sb.append(String.format("%10d%n", rowTotal));
        }
        return sb.toString();
    }

    public void exportCsv(List<PendaftaranTim> data, File targetFile) throws ArenaKampusException {
        try {
            exporter.exportToCsv(data, targetFile);
        } catch (IOException | RuntimeException e) {
            throw new ArenaKampusException("Gagal mengekspor laporan ke CSV: " + e.getMessage(), e);
        }
    }

    public void exportTxt(List<PendaftaranTim> data, String filterInfo, File targetFile) throws ArenaKampusException {
        try {
            int[][] matriks = hitungMatriksDistribusi(data);
            String header = filterInfo + "\n\nRekap Distribusi (Tingkat x Status):\n" + formatRingkasanMatriks(matriks);
            exporter.exportToTxt(data, header, targetFile);
        } catch (IOException | RuntimeException e) {
            throw new ArenaKampusException("Gagal mengekspor laporan ke TXT: " + e.getMessage(), e);
        }
    }

    private int indexOf(String[] arr, String target) {
        if (target == null) {
            return -1;
        }
        for (int i = 0; i < arr.length; i++) {
            if (arr[i].equalsIgnoreCase(target)) {
                return i;
            }
        }
        return -1;
    }
}
