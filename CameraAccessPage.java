import java.awt.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import javax.swing.*;

public class CameraAccessPage extends JFrame {

    public CameraAccessPage() {
        setTitle("Camera Access");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // Load Background Image
        ImageIcon bgIcon = new ImageIcon("distraction.jpeg"); // Ensure this image exists
        Image bgImage = bgIcon.getImage().getScaledInstance(800, 500, Image.SCALE_SMOOTH);
        JLabel background = new JLabel(new ImageIcon(bgImage));
        background.setBounds(0, 0, 800, 500);
        add(background);

        // Title Label
        JLabel titleLabel = new JLabel("Camera Access", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(200, 20, 400, 50);
        background.add(titleLabel);

        // Open Camera Button
        JButton openCameraButton = new JButton("Open Camera");
        openCameraButton.setFont(new Font("Arial", Font.BOLD, 18));
        openCameraButton.setBounds(300, 320, 200, 50);
        background.add(openCameraButton);

        // Back Button
        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("Arial", Font.BOLD, 16));
        backButton.setBounds(350, 400, 100, 40);
        background.add(backButton);

        // Button Actions
        openCameraButton.addActionListener(e -> askCameraPermission());
        backButton.addActionListener(e -> goBackToHome());

        setVisible(true);
    }

    // Method to ask for Camera Permission
    private void askCameraPermission() {
        int response = JOptionPane.showConfirmDialog(this, "Allow access to camera?", "Camera Permission",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (response == JOptionPane.YES_OPTION) {
            openCamera();
        } else {
            JOptionPane.showMessageDialog(this, "Camera access denied.");
        }
    }

    // Method to Call Python API for Camera Access
    private void openCamera() {
        try {
            URL url = new URL("http://127.0.0.1:5001/open_camera"); // Flask API Endpoint
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            String jsonInputString = "{\"request\": \"open_camera\"}"; // JSON request payload
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInputString.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            // Read API Response
            int responseCode = conn.getResponseCode();
            StringBuilder response = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"))) {
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }
            }

            // Show Response to User
            if (responseCode == HttpURLConnection.HTTP_OK) {
                JOptionPane.showMessageDialog(this, "Camera Access Granted: " + response.toString());
            } else {
                JOptionPane.showMessageDialog(this, "Failed to access camera. Response Code: " + responseCode);
            }

            conn.disconnect();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error connecting to Python API: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Method to go back to HomePage
    private void goBackToHome() {
        this.dispose(); // Close current window
        new HomePage().setVisible(true); // Open HomePage
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CameraAccessPage::new);
    }
}
