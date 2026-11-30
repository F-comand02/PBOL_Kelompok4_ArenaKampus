package com.arenakampus.view;

import com.arenakampus.config.AppConstants;
import com.arenakampus.exception.ArenaKampusException;
import com.arenakampus.model.KategoriLomba;
import com.arenakampus.model.User;
import com.arenakampus.service.MasterDataService;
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
import java.util.List;

/**
 * Halaman Data Master 1: Manajemen Kategori Lomba (CRUD + Search + JPopupMenu + MouseAdapter).
 */
public class KategoriPanel extends JPanel {

    private final MasterDataService service;
    private final User currentUser;

    private JTextField txtKode;
    private JTextField txtNama;
    private JComboBox<String> cmbKesulitan;
    private JSpinner spnMaksAnggota;
    private JTextField txtKeterangan;
    private JTextField txtCari;

    private JButton btnTambah;
    private JButton btnUbah;
    private JButton btnHapus;
    private JTable table;
    private DefaultTableModel tableModel;
    private List<KategoriLomba> currentData;
    private int selectedId = -1;

    public KategoriPanel(User currentUser) {
        this.service = new MasterDataService();
        this.currentUser = currentUser;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UIStyle.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        add(UIStyle.createTitleLabel("Data Master: Kategori Lomba"), BorderLayout.NORTH);

        // Panel Form Input (GridBagLayout)
        JPanel formCard = UIStyle.createCardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtKode = UIStyle.createTextField(12);
        txtNama = UIStyle.createTextField(20);
        cmbKesulitan = new JComboBox<>(AppConstants.DAFTAR_KESULITAN);
        cmbKesulitan.setFont(UIStyle.FONT_BODY);
        spnMaksAnggota = new JSpinner(new SpinnerNumberModel(3, AppConstants.MIN_ANGGOTA_TIM, AppConstants.MAX_ANGGOTA_KATEGORI, 1));
        spnMaksAnggota.setFont(UIStyle.FONT_BODY);
        txtKeterangan = UIStyle.createTextField(30);

        addField(formCard, gbc, 0, 0, "Kode Kategori", txtKode);
        addField(formCard, gbc, 2, 0, "Nama Kategori", txtNama);
        addField(formCard, gbc, 0, 1, "Tingkat Kesulitan", cmbKesulitan);
        addField(formCard, gbc, 2, 1, "Maks. Anggota Tim", spnMaksAnggota);
        addField(formCard, gbc, 0, 2, "Keterangan", txtKeterangan);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        btnBar.setOpaque(false);
        btnTambah = UIStyle.createPrimaryButton("Tambah");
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
        gbc.gridy = 3;
        gbc.gridwidth = 4;
        formCard.add(btnBar, gbc);

        // Panel Tabel & Pencarian
        JPanel tableCard = UIStyle.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBar.setOpaque(false);
        txtCari = UIStyle.createTextField(20);
        JButton btnCari = UIStyle.createPrimaryButton("Cari");
        JButton btnSemua = UIStyle.createNeutralButton("Tampilkan Semua");
        btnCari.addActionListener(e -> cariData());
        txtCari.addActionListener(e -> cariData());
        btnSemua.addActionListener(e -> {
            txtCari.setText("");
            refreshData();
        });
        searchBar.add(UIStyle.createFormLabel("Pencarian:"));
        searchBar.add(txtCari);
        searchBar.add(btnCari);
        searchBar.add(btnSemua);

        String[] columns = {"ID", "Kode", "Nama Kategori", "Kesulitan", "Maks Anggota", "Keterangan"};
        tableModel = new DefaultTableModel(columns, 0) {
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

    private void addField(JPanel panel, GridBagConstraints gbc, int col, int row, String label, java.awt.Component comp) {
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
        JMenuItem itemPilih = new JMenuItem("Muat ke Form Edit");
        JMenuItem itemHapus = new JMenuItem("Hapus Kategori");
        itemPilih.addActionListener(e -> muatBarisTerpilih());
        itemHapus.addActionListener(e -> {
            muatBarisTerpilih();
            hapusData();
        });
        popup.add(itemPilih);
        popup.add(itemHapus);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1 || e.getClickCount() == 2) {
                    muatBarisTerpilih();
                }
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
        KategoriLomba k = currentData.get(row);
        selectedId = k.getId();
        txtKode.setText(k.getKodeKategori());
        txtNama.setText(k.getNamaKategori());
        cmbKesulitan.setSelectedItem(k.getTingkatKesulitan());
        spnMaksAnggota.setValue(k.getMaksAnggota());
        txtKeterangan.setText(k.getKeterangan());

        btnUbah.setEnabled(currentUser.isAdmin());
        btnHapus.setEnabled(currentUser.isAdmin());
    }

    private void simpanData(boolean isUpdate) {
        if (isUpdate && selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data kategori dari tabel terlebih dahulu.", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        KategoriLomba k = new KategoriLomba(
                isUpdate ? selectedId : 0,
                txtKode.getText(),
                txtNama.getText(),
                (String) cmbKesulitan.getSelectedItem(),
                (Integer) spnMaksAnggota.getValue(),
                txtKeterangan.getText()
        );
        try {
            service.saveKategori(k, isUpdate);
            JOptionPane.showMessageDialog(this, isUpdate ? "Kategori berhasil diperbarui." : "Kategori baru berhasil ditambahkan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            resetForm();
            refreshData();
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi / Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusData() {
        if (selectedId < 0) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus kategori lomba terpilih?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.deleteKategori(selectedId);
            JOptionPane.showMessageDialog(this, "Kategori berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            resetForm();
            refreshData();
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Menghapus", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cariData() {
        try {
            renderTable(service.searchKategori(txtCari.getText()));
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error Pencarian", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshData() {
        try {
            renderTable(service.getAllKategori());
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void renderTable(List<KategoriLomba> list) {
        this.currentData = list;
        tableModel.setRowCount(0);
        for (KategoriLomba k : list) {
            tableModel.addRow(new Object[]{
                    k.getId(),
                    k.getKodeKategori(),
                    k.getNamaKategori(),
                    k.getTingkatKesulitan(),
                    k.getMaksAnggota() + " orang",
                    k.getKeterangan()
            });
        }
    }

    private void resetForm() {
        selectedId = -1;
        txtKode.setText("");
        txtNama.setText("");
        cmbKesulitan.setSelectedIndex(1);
        spnMaksAnggota.setValue(3);
        txtKeterangan.setText("");
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
        table.clearSelection();
    }
}
