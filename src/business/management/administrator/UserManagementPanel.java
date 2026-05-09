package business.management.administrator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

import business.management.database.DBConnection;  // Import your DBConnection class

public class UserManagementPanel extends JPanel {

    private JTable userTable;
    private DefaultTableModel tableModel;
    private JButton addUserBtn, editUserBtn, deleteUserBtn;

    public UserManagementPanel() {
        setLayout(new BorderLayout());

        String[] columns = { "Username", "Full Name", "Email", "Role" };
        tableModel = new DefaultTableModel(columns, 0);
        userTable = new JTable(tableModel);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(userTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        addUserBtn = new JButton("Add User");
        editUserBtn = new JButton("Edit User");
        deleteUserBtn = new JButton("Delete User");
        btnPanel.add(addUserBtn);
        btnPanel.add(editUserBtn);
        btnPanel.add(deleteUserBtn);
        add(btnPanel, BorderLayout.SOUTH);

        addUserBtn.addActionListener(e -> openUserDialog(null));

        editUserBtn.addActionListener(e -> {
            int selectedRow = userTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a user to edit.", "No selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            User user = getUserFromRow(selectedRow);
            openUserDialog(user);
        });

        deleteUserBtn.addActionListener(e -> {
            int selectedRow = userTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a user to delete.", "No selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String username = (String) tableModel.getValueAt(selectedRow, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this user?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                deleteUserFromDatabase(username);
                loadUsersFromDatabase(); // Refresh the table after deletion
            }
        });

        // Load data from database instead of dummy data
        loadUsersFromDatabase();
    }

    private void loadUsersFromDatabase() {
        tableModel.setRowCount(0); // Clear existing rows

        try (
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT username, full_name, email, role FROM users");
        ) {
            while (rs.next()) {
                String username = rs.getString("username");
                String fullName = rs.getString("full_name");
                String email = rs.getString("email");
                String role = rs.getString("role");
                tableModel.addRow(new Object[]{ username, fullName, email, role });
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading users from database", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteUserFromDatabase(String username) {
        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement("DELETE FROM users WHERE username = ?");
        ) {
            stmt.setString(1, username);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting user", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private User getUserFromRow(int row) {
        String username = (String) tableModel.getValueAt(row, 0);
        String fullName = (String) tableModel.getValueAt(row, 1);
        String email = (String) tableModel.getValueAt(row, 2);
        String role = (String) tableModel.getValueAt(row, 3);
        return new User(username, fullName, email, role);
    }

    private void openUserDialog(User userToEdit) {
        UserDialog dialog = new UserDialog(SwingUtilities.getWindowAncestor(this),
                                           userToEdit == null ? "Add User" : "Edit User",
                                           userToEdit);
        dialog.setVisible(true);
        User user = dialog.getUser();
        if (user != null) {
            // TODO: Add or update user in database here (insert or update query)
            // Then reload table data:
            loadUsersFromDatabase();
        }
    }

    public static class User {
        public String username, fullName, email, role;
        public User(String username, String fullName, String email, String role) {
            this.username = username;
            this.fullName = fullName;
            this.email = email;
            this.role = role;
        }
    }
}

