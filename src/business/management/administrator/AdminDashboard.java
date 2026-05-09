package business.management.administrator;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

import business.management.database.DBConnection;

// Import all panels
import business.management.administrator.UserManagementPanel;
import business.management.administrator.SalesOrdersPanel;
import business.management.administrator.ProductManagementPanel;
import business.management.administrator.CustomerManagementPanel;
import business.management.administrator.ReportsPanel;
import business.management.administrator.SettingsPanel;
import business.management.administrator.BackupAndLogsPanel;

public class AdminDashboard extends JFrame {

    private JPanel contentArea;

    public AdminDashboard() {
        setTitle("Admin Dashboard - Business Management System");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Sidebar
        JPanel sidebar = createSidebar();
        mainPanel.add(sidebar, BorderLayout.WEST);

        // Topbar
        JPanel topbar = createTopBar();
        mainPanel.add(topbar, BorderLayout.NORTH);

        // Content area
        contentArea = new JPanel(new BorderLayout());
        contentArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.add(contentArea, BorderLayout.CENTER);

        // Show Dashboard on startup
        showDashboard();

        add(mainPanel);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(180, 0));
        sidebar.setBackground(new Color(30, 40, 60));
        sidebar.setLayout(new GridLayout(9, 1, 5, 10)); // Increased to 9 to add Logout

        String[] menuItems = {
            "Dashboard",
            "User Management",
            "Product & Inventory",
            "Sales & Orders",
            "Customers & Complaints",
            "Reports",
            "Settings",
            "Backup & Logs",
            "Logout" // Added logout here
        };

        for (String item : menuItems) {
            JButton btn = new JButton(item);
            btn.setFocusPainted(false);
            btn.setForeground(Color.WHITE);
            btn.setBackground(new Color(45, 60, 90));
            btn.setBorderPainted(false);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setToolTipText("Go to " + item);

            btn.addActionListener(e -> {
                switch (item) {
                    case "Dashboard" -> showDashboard();
                    case "User Management" -> showUserManagement();
                    case "Product & Inventory" -> showProductInventory();
                    case "Sales & Orders" -> showSalesOrders();
                    case "Customers & Complaints" -> showComplaints();
                    case "Reports" -> showReports();
                    case "Settings" -> showSettings();
                    case "Backup & Logs" -> showBackupLogs();
                    case "Logout" -> {
                        int confirm = JOptionPane.showConfirmDialog(
                            this,
                            "Are you sure you want to logout and close the application?",
                            "Logout Confirmation",
                            JOptionPane.YES_NO_OPTION
                        );
                        if (confirm == JOptionPane.YES_OPTION) {
                            System.exit(0); // Completely exit application
                        }
                    }
                }
            });

            sidebar.add(btn);
        }

