package mortgage.app;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Use a professional look-and-feel for the banking app
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            MortgageGUI gui = new MortgageGUI();
            gui.setVisible(true);
            gui.setLocationRelativeTo(null); // Center on screen
        });
    }
}