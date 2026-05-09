package business.management.administrator;

import business.management.database.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class AddOrderDialog extends JDialog {

    private JTextField txtCustomerName;
    private JTextField txtOrderDate;
    private JComboBox<String> comboStatus;
    private boolean saved = false;

    public AddOrderDialog(Frame parent) {
        super(parent, "Add New Order", true);
        setSize(350, 250);
        setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Customer Name
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Customer Name:"), gbc);

        txtCustomerName = new JTextField();
        gbc.gridx = 1;
        gbc.gridy = 0;
        formPanel.add(txtCustomerName, gbc);

        // Order Date
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Order Date (YYYY-MM-DD):"), gbc);

        txtOrderDate = new JTextField();
        gbc.gridx = 1;
        gbc.gridy = 1;
        formPanel.add(txtOrderDate, gbc);

        // Order Status
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Order Status:"), gbc);

        comboStatus = new JComboBox<>(new String[]{"Pending", "Completed", "Cancelled"});
        gbc.gridx = 1;
        gbc.gridy = 2;
        formPanel.add(comboStatus, gbc);

        panel.add(formPanel, BorderLayout.CENTER);

        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSave = new JButton("Save");
        JButton btnCancel = new JButton("Cancel");

        btnSave.addActionListener(e -> onSave());
        btnCancel.addActionListener(e -> onCancel());

        buttonsPanel.add(btnSave);
        buttonsPanel.add(btnCancel);

        panel.add(buttonsPanel, BorderLayout.SOUTH);

        add(panel);
    }

    private void onSave() {
        String customerName = txtCustomerName.getText().trim();
        String orderDate = txtOrderDate.getText().trim();
        String status = (String) comboStatus.getSelectedItem();

        if (customerName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter customer name.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (orderDate.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter order date.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Default total amount
        double totalAmount = 0.0;

        String insertQuery = "INSERT INTO sales_orders (customer_name, order_date, status, total_amount) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {

            pstmt.setString(1, customerName);
            pstmt.setString(2, orderDate);
            pstmt.setString(3, status);
            pstmt.setDouble(4, totalAmount);

            int rowsInserted = pstmt.executeUpdate();

            if (rowsInserted > 0) {
                saved = true;
                JOptionPane.showMessageDialog(this, "Order saved successfully.");
                dispose(); // Close the dialog
            } else {
                JOptionPane.showMessageDialog(this, "Failed to save order.");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving order: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onCancel() {
        saved = false;
        dispose();
    }

    public boolean isSaved() {
        return saved;
    }

    public String getCustomerName() {
        return txtCustomerName.getText().trim();
    }

    public String getOrderDate() {
        return txtOrderDate.getText().trim();
    }

    public String getOrderStatus() {
        return (String) comboStatus.getSelectedItem();
    }
}
