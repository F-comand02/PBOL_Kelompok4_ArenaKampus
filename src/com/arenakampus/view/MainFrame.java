package com.arenakampus.view;

import com.arenakampus.config.AppConstants;
import com.arenakampus.model.User;
import com.arenakampus.util.UIStyle;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Jendela utama aplikasi ArenaKampus (single-window navigation).
 * Menggunakan BorderLayout + CardLayout, JMenuBar, Sidebar MouseAdapter,
 * dan RBAC (ADMIN vs OPERATOR).
 */
public class MainFrame extends JFrame {

    private final User currentUser;
    private final CardLayout cardLayout;
    private final JPanel contentPanel;
    private final JLabel lblPageTitle;
    private final Map<String, JButton> sidebarButtons;
    private String activeCard;

    public MainFrame(User user) {
        this.currentUser = user;
        this.cardLayout = new CardLayout();
        this.contentPanel = new JPanel(cardLayout);
        this.lblPageTitle = new JLabel("Dashboard");
        this.sidebarButtons = new LinkedHashMap<>();
        this.activeCard = AppConstants.CARD_DASHBOARD;

        initWindow();
        setJMenuBar(createMenuBar());
        add(createHeaderBar(), BorderLayout.NORTH);
        add(createSidebar(), BorderLayout.WEST);
        initCards();
        add(contentPanel, BorderLayout.CENTER);

        navigateTo(AppConstants.CARD_DASHBOARD, "Dashboard");
    }

