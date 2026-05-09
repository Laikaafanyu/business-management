package business.management.administrator;

import business.management.database.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductManagementPanel extends JPanel {

    private JTable productTable;
    private DefaultTableModel tableModel;
    private List<Product> products = new ArrayList<>();

    public ProductManagementPanel() {
        setLayout(new BorderLayout(10, 10));

        // Add "Stock" column back; Category is category_id (int)
        tableModel = new DefaultTableModel(new Object[]{"ID", "Product Name", "Category ID", "Price", "Stock"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(productTable);
        add(scrollPane, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit");
        JButton deleteBtn = new JButton("Delete");

        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(deleteBtn);

        add(btnPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> openProductDialog(null));
        editBtn.addActionListener(e -> {
            int selectedRow = productTable.getSelectedRow();
            if (selectedRow >= 0) {
                Product p = products.get(selectedRow);
                openProductDialog(p);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a product to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });
        deleteBtn.addActionListener(e -> {
            int selectedRow = productTable.getSelectedRow();
            if (selectedRow >= 0) {
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete the selected product?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    deleteProductFromDatabase(products.get(selectedRow).getId());
                    loadProductsFromDatabase();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a product to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        loadProductsFromDatabase();
    }

    private void openProductDialog(Product productToEdit) {
        ProductDialog dialog = new ProductDialog(SwingUtilities.getWindowAncestor(this), productToEdit);
        dialog.setVisible(true);

        Product product = dialog.getProduct();
        if (product != null) {
            if (productToEdit == null) {
                insertProductToDatabase(product);
            } else {
                updateProductInDatabase(product);
            }
            loadProductsFromDatabase();
        }
    }

    private void loadProductsFromDatabase() {
        products.clear();
        tableModel.setRowCount(0);

        String sql = "SELECT id, product_name, category_id, price, stock FROM products ORDER BY id";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Product p = new Product(
                        rs.getInt("id"),
                        rs.getString("product_name"),
                        rs.getInt("category_id"),
                        rs.getDouble("price"),
                        rs.getInt("stock")
                );
                products.add(p);
                tableModel.addRow(new Object[]{
                        p.getId(),
                        p.getProductName(),
                        p.getCategoryId(),
                        String.format("%.2f", p.getPrice()),
                        p.getStock()
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading products from database", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void insertProductToDatabase(Product p) {
        String sql = "INSERT INTO products (product_name, category_id, price, stock) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getProductName());
            ps.setInt(2, p.getCategoryId());
            ps.setDouble(3, p.getPrice());
            ps.setInt(4, p.getStock());

            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error inserting product into database", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateProductInDatabase(Product p) {
        String sql = "UPDATE products SET product_name = ?, category_id = ?, price = ?, stock = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getProductName());
            ps.setInt(2, p.getCategoryId());
            ps.setDouble(3, p.getPrice());
            ps.setInt(4, p.getStock());
            ps.setInt(5, p.getId());

            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating product in database", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteProductFromDatabase(int id) {
        String sql = "DELETE FROM products WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting product from database", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static class Product {
        private int id;
        private String productName;
        private int categoryId;
        private double price;
        private int stock;

        public Product(int id, String productName, int categoryId, double price, int stock) {
            this.id = id;
            this.productName = productName;
            this.categoryId = categoryId;
            this.price = price;
            this.stock = stock;
        }

        public int getId() { return id; }
        public String getProductName() { return productName; }
        public int getCategoryId() { return categoryId; }
        public double getPrice() { return price; }
        public int getStock() { return stock; }

        @Override
        public boolean equals(Object obj) {
            if (obj instanceof Product p) return this.id == p.id;
            return false;
        }
    }
}