        return sidebar;
    }

    private JPanel createTopBar() {
        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setBackground(new Color(70, 130, 180));
        topbar.setPreferredSize(new Dimension(0, 50));

        JLabel businessName = new JLabel("Business Management System");
        businessName.setForeground(Color.WHITE);
        businessName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        businessName.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));

        JButton profileBtn = new JButton("Admin ▼");
        profileBtn.setFocusPainted(false);
        profileBtn.setBackground(new Color(70, 130, 180));
        profileBtn.setForeground(Color.WHITE);
        profileBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        profileBtn.setBorderPainted(false);
        profileBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton notificationsBtn = new JButton("🔔");
        notificationsBtn.setFocusPainted(false);
        notificationsBtn.setBackground(new Color(70, 130, 180));
        notificationsBtn.setForeground(Color.WHITE);
        notificationsBtn.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        notificationsBtn.setBorderPainted(false);
        notificationsBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        rightPanel.setOpaque(false);
        rightPanel.add(notificationsBtn);
        rightPanel.add(profileBtn);

        topbar.add(businessName, BorderLayout.WEST);
        topbar.add(rightPanel, BorderLayout.EAST);

        return topbar;
    }

    private void showDashboard() {
        contentArea.removeAll();
        contentArea.add(createDashboardContent(), BorderLayout.CENTER);
        refreshContentArea();
    }

    private void showUserManagement() {
        contentArea.removeAll();
        contentArea.add(new UserManagementPanel(), BorderLayout.CENTER);
        refreshContentArea();
    }

    private void showProductInventory() {
        contentArea.removeAll();
        contentArea.add(new ProductManagementPanel(), BorderLayout.CENTER);
        refreshContentArea();
    }

    private void showSalesOrders() {
        contentArea.removeAll();
        contentArea.add(new SalesOrdersPanel(), BorderLayout.CENTER);
        refreshContentArea();
    }

    private void showComplaints() {
        contentArea.removeAll();
        contentArea.add(new CustomerManagementPanel(), BorderLayout.CENTER);
        refreshContentArea();
    }

    private void showReports() {
        contentArea.removeAll();
        contentArea.add(new ReportsPanel(), BorderLayout.CENTER);
        refreshContentArea();
    }

    private void showSettings() {
        contentArea.removeAll();
        contentArea.add(new SettingsPanel(), BorderLayout.CENTER);
        refreshContentArea();
    }

    private void showBackupLogs() {
        contentArea.removeAll();
        contentArea.add(new BackupAndLogsPanel(), BorderLayout.CENTER);
        refreshContentArea();
    }

    private JPanel createDashboardContent() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel widgetsPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        
        // Use dynamic sales data or fallback to hardcoded
        String salesOverview;
        try {
            salesOverview = fetchSalesOverview();
        } catch (Exception ex) {
            salesOverview = "Today: CFA 1,250\nThis Week: CFA 7,800\nThis Month: CFA 33,200"; // fallback
        }
        
        widgetsPanel.add(createWidgetPanel("Sales Overview", salesOverview));
        widgetsPanel.add(createWidgetPanel("Inventory Status", "Low stock:\n- Product A (5)\n- Product B (2)"));
        widgetsPanel.add(createWidgetPanel("New Users", "5 new users this week"));
        widgetsPanel.add(createWidgetPanel("Open Complaints", "3 open complaints\nPriority: 2 High"));
        widgetsPanel.add(createWidgetPanel("Recent Orders", "Order #1024 - Completed\nOrder #1025 - Pending"));
        widgetsPanel.add(createWidgetPanel("Performance KPIs", "Gross Profit: 65%\nOrder Fulfillment: 98%\nCustomer Satisfaction: 90%"));

        panel.add(widgetsPanel, BorderLayout.CENTER);

        JPanel quickActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        quickActions.setBorder(BorderFactory.createTitledBorder("Quick Actions"));

        JButton addUserBtn = createActionButton("Add New User", this::showUserManagement);
        JButton addProductBtn = createActionButton("Add New Product", this::showProductInventory);
        JButton newOrderBtn = createActionButton("Create New Order", this::showSalesOrders);
        JButton viewReportsBtn = createActionButton("View All Reports", this::showReports);

        quickActions.add(addUserBtn);
        quickActions.add(addProductBtn);
        quickActions.add(newOrderBtn);
        quickActions.add(viewReportsBtn);

        panel.add(quickActions, BorderLayout.SOUTH);

        return panel;
    }

    private JButton createActionButton(String label, Runnable action) {
        JButton btn = new JButton(label);
        btn.setFocusPainted(false);
        btn.setBackground(new Color(70, 130, 180));
        btn.setForeground(Color.WHITE);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private JPanel createWidgetPanel(String title, String content) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(new Color(30, 40, 60));

        JTextArea contentArea = new JTextArea(content);
        contentArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        contentArea.setEditable(false);
        contentArea.setBackground(Color.WHITE);
        contentArea.setForeground(new Color(60, 60, 60));
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(contentArea, BorderLayout.CENTER);

        return panel;
    }

    private void refreshContentArea() {
        contentArea.revalidate();
        contentArea.repaint();
    }

    /**
     * Fetch sales overview from DB - sum sales amount for today, this week, and this month.
     * Make sure your sales table has 'amount' (numeric) and 'sale_date' (date/time).
     */
    private String fetchSalesOverview() throws SQLException {
        String todaySales = "0";
        String weekSales = "0";
        String monthSales = "0";

        try (Connection conn = DBConnection.getConnection()) {
            // Sum of sales for today
            try (PreparedStatement psToday = conn.prepareStatement(
                    "SELECT IFNULL(SUM(amount), 0) FROM sales WHERE DATE(sale_date) = CURDATE()");
                 ResultSet rsToday = psToday.executeQuery()) {
                if (rsToday.next()) {
                    todaySales = rsToday.getString(1);
                }
            }

            // Sum of sales for this week (ISO week)
            try (PreparedStatement psWeek = conn.prepareStatement(
                    "SELECT IFNULL(SUM(amount), 0) FROM sales WHERE YEARWEEK(sale_date, 1) = YEARWEEK(CURDATE(), 1)");
                 ResultSet rsWeek = psWeek.executeQuery()) {
                if (rsWeek.next()) {
                    weekSales = rsWeek.getString(1);
                }
            }

            // Sum of sales for this month
            try (PreparedStatement psMonth = conn.prepareStatement(
                    "SELECT IFNULL(SUM(amount), 0) FROM sales WHERE MONTH(sale_date) = MONTH(CURDATE()) AND YEAR(sale_date) = YEAR(CURDATE())");
                 ResultSet rsMonth = psMonth.executeQuery()) {
                if (rsMonth.next()) {
                    monthSales = rsMonth.getString(1);
                }
            }
        }

        return String.format("Today: CFA %s\nThis Week: CFA %s\nThis Month: CFA %s", todaySales, weekSales, monthSales);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminDashboard().setVisible(true));
    }
}
