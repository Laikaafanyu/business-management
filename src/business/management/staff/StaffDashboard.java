package business.management.staff;

import javax.swing.*;
import java.awt.*;

public class StaffDashboard extends JFrame {

    private JPanel contentArea;
    private final String currentUsername;

    public StaffDashboard(String currentUsername) {
        this.currentUsername = currentUsername;

        setTitle("Staff Dashboard - Business Management System");
        setSize(900, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Sidebar
        mainPanel.add(createSidebar(), BorderLayout.WEST);

        // Topbar
        mainPanel.add(createTopBar(), BorderLayout.NORTH);

        // Content Area
        contentArea = new JPanel(new BorderLayout());
        contentArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.add(contentArea, BorderLayout.CENTER);

        // Default panel shown on dashboard load
        showProductView();

        add(mainPanel);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new GridLayout(5, 1, 5, 10));
        sidebar.setPreferredSize(new Dimension(180, 0));
        sidebar.setBackground(new Color(30, 40, 60));

        String[] menuItems = {
            "Products", "Orders", "Complaints", "Profile", "Logout"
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
                    case "Products" -> showProductView();
                    case "Orders" -> showOrderProcessing();
                    case "Complaints" -> showComplaints();
                    case "Profile" -> showProfile();
                    case "Logout" -> {
                        int confirm = JOptionPane.showConfirmDialog(
                            this,
                            "Are you sure you want to logout?",
                            "Logout Confirmation",
                            JOptionPane.YES_NO_OPTION
                        );
                        if (confirm == JOptionPane.YES_OPTION) {
                            // TODO: Ideally show login screen here instead of exit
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

        JLabel title = new JLabel("Staff Dashboard - Business Management System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));

        JButton profileBtn = new JButton(currentUsername + " ▼");
        profileBtn.setFocusPainted(false);
        profileBtn.setBackground(new Color(70, 130, 180));
        profileBtn.setForeground(Color.WHITE);
        profileBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        profileBtn.setBorderPainted(false);
        profileBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        profileBtn.setToolTipText("Logged in as: " + currentUsername);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        rightPanel.setOpaque(false);
        rightPanel.add(profileBtn);

        topbar.add(title, BorderLayout.WEST);
        topbar.add(rightPanel, BorderLayout.EAST);

        return topbar;
    }

    private void showProductView() {
        contentArea.removeAll();
        // Pass currentUsername here if ProductViewPanel requires it
        contentArea.add(new ProductViewPanel(), BorderLayout.CENTER);
        refreshContentArea();
    }

    private void showOrderProcessing() {
        contentArea.removeAll();
        // Pass currentUsername here if OrderProcessingPanel requires it
        contentArea.add(new OrderProcessingPanel(), BorderLayout.CENTER);
        refreshContentArea();
    }

    private void showComplaints() {
        contentArea.removeAll();
        // Pass currentUsername here if ComplaintsPanel requires it
        contentArea.add(new ComplaintsPanel(), BorderLayout.CENTER);
        refreshContentArea();
    }

    private void showProfile() {
        contentArea.removeAll();
        // ProfilePanel requires username, so we pass currentUsername here
        contentArea.add(new ProfilePanel(currentUsername), BorderLayout.CENTER);
        refreshContentArea();
    }

    private void refreshContentArea() {
        contentArea.revalidate();
        contentArea.repaint();
    }

    public static void main(String[] args) {
        // **IMPORTANT:** Pass a real username here from your login logic
        String loggedInUser = "naomi"; // <-- Replace this with real logged-in username
        SwingUtilities.invokeLater(() -> new StaffDashboard(loggedInUser).setVisible(true));
    }
}
