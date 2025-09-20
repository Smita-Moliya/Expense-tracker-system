import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class ExpenseSummaryForm extends JFrame {

    DefaultTableModel model;
    JTable table;
    String username;  // To filter expenses for the logged-in user

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "MySQL JDBC Driver not found!");
            System.exit(1);
        }
    }

    public ExpenseSummaryForm(String username) {
        this.username = username;
        setTitle("Expense Summary");
        setSize(650, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));

        // Main panel with padding
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        add(mainPanel);

        // Table setup
        model = new DefaultTableModel();
        table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setSelectionBackground(new Color(52, 152, 219));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(220, 220, 220));
        table.setShowGrid(true);
        
        // Center align amounts column
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.setDefaultRenderer(Object.class, centerRenderer);

        // Style table header
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.setBackground(new Color(52, 152, 219));
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Buttons panel with nicer layout
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(245, 248, 250));

        JButton btnAll = createStyledButton("Total Expenses");
        JButton btnCategory = createStyledButton("By Category");
        JButton btnMonth = createStyledButton("By Month");
        JButton btnBack = createStyledButton("Back");

        buttonPanel.add(btnAll);
        buttonPanel.add(btnCategory);
        buttonPanel.add(btnMonth);
        buttonPanel.add(btnBack);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Button actions
        btnAll.addActionListener(e -> showTotalExpenses());
        btnCategory.addActionListener(e -> showCategoryWiseExpenses());
        btnMonth.addActionListener(e -> showMonthWiseExpenses());
        btnBack.addActionListener(e -> dispose());

        setVisible(true);
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(new Color(52, 152, 219));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(140, 35));
        btn.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        return btn;
    }

    void showTotalExpenses() {
        model.setRowCount(0);
        model.setColumnIdentifiers(new String[]{"Description", "Amount"});

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/userdb", "root", "root")) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT SUM(amount) FROM expenses WHERE username = ?");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                double total = rs.getDouble(1);
                model.addRow(new Object[]{"Total Expenses (All Time)", String.format("₹ %.2f", total)});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    void showCategoryWiseExpenses() {
        model.setRowCount(0);
        model.setColumnIdentifiers(new String[]{"Category", "Amount"});

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/userdb", "root", "root")) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT category, SUM(amount) FROM expenses WHERE username = ? GROUP BY category");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String category = rs.getString(1);
                double amount = rs.getDouble(2);
                model.addRow(new Object[]{category, String.format("₹ %.2f", amount)});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    void showMonthWiseExpenses() {
        model.setRowCount(0);
        model.setColumnIdentifiers(new String[]{"Month", "Amount"});

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/userdb", "root", "root")) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT DATE_FORMAT(date, '%Y-%m') AS month, SUM(amount) " +
                "FROM expenses WHERE username = ? GROUP BY month ORDER BY month DESC");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String month = rs.getString(1);
                double amount = rs.getDouble(2);
                model.addRow(new Object[]{month, String.format("₹ %.2f", amount)});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    
}
