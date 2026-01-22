import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class SignUpPage extends JFrame {

    private JTextField nameField, emailField;
    private JPasswordField passField, confirmPassField;

    public SignUpPage() {
        setTitle("Sign Up - Eqilearn");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // Load Background Image
        ImageIcon bgIcon = new ImageIcon("loginimg.jpeg");
        Image bgImage = bgIcon.getImage().getScaledInstance(800, 500, Image.SCALE_SMOOTH);
        JLabel background = new JLabel(new ImageIcon(bgImage));
        background.setBounds(0, 0, 800, 500);
        add(background);

        // Sign Up Panel
        JPanel panel = new JPanel();
        panel.setBounds(50, 50, 300, 350);
        panel.setBackground(new Color(255, 255, 255, 220));
        panel.setLayout(null);

        JLabel titleLabel = new JLabel("EQILEARN - Sign Up");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBounds(50, 10, 200, 30);
        panel.add(titleLabel);

        // Name Field
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(20, 50, 200, 20);
        panel.add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(20, 70, 250, 25);
        panel.add(nameField);

        // Email Field
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(20, 100, 200, 20);
        panel.add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(20, 120, 250, 25);
        panel.add(emailField);

        // Password Field
        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(20, 150, 200, 20);
        panel.add(passLabel);

        passField = new JPasswordField();
        passField.setBounds(20, 170, 250, 25);
        panel.add(passField);

        // Confirm Password
        JLabel confirmPassLabel = new JLabel("Confirm Password:");
        confirmPassLabel.setBounds(20, 200, 200, 20);
        panel.add(confirmPassLabel);

        confirmPassField = new JPasswordField();
        confirmPassField.setBounds(20, 220, 250, 25);
        panel.add(confirmPassField);

        // Sign Up Button
        JButton signUpButton = new JButton("Sign Up");
        signUpButton.setBounds(90, 260, 120, 30);
        panel.add(signUpButton);

        background.add(panel);

        // Button Action
        signUpButton.addActionListener(e -> registerUser());

        setVisible(true);
    }

    private void registerUser() {
        String name = nameField.getText();
        String email = emailField.getText();
        String password = new String(passField.getPassword());
        String confirmPassword = new String(confirmPassField.getPassword());

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Database Connection
        try (Connection conn = connectToDatabase();
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO users (name, email, password) VALUES (?, ?, ?)")) {
             
            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.setString(3, password);
            int rowsInserted = stmt.executeUpdate();

            if (rowsInserted > 0) {
                JOptionPane.showMessageDialog(this, "Sign Up Successful!");
                new SignInPage(); // Redirect to Sign In
                dispose(); // Close SignUpPage
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Connection connectToDatabase() {
        String url = "jdbc:mysql://localhost:3306/your_database";
        String user = "root";
        String password = "mitraa@2005";

        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Connection Failed!", "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SignUpPage::new);
    }
}
