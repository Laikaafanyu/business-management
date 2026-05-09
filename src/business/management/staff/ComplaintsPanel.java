package business.management.staff;

import business.management.database.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ComplaintsPanel extends JPanel {

    private JTable complaintsTable;
    private DefaultTableModel model;

    public ComplaintsPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Customer Complaints");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(30, 40, 60));
        add(title, BorderLayout.NORTH);

        String[] columns = {"Complaint ID", "Customer", "Date", "Issue", "Description", "Status"};
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                // Only allow editing the Status column
                return column == 5;
            }
        };

        complaintsTable = new JTable(model);
        complaintsTable.setFillsViewportHeight(true);
        complaintsTable.setRowHeight(25);
        complaintsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        complaintsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(complaintsTable);
        add(scrollPane, BorderLayout.CENTER);

        JButton updateBtn = new JButton("Update Complaint Status");
        updateBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        updateBtn.setBackground(new Color(70, 130, 180));
        updateBtn.setForeground(Color.WHITE);
        updateBtn.setFocusPainted(false);

        updateBtn.addActionListener(e -> updateComplaintStatus());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(updateBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        loadComplaintData();
    }

    private void loadComplaintData() {
        // Updated to use full_name instead of name
        String sql = "SELECT comp.id, c.full_name AS customer_name, comp.date_created, comp.issue, comp.description, comp.status " +
                     "FROM complaints comp " +
                     "JOIN customers c ON comp.customer_id = c.id " +
                     "ORDER BY comp.date_created DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            model.setRowCount(0); // Clear existing data

            while (rs.next()) {
                String id = "C" + rs.getInt("id");
                String customer = rs.getString("customer_name");
                String date = rs.getString("date_created");
                String issue = rs.getString("issue");
                String description = rs.getString("description");
                String status = rs.getString("status");

                model.addRow(new Object[]{id, customer, date, issue, description, status});
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load complaints from database.", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateComplaintStatus() {
        int row = complaintsTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a complaint to update.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String complaintId = complaintsTable.getValueAt(row, 0).toString().substring(1); // remove 'C' prefix
        String newStatus = complaintsTable.getValueAt(row, 5).toString();

        String sql = "UPDATE complaints SET status = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newStatus);
            stmt.setInt(2, Integer.parseInt(complaintId));
            int updated = stmt.executeUpdate();

            if (updated > 0) {
                JOptionPane.showMessageDialog(this, "Complaint status updated successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Update failed. Complaint not found.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to update status in the database.", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
