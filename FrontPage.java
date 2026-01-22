import java.awt.*;
import javax.swing.*;

public class FrontPage extends JFrame {

    public FrontPage() {
        setTitle("Welcome to AI-Powered Learning");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // Load Background Image
        ImageIcon bgIcon = new ImageIcon("front.png"); // Change this to your image
        Image bgImage = bgIcon.getImage().getScaledInstance(800, 500, Image.SCALE_SMOOTH);
        JLabel background = new JLabel(new ImageIcon(bgImage));
        background.setBounds(0, 0, 800, 500);
        add(background);

        // Bottom Image (Logo or any Image)
        ImageIcon bottomIcon = new ImageIcon("bottom-image.png"); // Change this
        Image bottomImage = bottomIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        JLabel bottomImageLabel = new JLabel(new ImageIcon(bottomImage));
        bottomImageLabel.setBounds(350, 360, 100, 100); // Positioned slightly above the bottom

        // "Let's Start" Button (Moved to Bottom Center)
        JButton startButton = new JButton("Let's Start");
        startButton.setFont(new Font("Arial", Font.BOLD, 18));
        startButton.setBounds(300, 440, 200, 40); // Positioned at the bottom center
        startButton.setBackground(new Color(0, 102, 204));
        startButton.setForeground(Color.WHITE);

        // Button Action → Redirect to LoginPage
        startButton.addActionListener(e -> {
            new LoginPage(); // Open Login Page
            dispose(); // Close current page
        });

        // Add components
        background.add(bottomImageLabel);
        background.add(startButton);
        add(background); // Ensure the background is the last added component

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(FrontPage::new);
    }
}