    private void initWindow() {
        setTitle(AppConstants.APP_FULL_TITLE);
        setIconImage(UIStyle.createAppIcon());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1024, 660));
        setSize(1200, 740);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setFont(UIStyle.FONT_BODY);

        // Menu Navigasi
        JMenu menuNavigasi = new JMenu("Navigasi");
        menuNavigasi.setFont(UIStyle.FONT_BODY);

        JMenuItem miDashboard = createMenuItem("Dashboard", AppConstants.CARD_DASHBOARD, "Dashboard", true);
        JMenuItem miKategori = createMenuItem("Master Kategori Lomba", AppConstants.CARD_KATEGORI,
                "Master Kategori Lomba", currentUser.isAdmin());
        JMenuItem miKompetisi = createMenuItem("Master Kompetisi", AppConstants.CARD_KOMPETISI,
                "Master Kompetisi", true);
        JMenuItem miMahasiswa = createMenuItem("Master Mahasiswa", AppConstants.CARD_MAHASISWA,
                "Master Mahasiswa", true);
        JMenuItem miDosen = createMenuItem("Master Dosen Pembimbing", AppConstants.CARD_DOSEN,
                "Master Dosen Pembimbing", currentUser.isAdmin());
        JMenuItem miPendaftaran = createMenuItem("Pendaftaran Tim Delegasi", AppConstants.CARD_PENDAFTARAN,
                "Pendaftaran Tim Delegasi", true);
        JMenuItem miLaporan = createMenuItem("Laporan & Ekspor", AppConstants.CARD_LAPORAN,
                "Laporan & Ekspor", true);

        menuNavigasi.add(miDashboard);
        menuNavigasi.addSeparator();
        menuNavigasi.add(miKategori);
        menuNavigasi.add(miKompetisi);
        menuNavigasi.add(miMahasiswa);
        menuNavigasi.add(miDosen);
        menuNavigasi.addSeparator();
        menuNavigasi.add(miPendaftaran);
        menuNavigasi.add(miLaporan);

        // Menu Akun
        JMenu menuAkun = new JMenu("Akun");
        menuAkun.setFont(UIStyle.FONT_BODY);

        JMenuItem miProfil = new JMenuItem("Info Pengguna");
        miProfil.setFont(UIStyle.FONT_BODY);
        miProfil.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Nama: " + currentUser.getNamaLengkap()
                        + "\nUsername: " + currentUser.getUsername()
                        + "\nRole: " + currentUser.getRole(),
                "Profil Pengguna",
                JOptionPane.INFORMATION_MESSAGE
        ));

        JMenuItem miLogout = new JMenuItem("Logout");
        miLogout.setFont(UIStyle.FONT_BODY);
        miLogout.addActionListener(e -> logout());

        JMenuItem miKeluar = new JMenuItem("Keluar Aplikasi");
        miKeluar.setFont(UIStyle.FONT_BODY);
        miKeluar.addActionListener(e -> System.exit(0));

        menuAkun.add(miProfil);
        menuAkun.add(miLogout);
        menuAkun.addSeparator();
        menuAkun.add(miKeluar);

        // Menu Bantuan
        JMenu menuBantuan = new JMenu("Bantuan");
        menuBantuan.setFont(UIStyle.FONT_BODY);

        JMenuItem miTentang = new JMenuItem("Tentang ArenaKampus");
        miTentang.setFont(UIStyle.FONT_BODY);
        miTentang.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                AppConstants.APP_FULL_TITLE + "\nVersi " + AppConstants.APP_VERSION
                        + "\nPraktikum PBOL - Kelompok 4",
                "Tentang Aplikasi",
                JOptionPane.INFORMATION_MESSAGE
        ));
        menuBantuan.add(miTentang);

        menuBar.add(menuNavigasi);
        menuBar.add(menuAkun);
        menuBar.add(menuBantuan);
        return menuBar;
    }

    private JMenuItem createMenuItem(String label, String cardKey, String pageTitle, boolean allowed) {
        JMenuItem item = new JMenuItem(allowed ? label : label + " [Terkunci]");
        item.setFont(UIStyle.FONT_BODY);
        item.setEnabled(allowed);
        if (!allowed) {
            item.setToolTipText("Menu ini hanya dapat diakses oleh ADMIN.");
        } else {
            item.addActionListener(e -> navigateTo(cardKey, pageTitle));
        }
        return item;
    }

    private JPanel createHeaderBar() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UIStyle.COLOR_BORDER),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));

        lblPageTitle.setFont(UIStyle.FONT_TITLE);
        lblPageTitle.setForeground(UIStyle.COLOR_PRIMARY);
        header.add(lblPageTitle, BorderLayout.WEST);

        JPanel userBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        userBox.setOpaque(false);

        JLabel lblUserInfo = new JLabel(currentUser.getNamaLengkap() + " (" + currentUser.getRole() + ")");
        lblUserInfo.setFont(UIStyle.FONT_SUBTITLE);
        lblUserInfo.setForeground(UIStyle.COLOR_TEXT_DARK);

        JButton btnLogout = UIStyle.createDangerButton("Logout");
        btnLogout.addActionListener(e -> logout());

        userBox.add(lblUserInfo);
        userBox.add(btnLogout);
        header.add(userBox, BorderLayout.EAST);

        return header;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(UIStyle.COLOR_PRIMARY);
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        UIStyle.setPadding(sidebar, 18, 12, 18, 12);

        JLabel lblBrand = new JLabel(AppConstants.APP_NAME);
        lblBrand.setFont(UIStyle.FONT_HEADER);
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(lblBrand);

        JLabel lblRoleBadge = new JLabel("Role aktif: " + currentUser.getRole());
        lblRoleBadge.setFont(UIStyle.FONT_SMALL);
        lblRoleBadge.setForeground(new Color(148, 163, 184));
        lblRoleBadge.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(lblRoleBadge);
        sidebar.add(Box.createVerticalStrut(20));

        boolean isAdmin = currentUser.isAdmin();

        addSidebarButton(sidebar, "Dashboard", AppConstants.CARD_DASHBOARD, "Dashboard", true);
        addSidebarButton(sidebar, "Kategori Lomba", AppConstants.CARD_KATEGORI, "Master Kategori Lomba", isAdmin);
        addSidebarButton(sidebar, "Kompetisi", AppConstants.CARD_KOMPETISI, "Master Kompetisi", true);
        addSidebarButton(sidebar, "Mahasiswa", AppConstants.CARD_MAHASISWA, "Master Mahasiswa", true);
        addSidebarButton(sidebar, "Dosen Pembimbing", AppConstants.CARD_DOSEN, "Master Dosen Pembimbing", isAdmin);
        addSidebarButton(sidebar, "Pendaftaran Tim", AppConstants.CARD_PENDAFTARAN, "Pendaftaran Tim Delegasi", true);
        addSidebarButton(sidebar, "Laporan & Ekspor", AppConstants.CARD_LAPORAN, "Laporan & Ekspor", true);

        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    private void addSidebarButton(JPanel sidebar, String label, String cardKey, String pageTitle, boolean allowed) {
        String text = allowed ? label : label + " (Admin)";
        JButton btn = new JButton(text);
        btn.setFont(UIStyle.FONT_BUTTON);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setPreferredSize(new Dimension(226, 42));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        btn.setAlignmentX(LEFT_ALIGNMENT);

        if (allowed) {
            btn.setBackground(UIStyle.COLOR_PRIMARY);
            btn.setForeground(Color.WHITE);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (!cardKey.equals(activeCard)) {
                        btn.setBackground(UIStyle.COLOR_PRIMARY_HOVER);
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (!cardKey.equals(activeCard)) {
                        btn.setBackground(UIStyle.COLOR_PRIMARY);
                    }
                }
            });
            btn.addActionListener(e -> navigateTo(cardKey, pageTitle));
        } else {
            btn.setEnabled(false);
            btn.setBackground(UIStyle.COLOR_PRIMARY_DARK);
            btn.setForeground(UIStyle.COLOR_TEXT_MUTED);
            btn.setToolTipText("Menu ini terkunci untuk role OPERATOR.");
        }

        sidebarButtons.put(cardKey, btn);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(6));
    }

    private void initCards() {
        contentPanel.setBackground(UIStyle.COLOR_SURFACE);
        contentPanel.add(createPlaceholderCard(
                "Selamat Datang di " + AppConstants.APP_NAME,
                "Anda masuk sebagai " + currentUser.getNamaLengkap() + " [" + currentUser.getRole() + "]. "
                        + "Gunakan menu di sidebar untuk mengelola data master, pendaftaran tim, dan laporan."
        ), AppConstants.CARD_DASHBOARD);

        contentPanel.add(createPlaceholderCard(
                "Master Kategori Lomba",
                "Panel pengelolaan data Kategori Lomba (khusus ADMIN)."
        ), AppConstants.CARD_KATEGORI);

        contentPanel.add(createPlaceholderCard(
                "Master Kompetisi",
                "Panel pengelolaan data Kompetisi mahasiswa."
        ), AppConstants.CARD_KOMPETISI);

        contentPanel.add(createPlaceholderCard(
                "Master Mahasiswa",
                "Panel pengelolaan data Mahasiswa peserta delegasi."
        ), AppConstants.CARD_MAHASISWA);

        contentPanel.add(createPlaceholderCard(
                "Master Dosen Pembimbing",
                "Panel pengelolaan data Dosen Pembimbing (khusus ADMIN)."
        ), AppConstants.CARD_DOSEN);

        contentPanel.add(createPlaceholderCard(
                "Pendaftaran Tim Delegasi",
                "Panel transaksi pendaftaran tim delegasi, validasi aturan bisnis, dan perhitungan subsidi."
        ), AppConstants.CARD_PENDAFTARAN);

        contentPanel.add(createPlaceholderCard(
                "Laporan & Ekspor",
                "Panel rekap distribusi Tingkat x Status serta ekspor CSV/TXT."
        ), AppConstants.CARD_LAPORAN);
    }

    private JPanel createPlaceholderCard(String title, String description) {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UIStyle.COLOR_SURFACE);
        UIStyle.setPadding(wrapper, 24, 24, 24, 24);

        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UIStyle.FONT_HEADER);
        lblTitle.setForeground(UIStyle.COLOR_PRIMARY);
        lblTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblDesc = new JLabel(description);
        lblDesc.setFont(UIStyle.FONT_BODY);
        lblDesc.setForeground(UIStyle.COLOR_TEXT_MUTED);
        lblDesc.setAlignmentX(LEFT_ALIGNMENT);

        card.add(lblTitle);
        card.add(Box.createVerticalStrut(10));
        card.add(lblDesc);

        wrapper.add(card);
        return wrapper;
    }

    /**
     * Berpindah panel pada CardLayout serta memperbarui judul dan highlight sidebar.
     */
    public void navigateTo(String cardKey, String pageTitle) {
        this.activeCard = cardKey;
        cardLayout.show(contentPanel, cardKey);
        lblPageTitle.setText(pageTitle);

        for (Map.Entry<String, JButton> entry : sidebarButtons.entrySet()) {
            JButton btn = entry.getValue();
            if (!btn.isEnabled()) {
                continue;
            }
            if (entry.getKey().equals(cardKey)) {
                btn.setBackground(UIStyle.COLOR_ACCENT);
            } else {
                btn.setBackground(UIStyle.COLOR_PRIMARY);
            }
        }
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin keluar dari sesi ini?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}

