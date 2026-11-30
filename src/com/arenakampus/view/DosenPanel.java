package com.arenakampus.view;

import com.arenakampus.exception.ArenaKampusException;
import com.arenakampus.model.DosenPembimbing;
import com.arenakampus.model.User;
import com.arenakampus.service.MasterDataService;
import com.arenakampus.util.UIStyle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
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
 * Halaman Data Master 4: Manajemen Dosen Pembimbing (khusus Admin).
 */
public class DosenPanel extends JPanel {

    private final MasterDataService service;
    private final User currentUser;

    private JTextField txtNidn;
    private JTextField txtNama;
    private JTextField txtBidang;
    private JSpinner spnKuota;
    private JTextField txtCari;

    private JButton btnUbah;
    private JButton btnHapus;
    private JTable table;
    private DefaultTableModel tableModel;
    private List<DosenPembimbing> currentData;
    private int selectedId = -1;

    public DosenPanel(User currentUser) {
        this.service = new MasterDataService();
        this.currentUser = currentUser;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UIStyle.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        add(UIStyle.createTitleLabel("Data Master: Dosen Pembimbing"), BorderLayout.NORTH);

        JPanel formCard = UIStyle.createCardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNidn = UIStyle.createTextField(14);
        txtNama = UIStyle.createTextField(22);
        txtBidang = UIStyle.createTextField(22);
        spnKuota = new JSpinner(new SpinnerNumberModel(4, 1, 20, 1));
        spnKuota.setFont(UIStyle.FONT_BODY);

        addField(formCard, gbc, 0, 0, "NIDN", txtNidn);
        addField(formCard, gbc, 2, 0, "Nama Dosen", txtNama);
        addField(formCard, gbc, 0, 1, "Bidang Keahlian", txtBidang);
        addField(formCard, gbc, 2, 1, "Kuota Bimbingan (Tim)", spnKuota);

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
        gbc.gridy = 2;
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
        searchBar.add(UIStyle.createFormLabel("Cari NIDN / Nama / Bidang:"));
        searchBar.add(txtCari);
        searchBar.add(btnCari);
        searchBar.add(btnSemua);

        String[] cols = {"ID", "NIDN", "Nama Dosen", "Bidang Keahlian", "Kuota Bimbingan"};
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
        JMenuItem itemEdit = new JMenuItem("Muat ke Form Edit");
        JMenuItem itemHapus = new JMenuItem("Hapus Dosen");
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
        DosenPembimbing d = currentData.get(row);
        selectedId = d.getId();
        txtNidn.setText(d.getNidn());
        txtNama.setText(d.getNamaLengkap());
        txtBidang.setText(d.getBidangKeahlian());
        spnKuota.setValue(d.getKuotaBimbingan());

        btnUbah.setEnabled(currentUser.isAdmin());
        btnHapus.setEnabled(currentUser.isAdmin());
    }

    private void simpanData(boolean isUpdate) {
        DosenPembimbing d = new DosenPembimbing(
                isUpdate ? selectedId : 0,
                txtNidn.getText(),
                txtNama.getText(),
                txtBidang.getText(),
                (Integer) spnKuota.getValue()
        );
        try {
            service.saveDosen(d, isUpdate);
            JOptionPane.showMessageDialog(this, isUpdate ? "Data dosen berhasil diperbarui." : "Dosen baru berhasil ditambahkan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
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
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus data dosen terpilih?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.deleteDosen(selectedId);
            JOptionPane.showMessageDialog(this, "Dosen berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            resetForm();
            refreshData();
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Menghapus", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cariData() {
        try {
            renderTable(service.searchDosen(txtCari.getText()));
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error Pencarian", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshData() {
        try {
            renderTable(service.getAllDosen());
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void renderTable(List<DosenPembimbing> list) {
        this.currentData = list;
        tableModel.setRowCount(0);
        for (DosenPembimbing d : list) {
            tableModel.addRow(new Object[]{
                    d.getId(),
                    d.getNidn(),
                    d.getNamaLengkap(),
                    d.getBidangKeahlian(),
                    d.getKuotaBimbingan() + " tim"
            });
        }
    }

    private void resetForm() {
        selectedId = -1;
        txtNidn.setText("");
        txtNama.setText("");
        txtBidang.setText("");
        spnKuota.setValue(4);
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
        table.clearSelection();
    }
}
