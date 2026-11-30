package com.arenakampus.view;

import com.arenakampus.config.AppConstants;
import com.arenakampus.exception.ArenaKampusException;
import com.arenakampus.model.Mahasiswa;
import com.arenakampus.model.User;
import com.arenakampus.service.MasterDataService;
import com.arenakampus.util.UIStyle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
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

public class MahasiswaPanel extends JPanel {

    private final MasterDataService service;
    private final User currentUser;

    private JTextField txtNim;
    private JTextField txtNama;
    private JTextField txtProdi;
    private JSpinner spnAngkatan;
    private JTextField txtNoHp;
    private JCheckBox chkAktif;
    private JTextField txtCari;

    private JButton btnUbah;
    private JButton btnHapus;
    private JTable table;
    private DefaultTableModel tableModel;
    private List<Mahasiswa> currentData;
    private int selectedId = -1;

    public MahasiswaPanel(User currentUser) {
        this.service = new MasterDataService();
        this.currentUser = currentUser;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UIStyle.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        add(UIStyle.createTitleLabel("Data Master: Mahasiswa"), BorderLayout.NORTH);

        JPanel formCard = UIStyle.createCardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNim = UIStyle.createTextField(14);
        txtNama = UIStyle.createTextField(20);
        txtProdi = UIStyle.createTextField(18);
        spnAngkatan = new JSpinner(
                new SpinnerNumberModel(2025, AppConstants.MIN_ANGKATAN, AppConstants.MAX_ANGKATAN, 1));
        spnAngkatan.setFont(UIStyle.FONT_BODY);
        spnAngkatan.setEditor(new JSpinner.NumberEditor(spnAngkatan, "#"));
        txtNoHp = UIStyle.createTextField(15);
        chkAktif = new JCheckBox("Mahasiswa Aktif", true);
        chkAktif.setFont(UIStyle.FONT_BODY);
        chkAktif.setOpaque(false);

        addField(formCard, gbc, 0, 0, "NIM", txtNim);
        addField(formCard, gbc, 2, 0, "Nama Lengkap", txtNama);
        addField(formCard, gbc, 0, 1, "Program Studi", txtProdi);
        addField(formCard, gbc, 2, 1, "Angkatan", spnAngkatan);
        addField(formCard, gbc, 0, 2, "No. HP / WhatsApp", txtNoHp);
        addField(formCard, gbc, 2, 2, "Status", chkAktif);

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
        gbc.gridy = 3;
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
        searchBar.add(UIStyle.createFormLabel("Cari NIM / Nama / Prodi:"));
        searchBar.add(txtCari);
        searchBar.add(btnCari);
        searchBar.add(btnSemua);

        String[] cols = { "ID", "NIM", "Nama Lengkap", "Program Studi", "Angkatan", "No. HP", "Status" };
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
        JMenuItem itemHapus = new JMenuItem("Hapus Mahasiswa (Admin)");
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
        Mahasiswa m = currentData.get(row);
        selectedId = m.getId();
        txtNim.setText(m.getNim());
        txtNama.setText(m.getNamaLengkap());
        txtProdi.setText(m.getProdi());
        spnAngkatan.setValue(m.getAngkatan());
        txtNoHp.setText(m.getNoHp());
        chkAktif.setSelected(m.isStatusAktif());

        btnUbah.setEnabled(true);
        btnHapus.setEnabled(currentUser.isAdmin());
    }

    private void simpanData(boolean isUpdate) {
        Mahasiswa m = new Mahasiswa(
                isUpdate ? selectedId : 0,
                txtNim.getText(),
                txtNama.getText(),
                txtProdi.getText(),
                (Integer) spnAngkatan.getValue(),
                txtNoHp.getText(),
                chkAktif.isSelected());
        try {
            service.saveMahasiswa(m, isUpdate);
            JOptionPane.showMessageDialog(this,
                    isUpdate ? "Data mahasiswa berhasil diperbarui." : "Mahasiswa baru berhasil ditambahkan.", "Sukses",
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
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus data mahasiswa terpilih?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.deleteMahasiswa(selectedId);
            JOptionPane.showMessageDialog(this, "Mahasiswa berhasil dihapus.", "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
            resetForm();
            refreshData();
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Menghapus", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cariData() {
        try {
            renderTable(service.searchMahasiswa(txtCari.getText()));
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error Pencarian", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshData() {
        try {
            renderTable(service.getAllMahasiswa());
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void renderTable(List<Mahasiswa> list) {
        this.currentData = list;
        tableModel.setRowCount(0);
        for (Mahasiswa m : list) {
            tableModel.addRow(new Object[] {
                    m.getId(),
                    m.getNim(),
                    m.getNamaLengkap(),
                    m.getProdi(),
                    m.getAngkatan(),
                    m.getNoHp(),
                    m.isStatusAktif() ? "Aktif" : "Nonaktif"
            });
        }
    }

    private void resetForm() {
        selectedId = -1;
        txtNim.setText("");
        txtNama.setText("");
        txtProdi.setText("");
        spnAngkatan.setValue(2025);
        txtNoHp.setText("");
        chkAktif.setSelected(true);
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
        table.clearSelection();
    }
}
