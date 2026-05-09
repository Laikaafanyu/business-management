package business.management.manager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

import business.management.database.DBConnection;  // your DB connection helper

public class ProductManagementPanel extends JPanel {

    private JTable productTable;
    private DefaultTableModel tableModel;

    public ProductManagementPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Manage Products");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(30, 40, 60));
        add(titleLabel, BorderLayout.NORTH);

        String[] columns = { "Product ID", "Product Name", "Category", "Quantity", "Price (CFA)" };
        tableModel = new DefaultTableModel(columns, 0);
        productTable = new JTable(tableModel);
        productTable.setFillsViewportHeight(true);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(productTable);
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        buttonsPanel.setBackground(Color.WHITE);

        JButton addBtn = createButton("Add Product");
        JButton editBtn = createButton("Edit Product");
        JButton deleteBtn = createButton("Delete Product");
        JButton refreshBtn = createButton("Refresh");

        buttonsPanel.add(addBtn);
        buttonsPanel.add(editBtn);
        buttonsPanel.add(deleteBtn);
        buttonsPanel.add(refreshBtn);

        add(buttonsPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> openAddEditDialog(null));
        editBtn.addActionListener(e -> {
            int selectedRow = productTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a product to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Product product = getProductFromRow(selectedRow);
            openAddEditDialog(product);
        });
        deleteBtn.addActionListener(e -> {
            int selectedRow = productTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a product to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this product?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                Product product = getProductFromRow(selectedRow);
                deleteProductFromDB(product.getId());
                loadProductsFromDB();  // refresh after delete
            }
        });
        refreshBtn.addActionListener(e -> loadProductsFromDB());

        // Load products from DB on start
        loadProductsFromDB();
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBackground(new Color(70, 130, 180));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void loadProductsFromDB() {
        tableModel.setRowCount(0);  // clear table
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, product_name, category, quantity, price FROM products")) {

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("id"));
                row.add(rs.getString("product_name"));
                row.add(rs.getString("category"));
                row.add(rs.getInt("quantity"));
                row.add(rs.getDouble("price"));
                tableModel.addRow(row);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading products from database:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteProductFromDB(String productId) {
        String sql = "DELETE FROM products WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, productId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error deleting product:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveProductToDB(Product product, boolean isNew) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            if (isNew) {
                String insertSql = "INSERT INTO products (id, product_name, category, quantity, price) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setString(1, product.getId());
                    ps.setString(2, product.getProductName());
                    ps.setString(3, product.getCategory());
                    ps.setInt(4, product.getQuantity());
                    ps.setDouble(5, product.getPrice());
                    ps.executeUpdate();
                }
            } else {
                String updateSql = "UPDATE products SET product_name=?, category=?, quantity=?, price=? WHERE id=?";
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setString(1, product.getProductName());
                    ps.setString(2, product.getCategory());
                    ps.setInt(3, product.getQuantity());
                    ps.setDouble(4, product.getPrice());
                    ps.setString(5, product.getId());
                    ps.executeUpdate();
                }
            }
        }
    }

    private Product getProductFromRow(int row) {
        String id = (String) tableModel.getValueAt(row, 0);
        String productName = (String) tableModel.getValueAt(row, 1);
        String category = (String) tableModel.getValueAt(row, 2);
        int qty = Integer.parseInt(tableModel.getValueAt(row, 3).toString());
        double price = Double.parseDouble(tableModel.getValueAt(row, 4).toString());
        return new Product(id, productName, category, qty, price);
    }

    private void openAddEditDialog(Product product) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), true);
        dialog.setTitle(product == null ? "Add New Product" : "Edit Product");
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.setResizable(false);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);

        JLabel idLabel = new JLabel("Product ID:");
        JTextField idField = new JTextField(20);
        JLabel productNameLabel = new JLabel("Product Name:");
        JTextField productNameField = new JTextField(20);
        JLabel categoryLabel = new JLabel("Category:");
        JTextField categoryField = new JTextField(20);
        JLabel qtyLabel = new JLabel("Quantity:");
        JTextField qtyField = new JTextField(20);
        JLabel priceLabel = new JLabel("Price (CFA):");
        JTextField priceField = new JTextField(20);

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(idLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(productNameLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(productNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(categoryLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(categoryField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(qtyLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(qtyField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(priceLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(priceField, gbc);

        if (product != null) {
            idField.setText(product.getId());
            idField.setEditable(false);
            productNameField.setText(product.getProductName());
            categoryField.setText(product.getCategory());
            qtyField.setText(String.valueOf(product.getQuantity()));
            priceField.setText(String.valueOf(product.getPrice()));
        }

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(Color.WHITE);

        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);

        saveBtn.addActionListener(e -> {
            String id = idField.getText().trim();
            String productName = productNameField.getText().trim();
            String category = categoryField.getText().trim();
            String qtyText = qtyField.getText().trim();
            String priceText = priceField.getText().trim();

            if (id.isEmpty() || productName.isEmpty() || category.isEmpty() || qtyText.isEmpty() || priceText.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill all fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int quantity;
            double price;
            try {
                quantity = Integer.parseInt(qtyText);
                price = Double.parseDouble(priceText);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Quantity must be integer and Price must be number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                Product newProduct = new Product(id, productName, category, quantity, price);
                if (product == null) {
                    // check for duplicate
                    if (isDuplicateProductId(id)) {
                        JOptionPane.showMessageDialog(dialog, "Product ID already exists.", "Duplicate Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    saveProductToDB(newProduct, true);
                } else {
                    saveProductToDB(newProduct, false);
                }
                loadProductsFromDB();
                dialog.dispose();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Error saving product:\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    private boolean isDuplicateProductId(String id) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String existingId = (String) tableModel.getValueAt(i, 0);
            if (existingId.equalsIgnoreCase(id)) {
                return true;
            }
        }
        return false;
    }

    private static class Product {
        private final String id, productName, category;
        private final int quantity;
        private final double price;

        public Product(String id, String productName, String category, int quantity, double price) {
            this.id = id;
            this.productName = productName;
            this.category = category;
            this.quantity = quantity;
            this.price = price;
        }

        public String getId() { return id; }
        public String getProductName() { return productName; }
        public String getCategory() { return category; }
        public int getQuantity() { return quantity; }
        public double getPrice() { return price; }
    }
}

