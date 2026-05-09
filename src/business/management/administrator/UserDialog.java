package business.management.administrator;

import javax.swing.*;
import java.awt.*;

public class UserDialog extends JDialog {
    private JTextField usernameField, fullNameField, emailField;
    private JComboBox<String> roleCombo;
    private JButton saveBtn, cancelBtn;

    private UserManagementPanel.User user;
    private boolean isEditMode;

    public UserDialog(Window parent, String title, UserManagementPanel.User userToEdit) {
        super(parent, title, ModalityType.APPLICATION_MODAL);
        setSize(400, 300);
        setLocationRelativeTo(parent);
        setLayout(new GridBagLayout());

        this.user = userToEdit;
        this.isEditMode = (userToEdit != null);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        usernameField = new JTextField(20);
        add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy++;
        add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        fullNameField = new JTextField(20);
        add(fullNameField, gbc);

        gbc.gridx = 0; gbc.gridy++;
        add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        emailField = new JTextField(20);
        add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy++;
        add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        roleCombo = new JComboBox<>(new String[]{"Admin", "Staff", "Manager"});
        add(roleCombo, gbc);

        JPanel btnPanel = new JPanel();
        saveBtn = new JButton(isEditMode ? "Update" : "Save");
        cancelBtn = new JButton("Cancel");
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(btnPanel, gbc);

        if (isEditMode) {
            usernameField.setText(user.username);
            usernameField.setEnabled(false); // username shouldn't change on edit
            fullNameField.setText(user.fullName);
            emailField.setText(user.email);
            roleCombo.setSelectedItem(user.role);
        }

        saveBtn.addActionListener(e -> onSave());
        cancelBtn.addActionListener(e -> {
            user = null; // no changes saved
            dispose();
        });
    }

    private void onSave() {
        String username = usernameField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();
        String role = (String) roleCombo.getSelectedItem();

        if (username.isEmpty() || fullName.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Create new or updated user
        user = new UserManagementPanel.User(username, fullName, email, role);
        dispose();
    }

    public UserManagementPanel.User getUser() {
        return user;
    }
}
