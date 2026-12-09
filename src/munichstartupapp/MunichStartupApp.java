package munichstartupapp;

import javax.swing.SwingUtilities;

public class MunichStartupApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}