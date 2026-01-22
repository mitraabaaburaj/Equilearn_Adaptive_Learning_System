import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class SignInPage extends JFrame {
    private Connection conn;

    public SignInPage() {
        setTitle("Sign In - Eqilearn");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // Establish Database Connection
        connectToDatabase();

        // Load Background Image
        ImageIcon bgIcon = new ImageIcon("loginimg.jpeg");
        Image bgImage = bgIcon.getImage().getScaledInstance(800, 500, Image.SCALE_SMOOTH);
        JLabel background = new JLabel(new ImageIcon(bgImage));
        background.setBounds(0, 0, 800, 500);
        add(background);

        // Login Panel
        JPanel panel = new JPanel();
        panel.setBounds(50, 80, 300, 250);
        panel.setBackground(new Color(255, 255, 255, 220));
        panel.setLayout(null);

        JLabel titleLabel = new JLabel("EQILEARN - Sign In");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBounds(50, 10, 200, 30);
        panel.add(titleLabel);

        // Email Field
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(20, 50, 200, 20);
        panel.add(emailLabel);

        JTextField emailField = new JTextField();
        emailField.setBounds(20, 70, 250, 25);
        panel.add(emailField);

        // Password Field
        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(20, 100, 200, 20);
        panel.add(passLabel);

        JPasswordField passField = new JPasswordField();
        passField.setBounds(20, 120, 250, 25);
        panel.add(passField);

        // Sign In Button
        JButton signInButton = new JButton("Sign In");
        signInButton.setBounds(90, 160, 120, 30);
        panel.add(signInButton);

        // Back Button
        JButton backButton = new JButton("Back");
        backButton.setBounds(90, 200, 120, 30);
        panel.add(backButton);

        background.add(panel);

        // Button Actions
        signInButton.addActionListener(e -> {
            if (validateUser(emailField.getText(), new String(passField.getPassword()))) {
                new HomePage(); // Redirect to HomePage
                dispose(); // Close current SignInPage
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Email or Password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        backButton.addActionListener(e -> {
            new LoginPage(); // Open LoginPage
            dispose(); // Close current SignInPage
        });

        setVisible(true);
    }

    // Connect to MySQL Database
    private void connectToDatabase() {
        try {
            String url = "jdbc:mysql://localhost:3306/your_database";
            String user = "root";
            String password = "mitra@2005";
            conn = DriverManager.getConnection(url, user, password);
            System.out.println("Connected to Database");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Connection Error!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Validate User Login
    private boolean validateUser(String email, String password) {
        try {
            String query = "SELECT * FROM users WHERE email = ? AND password = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, email);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SignInPage::new);
    }
}