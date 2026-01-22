import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.sql.*;
import javax.swing.*;

public class LoginPage extends JFrame {
    private Connection conn;

    public LoginPage() {
        setTitle("AI-Powered Learning");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // Establish Database Connection
        connectToDatabase();
        
        // Load Background Image Safely
        ImageIcon bgIcon = new ImageIcon(getClass().getResource("/loginimg.jpeg"));
        Image bgImage = bgIcon.getImage().getScaledInstance(800, 500, Image.SCALE_SMOOTH);
        JLabel background = new JLabel(new ImageIcon(bgImage));
        background.setBounds(0, 0, 800, 500);
        setContentPane(background); // Ensure components are added properly

        // Load Brittany Font
        Font brittanyFont = new Font("Serif", Font.BOLD, 20); // Default font
        try {
            File fontFile = new File(getClass().getResource("/Brittany.ttf").toURI());
            Font customFont = Font.createFont(Font.TRUETYPE_FONT, fontFile).deriveFont(28f);
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            ge.registerFont(customFont);
            brittanyFont = customFont;
        } catch (Exception e) {
            System.out.println("Custom font not loaded, using default font.");
        }

        // Login Panel
        JPanel panel = new JPanel();
        panel.setBounds(50, 80, 300, 300);
        panel.setBackground(new Color(255, 255, 255, 220)); // Semi-transparent White
        panel.setLayout(null);

        JLabel titleLabel = new JLabel("EQILEARN");
        titleLabel.setFont(brittanyFont);
        titleLabel.setBounds(80, 10, 200, 40);
        panel.add(titleLabel);

        // Email Field
        JLabel emailLabel = new JLabel("Enter your email:");
        emailLabel.setBounds(20, 50, 200, 20);
        panel.add(emailLabel);

        JTextField emailField = new JTextField();
        emailField.setBounds(20, 70, 250, 25);
        panel.add(emailField);

        // Password Field
        JLabel passLabel = new JLabel("Enter your password:");
        passLabel.setBounds(20, 100, 200, 20);
        panel.add(passLabel);

        JPasswordField passField = new JPasswordField();
        passField.setBounds(20, 120, 250, 25);
        panel.add(passField);

        // Forgot Password
        JLabel forgotPass = new JLabel("<html><u>Forgot Password?</u></html>");
        forgotPass.setForeground(Color.BLUE);
        forgotPass.setBounds(20, 150, 120, 20);
        panel.add(forgotPass);

        // Buttons
        JButton signInButton = new JButton("Sign In");
        signInButton.setBounds(20, 180, 120, 30);
        panel.add(signInButton);

        JButton signUpButton = new JButton("Sign Up");
        signUpButton.setBounds(150, 180, 120, 30);
        panel.add(signUpButton);

        add(panel);

        // Button Actions
        signInButton.addActionListener(e -> {
            if (validateUser(emailField.getText(), new String(passField.getPassword()))) {
                SwingUtilities.invokeLater(() -> new SignInPage());
                dispose(); 
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Email or Password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        signUpButton.addActionListener(e -> {
            SwingUtilities.invokeLater(() -> new SignUpPage());
            dispose(); 
        });

        setVisible(true);
    }

    // Connect to MySQL Database
    private void connectToDatabase() {
        try {
            String url = "jdbc:mysql://localhost:3306/equi";
            String user = "root";
            String password = "mitraa@2005";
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
            boolean userExists = rs.next();
            stmt.close();
            return userExists;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginPage::new);
    }
}
