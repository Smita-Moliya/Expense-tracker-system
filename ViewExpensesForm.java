import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ViewExpensesForm extends JFrame {
    JTable table;
    DefaultTableModel model;
    String username;

    public ViewExpensesForm(String username) {
        this.username = username;
        setTitle("View Expenses");

        // Use BorderLayout for overall structure
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Table setup
        model = new DefaultTableModel(new String[]{"ID", "Amount", "Category", "Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // prevent direct table editing
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane pane = new JScrollPane(table);
        pane.setPreferredSize(new Dimension(500, 250));
        add(pane, BorderLayout.CENTER);

        // Button panel at bottom
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JButton btnDelete = new JButton("Delete");
        JButton btnEdit = new JButton("Edit");
        JButton btnBack = new JButton("Back");

        buttonPanel.add(btnDelete);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnBack);

        add(buttonPanel, BorderLayout.SOUTH);

        btnDelete.addActionListener(e -> deleteSelected());
        btnEdit.addActionListener(e -> editSelected());
        btnBack.addActionListener(e -> {
            dispose();
            new Dashboard(username); // Assuming Dashboard is your main window
        });

        loadExpenses();

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    void loadExpenses() {
        model.setRowCount(0);
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/userdb", "root", "root")) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM expenses WHERE username = ?");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    String.format("₹ %.2f", rs.getDouble("amount")),
                    rs.getString("category"),
                    rs.getString("date")
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + ex.getMessage());
        }
    }

    void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete the selected expense?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/userdb", "root", "root")) {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM expenses WHERE id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Deleted successfully!");
            loadExpenses();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    void editSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row to edit.");
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        // Remove ₹ sign and parse amount
        String amountStr = ((String) model.getValueAt(row, 1)).replace("₹", "").trim();

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid amount format in table.");
            return;
        }

        String category = (String) model.getValueAt(row, 2);
        String date = (String) model.getValueAt(row, 3);

        JTextField txtAmount = new JTextField(String.valueOf(amount));
        JComboBox<String> cbCategory = new JComboBox<>(new String[]{
            "Food", "Transport", "Utilities", "Entertainment", "Shopping", "Health", "Other"
        });
        cbCategory.setSelectedItem(category);
        JTextField txtDate = new JTextField(date);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(0, 1, 5, 5));
        panel.add(new JLabel("Amount:"));
        panel.add(txtAmount);
        panel.add(new JLabel("Category:"));
        panel.add(cbCategory);
        panel.add(new JLabel("Date (YYYY-MM-DD):"));
        panel.add(txtDate);

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Expense", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                double newAmount = Double.parseDouble(txtAmount.getText().trim());
                String newCategory = (String) cbCategory.getSelectedItem();
                String newDate = txtDate.getText().trim();

                // Basic date format validation (YYYY-MM-DD)
                if (!newDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
                    JOptionPane.showMessageDialog(this, "Date must be in YYYY-MM-DD format.");
                    return;
                }

                try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/userdb", "root", "root")) {
                    PreparedStatement ps = conn.prepareStatement("UPDATE expenses SET amount=?, category=?, date=? WHERE id=?");
                    ps.setDouble(1, newAmount);
                    ps.setString(2, newCategory);
                    ps.setString(3, newDate);
                    ps.setInt(4, id);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Expense updated successfully!");
                    loadExpenses();
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number for amount.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error updating expense: " + ex.getMessage());
            }
        }
    }

}
