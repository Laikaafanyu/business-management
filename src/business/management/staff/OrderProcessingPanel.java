package business.management.staff;

import business.management.database.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class OrderProcessingPanel extends JPanel {

    private JTable ordersTable;
    private DefaultTableModel model;

    public OrderProcessingPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Order Processing");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(30, 40, 60));
        add(title, BorderLayout.NORTH);

        String[] columns = {"Order ID", "Customer", "Date", "Status"};
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return column == 3; // Only Status is editable
            }
        };

        ordersTable = new JTable(model);
        ordersTable.setFillsViewportHeight(true);
        ordersTable.setRowHeight(25);
        ordersTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        ordersTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(ordersTable);
        add(scrollPane, BorderLayout.CENTER);

        JButton updateBtn = new JButton("Update Order Status");
        updateBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        updateBtn.setBackground(new Color(70, 130, 180));
        updateBtn.setForeground(Color.WHITE);
        updateBtn.setFocusPainted(false);

        updateBtn.addActionListener(e -> updateOrderStatus());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(updateBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        loadOrdersFromDatabase();
    }

    private void loadOrdersFromDatabase() {
        String sql = "SELECT order_id, customer_name, order_date, status " +
                     "FROM sales_orders " +
                     "ORDER BY order_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            model.setRowCount(0); // Clear previous data

            while (rs.next()) {
                String orderId = "O" + rs.getInt("order_id");
                String customer = rs.getString("customer_name");
                String date = rs.getString("order_date");
                String status = rs.getString("status");

                model.addRow(new Object[]{orderId, customer, date, status});
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading orders from database.", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateOrderStatus() {
        int selectedRow = ordersTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order to update.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String orderIdStr = ordersTable.getValueAt(selectedRow, 0).toString().substring(1); // remove 'O'
            String newStatus = ordersTable.getValueAt(selectedRow, 3).toString();

            String sql = "UPDATE sales_orders SET status = ? WHERE order_id = ?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, newStatus);
                stmt.setInt(2, Integer.parseInt(orderIdStr));

                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(this, "Order status updated successfully.");
                    loadOrdersFromDatabase();  // Refresh data
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update order status.", "Update Failed", JOptionPane.ERROR_MESSAGE);
                }
            }

        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Invalid order ID format.", "Format Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error while updating order status.", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
