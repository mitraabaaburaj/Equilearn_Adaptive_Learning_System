import java.awt.*;
import java.awt.event.ActionEvent;
import javax.swing.*;

public class SettingsPage extends JFrame {

    private JCheckBox darkModeCheckBox, notificationsCheckBox;
    private JComboBox<String> languageDropdown;

    public SettingsPage() {
        setTitle("Settings");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // Load Background Image
        ImageIcon bgIcon = new ImageIcon("setting.jpeg"); // Ensure this image exists
        Image bgImage = bgIcon.getImage().getScaledInstance(600, 400, Image.SCALE_SMOOTH);
        JLabel background = new JLabel(new ImageIcon(bgImage));
        background.setBounds(0, 0, 600, 400);
        add(background);

        // Title Label
        JLabel titleLabel = new JLabel("Settings", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(200, 20, 200, 30);
        background.add(titleLabel);

        // Dark Mode Checkbox
        darkModeCheckBox = new JCheckBox("Enable Dark Mode");
        darkModeCheckBox.setBounds(200, 80, 200, 30);
        darkModeCheckBox.setOpaque(false);
        darkModeCheckBox.setForeground(Color.WHITE);
        background.add(darkModeCheckBox);

        // Notifications Checkbox
        notificationsCheckBox = new JCheckBox("Enable Notifications");
        notificationsCheckBox.setBounds(200, 120, 200, 30);
        notificationsCheckBox.setOpaque(false);
        notificationsCheckBox.setForeground(Color.WHITE);
        background.add(notificationsCheckBox);

        // Language Selection
        JLabel languageLabel = new JLabel("Select Language:");
        languageLabel.setForeground(Color.WHITE);
        languageLabel.setBounds(200, 160, 120, 25);
        background.add(languageLabel);

        String[] languages = {"English", "Spanish", "French", "German", "Chinese"};
        languageDropdown = new JComboBox<>(languages);
        languageDropdown.setBounds(200, 190, 200, 25);
        background.add(languageDropdown);

        // Save Button
        JButton saveButton = new JButton("Save");
        saveButton.setBounds(230, 250, 90, 30);
        background.add(saveButton);

        // Back Button
        JButton backButton = new JButton("Back");
        backButton.setBounds(330, 250, 90, 30);
        background.add(backButton);

        // Save Button Action
        saveButton.addActionListener(e -> saveSettings());

        // Back Button Action (Redirect to HomePage)
        backButton.addActionListener(e -> {
            new HomePage();
            dispose(); // Close the settings page
        });

        setVisible(true);
    }

    // Method to save settings
    private void saveSettings() {
        boolean darkMode = darkModeCheckBox.isSelected();
        boolean notifications = notificationsCheckBox.isSelected();
        String selectedLanguage = (String) languageDropdown.getSelectedItem();

        JOptionPane.showMessageDialog(this,
                "Settings Saved:\nDark Mode: " + (darkMode ? "Enabled" : "Disabled") +
                        "\nNotifications: " + (notifications ? "Enabled" : "Disabled") +
                        "\nLanguage: " + selectedLanguage,
                "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SettingsPage::new);
    }
}
