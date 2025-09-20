import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AddExpenseForm extends JFrame {
    JTextField txtAmount, txtDate;
    JComboBox<String> cbCategory;
    JButton btnAdd;
    String username;

    public AddExpenseForm(String username) {
        this.username = username;
        setTitle("Add Expense");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Outer wrapper panel (centers the box)
        JPanel outerPanel = new JPanel(new GridBagLayout());
        outerPanel.setBackground(new Color(245, 248, 250));
        add(outerPanel);

        // Inner box panel with vertical layout
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(20, 30, 20, 30)
        ));

        // Title
        JLabel title = new JLabel("Add New Expense");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setForeground(new Color(52, 73, 94));
        formPanel.add(title);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Amount
        formPanel.add(createFormRow("Amount:", txtAmount = new JTextField(15)));

        // Category
        cbCategory = new JComboBox<>(new String[]{
            "Food", "Transport", "Utilities", "Entertainment", "Shopping", "Health", "Other"
        });
        formPanel.add(createFormRow("Category:", cbCategory));

        // Date
        formPanel.add(createFormRow("Date(YYYY-MM-DD):", txtDate = new JTextField(15)));

        // Add button
        btnAdd = new JButton("Add Expense");
        styleButton(btnAdd);
        btnAdd.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        formPanel.add(btnAdd);

        btnAdd.addActionListener(e -> addExpense());

        outerPanel.add(formPanel); // Add to center of outer panel
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

     JPanel createFormRow(String labelText, JComponent inputField) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        row.setBackground(Color.WHITE);

        JLabel label = new JLabel(labelText);
        styleLabel(label);
        row.add(label);

        if (inputField instanceof JTextField) {
            styleTextField((JTextField) inputField);
        } else if (inputField instanceof JComboBox) {
            styleComboBox((JComboBox<?>) inputField);
        }

        row.add(inputField);
        return row;
    }

     void styleLabel(JLabel label) {
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(new Color(33, 47, 61));
        label.setPreferredSize(new Dimension(140, 25));
    }

     void styleTextField(JTextField txt) {
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txt.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
    }

     void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comboBox.setPreferredSize(new Dimension(200, 25));
    }

     void styleButton(JButton btn) {
        btn.setBackground(new Color(52, 152, 219));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
    }

    void addExpense() {
        String amountStr = txtAmount.getText().trim();
        String category = (String) cbCategory.getSelectedItem();
        String date = txtDate.getText().trim();

        if (amountStr.isEmpty() || date.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all the fields.");
            return;
        }

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/userdb", "root", "root")) {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO expenses (username, amount, category, date) VALUES (?, ?, ?, ?)"
            );
            ps.setString(1, username);
            ps.setDouble(2, Double.parseDouble(amountStr));
            ps.setString(3, category);
            ps.setString(4, date);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Expense added successfully!");
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
