package business.management.administrator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class CustomerManagementPanel extends JPanel {

    private JTable customerTable;
    private DefaultTableModel tableModel;

    public CustomerManagementPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Table columns: ID, Full Name, Email, Phone, Complaint
        String[] columns = { "ID", "Full Name", "Email", "Phone", "Complaint" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table cells read-only
            }
        };

        customerTable = new JTable(tableModel);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(customerTable);
        add(scrollPane, BorderLayout.CENTER);

        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton btnAdd = new JButton("Add Customer");
        JButton btnEdit = new JButton("Edit Customer");
        JButton btnDelete = new JButton("Delete Customer");

        // Add Customer button action
        btnAdd.addActionListener(e -> {
            AddCustomerDialog dialog = new AddCustomerDialog((JFrame) SwingUtilities.getWindowAncestor(this));
            dialog.setVisible(true);

            if (dialog.isSaved()) {
                String[] data = dialog.getCustomerData();
                addCustomerToDatabase(data[0], data[1], data[2], data[3]);
                loadCustomersFromDatabase();
            }
        });

        // Edit Customer button action
        btnEdit.addActionListener(e -> {
            int selectedRow = customerTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a customer to edit.");
            } else {
                // Get values from selected row
                String id = String.valueOf(tableModel.getValueAt(selectedRow, 0));
                String fullName = String.valueOf(tableModel.getValueAt(selectedRow, 1));
                String email = String.valueOf(tableModel.getValueAt(selectedRow, 2));
                String phone = String.valueOf(tableModel.getValueAt(selectedRow, 3));
                String complaint = String.valueOf(tableModel.getValueAt(selectedRow, 4));

                EditCustomerDialog dialog = new EditCustomerDialog(
                        (JFrame) SwingUtilities.getWindowAncestor(this), fullName, email, phone, complaint
                );
                dialog.setVisible(true);

                if (dialog.isSaved()) {
                    String[] updated = dialog.getCustomerData();
                    updateCustomerInDatabase(id, updated[0], updated[1], updated[2], updated[3]);
                    loadCustomersFromDatabase();
                }
            }
        });

        // Delete Customer button action
        btnDelete.addActionListener(e -> {
            int selectedRow = customerTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a customer to delete.");
            } else {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to delete this customer?",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    String id = String.valueOf(tableModel.getValueAt(selectedRow, 0));
                    deleteCustomerFromDatabase(id);
                    loadCustomersFromDatabase();
                    JOptionPane.showMessageDialog(this, "Customer deleted.");
                }
            }
        });

        buttonsPanel.add(btnAdd);
        buttonsPanel.add(btnEdit);
        buttonsPanel.add(btnDelete);
        add(buttonsPanel, BorderLayout.SOUTH);

        // Load customers from database initially
        loadCustomersFromDatabase();
    }

    // Load customers from database
    private void loadCustomersFromDatabase() {
        tableModel.setRowCount(0); // Clear existing data

        String sql = "SELECT id, full_name, email, phone, complaint FROM customers";

        try (Connection conn = business.management.database.DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Object id = rs.getInt("id");
                Object fullName = rs.getString("full_name");
                Object email = rs.getString("email");
                Object phone = rs.getString("phone");
                Object complaint = rs.getString("complaint");

                tableModel.addRow(new Object[]{id, fullName, email, phone, complaint});
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading customers from database", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Add a new customer to the database
    private void addCustomerToDatabase(String fullName, String email, String phone, String complaint) {
        String sql = "INSERT INTO customers (full_name, email, phone, complaint) VALUES (?, ?, ?, ?)";

        try (Connection conn = business.management.database.DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, fullName);
            stmt.setString(2, email);
            stmt.setString(3, phone);
            stmt.setString(4, complaint);

            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding customer to database", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Update existing customer data in the database
    private void updateCustomerInDatabase(String id, String fullName, String email, String phone, String complaint) {
        String sql = "UPDATE customers SET full_name = ?, email = ?, phone = ?, complaint = ? WHERE id = ?";

        try (Connection conn = business.management.database.DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, fullName);
            stmt.setString(2, email);
            stmt.setString(3, phone);
            stmt.setString(4, complaint);
            stmt.setInt(5, Integer.parseInt(id));

            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating customer in database", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Delete a customer from the database
    private void deleteCustomerFromDatabase(String id) {
        String sql = "DELETE FROM customers WHERE id = ?";

        try (Connection conn = business.management.database.DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, Integer.parseInt(id));
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting customer from database", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
