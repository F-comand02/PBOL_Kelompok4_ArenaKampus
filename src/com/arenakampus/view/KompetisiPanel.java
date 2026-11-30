package com.arenakampus.view;

import com.arenakampus.config.AppConstants;
import com.arenakampus.exception.ArenaKampusException;
import com.arenakampus.model.KategoriLomba;
import com.arenakampus.model.Kompetisi;
import com.arenakampus.model.User;
import com.arenakampus.service.MasterDataService;
import com.arenakampus.util.FormatUtil;
import com.arenakampus.util.UIStyle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class KompetisiPanel extends JPanel {

    private final MasterDataService service;
    private final User currentUser;

    private JComboBox<KategoriLomba> cmbKategori;
    private JTextField txtNama;
    private JTextField txtPenyelenggara;
    private JComboBox<String> cmbTingkat;
    private JSpinner spnBiaya;
    private JTextField txtTanggalTutup;
    private JSpinner spnKuota;
    private JComboBox<String> cmbStatus;
    private JTextField txtCari;

    private JButton btnUbah;
    private JButton btnHapus;
    private JTable table;
    private DefaultTableModel tableModel;
    private List<Kompetisi> currentData;
    private int selectedId = -1;

    public KompetisiPanel(User currentUser) {
        this.service = new MasterDataService();
        this.currentUser = currentUser;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UIStyle.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        add(UIStyle.createTitleLabel("Data Master: Kompetisi & Perlombaan"), BorderLayout.NORTH);

        JPanel formCard = UIStyle.createCardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbKategori = new JComboBox<>();
        cmbKategori.setFont(UIStyle.FONT_BODY);
        txtNama = UIStyle.createTextField(20);
        txtPenyelenggara = UIStyle.createTextField(20);
        cmbTingkat = new JComboBox<>(AppConstants.DAFTAR_TINGKAT);
        cmbTingkat.setFont(UIStyle.FONT_BODY);
        spnBiaya = new JSpinner(new SpinnerNumberModel(150000.0, 0.0, 50000000.0, 25000.0));
        spnBiaya.setFont(UIStyle.FONT_BODY);
        txtTanggalTutup = UIStyle.createTextField(12);
        txtTanggalTutup.setText(FormatUtil.formatTanggalIso(LocalDate.now().plusDays(30)));
        spnKuota = new JSpinner(new SpinnerNumberModel(5, 0, 100, 1));
        spnKuota.setFont(UIStyle.FONT_BODY);
        cmbStatus = new JComboBox<>(AppConstants.DAFTAR_STATUS_KOMPETISI);
        cmbStatus.setFont(UIStyle.FONT_BODY);

        addField(formCard, gbc, 0, 0, "Kategori Lomba", cmbKategori);
        addField(formCard, gbc, 2, 0, "Nama Kompetisi", txtNama);
        addField(formCard, gbc, 0, 1, "Penyelenggara", txtPenyelenggara);
        addField(formCard, gbc, 2, 1, "Tingkat", cmbTingkat);
        addField(formCard, gbc, 0, 2, "Biaya Daftar (Rp)", spnBiaya);
        addField(formCard, gbc, 2, 2, "Tutup (yyyy-MM-dd)", txtTanggalTutup);
        addField(formCard, gbc, 0, 3, "Kuota Tim", spnKuota);
        addField(formCard, gbc, 2, 3, "Status", cmbStatus);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        btnBar.setOpaque(false);
        JButton btnTambah = UIStyle.createPrimaryButton("Tambah");
        btnUbah = UIStyle.createSuccessButton("Ubah");
        btnHapus = UIStyle.createDangerButton("Hapus");
        JButton btnReset = UIStyle.createNeutralButton("Reset");

        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);

        btnTambah.addActionListener(e -> simpanData(false));
        btnUbah.addActionListener(e -> simpanData(true));
        btnHapus.addActionListener(e -> hapusData());
        btnReset.addActionListener(e -> resetForm());

        btnBar.add(btnTambah);
        btnBar.add(btnUbah);
        btnBar.add(btnHapus);
        btnBar.add(btnReset);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 4;
        formCard.add(btnBar, gbc);

        JPanel tableCard = UIStyle.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBar.setOpaque(false);
        txtCari = UIStyle.createTextField(20);
        JButton btnCari = UIStyle.createPrimaryButton("Cari");
        JButton btnSemua = UIStyle.createNeutralButton("Semua");
        btnCari.addActionListener(e -> cariData());
        txtCari.addActionListener(e -> cariData());
        btnSemua.addActionListener(e -> {
            txtCari.setText("");
            refreshData();
        });
        searchBar.add(UIStyle.createFormLabel("Cari Kompetisi:"));
        searchBar.add(txtCari);
        searchBar.add(btnCari);
        searchBar.add(btnSemua);

        String[] cols = { "ID", "Kompetisi", "Kategori", "Tingkat", "Biaya Daftar", "Tutup", "Kuota", "Status" };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UIStyle.styleTable(table);
        pasangMouseDanPopup();

        tableCard.add(searchBar, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.add(formCard, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int col, int row, String label,
            java.awt.Component comp) {
        gbc.gridwidth = 1;
        gbc.weightx = 0.0;
        gbc.gridx = col;
        gbc.gridy = row;
        panel.add(UIStyle.createFormLabel(label), gbc);

        gbc.weightx = 1.0;
        gbc.gridx = col + 1;
        panel.add(comp, gbc);
    }

    private void pasangMouseDanPopup() {
        JPopupMenu popup = new JPopupMenu();
        JMenuItem itemEdit = new JMenuItem("Muat ke Form Edit");
        JMenuItem itemHapus = new JMenuItem("Hapus Kompetisi (Admin)");
        itemHapus.setEnabled(currentUser.isAdmin());

        itemEdit.addActionListener(e -> muatBarisTerpilih());
        itemHapus.addActionListener(e -> {
            muatBarisTerpilih();
            hapusData();
        });
        popup.add(itemEdit);
        popup.add(itemHapus);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                muatBarisTerpilih();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                tampilkanPopup(e, popup);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                tampilkanPopup(e, popup);
            }
        });
    }

    private void tampilkanPopup(MouseEvent e, JPopupMenu popup) {
        if (e.isPopupTrigger()) {
            int row = table.rowAtPoint(e.getPoint());
            if (row >= 0) {
                table.setRowSelectionInterval(row, row);
                popup.show(e.getComponent(), e.getX(), e.getY());
            }
        }
    }

    private void muatBarisTerpilih() {
        int row = table.getSelectedRow();
        if (row < 0 || currentData == null || row >= currentData.size()) {
            return;
        }
        Kompetisi k = currentData.get(row);
        selectedId = k.getId();
        pilihKategoriDiCombo(k.getIdKategori());
        txtNama.setText(k.getNamaKompetisi());
        txtPenyelenggara.setText(k.getPenyelenggara());
        cmbTingkat.setSelectedItem(k.getTingkat());
        spnBiaya.setValue(k.getBiayaDaftar());
        txtTanggalTutup.setText(FormatUtil.formatTanggalIso(k.getTanggalTutup()));
        spnKuota.setValue(k.getKuotaTim());
        cmbStatus.setSelectedItem(k.getStatus());

        btnUbah.setEnabled(true);
        btnHapus.setEnabled(currentUser.isAdmin());
    }

    private void pilihKategoriDiCombo(int idKategori) {
        for (int i = 0; i < cmbKategori.getItemCount(); i++) {
            KategoriLomba item = cmbKategori.getItemAt(i);
            if (item != null && item.getId() == idKategori) {
                cmbKategori.setSelectedIndex(i);
                return;
            }
        }
    }

    private void simpanData(boolean isUpdate) {
        KategoriLomba kat = (KategoriLomba) cmbKategori.getSelectedItem();
        if (kat == null) {
            JOptionPane.showMessageDialog(this, "Kategori lomba belum tersedia.", "Validasi",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        LocalDate tglTutup;
        try {
            tglTutup = FormatUtil.parseTanggalIso(txtTanggalTutup.getText());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal tutup harus yyyy-MM-dd (contoh: 2026-12-25).",
                    "Format Tanggal Salah", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Kompetisi k = new Kompetisi(
                isUpdate ? selectedId : 0,
                kat.getId(),
                txtNama.getText(),
                txtPenyelenggara.getText(),
                (String) cmbTingkat.getSelectedItem(),
                ((Number) spnBiaya.getValue()).doubleValue(),
                tglTutup,
                (Integer) spnKuota.getValue(),
                (String) cmbStatus.getSelectedItem());

        try {
            service.saveKompetisi(k, isUpdate);
            JOptionPane.showMessageDialog(this,
                    isUpdate ? "Data kompetisi berhasil diperbarui." : "Kompetisi baru berhasil ditambahkan.", "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
            resetForm();
            refreshData();
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi / Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusData() {
        if (!currentUser.isAdmin() || selectedId < 0) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus kompetisi terpilih?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.deleteKompetisi(selectedId);
            JOptionPane.showMessageDialog(this, "Kompetisi berhasil dihapus.", "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
            resetForm();
            refreshData();
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Menghapus", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cariData() {
        try {
            renderTable(service.searchKompetisi(txtCari.getText()));
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error Pencarian", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshData() {
        try {
            cmbKategori.removeAllItems();
            for (KategoriLomba kat : service.getAllKategori()) {
                cmbKategori.addItem(kat);
            }
            renderTable(service.getAllKompetisi());
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void renderTable(List<Kompetisi> list) {
        this.currentData = list;
        tableModel.setRowCount(0);
        for (Kompetisi k : list) {
            tableModel.addRow(new Object[] {
                    k.getId(),
                    k.getNamaKompetisi(),
                    k.getNamaKategori(),
                    k.getTingkat(),
                    FormatUtil.formatRupiah(k.getBiayaDaftar()),
                    FormatUtil.formatTanggal(k.getTanggalTutup()),
                    k.getKuotaTim(),
                    k.getStatus()
            });
        }
    }

    private void resetForm() {
        selectedId = -1;
        txtNama.setText("");
        txtPenyelenggara.setText("");
        cmbTingkat.setSelectedIndex(0);
        spnBiaya.setValue(150000.0);
        txtTanggalTutup.setText(FormatUtil.formatTanggalIso(LocalDate.now().plusDays(30)));
        spnKuota.setValue(5);
        cmbStatus.setSelectedIndex(0);
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
        table.clearSelection();
    }
}
