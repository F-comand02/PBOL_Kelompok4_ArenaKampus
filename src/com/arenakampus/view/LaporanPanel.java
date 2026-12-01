package com.arenakampus.view;

import com.arenakampus.config.AppConstants;
import com.arenakampus.exception.ArenaKampusException;
import com.arenakampus.model.PendaftaranTim;
import com.arenakampus.service.LaporanService;
import com.arenakampus.service.PendaftaranService;
import com.arenakampus.util.FormatUtil;
import com.arenakampus.util.UIStyle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class LaporanPanel extends JPanel {

    private final PendaftaranService pendaftaranService;
    private final LaporanService laporanService;

    private JComboBox<String> cmbStatus;
    private JComboBox<String> cmbTingkat;
    private JTextField txtDari;
    private JTextField txtSampai;

    private DefaultTableModel modelLaporan;
    private DefaultTableModel modelMatriks;
    private JLabel lblRingkasanKeuangan;
    private List<PendaftaranTim> currentFiltered;

    public LaporanPanel() {
        this.pendaftaranService = new PendaftaranService();
        this.laporanService = new LaporanService();
        this.currentFiltered = new ArrayList<>();
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(14, 14));
        setBackground(UIStyle.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        add(UIStyle.createTitleLabel("Laporan & Rekap Delegasi Kompetisi"), BorderLayout.NORTH);

        JPanel filterCard = UIStyle.createCardPanel();
        filterCard.setLayout(new java.awt.GridLayout(2, 1, 0, 6));

        cmbStatus = new JComboBox<>();
        cmbStatus.addItem("SEMUA");
        for (String st : AppConstants.DAFTAR_STATUS_PENDAFTARAN) {
            cmbStatus.addItem(st);
        }
        cmbStatus.setFont(UIStyle.FONT_BODY);

        cmbTingkat = new JComboBox<>();
        cmbTingkat.addItem("SEMUA");
        for (String tg : AppConstants.DAFTAR_TINGKAT) {
            cmbTingkat.addItem(tg);
        }
        cmbTingkat.setFont(UIStyle.FONT_BODY);

        txtDari = UIStyle.createTextField(9);
        txtSampai = UIStyle.createTextField(9);

        JButton btnFilter = UIStyle.createPrimaryButton("Terapkan");
        btnFilter.setPreferredSize(new Dimension(110, 34));
        JButton btnReset = UIStyle.createNeutralButton("Reset");
        btnReset.setPreferredSize(new Dimension(85, 34));
        JButton btnCsv = UIStyle.createSuccessButton("Ekspor CSV");
        btnCsv.setPreferredSize(new Dimension(115, 34));
        JButton btnTxt = UIStyle.createSuccessButton("Ekspor TXT");
        btnTxt.setPreferredSize(new Dimension(115, 34));

        btnFilter.addActionListener(e -> terapkanFilter());
        btnReset.addActionListener(e -> resetFilter());
        btnCsv.addActionListener(e -> eksporFile(true));
        btnTxt.addActionListener(e -> eksporFile(false));

        JPanel rowFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        rowFilter.setOpaque(false);
        rowFilter.add(UIStyle.createFormLabel("Status:"));
        rowFilter.add(cmbStatus);
        rowFilter.add(UIStyle.createFormLabel("Tingkat:"));
        rowFilter.add(cmbTingkat);
        rowFilter.add(UIStyle.createFormLabel("Dari (yyyy-MM-dd):"));
        rowFilter.add(txtDari);
        rowFilter.add(UIStyle.createFormLabel("Sampai:"));
        rowFilter.add(txtSampai);

        JPanel rowAction = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        rowAction.setOpaque(false);
        rowAction.add(btnFilter);
        rowAction.add(btnReset);
        rowAction.add(btnCsv);
        rowAction.add(btnTxt);

        filterCard.add(rowFilter);
        filterCard.add(rowAction);

        JPanel tableCard = UIStyle.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));

        String[] cols = {"Kode", "Tanggal", "Nama Tim", "Kompetisi", "Tingkat", "Kategori", "Total Biaya", "Subsidi", "Mandiri", "Status"};
        modelLaporan = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable tblLaporan = new JTable(modelLaporan);
        UIStyle.styleTable(tblLaporan);

        lblRingkasanKeuangan = new JLabel("Total Tim: 0 | Total Subsidi: Rp0 | Total Mandiri: Rp0");
        lblRingkasanKeuangan.setFont(UIStyle.FONT_SUBTITLE);
        lblRingkasanKeuangan.setForeground(UIStyle.COLOR_PRIMARY);

        tableCard.add(new JScrollPane(tblLaporan), BorderLayout.CENTER);
        tableCard.add(lblRingkasanKeuangan, BorderLayout.SOUTH);

        JPanel matriksCard = UIStyle.createCardPanel();
        matriksCard.setLayout(new BorderLayout(0, 8));
        matriksCard.add(UIStyle.createFormLabel("Matriks 2D Distribusi Delegasi (Tingkat x Status)"), BorderLayout.NORTH);

        String[] colMatriks = {"Tingkat", "MENUNGGU", "DISETUJUI", "DITOLAK", "SELESAI", "TOTAL"};
        modelMatriks = new DefaultTableModel(colMatriks, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable tblMatriks = new JTable(modelMatriks);
        UIStyle.styleTable(tblMatriks);
        JScrollPane scrollMatriks = new JScrollPane(tblMatriks);
        scrollMatriks.setPreferredSize(new Dimension(600, 158));
        matriksCard.add(scrollMatriks, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.add(filterCard, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);
        body.add(matriksCard, BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);
    }

    public void refreshData() {
        terapkanFilter();
    }

    private void terapkanFilter() {
        LocalDate dari = null;
        LocalDate sampai = null;
        try {
            dari = FormatUtil.parseTanggalIso(txtDari.getText());
            sampai = FormatUtil.parseTanggalIso(txtSampai.getText());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal filter harus yyyy-MM-dd (contoh: 2026-11-01).", "Format Tanggal Salah", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String status = (String) cmbStatus.getSelectedItem();
        String tingkat = (String) cmbTingkat.getSelectedItem();

        try {
            currentFiltered = pendaftaranService.cariPendaftaran(status, tingkat, dari, sampai);
            renderLaporan();
            renderMatriks();
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan Filter", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void renderLaporan() {
        modelLaporan.setRowCount(0);
        double totalBiaya = 0;
        double totalSubsidi = 0;
        double totalMandiri = 0;

        for (PendaftaranTim p : currentFiltered) {
            modelLaporan.addRow(new Object[]{
                    p.getKodeRegistrasi(),
                    FormatUtil.formatTanggal(p.getTanggalDaftar()),
                    p.getNamaTim(),
                    p.getNamaKompetisi(),
                    p.getTingkatKompetisi(),
                    p.getNamaKategori(),
                    FormatUtil.formatRupiah(p.getTotalBiaya()),
                    FormatUtil.formatRupiah(p.getSubsidiKampus()),
                    FormatUtil.formatRupiah(p.getBiayaMandiri()),
                    p.getStatus()
            });
            totalBiaya += p.getTotalBiaya();
            totalSubsidi += p.getSubsidiKampus();
            totalMandiri += p.getBiayaMandiri();
        }

        lblRingkasanKeuangan.setText(
                "Total Tim: " + currentFiltered.size()
                        + "   |   Total Biaya Pendaftaran: " + FormatUtil.formatRupiah(totalBiaya)
                        + "   |   Total Subsidi Kampus: " + FormatUtil.formatRupiah(totalSubsidi)
                        + "   |   Total Biaya Mandiri: " + FormatUtil.formatRupiah(totalMandiri)
        );
    }

    private void renderMatriks() {
        modelMatriks.setRowCount(0);
        int[][] matriks = laporanService.hitungMatriksDistribusi(currentFiltered);
        String[] tingkatList = AppConstants.DAFTAR_TINGKAT;

        for (int i = 0; i < tingkatList.length; i++) {
            int rowSum = matriks[i][0] + matriks[i][1] + matriks[i][2] + matriks[i][3];
            modelMatriks.addRow(new Object[]{
                    tingkatList[i],
                    matriks[i][0],
                    matriks[i][1],
                    matriks[i][2],
                    matriks[i][3],
                    rowSum
            });
        }
    }

    private void eksporFile(boolean isCsv) {
        if (currentFiltered.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada data laporan untuk diekspor.", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        String ext = isCsv ? "csv" : "txt";
        chooser.setDialogTitle("Simpan Laporan sebagai ." + ext.toUpperCase());
        chooser.setFileFilter(new FileNameExtensionFilter(ext.toUpperCase() + " Files (*." + ext + ")", ext));
        chooser.setSelectedFile(new File("laporan_delegasi_arenakampus." + ext));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File target = chooser.getSelectedFile();
        if (!target.getName().toLowerCase().endsWith("." + ext)) {
            target = new File(target.getAbsolutePath() + "." + ext);
        }

        try {
            if (isCsv) {
                laporanService.exportCsv(currentFiltered, target);
            } else {
                String filterInfo = "Filter -> Status: " + cmbStatus.getSelectedItem()
                        + " | Tingkat: " + cmbTingkat.getSelectedItem()
                        + " | Tanggal: " + (txtDari.getText().isBlank() ? "Awal" : txtDari.getText())
                        + " s/d " + (txtSampai.getText().isBlank() ? "Sekarang" : txtSampai.getText());
                laporanService.exportTxt(currentFiltered, filterInfo, target);
            }
            JOptionPane.showMessageDialog(this, "Laporan berhasil diekspor ke:\n" + target.getAbsolutePath(), "Ekspor Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Ekspor", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetFilter() {
        cmbStatus.setSelectedIndex(0);
        cmbTingkat.setSelectedIndex(0);
        txtDari.setText("");
        txtSampai.setText("");
        terapkanFilter();
    }
}
