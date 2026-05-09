
package business.management.manager;



import javax.swing.*;
import java.awt.*;
import java.sql.*;

import business.management.database.DBConnection;

public class AddUserPanel extends JPanel {
    private JTextField fullNameField, usernameField, emailField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;
    private JLabel messageLabel;

    public AddUserPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 80, 20, 40));

        JLabel header = new JLabel("Register New User", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.setForeground(new Color(30, 40, 60));
        add(header, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 10, 12, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        fullNameField = createTextField("Full Name");
        usernameField = createTextField("Username");
        emailField = createTextField("Email");
        passwordField = new JPasswordField();
        passwordField.setBorder(BorderFactory.createTitledBorder("Password"));

        roleCombo = new JComboBox<>(new String[]{"Admin", "Manager", "Staff"});
        roleCombo.setBorder(BorderFactory.createTitledBorder("Role"));

        formPanel.add(fullNameField, gbc); gbc.gridy++;
        formPanel.add(usernameField, gbc); gbc.gridy++;
        formPanel.add(emailField, gbc); gbc.gridy++;
        formPanel.add(passwordField, gbc); gbc.gridy++;
        formPanel.add(roleCombo, gbc); gbc.gridy++;

        messageLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel.setForeground(Color.RED);
        formPanel.add(messageLabel, gbc); gbc.gridy++;

        JButton registerBtn = new JButton("Add User");
        registerBtn.setFocusPainted(false);
        registerBtn.setBackground(new Color(70, 130, 180));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        registerBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        registerBtn.addActionListener(e -> registerUser());

        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(registerBtn, gbc);

        add(formPanel, BorderLayout.CENTER);
    }

    private JTextField createTextField(String title) {
        JTextField field = new JTextField();
        field.setBorder(BorderFactory.createTitledBorder(title));
        return field;
    }

    private void registerUser() {
        String fullname = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String role = roleCombo.getSelectedItem().toString();

        if (fullname.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please fill in all fields.");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO users (fullname, username, email, password, role) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, fullname);
            stmt.setString(2, username);
            stmt.setString(3, email);
            stmt.setString(4, password);
            stmt.setString(5, role);
            stmt.executeUpdate();
            messageLabel.setForeground(new Color(0, 128, 0));
            messageLabel.setText("User registered successfully!");
            clearFields();
        } catch (SQLIntegrityConstraintViolationException e) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("Username or email already exists.");
        } catch (Exception ex) {
            ex.printStackTrace();
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("Error registering user.");
        }
    }

    private void clearFields() {
        fullNameField.setText("");
        usernameField.setText("");
        emailField.setText("");
        passwordField.setText("");
        roleCombo.setSelectedIndex(0);
    }
}

