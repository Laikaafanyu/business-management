package business.management.administrator;

import javax.swing.*;
import java.awt.*;

public class SettingsPanel extends JPanel {

    public SettingsPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(Color.WHITE);

        // Title Label
        JLabel title = new JLabel("System Settings");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(new Color(30, 40, 60));
        add(title, BorderLayout.NORTH);

        // Main form area
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 10, 12, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 16);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 15);

        // Username
        JLabel lblUsername = new JLabel("Admin Username:");
        lblUsername.setFont(labelFont);
        JTextField txtUsername = new JTextField("admin");
        txtUsername.setFont(fieldFont);

        // Email
        JLabel lblEmail = new JLabel("Contact Email:");
        lblEmail.setFont(labelFont);
        JTextField txtEmail = new JTextField("admin@example.com");
        txtEmail.setFont(fieldFont);

        // Theme
        JLabel lblTheme = new JLabel("Theme:");
        lblTheme.setFont(labelFont);
        String[] themes = { "Light", "Dark", "System Default" };
        JComboBox<String> cmbTheme = new JComboBox<>(themes);
        cmbTheme.setFont(fieldFont);

        // Notification Toggle
        JLabel lblNotify = new JLabel("Enable Notifications:");
        lblNotify.setFont(labelFont);
        JCheckBox chkNotify = new JCheckBox("Yes", true);
        chkNotify.setFont(fieldFont);
        chkNotify.setBackground(Color.WHITE);

        // Add form components
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(lblUsername, gbc);
        gbc.gridx = 1;
        formPanel.add(txtUsername, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(lblEmail, gbc);
        gbc.gridx = 1;
        formPanel.add(txtEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(lblTheme, gbc);
        gbc.gridx = 1;
        formPanel.add(cmbTheme, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(lblNotify, gbc);
        gbc.gridx = 1;
        formPanel.add(chkNotify, gbc);

        add(formPanel, BorderLayout.CENTER);

        // Save Button
        JButton btnSave = new JButton("💾 Save Settings");
        btnSave.setFocusPainted(false);
        btnSave.setBackground(new Color(70, 130, 180));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSave.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setOpaque(false);
        btnPanel.add(btnSave);

        add(btnPanel, BorderLayout.SOUTH);

        // Save button action
        btnSave.addActionListener(e -> {
            JOptionPane.showMessageDialog(
                this,
                "✅ Settings saved successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );
        });
    }
}
