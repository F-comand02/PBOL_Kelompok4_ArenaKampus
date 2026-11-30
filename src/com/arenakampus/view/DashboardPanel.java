package com.arenakampus.view;

import com.arenakampus.config.AppConstants;
import com.arenakampus.exception.ArenaKampusException;
import com.arenakampus.model.Kompetisi;
import com.arenakampus.model.Person;
import com.arenakampus.service.MasterDataService;
import com.arenakampus.service.PendaftaranService;
import com.arenakampus.util.FormatUtil;
import com.arenakampus.util.UIStyle;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.List;

/**
 * Panel Dashboard utama dengan 4 KPI cards live dari PostgreSQL,
 * tabel kompetisi aktif/kuota menipis, serta tabel direktori civitas polimorfik (List<Person>).
 */
public class DashboardPanel extends JPanel {

    private final MasterDataService masterService;
    private final PendaftaranService pendaftaranService;

    private final JLabel lblKpiKompetisi;
    private final JLabel lblKpiKuotaMenipis;
    private final JLabel lblKpiTotalTim;
    private final JLabel lblKpiTotalSubsidi;

    private final DefaultTableModel modelKompetisi;
    private final DefaultTableModel modelCivitas;

    public DashboardPanel() {
        this.masterService = new MasterDataService();
        this.pendaftaranService = new PendaftaranService();

        this.lblKpiKompetisi = new JLabel("0");
        this.lblKpiKuotaMenipis = new JLabel("0");
        this.lblKpiTotalTim = new JLabel("0");
        this.lblKpiTotalSubsidi = new JLabel("Rp0");

        this.modelKompetisi = new DefaultTableModel(
                new String[]{"Kompetisi", "Tingkat", "Batas Daftar", "Kuota", "Keterangan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        this.modelCivitas = new DefaultTableModel(
                new String[]{"Peran", "NIM / NIDN", "Nama Lengkap", "Ringkasan (Dynamic Binding)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        setLayout(new BorderLayout(16, 16));
        setBackground(UIStyle.COLOR_SURFACE);
        UIStyle.setPadding(this, 20, 20, 20, 20);

        add(createTopSection(), BorderLayout.NORTH);
        add(createTablesSection(), BorderLayout.CENTER);

        refreshData();
    }

    private JPanel createTopSection() {
        JPanel top = new JPanel(new BorderLayout(12, 12));
        top.setOpaque(false);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);

        JLabel lblInfo = new JLabel("Ringkasan Ekosistem Kompetisi & Delegasi Mahasiswa");
        lblInfo.setFont(UIStyle.FONT_SUBTITLE);
        lblInfo.setForeground(UIStyle.COLOR_TEXT_MUTED);

        JButton btnRefresh = UIStyle.createPrimaryButton("Refresh Data");
        btnRefresh.addActionListener(e -> refreshData());

        bar.add(lblInfo, BorderLayout.WEST);
        bar.add(btnRefresh, BorderLayout.EAST);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 16, 16));
        kpiGrid.setOpaque(false);
        kpiGrid.add(createKpiCard("Kompetisi Aktif", lblKpiKompetisi, UIStyle.COLOR_PRIMARY));
        kpiGrid.add(createKpiCard("Kuota Menipis (<= " + AppConstants.BATAS_KUOTA_MENIPIS + ")",
                lblKpiKuotaMenipis, UIStyle.COLOR_DANGER));
        kpiGrid.add(createKpiCard("Total Tim Terdaftar", lblKpiTotalTim, UIStyle.COLOR_ACCENT));
        kpiGrid.add(createKpiCard("Total Subsidi Disetujui", lblKpiTotalSubsidi, UIStyle.COLOR_PRIMARY));

        top.add(bar, BorderLayout.NORTH);
        top.add(kpiGrid, BorderLayout.CENTER);
        return top;
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, accentColor),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UIStyle.FONT_SMALL);
        lblTitle.setForeground(UIStyle.COLOR_TEXT_MUTED);
        lblTitle.setAlignmentX(LEFT_ALIGNMENT);

        valueLabel.setFont(UIStyle.FONT_HEADER);
        valueLabel.setForeground(UIStyle.COLOR_TEXT_DARK);
        valueLabel.setAlignmentX(LEFT_ALIGNMENT);

        card.add(lblTitle);
        card.add(Box.createVerticalStrut(6));
        card.add(valueLabel);
        return card;
    }

    private JPanel createTablesSection() {
        JPanel grid = new JPanel(new GridLayout(1, 2, 16, 16));
        grid.setOpaque(false);

        // Tabel 1: Kompetisi Aktif & Kuota Menipis
        JPanel leftCard = UIStyle.createCardPanel();
        leftCard.setLayout(new BorderLayout(8, 10));
        JLabel lblLeft = new JLabel("Kompetisi Aktif & Status Kuota");
        lblLeft.setFont(UIStyle.FONT_TITLE);
        lblLeft.setForeground(UIStyle.COLOR_PRIMARY);

        JTable tblKompetisi = new JTable(modelKompetisi);
        UIStyle.styleTable(tblKompetisi);
        leftCard.add(lblLeft, BorderLayout.NORTH);
        leftCard.add(new JScrollPane(tblKompetisi), BorderLayout.CENTER);

        // Tabel 2: Direktori Civitas Polimorfik (List<Person>)
        JPanel rightCard = UIStyle.createCardPanel();
        rightCard.setLayout(new BorderLayout(8, 10));
        JLabel lblRight = new JLabel("Direktori Civitas Polimorfik (List<Person>)");
        lblRight.setFont(UIStyle.FONT_TITLE);
        lblRight.setForeground(UIStyle.COLOR_PRIMARY);

        JTable tblCivitas = new JTable(modelCivitas);
        UIStyle.styleTable(tblCivitas);
        rightCard.add(lblRight, BorderLayout.NORTH);
        rightCard.add(new JScrollPane(tblCivitas), BorderLayout.CENTER);

        grid.add(leftCard);
        grid.add(rightCard);
        return grid;
    }

    /**
     * Memuat ulang seluruh angka KPI, tabel kompetisi aktif, dan direktori civitas
     * langsung dari PostgreSQL melalui Service layer.
     */
    public final void refreshData() {
        try {
            List<Kompetisi> kompetisiAktif = masterService.getKompetisiAktif();
            int kuotaMenipis = masterService.countKompetisiKuotaMenipis();
            int totalTim = pendaftaranService.getAllPendaftaran().size();
            double totalSubsidi = pendaftaranService.getTotalSubsidiDisetujui();

            lblKpiKompetisi.setText(String.valueOf(kompetisiAktif.size()));
            lblKpiKuotaMenipis.setText(String.valueOf(kuotaMenipis));
            lblKpiTotalTim.setText(String.valueOf(totalTim));
            lblKpiTotalSubsidi.setText(FormatUtil.formatRupiah(totalSubsidi));

            // Isi tabel kompetisi aktif
            modelKompetisi.setRowCount(0);
            for (Kompetisi k : kompetisiAktif) {
                String statusKuota = k.getKuotaTim() <= AppConstants.BATAS_KUOTA_MENIPIS
                        ? "KUOTA MENIPIS"
                        : "TERSEDIA";
                modelKompetisi.addRow(new Object[]{
                        k.getNamaKompetisi(),
                        k.getTingkat(),
                        FormatUtil.formatTanggal(k.getTanggalTutup()),
                        k.getKuotaTim(),
                        statusKuota
                });
            }

            // Isi tabel direktori civitas polimorfik (Upcasting & Dynamic Binding)
            modelCivitas.setRowCount(0);
            List<Person> daftarCivitas = masterService.getDaftarCivitasPolimorfik();
            for (Person person : daftarCivitas) {
                modelCivitas.addRow(new Object[]{
                        person.getPeranAkademik(),
                        person.getIdentitasUnik(),
                        person.getNamaLengkap(),
                        person.getRingkasan()
                });
            }
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat data dashboard: " + ex.getMessage(),
                    "Kesalahan Data",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
