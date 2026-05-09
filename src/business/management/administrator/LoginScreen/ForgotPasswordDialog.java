package business.management.administrator;

import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class ForgotPasswordDialog extends JDialog {

    private JTextField usernameEmailField;
    private JTextField codeField;
    private JPasswordField newPasswordField;
    private JButton sendCodeBtn;
    private JButton resetPasswordBtn;
    private JLabel statusLabel;

    private String generatedCode;

    public ForgotPasswordDialog(Frame parent) {
        super(parent, "Forgot Password", true);
        setSize(400, 320);
        setLocationRelativeTo(parent);
        setLayout(new GridBagLayout());
        setResizable(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridwidth = 2;

        // Step 1: Instruction Label
        JLabel instructionLabel = new JLabel("Enter your username or email:");
        instructionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridy = 0;
        add(instructionLabel, gbc);

        // Username/Email input
        usernameEmailField = new JTextField();
        usernameEmailField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridy = 1;
        add(usernameEmailField, gbc);

        // Send reset code button
        sendCodeBtn = new JButton("Send Reset Code");
        styleButton(sendCodeBtn);
        gbc.gridy = 2;
        add(sendCodeBtn, gbc);

        // Step 2: Reset code label and input - hidden initially
        JLabel codeLabel = new JLabel("Enter the reset code:");
        codeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridy = 3;
        add(codeLabel, gbc);
        codeLabel.setVisible(false);

        codeField = new JTextField();
        codeField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridy = 4;
        add(codeField, gbc);
        codeField.setVisible(false);

        // Step 3: New password label and input - hidden initially
        JLabel newPassLabel = new JLabel("Enter new password:");
        newPassLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridy = 5;
        add(newPassLabel, gbc);
        newPassLabel.setVisible(false);

        newPasswordField = new JPasswordField();
        newPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridy = 6;
        add(newPasswordField, gbc);
        newPasswordField.setVisible(false);

        // Reset password button - hidden initially
        resetPasswordBtn = new JButton("Reset Password");
        styleButton(resetPasswordBtn);
        gbc.gridy = 7;
        add(resetPasswordBtn, gbc);
        resetPasswordBtn.setVisible(false);

        // Status label for error/info messages
        statusLabel = new JLabel(" ");
        statusLabel.setForeground(Color.RED);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 8;
        add(statusLabel, gbc);

        // Action listeners

        sendCodeBtn.addActionListener(e -> handleSendCode(codeLabel, codeField, newPassLabel, newPasswordField, resetPasswordBtn));
        resetPasswordBtn.addActionListener(e -> handleResetPassword());
    }

    private void styleButton(JButton button) {
        button.setBackground(new Color(70, 130, 180));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
    }

    private void handleSendCode(JLabel codeLabel, JTextField codeField, JLabel newPassLabel, JPasswordField newPasswordField, JButton resetPasswordBtn) {
        String userInput = usernameEmailField.getText().trim();

        if (userInput.isEmpty()) {
            setStatus("Please enter your username or email.");
            return;
        }
        if (!userExists(userInput)) {
            setStatus("User/email not found.");
            return;
        }

        generatedCode = generateResetCode();

        // Simulate sending code via email
        JOptionPane.showMessageDialog(this,
                "Reset code sent to your registered email (simulated): " + generatedCode);

        // Show next input fields and buttons
        codeLabel.setVisible(true);
        codeField.setVisible(true);
        newPassLabel.setVisible(true);
        newPasswordField.setVisible(true);
        resetPasswordBtn.setVisible(true);

        sendCodeBtn.setEnabled(false);
        setStatus("Enter the code you received and set new password.");
    }

    private void handleResetPassword() {
        String codeInput = codeField.getText().trim();
        String newPass = new String(newPasswordField.getPassword()).trim();

        if (codeInput.isEmpty() || newPass.isEmpty()) {
            setStatus("Please enter the code and new password.");
            return;
        }
        if (!codeInput.equals(generatedCode)) {
            setStatus("Invalid reset code.");
            return;
        }
        if (!isStrongPassword(newPass)) {
            setStatus("Password must be at least 6 characters.");
            return;
        }

        // Update password in database here
        boolean updated = updatePassword(usernameEmailField.getText().trim(), newPass);
        if (updated) {
            JOptionPane.showMessageDialog(this, "Password reset successful!");
            dispose();
        } else {
            setStatus("Error resetting password. Try again.");
        }
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    // Dummy user check - replace with DB query
    private boolean userExists(String usernameOrEmail) {
        // For demo, only "admin" exists
        return usernameOrEmail.equalsIgnoreCase("admin") || usernameOrEmail.equalsIgnoreCase("admin@example.com");
    }

    // Dummy password update - replace with DB update
    private boolean updatePassword(String usernameOrEmail, String newPassword) {
        // Update DB here
        System.out.println("Password updated for user: " + usernameOrEmail);
        return true;
    }

    private String generateResetCode() {
        Random rand = new Random();
        int code = 100000 + rand.nextInt(900000);
        return String.valueOf(code);
    }

    private boolean isStrongPassword(String password) {
        return password.length() >= 6;  // You can add more rules here
    }
}
