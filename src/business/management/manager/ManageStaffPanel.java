package business.management.manager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;

public class ManageStaffPanel extends JPanel {

    private JTextField searchField;
    private JTable staffTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;

    public ManageStaffPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Title
        JLabel titleLabel = new JLabel("Manage Staff");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(30, 40, 60));
        titleLabel.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(titleLabel, BorderLayout.NORTH);

        // Table and Scroll Pane
        String[] columnNames = {"Staff ID", "Full Name", "Email", "Phone", "Role"};
        Object[][] data = {
            {"S001", "John Doe", "john.doe@example.com", "123-456-7890", "Manager"},
            {"S002", "Jane Smith", "jane.smith@example.com", "987-654-3210", "Staff"},
            {"S003", "Mike Johnson", "mike.j@example.com", "555-234-5678", "Staff"}
        };

        tableModel = new DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;  // Disable direct editing on table cells
            }
        };

        staffTable = new JTable(tableModel);
        staffTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        staffTable.setRowHeight(28);
        staffTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        staffTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(staffTable);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10),
            BorderFactory.createLineBorder(new Color(70, 130, 180), 2)
        ));
        add(scrollPane, BorderLayout.CENTER);

        // Search and Buttons panel (at bottom)
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        bottomPanel.setBackground(Color.WHITE);

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        searchPanel.setBackground(Color.WHITE);

        JLabel searchLabel = new JLabel("Search: ");
        searchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchPanel.add(searchLabel);

        searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchPanel.add(searchField);

        bottomPanel.add(searchPanel, BorderLayout.WEST);

        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setBackground(Color.WHITE);

        JButton addBtn = createButton("Add Staff");
        JButton editBtn = createButton("Edit Staff");
        JButton deleteBtn = createButton("Delete Staff");

        buttonsPanel.add(addBtn);
        buttonsPanel.add(editBtn);
        buttonsPanel.add(deleteBtn);

        bottomPanel.add(buttonsPanel, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        // Setup row sorter for filtering
        rowSorter = new TableRowSorter<>(tableModel);
        staffTable.setRowSorter(rowSorter);

        // Search field listener for live filter
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filter(); }
            @Override public void removeUpdate(DocumentEvent e) { filter(); }
            @Override public void changedUpdate(DocumentEvent e) { filter(); }

            private void filter() {
                String text = searchField.getText();
                if (text.trim().length() == 0) {
                    rowSorter.setRowFilter(null);
                } else {
                    rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });

        // Add button action
        addBtn.addActionListener(e -> showStaffDialog(null, -1));

        // Edit button action
        editBtn.addActionListener(e -> {
            int selectedRow = staffTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a staff member to edit.", "No selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int modelRow = staffTable.convertRowIndexToModel(selectedRow);
            showStaffDialog(getStaffData(modelRow), modelRow);
        });

        // Delete button action
        deleteBtn.addActionListener(e -> {
            int selectedRow = staffTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a staff member to delete.", "No selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete the selected staff member?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                int modelRow = staffTable.convertRowIndexToModel(selectedRow);
                tableModel.removeRow(modelRow);
            }
        });

        // Tooltips
        addBtn.setToolTipText("Add a new staff member");
        editBtn.setToolTipText("Edit selected staff member");
        deleteBtn.setToolTipText("Delete selected staff member");
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setBackground(new Color(70, 130, 180));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private String[] getStaffData(int row) {
        String[] data = new String[5];
        for (int i = 0; i < 5; i++) {
            data[i] = (String) tableModel.getValueAt(row, i);
        }
        return data;
    }

    private void showStaffDialog(String[] existingData, int modelRow) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), true);
        dialog.setTitle(existingData == null ? "Add New Staff" : "Edit Staff");
        dialog.setSize(450, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.setResizable(false);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        JLabel idLabel = new JLabel("Staff ID:");
        idLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(idLabel, gbc);

        JTextField idField = new JTextField(30);
        idField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 1;
        formPanel.add(idField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(nameLabel, gbc);

        JTextField nameField = new JTextField(30);
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(emailLabel, gbc);

        JTextField emailField = new JTextField(30);
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(phoneLabel, gbc);

        JTextField phoneField = new JTextField(30);
        phoneField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 1;
        formPanel.add(phoneField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(roleLabel, gbc);

        String[] roles = {"Manager", "Staff"};
        JComboBox<String> roleCombo = new JComboBox<>(roles);
        roleCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 1;
        formPanel.add(roleCombo, gbc);

        // Fill fields if editing
        if (existingData != null) {
            idField.setText(existingData[0]);
            idField.setEditable(false);  // Don't allow editing ID
            nameField.setText(existingData[1]);
            emailField.setText(existingData[2]);
            phoneField.setText(existingData[3]);
            roleCombo.setSelectedItem(existingData[4]);
        }

        // Buttons Panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        buttonsPanel.setBackground(Color.WHITE);

        JButton saveBtn = new JButton(existingData == null ? "Add" : "Save");
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saveBtn.setBackground(new Color(70, 130, 180));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cancelBtn.setBackground(Color.LIGHT_GRAY);
        cancelBtn.setForeground(Color.BLACK);
        cancelBtn.setFocusPainted(false);
        cancelBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        buttonsPanel.add(saveBtn);
        buttonsPanel.add(cancelBtn);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonsPanel, BorderLayout.SOUTH);

        // Save button action - validation
        saveBtn.addActionListener(e -> {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String role = (String) roleCombo.getSelectedItem();

            if (id.isEmpty() || name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill in all fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!email.matches("^\\S+@\\S+\\.\\S+$")) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid email address.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Check for duplicate ID when adding new staff
            if (existingData == null && isDuplicateStaffId(id)) {
                JOptionPane.showMessageDialog(dialog, "Staff ID already exists.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (existingData == null) {
                // Add new row
                tableModel.addRow(new Object[]{id, name, email, phone, role});
            } else {
                // Update existing row
                tableModel.setValueAt(name, modelRow, 1);
                tableModel.setValueAt(email, modelRow, 2);
                tableModel.setValueAt(phone, modelRow, 3);
                tableModel.setValueAt(role, modelRow, 4);
            }

            dialog.dispose();
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    private boolean isDuplicateStaffId(String id) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String existingId = (String) tableModel.getValueAt(i, 0);
            if (existingId.equalsIgnoreCase(id)) {
                return true;
            }
        }
        return false;
    }
}

