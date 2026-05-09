package business.management.administrator;

import javax.swing.*;
import java.awt.*;

public class EditCustomerDialog extends JDialog {

    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextArea complaintArea;
    private boolean saved = false;

    public EditCustomerDialog(JFrame parent, String name, String email, String phone, String complaint) {
        super(parent, "Edit Customer", true);
        setSize(400, 350);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        nameField = new JTextField(name);
        emailField = new JTextField(email);
        phoneField = new JTextField(phone);
        complaintArea = new JTextArea(3, 20);
        complaintArea.setText(complaint);
        complaintArea.setLineWrap(true);

        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Phone:"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("Complaint:"));
        formPanel.add(new JScrollPane(complaintArea));

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSave = new JButton("Save");
        JButton btnCancel = new JButton("Cancel");

        btnSave.addActionListener(e -> {
            if (nameField.getText().trim().isEmpty() || emailField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name and Email are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            saved = true;
            dispose();
        });

        btnCancel.addActionListener(e -> dispose());

        buttonsPanel.add(btnCancel);
        buttonsPanel.add(btnSave);

        add(buttonsPanel, BorderLayout.SOUTH);
    }

    public boolean isSaved() {
        return saved;
    }

    public String[] getCustomerData() {
        return new String[]{
                nameField.getText().trim(),
                emailField.getText().trim(),
                phoneField.getText().trim(),
                complaintArea.getText().trim()
        };
    }
}
