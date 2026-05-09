package business.management;

import business.management.administrator.LoginScreen;
import javax.swing.SwingUtilities;

public class MainApp {
    public static void main(String[] args) {
        // Ensure GUI is created on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            // Start the app by showing the login screen
            new LoginScreen().setVisible(true);
        });
    }
}
