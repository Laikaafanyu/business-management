package business.management.manager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

import business.management.database.DBConnection;

public class SettingsPanel extends JPanel {

    private JTextField nameField, emailField, roleField;
    private JPasswordField currentPasswordField, newPasswordField, confirmPasswordField;
    private JButton saveBtn;

    private final String currentUserId;

    public SettingsPanel(String userId) {
        this.currentUserId = userId;

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Settings");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(new Color(30, 40, 60));
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Name
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Full Name:"), gbc);
        nameField = new JTextField(25);
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        // Email
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Email:"), gbc);
        emailField = new JTextField(25);
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);

        // Role (non-editable)
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Role:"), gbc);
        roleField = new JTextField(25);
        roleField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        roleField.setEditable(false);
        roleField.setBackground(new Color(240, 240, 240));
        gbc.gridx = 1;
        formPanel.add(roleField, gbc);

        // Separator
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        JSeparator separator = new JSeparator();
        separator.setPreferredSize(new Dimension(400, 1));
        formPanel.add(separator, gbc);
        gbc.gridwidth = 1;

        // Current Password
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Current Password:"), gbc);
        currentPasswordField = new JPasswordField(25);
        currentPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 1;
        formPanel.add(currentPasswordField, gbc);

        // New Password
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("New Password:"), gbc);
        newPasswordField = new JPasswordField(25);
        newPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 1;
        formPanel.add(newPasswordField, gbc);

        // Confirm Password
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Confirm Password:"), gbc);
        confirmPasswordField = new JPasswordField(25);
        confirmPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 1;
        formPanel.add(confirmPasswordField, gbc);

        // Save button
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        saveBtn = new JButton("Save Changes");
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        saveBtn.setBackground(new Color(70, 130, 180));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        formPanel.add(saveBtn, gbc);

        add(formPanel, BorderLayout.CENTER);

        loadUserDataFromDB();

        saveBtn.addActionListener(e -> saveSettingsToDB());
    }

    private void loadUserDataFromDB() {
        String sql = "SELECT fullname, email, role FROM users WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, currentUserId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                nameField.setText(rs.getString("fullname"));
                emailField.setText(rs.getString("email"));
                roleField.setText(rs.getString("role"));
            } else {
                JOptionPane.showMessageDialog(this, "User data not found.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading user data:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveSettingsToDB() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String currentPass = new String(currentPasswordField.getPassword());
        String newPass = new String(newPasswordField.getPassword());
        String confirmPass = new String(confirmPasswordField.getPassword());

        if (name.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Email cannot be empty.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!email.matches("^\\S+@\\S+\\.\\S+$")) {
            JOptionPane.showMessageDialog(this, "Invalid email format.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validate current password if changing password
        if (!currentPass.isEmpty() || !newPass.isEmpty() || !confirmPass.isEmpty()) {
            if (currentPass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter your current password to change it.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (newPass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "New password cannot be empty.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!newPass.equals(confirmPass)) {
                JOptionPane.showMessageDialog(this, "New password and confirm password do not match.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!checkCurrentPassword(currentPass)) {
                JOptionPane.showMessageDialog(this, "Current password is incorrect.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // Update user info (and password if changed)
        try (Connection conn = DBConnection.getConnection()) {
            if (!newPass.isEmpty()) {
                String updateSql = "UPDATE users SET fullname=?, email=?, password=? WHERE id=?";
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setString(1, name);
                    ps.setString(2, email);
                    ps.setString(3, newPass); // TODO: hash in real apps
                    ps.setString(4, currentUserId);
                    ps.executeUpdate();
                }
            } else {
                String updateSql = "UPDATE users SET fullname=?, email=? WHERE id=?";
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setString(1, name);
                    ps.setString(2, email);
                    ps.setString(3, currentUserId);
                    ps.executeUpdate();
                }
            }

            JOptionPane.showMessageDialog(this, "Settings updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

            currentPasswordField.setText("");
            newPasswordField.setText("");
            confirmPasswordField.setText("");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error saving settings:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean checkCurrentPassword(String currentPass) {
        String sql = "SELECT password FROM users WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, currentUserId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String storedPass = rs.getString("password");
                return storedPass.equals(currentPass);  // Plain compare, hash in real apps
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error verifying password:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }
}
