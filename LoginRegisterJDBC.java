import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.regex.Pattern;

 class LoginRegisterJDBC {
     JFrame frame;
     JTextField txtEmail, txtName;
     JPasswordField txtPassword;
     JButton btnLogin, btnRegister, btnSwitch;
     boolean isLogin = true;

     Connection conn;

     LoginRegisterJDBC() {
        connectToDatabase(); // Establish database connection
        createUI(); // Create the UI for login/register
    }

     void connectToDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/userdb", "root", "root");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Database Connection Failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

     void createUI() {
        frame = new JFrame("User Authentication Portal");
        frame.setSize(400, 350);
        frame.setLocationRelativeTo(null); // Center the frame
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);
        frame.getContentPane().setBackground(new Color(240, 248, 255));

        JLabel title = new JLabel("Expense Tracker", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setBounds(100, 10, 200, 30);
        frame.add(title);

        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setBounds(50, 60, 100, 25);
        frame.add(lblEmail);

        txtEmail = new JTextField();
        txtEmail.setBounds(150, 60, 180, 25);
        txtEmail.setToolTipText("Enter your email");
        frame.add(txtEmail);

        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setBounds(50, 100, 100, 25);
        frame.add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(150, 100, 180, 25);
        txtPassword.setToolTipText("Enter your password");
        frame.add(txtPassword);

        JLabel lblName = new JLabel("Name:");
        lblName.setBounds(50, 140, 100, 25);
        lblName.setVisible(false);
        frame.add(lblName);

        txtName = new JTextField();
        txtName.setBounds(150, 140, 180, 25);
        txtName.setVisible(false);
        txtName.setToolTipText("Enter your name");
        frame.add(txtName);

        btnLogin = new JButton("Login");
        btnLogin.setBounds(50, 190, 120, 30);
        frame.add(btnLogin);

        btnRegister = new JButton("Register");
        btnRegister.setBounds(50, 190, 120, 30);
        btnRegister.setVisible(false);
        frame.add(btnRegister);

        btnSwitch = new JButton("Switch to Register");
        btnSwitch.setBounds(180, 190, 150, 30);
        frame.add(btnSwitch);

        JLabel footer = new JLabel("Developed by Smita", SwingConstants.CENTER);
        footer.setBounds(100, 240, 200, 25);
        footer.setFont(new Font("Arial", Font.ITALIC, 10));
        frame.add(footer);

        btnLogin.addActionListener(e -> login());
        btnRegister.addActionListener(e -> register());
        btnSwitch.addActionListener(e -> toggleMode(lblName, txtName));

        frame.setVisible(true);
    }

     void login() {
        String email = txtEmail.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();

        if (email.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please fill in all fields.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!isValidEmail(email)) {
            JOptionPane.showMessageDialog(frame, "Please enter a valid email address.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE Email=?");
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(frame, "User not registered.", "Info", JOptionPane.INFORMATION_MESSAGE);
            } else {
                String storedPass = rs.getString("Password");
                if (storedPass.equals(pass)) {
                    JOptionPane.showMessageDialog(frame, "Login successful! Welcome " + rs.getString("Name"));
                    frame.dispose();
                    new Dashboard(rs.getString("Name"));
                } else {
                    JOptionPane.showMessageDialog(frame, "Incorrect password.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Login Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

     void register() {
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();

        if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please fill in all fields.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!isValidName(name)) {
            JOptionPane.showMessageDialog(frame, "Name must contain only letters and spaces.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!isValidEmail(email)) {
            JOptionPane.showMessageDialog(frame, "Please enter a valid email address.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (pass.length() < 6) {
            JOptionPane.showMessageDialog(frame, "Password must be at least 6 characters long.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            PreparedStatement check = conn.prepareStatement("SELECT * FROM users WHERE Email=?");
            check.setString(1, email);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(frame, "Email already registered.", "Info", JOptionPane.INFORMATION_MESSAGE);
            } else {
                PreparedStatement ps = conn.prepareStatement("INSERT INTO users (Name, Email, Password) VALUES (?, ?, ?)");
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, pass);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(frame, "Registration successful!");
                toggleMode(null, null);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Register Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

     void toggleMode(JLabel lblName, JTextField txtName) {
        isLogin = !isLogin;
        btnLogin.setVisible(isLogin);
        btnRegister.setVisible(!isLogin);
        if (lblName != null && txtName != null) {
            lblName.setVisible(!isLogin);
            txtName.setVisible(!isLogin);
        }
        btnSwitch.setText(isLogin ? "Switch to Register" : "Switch to Login");

        this.txtEmail.setText("");
        this.txtPassword.setText("");
        this.txtName.setText("");
    }

     boolean isValidEmail(String email) {
        String emailRegex = "^[\\w.-]+@[\\w.-]+\\.[A-Za-z]{2,6}$";
        return Pattern.matches(emailRegex, email);
    }

     boolean isValidName(String name) {
        // Only letters (upper/lower case) and spaces allowed
        String nameRegex = "^[A-Za-z ]+$";
        return Pattern.matches(nameRegex, name);
    }

    public static void main(String[] args) {
        new LoginRegisterJDBC();
    }
}
