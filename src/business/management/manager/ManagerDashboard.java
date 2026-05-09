package business.management.manager;

import javax.swing.*;
import java.awt.*;

// Import your panels
import business.management.manager.ViewReportsPanel;
import business.management.manager.ProductManagementPanel;
import business.management.manager.SettingsPanel;
import business.management.manager.AddUserPanel;

public class ManagerDashboard extends JFrame {

    private JPanel contentArea;
    private String username;  // Store the logged-in manager's username
    private String userId;    // Store the logged-in manager's user ID

    /**
     * Constructor requires userId and username for personalized info & DB loading.
     * @param userId The unique ID of the logged-in user from DB
     * @param username The username/display name of the logged-in user
     */
    public ManagerDashboard(String userId, String username) {
        this.userId = userId;
        this.username = username;

        setTitle("Manager Dashboard - Business Management System");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());

        JPanel sidebar = createSidebar();
        mainPanel.add(sidebar, BorderLayout.WEST);

        JPanel topbar = createTopBar(); // uses `username`
        mainPanel.add(topbar, BorderLayout.NORTH);

        contentArea = new JPanel(new BorderLayout());
        contentArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contentArea.setBackground(Color.WHITE);
        mainPanel.add(contentArea, BorderLayout.CENTER);

        showDashboard();

        add(mainPanel);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(180, 0));
        sidebar.setBackground(new Color(30, 40, 60));
        sidebar.setLayout(new GridLayout(6, 1, 5, 10));

        String[] menuItems = {
            "Dashboard",
            "Manage Products",
            "View Reports",
            "Manage Staff",
            "Settings",
            "Logout"
        };

        for (String item : menuItems) {
            JButton btn = new JButton(item);
            btn.setFocusPainted(false);
            btn.setForeground(Color.WHITE);
            btn.setBackground(new Color(45, 60, 90));
            btn.setBorderPainted(false);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            btn.addActionListener(e -> {
                switch (item) {
                    case "Dashboard" -> showDashboard();
                    case "Manage Products" -> showManageProducts();
                    case "View Reports" -> showViewReports();
                    case "Manage Staff" -> showManageStaff();
                    case "Settings" -> showSettings();
                    case "Logout" -> {
                        int confirm = JOptionPane.showConfirmDialog(
                            this,
                            "Are you sure you want to logout and close the application?",
                            "Confirm Logout",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.QUESTION_MESSAGE
                        );
                        if (confirm == JOptionPane.YES_OPTION) {
                            System.exit(0);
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

        JLabel businessName = new JLabel("Manager Dashboard - Business Management System");
        businessName.setForeground(Color.WHITE);
        businessName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        businessName.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));

        JButton profileBtn = new JButton("Welcome, " + username + " ▼");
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
        contentArea.add(createPlaceholderPanel("Welcome to the Manager Dashboard"), BorderLayout.CENTER);
        refreshContentArea();
    }

    private void showManageProducts() {
        contentArea.removeAll();
        contentArea.add(new ProductManagementPanel(), BorderLayout.CENTER);
        refreshContentArea();
    }

    private void showViewReports() {
        contentArea.removeAll();
        contentArea.add(new ViewReportsPanel(), BorderLayout.CENTER);
        refreshContentArea();
    }

    private void showManageStaff() {
        contentArea.removeAll();
        contentArea.add(new AddUserPanel(), BorderLayout.CENTER);
        refreshContentArea();
    }

    private void showSettings() {
        contentArea.removeAll();
        contentArea.add(new SettingsPanel(userId), BorderLayout.CENTER); // Pass userId here
        refreshContentArea();
    }

    private JPanel createPlaceholderPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel label = new JLabel(title, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 24));
        label.setForeground(new Color(30, 40, 60));
        panel.setBackground(Color.WHITE);
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    private void refreshContentArea() {
        contentArea.revalidate();
        contentArea.repaint();
    }

    // Optional for testing
    public static void main(String[] args) {
        // Example usage; replace with actual userId and username from your login
        SwingUtilities.invokeLater(() -> new ManagerDashboard("1", "ManagerUser").setVisible(true));
    }
}
