package business.management.staff;

import business.management.database.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class ProfilePanel extends JPanel {

    private String username; // logged-in username

    public ProfilePanel(String currentUsername) {
        this.username = currentUsername;

        System.out.println("[DEBUG] Loading profile for username: " + username);

        setLayout(new BorderLayout(0, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("Staff Profile");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(30, 40, 60));
        add(title, BorderLayout.NORTH);

        JPanel infoPanel = new JPanel(new GridLayout(5, 2, 20, 15));
        infoPanel.setBackground(Color.WHITE);

        Font labelFont = new Font("Segoe UI", Font.BOLD, 14);
        Font valueFont = new Font("Segoe UI", Font.PLAIN, 14);
        Color labelColor = new Color(60, 60, 60);
        Color valueColor = new Color(90, 90, 90);

        String sql = "SELECT full_name, username, email, role, contact_number FROM users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                addProfileField(infoPanel, "Full Name:", rs.getString("full_name"), labelFont, valueFont, labelColor, valueColor);
                addProfileField(infoPanel, "Username:", rs.getString("username"), labelFont, valueFont, labelColor, valueColor);
                addProfileField(infoPanel, "Email:", rs.getString("email"), labelFont, valueFont, labelColor, valueColor);
                addProfileField(infoPanel, "Role:", rs.getString("role"), labelFont, valueFont, labelColor, valueColor);

                // If your DB does NOT have contact_number, comment out the next line:
                addProfileField(infoPanel, "Contact Number:", rs.getString("contact_number"), labelFont, valueFont, labelColor, valueColor);
            } else {
                JOptionPane.showMessageDialog(this,
                        "User profile not found for username: " + username,
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                System.out.println("[DEBUG] No user found with username: " + username);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error fetching profile information from database.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }

        add(infoPanel, BorderLayout.CENTER);
    }

    private void addProfileField(JPanel panel, String labelText, String valueText,
                                 Font labelFont, Font valueFont,
                                 Color labelColor, Color valueColor) {
        JLabel label = new JLabel(labelText);
        label.setFont(labelFont);
        label.setForeground(labelColor);

        JLabel value = new JLabel(valueText != null ? valueText : "N/A");
        value.setFont(valueFont);
        value.setForeground(valueColor);

        panel.add(label);
        panel.add(value);
    }
}

