package business.management.administrator;

import business.management.database.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;

public class SalesOrdersPanel extends JPanel {

    private JTable ordersTable;
    private DefaultTableModel ordersTableModel;

    public SalesOrdersPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Sales & Orders");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);

        // Table setup
        ordersTableModel = new DefaultTableModel(
                new Object[][]{},
                new String[]{"Order ID", "Customer", "Date", "Status", "Total"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // make table read-only
            }
        };

        ordersTable = new JTable(ordersTableModel);
        JScrollPane scrollPane = new JScrollPane(ordersTable);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom panel with buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAddOrder = new JButton("Add Order");
        JButton btnEditOrder = new JButton("Edit Order");
        JButton btnDeleteOrder = new JButton("Delete Order");

        bottomPanel.add(btnAddOrder);
        bottomPanel.add(btnEditOrder);
        bottomPanel.add(btnDeleteOrder);
        add(bottomPanel, BorderLayout.SOUTH);

        // Add order action
        btnAddOrder.addActionListener(this::openAddOrderDialog);

        // Edit and Delete actions
        btnEditOrder.addActionListener(e -> editSelectedOrder());
        btnDeleteOrder.addActionListener(e -> deleteSelectedOrder());

        // Load orders from database initially
        loadOrdersFromDatabase();
    }

    private void loadOrdersFromDatabase() {
        ordersTableModel.setRowCount(0); // clear existing rows
        String query = "SELECT order_id, customer_name, order_date, status, total_amount FROM sales_orders";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("order_id"),
                    rs.getString("customer_name"),
                    rs.getDate("order_date"),
                    rs.getString("status"),
                    rs.getDouble("total_amount")
                };
                ordersTableModel.addRow(row);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading orders from database", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openAddOrderDialog(ActionEvent e) {
        Window window = SwingUtilities.getWindowAncestor(this);
        Frame frame = (window instanceof Frame) ? (Frame) window : null;

        AddOrderDialog dialog = new AddOrderDialog(frame);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            loadOrdersFromDatabase(); // refresh after add
        }
    }

    private void editSelectedOrder() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order to edit.");
            return;
        }
        int orderId = (int) ordersTableModel.getValueAt(selectedRow, 0);

        // TODO: Open an edit dialog passing selected order details
        loadOrdersFromDatabase(); // refresh after edit
    }

    private void deleteSelectedOrder() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order to delete.");
            return;
        }

        int orderId = (int) ordersTableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this order?", "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String deleteQuery = "DELETE FROM sales_orders WHERE order_id = ?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(deleteQuery)) {

                pstmt.setInt(1, orderId);
                pstmt.executeUpdate();
                loadOrdersFromDatabase(); // refresh table
                JOptionPane.showMessageDialog(this, "Order deleted.");

            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error deleting order from database", "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
