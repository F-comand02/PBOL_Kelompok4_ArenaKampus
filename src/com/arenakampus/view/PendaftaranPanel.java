package com.arenakampus.view;

import com.arenakampus.config.AppConstants;
import com.arenakampus.exception.ArenaKampusException;
import com.arenakampus.model.AnggotaTim;
import com.arenakampus.model.DosenPembimbing;
import com.arenakampus.model.Kompetisi;
import com.arenakampus.model.Mahasiswa;
import com.arenakampus.model.PendaftaranTim;
import com.arenakampus.model.User;
import com.arenakampus.service.MasterDataService;
import com.arenakampus.service.PendaftaranService;
import com.arenakampus.service.SubsidiPolicy;
import com.arenakampus.service.SubsidiPolicyFactory;
import com.arenakampus.util.FormatUtil;
import com.arenakampus.util.UIStyle;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class PendaftaranPanel extends JPanel {

    private final User currentUser;
    private final PendaftaranService pendaftaranService;
    private final MasterDataService masterService;

    private final JTextField txtNamaTim;
    private final JComboBox<Kompetisi> cmbKompetisi;
    private final JComboBox<DosenPembimbing> cmbDosen;

    private final JLabel lblKebijakan;
    private final JLabel lblTotalBiaya;
    private final JLabel lblSubsidi;
    private final JLabel lblBiayaMandiri;

    private final JComboBox<Mahasiswa> cmbMahasiswa;
    private final JComboBox<String> cmbPeran;
    private final List<AnggotaTim> anggotaSementara;
    private final DefaultTableModel modelAnggota;
    private final JTable tblAnggota;

    private final JTextField txtCari;
    private final DefaultTableModel modelRiwayat;
    private final JTable tblRiwayat;

    public PendaftaranPanel(User currentUser) {
        this.currentUser = currentUser;
        this.pendaftaranService = new PendaftaranService();
        this.masterService = new MasterDataService();

        this.txtNamaTim = new JTextField(20);
        this.cmbKompetisi = new JComboBox<>();
        this.cmbDosen = new JComboBox<>();

        this.lblKebijakan = new JLabel("-");
        this.lblTotalBiaya = new JLabel("Rp0");
        this.lblSubsidi = new JLabel("Rp0");
        this.lblBiayaMandiri = new JLabel("Rp0");

        this.cmbMahasiswa = new JComboBox<>();
        this.cmbPeran = new JComboBox<>(new String[] { AppConstants.PERAN_KETUA, AppConstants.PERAN_ANGGOTA });
        this.anggotaSementara = new ArrayList<>();
        this.modelAnggota = new DefaultTableModel(
                new String[] { "NIM", "Nama Mahasiswa", "Prodi", "Peran" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.tblAnggota = new JTable(modelAnggota);

        this.txtCari = new JTextField(18);
        this.modelRiwayat = new DefaultTableModel(
                new String[] { "ID", "Kode", "Nama Tim", "Kompetisi", "Tingkat",
                        "Dosen", "Total", "Subsidi", "Mandiri", "Status", "Tanggal" },
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.tblRiwayat = new JTable(modelRiwayat);

        setLayout(new BorderLayout(12, 12));
        setBackground(UIStyle.COLOR_SURFACE);
        UIStyle.setPadding(this, 16, 16, 16, 16);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, createTopFormSection(),
                createHistorySection());
        splitPane.setResizeWeight(0.52);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);
        add(splitPane, BorderLayout.CENTER);

        initListeners();
        refreshData();
    }

    private JPanel createTopFormSection() {
        JPanel grid = new JPanel(new GridLayout(1, 2, 14, 14));
        grid.setOpaque(false);

        JPanel leftCard = UIStyle.createCardPanel();
        leftCard.setLayout(new BorderLayout(10, 10));

        JLabel lblHeader = new JLabel("Form Pendaftaran Tim Delegasi");
        lblHeader.setFont(UIStyle.FONT_TITLE);
        lblHeader.setForeground(UIStyle.COLOR_PRIMARY);
        leftCard.add(lblHeader, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        UIStyle.styleTextField(txtNamaTim);
        cmbKompetisi.setFont(UIStyle.FONT_BODY);
        cmbDosen.setFont(UIStyle.FONT_BODY);

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(createLabel("Nama Tim"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(txtNamaTim, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formPanel.add(createLabel("Kompetisi"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(cmbKompetisi, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        formPanel.add(createLabel("Dosen Pembimbing"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(cmbDosen, gbc);

        JPanel previewBox = new JPanel(new GridLayout(4, 2, 6, 4));
        previewBox.setBackground(UIStyle.COLOR_SURFACE);
        previewBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Preview Subsidi Polimorfik (Real-Time)"),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        lblKebijakan.setFont(UIStyle.FONT_SUBTITLE);
        lblKebijakan.setForeground(UIStyle.COLOR_PRIMARY);
        lblTotalBiaya.setFont(UIStyle.FONT_BODY);
        lblSubsidi.setFont(UIStyle.FONT_SUBTITLE);
        lblSubsidi.setForeground(UIStyle.COLOR_ACCENT);
        lblBiayaMandiri.setFont(UIStyle.FONT_SUBTITLE);

        previewBox.add(createLabel("Kebijakan:"));
        previewBox.add(lblKebijakan);
        previewBox.add(createLabel("Total Biaya:"));
        previewBox.add(lblTotalBiaya);
        previewBox.add(createLabel("Subsidi Kampus:"));
        previewBox.add(lblSubsidi);
        previewBox.add(createLabel("Biaya Mandiri:"));
        previewBox.add(lblBiayaMandiri);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        formPanel.add(previewBox, gbc);

        leftCard.add(formPanel, BorderLayout.CENTER);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBar.setOpaque(false);
        JButton btnReset = UIStyle.createSecondaryButton("Reset");
        JButton btnSimpan = UIStyle.createPrimaryButton("Simpan Pendaftaran");
        btnReset.addActionListener(e -> resetForm());
        btnSimpan.addActionListener(e -> simpanPendaftaran());
        actionBar.add(btnReset);
        actionBar.add(btnSimpan);
        leftCard.add(actionBar, BorderLayout.SOUTH);

        JPanel rightCard = UIStyle.createCardPanel();
        rightCard.setLayout(new BorderLayout(8, 10));

        JLabel lblAnggota = new JLabel("Anggota Tim Sementara");
        lblAnggota.setFont(UIStyle.FONT_TITLE);
        lblAnggota.setForeground(UIStyle.COLOR_PRIMARY);

        JPanel addMemberBar = new JPanel(new java.awt.GridLayout(2, 1, 0, 6));
        addMemberBar.setOpaque(false);
        cmbMahasiswa.setFont(UIStyle.FONT_BODY);
        cmbPeran.setFont(UIStyle.FONT_BODY);

        JPanel rowPilih = new JPanel(new BorderLayout(6, 0));
        rowPilih.setOpaque(false);
        rowPilih.add(cmbMahasiswa, BorderLayout.CENTER);
        rowPilih.add(cmbPeran, BorderLayout.EAST);

        JButton btnTambahAnggota = UIStyle.createPrimaryButton("+ Tambah");
        JButton btnHapusAnggota = UIStyle.createDangerButton("Hapus");
        btnTambahAnggota.addActionListener(e -> tambahAnggotaSementara());
        btnHapusAnggota.addActionListener(e -> hapusAnggotaSementara());

        JPanel rowBtn = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        rowBtn.setOpaque(false);
        rowBtn.add(btnTambahAnggota);
        rowBtn.add(btnHapusAnggota);

        addMemberBar.add(rowPilih);
        addMemberBar.add(rowBtn);

        JPanel northRight = new JPanel(new BorderLayout(6, 6));
        northRight.setOpaque(false);
        northRight.add(lblAnggota, BorderLayout.NORTH);
        northRight.add(addMemberBar, BorderLayout.CENTER);

        UIStyle.styleTable(tblAnggota);
        tblAnggota.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        rightCard.add(northRight, BorderLayout.NORTH);
        rightCard.add(new JScrollPane(tblAnggota), BorderLayout.CENTER);

        grid.add(leftCard);
        grid.add(rightCard);
        return grid;
    }

    private JPanel createHistorySection() {
        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new BorderLayout(8, 10));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel lblTitle = new JLabel("Riwayat Pendaftaran (Klik Kanan / 2x Klik)");
        lblTitle.setFont(UIStyle.FONT_TITLE);
        lblTitle.setForeground(UIStyle.COLOR_PRIMARY);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBar.setOpaque(false);
        UIStyle.styleTextField(txtCari);
        JButton btnCari = UIStyle.createSecondaryButton("Cari");
        JButton btnRefresh = UIStyle.createPrimaryButton("Refresh");
        btnCari.addActionListener(e -> loadRiwayat(txtCari.getText()));
        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            refreshData();
        });
        searchBar.add(txtCari);
        searchBar.add(btnCari);
        searchBar.add(btnRefresh);

        header.add(lblTitle, BorderLayout.WEST);
        header.add(searchBar, BorderLayout.EAST);

        UIStyle.styleTable(tblRiwayat);
        tblRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblRiwayat.setComponentPopupMenu(createPopupMenu());

        card.add(header, BorderLayout.NORTH);
        card.add(new JScrollPane(tblRiwayat), BorderLayout.CENTER);
        return card;
    }

    private JPopupMenu createPopupMenu() {
        JPopupMenu popup = new JPopupMenu();

        JMenuItem miDetail = new JMenuItem("Lihat Detail Anggota Tim");
        miDetail.setFont(UIStyle.FONT_BODY);
        miDetail.addActionListener(e -> tampilkanDetailAnggotaTerpilih());
        popup.add(miDetail);

        if (currentUser.isAdmin()) {
            popup.addSeparator();
            JMenuItem miSetujui = new JMenuItem("Setujui (DISETUJUI)");
            JMenuItem miTolak = new JMenuItem("Tolak (DITOLAK)");
            JMenuItem miSelesai = new JMenuItem("Tandai Selesai (SELESAI)");

            miSetujui.setFont(UIStyle.FONT_BODY);
            miTolak.setFont(UIStyle.FONT_BODY);
            miSelesai.setFont(UIStyle.FONT_BODY);

            miSetujui.addActionListener(e -> ubahStatusTerpilih(AppConstants.STATUS_DISETUJUI));
            miTolak.addActionListener(e -> ubahStatusTerpilih(AppConstants.STATUS_DITOLAK));
            miSelesai.addActionListener(e -> ubahStatusTerpilih(AppConstants.STATUS_SELESAI));

            popup.add(miSetujui);
            popup.add(miTolak);
            popup.add(miSelesai);
        }
        return popup;
    }

    private void initListeners() {
        cmbKompetisi.addActionListener(e -> updatePreviewSubsidi());

        tblRiwayat.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int row = tblRiwayat.rowAtPoint(e.getPoint());
                if (row >= 0) {
                    tblRiwayat.setRowSelectionInterval(row, row);
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblRiwayat.getSelectedRow() >= 0) {
                    tampilkanDetailAnggotaTerpilih();
                }
            }
        });
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UIStyle.FONT_SUBTITLE);
        lbl.setForeground(UIStyle.COLOR_TEXT_DARK);
        return lbl;
    }

    private void updatePreviewSubsidi() {
        Kompetisi selected = (Kompetisi) cmbKompetisi.getSelectedItem();
        if (selected == null) {
            lblKebijakan.setText("-");
            lblTotalBiaya.setText("Rp0");
            lblSubsidi.setText("Rp0");
            lblBiayaMandiri.setText("Rp0");
            return;
        }
        SubsidiPolicy policy = SubsidiPolicyFactory.getPolicy(selected.getTingkat());
        double[] estimasi = pendaftaranService.hitungEstimasiBiaya(selected);

        lblKebijakan.setText(policy.getKeteranganKebijakan());
        lblTotalBiaya.setText(FormatUtil.formatRupiah(estimasi[0]));
        lblSubsidi.setText(FormatUtil.formatRupiah(estimasi[1]));
        lblBiayaMandiri.setText(FormatUtil.formatRupiah(estimasi[2]));
    }

    private void tambahAnggotaSementara() {
        Mahasiswa m = (Mahasiswa) cmbMahasiswa.getSelectedItem();
        String peran = (String) cmbPeran.getSelectedItem();
        if (m == null) {
            return;
        }

        AnggotaTim item = new AnggotaTim(m.getId(), m.getNim(), m.getNamaLengkap(), m.getProdi(), peran);
        anggotaSementara.add(item);
        modelAnggota.addRow(new Object[] {
                item.getNimMahasiswa(),
                item.getNamaMahasiswa(),
                item.getProdiMahasiswa(),
                item.getPeranTim()
        });
    }

    private void hapusAnggotaSementara() {
        int row = tblAnggota.getSelectedRow();
        if (row >= 0 && row < anggotaSementara.size()) {
            anggotaSementara.remove(row);
            modelAnggota.removeRow(row);
        }
    }

    private void simpanPendaftaran() {
        Kompetisi k = (Kompetisi) cmbKompetisi.getSelectedItem();
        DosenPembimbing d = (DosenPembimbing) cmbDosen.getSelectedItem();
        if (k == null || d == null) {
            JOptionPane.showMessageDialog(this, "Kompetisi dan dosen pembimbing wajib dipilih.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            PendaftaranTim hasil = pendaftaranService.daftarkanTim(
                    txtNamaTim.getText(),
                    k.getId(),
                    d.getId(),
                    new ArrayList<>(anggotaSementara),
                    currentUser);
            JOptionPane.showMessageDialog(
                    this,
                    "Pendaftaran berhasil disimpan!\nKode Registrasi: " + hasil.getKodeRegistrasi()
                            + "\nSubsidi Kampus: " + FormatUtil.formatRupiah(hasil.getSubsidiKampus()),
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
            resetForm();
            refreshData();
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Pendaftaran Ditolak", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void resetForm() {
        txtNamaTim.setText("");
        anggotaSementara.clear();
        modelAnggota.setRowCount(0);
    }

    private void tampilkanDetailAnggotaTerpilih() {
        int row = tblRiwayat.getSelectedRow();
        if (row < 0) {
            return;
        }
        int idPendaftaran = (int) modelRiwayat.getValueAt(row, 0);
        String kode = String.valueOf(modelRiwayat.getValueAt(row, 1));
        String namaTim = String.valueOf(modelRiwayat.getValueAt(row, 2));

        try {
            List<AnggotaTim> anggota = pendaftaranService.getAnggotaTim(idPendaftaran);
            StringBuilder sb = new StringBuilder();
            sb.append("Tim: ").append(namaTim).append(" (").append(kode).append(")\n\n");
            for (AnggotaTim a : anggota) {
                sb.append("- ").append(a.getRingkasan())
                        .append(" | ").append(a.getProdiMahasiswa()).append("\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString(), "Detail Anggota Tim", JOptionPane.INFORMATION_MESSAGE);
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ubahStatusTerpilih(String statusBaru) {
        int row = tblRiwayat.getSelectedRow();
        if (row < 0) {
            return;
        }
        int idPendaftaran = (int) modelRiwayat.getValueAt(row, 0);
        try {
            pendaftaranService.ubahStatusPendaftaran(idPendaftaran, statusBaru, currentUser);
            JOptionPane.showMessageDialog(this, "Status berhasil diubah menjadi " + statusBaru + ".",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            refreshData();
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Ubah Status", JOptionPane.WARNING_MESSAGE);
        }
    }

    public final void refreshData() {
        try {
            cmbKompetisi.removeAllItems();
            for (Kompetisi k : masterService.getKompetisiAktif()) {
                cmbKompetisi.addItem(k);
            }

            cmbDosen.removeAllItems();
            for (DosenPembimbing d : masterService.getAllDosen()) {
                cmbDosen.addItem(d);
            }

            cmbMahasiswa.removeAllItems();
            for (Mahasiswa m : masterService.getMahasiswaAktif()) {
                cmbMahasiswa.addItem(m);
            }

            updatePreviewSubsidi();
            loadRiwayat(txtCari.getText());
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Memuat Data", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadRiwayat(String keyword) {
        try {
            List<PendaftaranTim> list = FormatUtil.sanitize(keyword).isEmpty()
                    ? pendaftaranService.getAllPendaftaran()
                    : pendaftaranService.cariPendaftaran(keyword);
            modelRiwayat.setRowCount(0);
            for (PendaftaranTim p : list) {
                modelRiwayat.addRow(new Object[] {
                        p.getId(),
                        p.getKodeRegistrasi(),
                        p.getNamaTim(),
                        p.getNamaKompetisi(),
                        p.getTingkatKompetisi(),
                        p.getNamaDosen(),
                        FormatUtil.formatRupiah(p.getTotalBiaya()),
                        FormatUtil.formatRupiah(p.getSubsidiKampus()),
                        FormatUtil.formatRupiah(p.getBiayaMandiri()),
                        p.getStatus(),
                        FormatUtil.formatTanggal(p.getTanggalDaftar())
                });
            }
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Memuat Riwayat", JOptionPane.ERROR_MESSAGE);
        }
    }
}
