package business.management.administrator;

import business.management.database.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class ReportsPanel extends JPanel {

    public ReportsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Business Reports");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("📊 Sales Summary", createSalesSummaryPanel());
        tabbedPane.addTab("🏆 Top Products", createTopProductsPanel());
        tabbedPane.addTab("👥 Customer Activity", createCustomerActivityPanel());
        tabbedPane.addTab("📢 Complaints", createComplaintsPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createSalesSummaryPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 15, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Sales Summary (This Month)"));
        panel.setBackground(Color.WHITE);

        double totalSales = 0;
        int totalOrders = 0;
        double averageOrder = 0;
        double refunds = 0;
        double netRevenue = 0;
        double grossProfitRate = 0.65;

        String sql = "SELECT COUNT(*) AS order_count, SUM(total_amount) AS total_sales " +
                     "FROM sales_orders WHERE MONTH(order_date) = ? AND YEAR(order_date) = ?";

        LocalDate now = LocalDate.now();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, now.getMonthValue());
            pstmt.setInt(2, now.getYear());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    totalOrders = rs.getInt("order_count");
                    totalSales = rs.getDouble("total_sales");
                    averageOrder = totalOrders > 0 ? totalSales / totalOrders : 0;
                    netRevenue = totalSales - refunds;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        panel.add(createStatBox("Total Sales", formatFCFA(totalSales)));
        panel.add(createStatBox("Total Orders", String.valueOf(totalOrders)));
        panel.add(createStatBox("Average Order Value", formatFCFA(averageOrder)));
        panel.add(createStatBox("Gross Profit", (int)(grossProfitRate * 100) + "%"));
        panel.add(createStatBox("Refunds", formatFCFA(refunds)));
        panel.add(createStatBox("Net Revenue", formatFCFA(netRevenue)));

        return panel;
    }

    private JPanel createTopProductsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        String[] columns = {"Product Name", "Units Sold", "Revenue"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        String sql = """
            SELECT p.product_name, SUM(soi.quantity) AS units_sold, 
                   SUM(soi.quantity * soi.unit_price) AS revenue
            FROM sales_order_items soi
            JOIN products p ON soi.product_id = p.id
            JOIN sales_orders so ON soi.order_id = so.order_id
            WHERE MONTH(so.order_date) = ? AND YEAR(so.order_date) = ?
            GROUP BY p.product_name
            ORDER BY revenue DESC
            LIMIT 10
        """;

        LocalDate now = LocalDate.now();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, now.getMonthValue());
            stmt.setInt(2, now.getYear());

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String name = rs.getString("product_name");
                int sold = rs.getInt("units_sold");
                double revenue = rs.getDouble("revenue");
                model.addRow(new Object[]{name, sold, formatFCFA(revenue)});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createCustomerActivityPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Customer Statistics"));
        panel.setBackground(Color.WHITE);

        int newCustomers = 0, returning = 0, total = 0;
        String satisfaction = "90%";

        LocalDate now = LocalDate.now();

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement newStmt = conn.prepareStatement(
                "SELECT COUNT(*) FROM customers WHERE MONTH(created_at) = ? AND YEAR(created_at) = ?"
            );
            newStmt.setInt(1, now.getMonthValue());
            newStmt.setInt(2, now.getYear());
            ResultSet rs1 = newStmt.executeQuery();
            if (rs1.next()) newCustomers = rs1.getInt(1);

            Statement totalStmt = conn.createStatement();
            ResultSet rs2 = totalStmt.executeQuery("SELECT COUNT(*) FROM customers");
            if (rs2.next()) total = rs2.getInt(1);

            returning = total - newCustomers;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        panel.add(createStatBox("New Customers This Month", String.valueOf(newCustomers)));
        panel.add(createStatBox("Returning Customers", String.valueOf(returning)));
        panel.add(createStatBox("Total Customers", String.valueOf(total)));
        panel.add(createStatBox("Customer Satisfaction", satisfaction));

        return panel;
    }

    private JPanel createComplaintsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        String[] columns = {"Customer", "Complaint", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        String sql = """
            SELECT c.full_name, comp.details, comp.status
            FROM complaints comp
            JOIN customers c ON comp.customer_id = c.customer_id
            ORDER BY comp.created_at DESC
            LIMIT 10
        """;

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String name = rs.getString("full_name");
                String complaint = rs.getString("details");
                String status = rs.getString("status");
                model.addRow(new Object[]{name, complaint, status});
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createStatBox(String label, String value) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.setBackground(Color.WHITE);
        panel.setPreferredSize(new Dimension(200, 70));

        JLabel title = new JLabel(label);
        title.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel amount = new JLabel(value);
        amount.setFont(new Font("Segoe UI", Font.BOLD, 18));
        amount.setForeground(new Color(30, 60, 90));

        panel.add(title, BorderLayout.NORTH);
        panel.add(amount, BorderLayout.CENTER);

        return panel;
    }

    private String formatFCFA(double amount) {
        return "₣" + String.format("%,.0f", amount);
    }
}

