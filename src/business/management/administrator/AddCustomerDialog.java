package business.management.administrator;

import business.management.database.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AddCustomerDialog extends JDialog {

    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextArea complaintArea;
    private boolean saved = false;

    public AddCustomerDialog(JFrame parent) {
        super(parent, "Add Customer", true);
        setSize(400, 350);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        nameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();
        complaintArea = new JTextArea(3, 20);
        complaintArea.setLineWrap(true);

        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Phone:"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("Complaint:"));
        formPanel.add(new JScrollPane(complaintArea));

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSave = new JButton("Save");
        JButton btnCancel = new JButton("Cancel");

        btnSave.addActionListener(e -> {
            if (nameField.getText().trim().isEmpty() || emailField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name and Email are required.");
                return;
            }

            // Save to database
            if (saveCustomerToDatabase()) {
                saved = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to save customer. Try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCancel.addActionListener(e -> dispose());

        buttonsPanel.add(btnCancel);
        buttonsPanel.add(btnSave);

        add(buttonsPanel, BorderLayout.SOUTH);
    }

    private boolean saveCustomerToDatabase() {
        String insertSQL = "INSERT INTO customers (name, email, phone, complaint) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {

            pstmt.setString(1, nameField.getText().trim());
            pstmt.setString(2, emailField.getText().trim());
            pstmt.setString(3, phoneField.getText().trim());
            pstmt.setString(4, complaintArea.getText().trim());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public boolean isSaved() {
        return saved;
    }

    public String[] getCustomerData() {
        return new String[]{
                nameField.getText().trim(),
                emailField.getText().trim(),
                phoneField.getText().trim(),
                complaintArea.getText().trim()
        };
    }
}
