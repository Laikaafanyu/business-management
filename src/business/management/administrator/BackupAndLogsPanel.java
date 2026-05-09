package business.management.administrator;

import business.management.database.DBConnection;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BackupAndLogsPanel extends JPanel {

    private JLabel backupStatusLabel;
    private JTable logsTable;
    private DefaultTableModel logsTableModel;
    private JButton backupButton;
    private JButton refreshButton;

    public BackupAndLogsPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Backup Panel
        JPanel backupPanel = createBackupPanel();
        add(backupPanel, BorderLayout.NORTH);

        // Logs Panel
        JPanel logsPanel = createLogsPanel();
        add(logsPanel, BorderLayout.CENTER);
    }

    private JPanel createBackupPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
                "Database Backup",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 18),
                new Color(30, 40, 60)
        ));
        panel.setBackground(Color.WHITE);

        backupButton = new JButton("Create Backup");
        styleButton(backupButton);
        backupButton.setToolTipText("Click to create a new backup of the database");
        backupButton.addActionListener(this::handleBackup);

        backupStatusLabel = new JLabel("No backup created yet.");
        backupStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        backupStatusLabel.setForeground(new Color(80, 80, 80));

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(backupStatusLabel, BorderLayout.CENTER);

        panel.add(backupButton, BorderLayout.WEST);
        panel.add(centerPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createLogsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
                "System Logs",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 18),
                new Color(30, 40, 60)
        ));
        panel.setBackground(Color.WHITE);

        // Table setup
        String[] columns = {"Timestamp", "User", "Action"};
        logsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        logsTable = new JTable(logsTableModel);
        logsTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        logsTable.setRowHeight(26);
        logsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        logsTable.setFillsViewportHeight(true);

        JScrollPane scrollPane = new JScrollPane(logsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        refreshButton = new JButton("Refresh Logs");
        styleButton(refreshButton);
        refreshButton.setToolTipText("Reload system logs");
        refreshButton.addActionListener(e -> loadLogs());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.setBackground(Color.WHITE);
        topPanel.add(refreshButton);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Initially load logs
        loadLogs();

        return panel;
    }

    private void styleButton(JButton button) {
        button.setFocusPainted(false);
        button.setBackground(new Color(70, 130, 180));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(90, 150, 200));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(70, 130, 180));
            }
        });
    }

    private void handleBackup(ActionEvent e) {
        backupButton.setEnabled(false);
        backupStatusLabel.setText("Backing up database, please wait...");

        new Thread(() -> {
            try {
                Thread.sleep(2000);  // Simulate backup process

                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                insertBackupLog(timestamp);

                SwingUtilities.invokeLater(() -> {
                    backupStatusLabel.setText("Backup created successfully at " + timestamp);
                    logsTableModel.addRow(new Object[]{timestamp, "Admin", "Database backup created."});
                    backupButton.setEnabled(true);
                });
            } catch (InterruptedException ex) {
                SwingUtilities.invokeLater(() -> {
                    backupStatusLabel.setText("Backup interrupted.");
                    backupButton.setEnabled(true);
                });
            }
        }).start();
    }

    private void insertBackupLog(String timestamp) {
        String sql = "INSERT INTO log (user_id, action, log_time, timestamp) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, 1); // hardcoded user_id; update this based on logged-in user
            pstmt.setString(2, "Database backup created.");
            pstmt.setString(3, timestamp);  // log_time
            pstmt.setString(4, timestamp);  // timestamp

            pstmt.executeUpdate();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadLogs() {
        logsTableModel.setRowCount(0);

        String sql = "SELECT timestamp, user_id, action FROM log ORDER BY timestamp DESC LIMIT 100";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                String timestamp = rs.getString("timestamp");
                String user = "User " + rs.getInt("user_id");
                String action = rs.getString("action");

                logsTableModel.addRow(new Object[]{timestamp, user, action});
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            logsTableModel.addRow(new Object[]{"N/A", "ERROR", "Failed to load logs from database."});
        }
    }
}

