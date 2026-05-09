package business.management.administrator;

import business.management.staff.StaffDashboard;
import business.management.manager.ManagerDashboard;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginScreen extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel errorLabel;

    public LoginScreen() {
        setTitle("Login - Business Management System");
        setSize(420, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(new Color(245, 247, 250));
        add(background);

        JPanel card = new JPanel(new GridBagLayout());
        card.setPreferredSize(new Dimension(360, 400));
        card.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 8, 10, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        card.setBorder(BorderFactory.createTitledBorder(""));

        // Title
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel title = new JLabel("Sign in to your account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(title, gbc);

        // Username
        gbc.gridy++;
        gbc.gridwidth = 2;
        usernameField = new JTextField();
        usernameField.setBorder(BorderFactory.createTitledBorder("Username"));
        card.add(usernameField, gbc);

        // Password
        gbc.gridy++;
        passwordField = new JPasswordField();
        passwordField.setBorder(BorderFactory.createTitledBorder("Password"));
        card.add(passwordField, gbc);

        // Forgot Password
        gbc.gridy++;
        JLabel forgotLabel = new JLabel("<HTML><U>Forgot Password?</U></HTML>");
        forgotLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        forgotLabel.setForeground(Color.BLUE);
        forgotLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        forgotLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        forgotLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                new ForgotPasswordDialog(LoginScreen.this).setVisible(true);
            }
        });
        card.add(forgotLabel, gbc);

        // Login Button
        gbc.gridy++;
        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(new Color(60, 120, 200));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.addActionListener(e -> attemptLogin());
        card.add(loginBtn, gbc);

        // Error Label
        gbc.gridy++;
        errorLabel = new JLabel("");
        errorLabel.setForeground(Color.RED);
        errorLabel.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(errorLabel, gbc);

        background.add(card);
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = String.valueOf(passwordField.getPassword()).trim();

        String role = UserDAO.getUserRole(username, password);

        if (role == null) {
            showError("Invalid username or password.");
            return;
        }

        // Successful login → open correct dashboard
        dispose();
        switch (role) {
            case "Admin" -> new AdminDashboard().setVisible(true);
            case "Manager" -> new ManagerDashboard(username, username).setVisible(true); // Pass userId and username
            case "Staff" -> new StaffDashboard(username).setVisible(true);     // Pass username to StaffDashboard
            default -> JOptionPane.showMessageDialog(this, "Unknown role.");
        }
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
    }

    // Simple forgot password dialog
    public static class ForgotPasswordDialog extends JDialog {
        public ForgotPasswordDialog(JFrame parent) {
            super(parent, "Forgot Password", true);
            setSize(300, 150);
            setLocationRelativeTo(parent);
            setLayout(new BorderLayout());

            JLabel msg = new JLabel("<html><center>Contact the administrator<br>to reset your password.</center></html>");
            msg.setHorizontalAlignment(SwingConstants.CENTER);
            add(msg, BorderLayout.CENTER);

            JButton close = new JButton("Close");
            close.addActionListener(e -> dispose());
            add(close, BorderLayout.SOUTH);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginScreen().setVisible(true));
    }
}
