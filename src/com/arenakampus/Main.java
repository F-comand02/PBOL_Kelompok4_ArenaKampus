package com.arenakampus;

import com.arenakampus.view.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point aplikasi desktop ArenaKampus.
 */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fallback ke Look & Feel default JVM jika sistem L&F tidak tersedia
        }

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}

