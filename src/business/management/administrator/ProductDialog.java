package business.management.administrator;

import business.management.database.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class ProductDialog extends JDialog {

    private JTextField nameField, priceField, categoryIdField, stockField;
    private JButton saveBtn, cancelBtn;

    private ProductManagementPanel.Product product;
    private boolean isEditMode;

    public ProductDialog(Window parent, ProductManagementPanel.Product productToEdit) {
        super(parent, productToEdit == null ? "Add Product" : "Edit Product", ModalityType.APPLICATION_MODAL);
        this.product = productToEdit;
        this.isEditMode = (productToEdit != null);

        setSize(400, 300);
        setLocationRelativeTo(parent);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Product Name
        gbc.gridx = 0; gbc.gridy = 0;
        add(new JLabel("Product Name:"), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(20);
        add(nameField, gbc);

        // Category ID
        gbc.gridx = 0; gbc.gridy++;
        add(new JLabel("Category ID:"), gbc);
        gbc.gridx = 1;
        categoryIdField = new JTextField(10);
        add(categoryIdField, gbc);

        // Price
        gbc.gridx = 0; gbc.gridy++;
        add(new JLabel("Price:"), gbc);
        gbc.gridx = 1;
        priceField = new JTextField(10);
        add(priceField, gbc);

        // Stock
        gbc.gridx = 0; gbc.gridy++;
        add(new JLabel("Stock Quantity:"), gbc);
        gbc.gridx = 1;
        stockField = new JTextField(10);
        add(stockField, gbc);

        // Buttons
        JPanel btnPanel = new JPanel();
        saveBtn = new JButton(isEditMode ? "Update" : "Save");
        cancelBtn = new JButton("Cancel");
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(btnPanel, gbc);

        // Populate fields if editing
        if (isEditMode) {
            nameField.setText(product.getProductName());
            categoryIdField.setText(String.valueOf(product.getCategoryId()));
            priceField.setText(String.valueOf(product.getPrice()));
            stockField.setText(String.valueOf(product.getStock()));
        }

        saveBtn.addActionListener(e -> onSave());
        cancelBtn.addActionListener(e -> {
            product = null;  // discard changes
            dispose();
        });
    }

    private void onSave() {
        String productName = nameField.getText().trim();
        String categoryIdText = categoryIdField.getText().trim();
        String priceText = priceField.getText().trim();
        String stockText = stockField.getText().trim();

        if (productName.isEmpty() || categoryIdText.isEmpty() || priceText.isEmpty() || stockText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int categoryId, stock;
        double price;

        try {
            categoryId = Integer.parseInt(categoryIdText);
            if (categoryId < 0) throw new NumberFormatException("Category ID cannot be negative");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid positive integer for Category ID.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            price = Double.parseDouble(priceText);
            if (price < 0) throw new NumberFormatException("Price cannot be negative");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid positive number for Price.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            stock = Integer.parseInt(stockText);
            if (stock < 0) throw new NumberFormatException("Stock cannot be negative");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid positive integer for Stock Quantity.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            if (isEditMode) {
                String updateSQL = "UPDATE products SET product_name = ?, category_id = ?, price = ?, stock = ? WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(updateSQL)) {
                    ps.setString(1, productName);
                    ps.setInt(2, categoryId);
                    ps.setDouble(3, price);
                    ps.setInt(4, stock);
                    ps.setInt(5, product.getId());
                    ps.executeUpdate();
                }
                product = new ProductManagementPanel.Product(product.getId(), productName, categoryId, price, stock);
            } else {
                String insertSQL = "INSERT INTO products (product_name, category_id, price, stock) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertSQL, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, productName);
                    ps.setInt(2, categoryId);
                    ps.setDouble(3, price);
                    ps.setInt(4, stock);
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            int newId = keys.getInt(1);
                            product = new ProductManagementPanel.Product(newId, productName, categoryId, price, stock);
                        }
                    }
                }
            }
            dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving product to database", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public ProductManagementPanel.Product getProduct() {
        return product;
    }
}
