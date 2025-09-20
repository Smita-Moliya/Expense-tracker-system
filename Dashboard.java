import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {

    public Dashboard(String username) {
        setTitle("Expense Tracker Dashboard - " + username);
        setSize(400, 300);
        setLocationRelativeTo(null); // Center window
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Set background color
        getContentPane().setBackground(new Color(240, 248, 255)); // Light blue-gray
        setLayout(new BorderLayout());

        // Welcome label at the top
        JLabel lblWelcome = new JLabel("Welcome, " + username + "!");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblWelcome.setForeground(new Color(33, 47, 61)); // Dark slate
        lblWelcome.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(lblWelcome, BorderLayout.NORTH);

        // Panel to hold buttons vertically with spacing
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(240, 248, 255));
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 50, 30, 50)); // padding

        // Buttons
        JButton btnAddExpense = new JButton("Add Expense");
        JButton btnViewExpenses = new JButton("View Expenses");
        JButton btnTotalExpense = new JButton("Total Expense");

        // Style buttons and add some vertical spacing
        styleButton(btnAddExpense);
        styleButton(btnViewExpenses);
        styleButton(btnTotalExpense);

        buttonPanel.add(btnAddExpense);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 15))); // vertical space
        buttonPanel.add(btnViewExpenses);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 15))); // vertical space
        buttonPanel.add(btnTotalExpense);

        add(buttonPanel, BorderLayout.CENTER);

        // Button actions (functionality unchanged)
        btnAddExpense.addActionListener(e -> new AddExpenseForm(username));
        btnViewExpenses.addActionListener(e -> new ViewExpensesForm(username));
        btnTotalExpense.addActionListener(e -> new ExpenseSummaryForm(username));

        setVisible(true);
    }

    // Style helper for buttons
     void styleButton(JButton btn) {
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(200, 40));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        btn.setBackground(new Color(52, 152, 219)); // Blue
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder());
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

   
}
