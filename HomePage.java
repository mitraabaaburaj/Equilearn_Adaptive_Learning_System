import java.awt.*;
import javax.swing.*;

public class HomePage extends JFrame {

    public HomePage() {
        setTitle("AI-Powered Learning - Home");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // Load Background Image
        ImageIcon bgIcon = new ImageIcon("homebg.jpeg"); // Ensure image exists
        Image bgImage = bgIcon.getImage().getScaledInstance(800, 500, Image.SCALE_SMOOTH);
        JLabel background = new JLabel(new ImageIcon(bgImage));
        background.setBounds(0, 0, 800, 500);
        add(background);

        // Dropdown Menu in Top Left Corner
        String[] menuItems = {"Select", "Profile", "Settings", "Logout", "yourmail@example.com"};
        JComboBox<String> menuDropdown = new JComboBox<>(menuItems);
        menuDropdown.setBounds(20, 20, 150, 30);
        background.add(menuDropdown);

        // Handle Dropdown Selection
        menuDropdown.addActionListener(e -> {
            String selectedItem = (String) menuDropdown.getSelectedItem();
            if ("Profile".equals(selectedItem)) {
                openPage(new ProfilePage()); // Redirect to ProfilePage
            } else if ("Settings".equals(selectedItem)) {
                openPage(new SettingsPage()); // Redirect to SettingsPage
            } else if ("Logout".equals(selectedItem)) {
                JOptionPane.showMessageDialog(this, "Logging out...");
                System.exit(0); // Exit application
            }
        });

        // Centered Text Label
        JLabel centerText = new JLabel("AI-Powered Learning", SwingConstants.CENTER);
        centerText.setFont(new Font("Arial", Font.BOLD, 20));
        centerText.setForeground(Color.BLACK);
        centerText.setBounds(200, 100, 400, 30); // Adjusted position since the image is removed
        background.add(centerText);

        // Panel for Buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBounds(200, 180, 400, 140); // Adjusted position
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new GridLayout(2, 1, 20, 20));

        // Row 1: Two Buttons in One Line
        JPanel topRow = new JPanel(new GridLayout(1, 2, 20, 20));
        topRow.setOpaque(false);

        JButton emotionDetectionBtn = new JButton("Facial Emotion Detection");
        JButton multiLangBtn = new JButton("Multilingual Speech Processing");

        Dimension buttonSize = new Dimension(180, 50);
        emotionDetectionBtn.setPreferredSize(buttonSize);
        multiLangBtn.setPreferredSize(buttonSize);

        topRow.add(emotionDetectionBtn);
        topRow.add(multiLangBtn);

        // Row 2: Third Button Centered
        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomRow.setOpaque(false);

        JButton distractionTrackerBtn = new JButton("Distraction Tracker");
        distractionTrackerBtn.setPreferredSize(new Dimension(200, 50));

        bottomRow.add(distractionTrackerBtn);

        // Add rows to button panel
        buttonPanel.add(topRow);
        buttonPanel.add(bottomRow);
        background.add(buttonPanel);

        // Button Actions (Redirect to other pages)
        emotionDetectionBtn.addActionListener(e -> openPage(new FacialDetectionPage())); // Redirect to Facial Detection
        multiLangBtn.addActionListener(e -> openPage(new MultiLanguageDetection())); // Redirect to MultiLanguage Detection
        distractionTrackerBtn.addActionListener(e -> openPage(new CameraAccessPage())); // Redirect to Camera Access

        setVisible(true);
    }

    // Method to open new page and close the current window
    private void openPage(JFrame newPage) {
        this.dispose(); // Close current window
        newPage.setVisible(true); // Open new window
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(HomePage::new);
    }
}
