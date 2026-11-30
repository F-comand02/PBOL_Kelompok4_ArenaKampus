package com.arenakampus.view;

import com.arenakampus.config.AppConstants;
import com.arenakampus.config.DatabaseConnection;
import com.arenakampus.exception.ArenaKampusException;
import com.arenakampus.model.User;
import com.arenakampus.service.AuthService;
import com.arenakampus.util.UIStyle;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Halaman login aplikasi ArenaKampus.
 * Seluruh autentikasi didelegasikan ke AuthService tanpa logika bisnis di View.
 */
public class LoginFrame extends JFrame {

    private final AuthService authService;
    private final JTextField txtUsername;
    private final JPasswordField txtPassword;
    private final JButton btnLogin;
    private final JButton btnCekKoneksi;

    public LoginFrame() {
        this.authService = new AuthService();
        this.txtUsername = new JTextField(20);
        this.txtPassword = new JPasswordField(20);
        this.btnLogin = UIStyle.createPrimaryButton("Masuk");
        this.btnCekKoneksi = UIStyle.createSecondaryButton("Cek Koneksi DB");

        initWindow();
        initComponents();
        initListeners();
    }

    private void initWindow() {
        setTitle("Login - " + AppConstants.APP_NAME);
        setIconImage(UIStyle.createAppIcon());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(500, 440));
        setSize(540, 470);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UIStyle.COLOR_SURFACE);
        setLayout(new BorderLayout());
    }

    private void initComponents() {
        // Header Banner (NORTH)
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(UIStyle.COLOR_PRIMARY);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        UIStyle.setPadding(headerPanel, 22, 24, 22, 24);

        JLabel lblLogo = new JLabel(new ImageIcon(UIStyle.createAppIcon()));
        lblLogo.setAlignmentX(CENTER_ALIGNMENT);

        JLabel lblTitle = new JLabel(AppConstants.APP_NAME, SwingConstants.CENTER);
        lblTitle.setFont(UIStyle.FONT_HEADER);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(CENTER_ALIGNMENT);

        JLabel lblSubtitle = new JLabel("Sistem Manajemen Kompetisi & Delegasi Mahasiswa", SwingConstants.CENTER);
        lblSubtitle.setFont(UIStyle.FONT_SMALL);
        lblSubtitle.setForeground(new Color(203, 213, 225));
        lblSubtitle.setAlignmentX(CENTER_ALIGNMENT);

        headerPanel.add(lblLogo);
        headerPanel.add(Box.createVerticalStrut(10));
        headerPanel.add(lblTitle);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(lblSubtitle);

        add(headerPanel, BorderLayout.NORTH);

        // Form Card (CENTER)
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(UIStyle.COLOR_SURFACE);
        UIStyle.setPadding(centerWrapper, 20, 24, 20, 24);

        JPanel formCard = UIStyle.createCardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lblFormHeader = new JLabel("Silakan Masuk ke Akun Anda");
        lblFormHeader.setFont(UIStyle.FONT_TITLE);
        lblFormHeader.setForeground(UIStyle.COLOR_PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        formCard.add(lblFormHeader, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(UIStyle.FONT_SUBTITLE);
        lblUser.setForeground(UIStyle.COLOR_TEXT_DARK);
        formCard.add(lblUser, gbc);

        gbc.gridx = 1;
        UIStyle.styleTextField(txtUsername);
        formCard.add(txtUsername, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(UIStyle.FONT_SUBTITLE);
        lblPass.setForeground(UIStyle.COLOR_TEXT_DARK);
        formCard.add(lblPass, gbc);

        gbc.gridx = 1;
        UIStyle.styleTextField(txtPassword);
        formCard.add(txtPassword, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        btnPanel.setOpaque(false);
        btnPanel.add(btnCekKoneksi);
        btnPanel.add(btnLogin);
        formCard.add(btnPanel, gbc);

        gbc.gridy = 4;
        JLabel lblHint = new JLabel("Demo: admin / admin123  atau  operator / operator123");
        lblHint.setFont(UIStyle.FONT_SMALL);
        lblHint.setForeground(UIStyle.COLOR_TEXT_MUTED);
        lblHint.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        formCard.add(lblHint, gbc);

        centerWrapper.add(formCard);
        add(centerWrapper, BorderLayout.CENTER);

        getRootPane().setDefaultButton(btnLogin);
    }

    private void initListeners() {
        btnLogin.addActionListener(e -> prosesLogin());
        btnCekKoneksi.addActionListener(e -> cekKoneksiDatabase());
    }

    private void prosesLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());

        try {
            User user = authService.login(username, password);
            MainFrame mainFrame = new MainFrame(user);
            mainFrame.setVisible(true);
            dispose();
        } catch (ArenaKampusException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Login Gagal",
                    JOptionPane.WARNING_MESSAGE
            );
            txtPassword.setText("");
            txtPassword.requestFocusInWindow();
        }
    }

    private void cekKoneksiDatabase() {
        boolean ok = DatabaseConnection.testConnection();
        if (ok) {
            JOptionPane.showMessageDialog(
                    this,
                    "Koneksi ke database PostgreSQL berhasil!",
                    "Koneksi Sukses",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal terhubung ke PostgreSQL. Pastikan db.properties dan server database aktif.",
                    "Koneksi Gagal",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}

