package business.management.manager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;

public class ViewReportsPanel extends JPanel {

    private JTable reportTable;
    private JComboBox<String> reportTypeCombo;
    private JTextField fromDateField, toDateField;
    private DefaultTableModel tableModel;

    public ViewReportsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // Title
        JLabel titleLabel = new JLabel("📊 View Reports");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(30, 40, 60));
        add(titleLabel, BorderLayout.NORTH);

        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterPanel.setBackground(new Color(245, 245, 245));
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Filter Options"),
                new EmptyBorder(10, 10, 10, 10)
        ));

        reportTypeCombo = new JComboBox<>(new String[]{"Sales Report", "Inventory Report", "Staff Activity"});
        fromDateField = new JTextField(10);
        toDateField = new JTextField(10);
        JButton generateBtn = new JButton("Generate");

        styleCombo(reportTypeCombo);
        styleField(fromDateField, "From Date (yyyy-mm-dd)");
        styleField(toDateField, "To Date (yyyy-mm-dd)");
        styleButton(generateBtn);

        filterPanel.add(new JLabel("Report:"));
        filterPanel.add(reportTypeCombo);
        filterPanel.add(new JLabel("From:"));
        filterPanel.add(fromDateField);
        filterPanel.add(new JLabel("To:"));
        filterPanel.add(toDateField);
        filterPanel.add(generateBtn);

        add(filterPanel, BorderLayout.CENTER);

        // Table setup
        tableModel = new DefaultTableModel();
        reportTable = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(reportTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Report Data"));

        add(tableScroll, BorderLayout.SOUTH);

        // Event handler
        generateBtn.addActionListener(this::generateReport);
    }

    private void generateReport(ActionEvent e) {
        String selectedReport = (String) reportTypeCombo.getSelectedItem();
        tableModel.setRowCount(0);
        tableModel.setColumnCount(0);

        switch (selectedReport) {
            case "Sales Report" -> {
                tableModel.setColumnIdentifiers(new String[]{"Date", "Product", "Qty Sold", "Revenue"});
                tableModel.addRow(new Object[]{"2025-06-01", "Soap", 50, "₦5,000"});
                tableModel.addRow(new Object[]{"2025-06-02", "Shampoo", 20, "₦3,000"});
            }
            case "Inventory Report" -> {
                tableModel.setColumnIdentifiers(new String[]{"Product", "Category", "Stock Left"});
                tableModel.addRow(new Object[]{"Sugar", "Grocery", 150});
                tableModel.addRow(new Object[]{"Rice", "Food", 80});
            }
            case "Staff Activity" -> {
                tableModel.setColumnIdentifiers(new String[]{"Staff Name", "Action", "Date"});
                tableModel.addRow(new Object[]{"Linda", "Updated product", "2025-06-02"});
                tableModel.addRow(new Object[]{"Mark", "Restocked item", "2025-06-01"});
            }
        }
    }

    private void styleCombo(JComboBox<String> comboBox) {
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comboBox.setPreferredSize(new Dimension(160, 30));
    }

    private void styleField(JTextField field, String placeholder) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(130, 30));
        field.setText(placeholder);
        field.setForeground(Color.GRAY);

        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(Color.BLACK);
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(Color.GRAY);
                }
            }
        });
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(new Color(70, 130, 180));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 30));
    }
}
