package business.management.staff;

import business.management.database.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ProductViewPanel extends JPanel {

    private JTable productTable;
    private DefaultTableModel model;

    public ProductViewPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Product List");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(30, 40, 60));
        add(title, BorderLayout.NORTH);

        String[] columns = {"Product ID", "Name", "Category", "Price", "Stock"};
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false; // read-only table
            }
        };

        productTable = new JTable(model);
        productTable.setFillsViewportHeight(true);
        productTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        productTable.setRowHeight(25);
        productTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(productTable);
        add(scrollPane, BorderLayout.CENTER);

        loadProductDataFromDatabase();
    }

    private void loadProductDataFromDatabase() {
        String sql = "SELECT p.id, p.product_name, c.name AS category_name, p.price, p.stock " +
                     "FROM products p JOIN categories c ON p.category_id = c.id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            model.setRowCount(0); // Clear previous rows

            while (rs.next()) {
                String id = "P" + rs.getInt("id");
                String name = rs.getString("product_name");
                String category = rs.getString("category_name");
                double price = rs.getDouble("price");
                int stock = rs.getInt("stock");

                model.addRow(new Object[]{
                        id, name, category, formatFCFA(price), stock
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading products from database.", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String formatFCFA(double amount) {
        return "₣" + String.format("%,.2f", amount);
    }
}
