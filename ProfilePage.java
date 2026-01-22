import java.awt.*;
import java.awt.event.ActionEvent;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;

public class ProfilePage extends JFrame {

    private JLabel profilePicLabel;
    private JTextField nameField, emailField;

    public ProfilePage() {
        setTitle("User Profile");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // Load Background Image
        ImageIcon bgIcon = new ImageIcon("profile.jpeg"); // Ensure this image exists
        Image bgImage = bgIcon.getImage().getScaledInstance(600, 400, Image.SCALE_SMOOTH);
        JLabel background = new JLabel(new ImageIcon(bgImage));
        background.setBounds(0, 0, 600, 400);
        add(background);

        // Title Label
        JLabel titleLabel = new JLabel("Profile Page", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(200, 20, 200, 30);
        background.add(titleLabel);

        // Profile Picture
        profilePicLabel = new JLabel();
        profilePicLabel.setBounds(250, 60, 100, 100);
        profilePicLabel.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        profilePicLabel.setHorizontalAlignment(JLabel.CENTER);
        background.add(profilePicLabel);

        // Upload Button
        JButton uploadPicButton = new JButton("Upload Photo");
        uploadPicButton.setBounds(230, 170, 140, 30);
        background.add(uploadPicButton);

        // Name Label & Field
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setBounds(150, 220, 80, 25);
        background.add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(230, 220, 200, 25);
        background.add(nameField);

        // Email Label & Field
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setForeground(Color.WHITE);
        emailLabel.setBounds(150, 260, 80, 25);
        background.add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(230, 260, 200, 25);
        background.add(emailField);

        // Save Button
        JButton saveButton = new JButton("Save");
        saveButton.setBounds(230, 300, 90, 30);
        background.add(saveButton);

        // Back Button
        JButton backButton = new JButton("Back");
        backButton.setBounds(330, 300, 90, 30);
        background.add(backButton);

        // Upload Picture Action
        uploadPicButton.addActionListener(e -> uploadProfilePicture());

        // Save Button Action
        saveButton.addActionListener(e -> saveProfile());

        // Back Button Action (Redirect to HomePage)
        backButton.addActionListener(e -> {
            new HomePage();
            dispose(); // Close the profile page
        });

        setVisible(true);
    }

    // Method to upload and display a profile picture
    private void uploadProfilePicture() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Image Files", "jpg", "png", "jpeg"));
        int option = fileChooser.showOpenDialog(null);

        if (option == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            ImageIcon profileImage = new ImageIcon(file.getAbsolutePath());
            Image scaledImage = profileImage.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
            profilePicLabel.setIcon(new ImageIcon(scaledImage));
        }
    }

    // Method to save profile information (Placeholder for actual saving mechanism)
    private void saveProfile() {
        String name = nameField.getText();
        String email = emailField.getText();

        if (name.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ProfilePage::new);
    }
}
