import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import org.json.JSONObject; // ✅ Import JSON library

public class EmotionDetectionPage {
    private JFrame frame;
    private JLabel imageLabel;
    private JButton uploadButton, removeButton, runModelButton;
    private String uploadedImagePath;

    public EmotionDetectionPage() {
        // Frame Setup
        frame = new JFrame("Emotion Detection");
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);

        // Background Panel
        JPanel background = new JPanel();
        background.setBounds(0, 0, 800, 600);
        background.setLayout(null);
        frame.add(background);

        // Image Label (For Displaying Uploaded Image)
        imageLabel = new JLabel("Upload an Image", SwingConstants.CENTER);
        imageLabel.setBounds(200, 50, 400, 250);
        imageLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        imageLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        background.add(imageLabel);

        // Upload Button
        uploadButton = new JButton("Upload Image");
        uploadButton.setFont(new Font("Arial", Font.BOLD, 16));
        uploadButton.setBounds(300, 320, 200, 40);
        background.add(uploadButton);

        // Remove Button (Initially Hidden)
        removeButton = new JButton("Remove Image");
        removeButton.setFont(new Font("Arial", Font.BOLD, 16));
        removeButton.setBounds(300, 380, 200, 40);
        removeButton.setVisible(false);
        background.add(removeButton);

        // Run Model Button (Initially Hidden)
        runModelButton = new JButton("Run Model");
        runModelButton.setFont(new Font("Arial", Font.BOLD, 16));
        runModelButton.setBounds(300, 440, 200, 40);
        runModelButton.setVisible(false);
        background.add(runModelButton);

        // Upload Button ActionListener
        uploadButton.addActionListener(e -> uploadImage());

        // Remove Button ActionListener
        removeButton.addActionListener(e -> removeImage());

        // Run Model Button ActionListener
        runModelButton.addActionListener(e -> runEmotionDetectionModel());

        frame.setVisible(true);
    }

    // 🔹 Method to Upload Image
    private void uploadImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Image Files", "jpg", "png", "jpeg"));
        int option = fileChooser.showOpenDialog(null);

        if (option == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            uploadedImagePath = file.getAbsolutePath();

            // Validate File Format
            if (!isValidImage(uploadedImagePath)) {
                JOptionPane.showMessageDialog(null, "Invalid image format! Please select a JPG, PNG, or JPEG.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Display Image
            ImageIcon uploadedImage = new ImageIcon(uploadedImagePath);
            Image scaledImage = uploadedImage.getImage().getScaledInstance(400, 250, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(scaledImage));

            // Show Remove & Run Model Buttons
            removeButton.setVisible(true);
            runModelButton.setVisible(true);
        }
    }

    // 🔹 Method to Remove Image
    private void removeImage() {
        imageLabel.setIcon(null);
        uploadedImagePath = null;
        imageLabel.setText("Upload an Image");
        removeButton.setVisible(false);
        runModelButton.setVisible(false);
    }

    // 🔹 Method to Run Flask Emotion Detection Model
    private void runEmotionDetectionModel() {
        if (uploadedImagePath == null) {
            JOptionPane.showMessageDialog(null, "No image uploaded!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            String output = sendImageToFlask(uploadedImagePath);
            JOptionPane.showMessageDialog(null, output, "Result", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Error running model: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    // ✅ Method to Send Image to Flask API
    private String sendImageToFlask(String imagePath) throws IOException {
        File file = new File(imagePath);
        String boundary = "*****";
        String fileType = Files.probeContentType(Paths.get(imagePath));

        // Open connection
        URL url = new URL("http://127.0.0.1:5000/predict-emotion");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
        conn.setDoOutput(true);
        conn.setDoInput(true);

        try (OutputStream os = conn.getOutputStream();
             PrintWriter writer = new PrintWriter(new OutputStreamWriter(os, "UTF-8"), true);
             FileInputStream fis = new FileInputStream(file)) {

            // Add File Part
            writer.append("--").append(boundary).append("\r\n");
            writer.append("Content-Disposition: form-data; name=\"image\"; filename=\"").append(file.getName()).append("\"\r\n");
            writer.append("Content-Type: ").append(fileType).append("\r\n\r\n");
            writer.flush();

            // Read file and send bytes
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            os.flush();

            // End of multipart
            writer.append("\r\n--").append(boundary).append("--\r\n");
            writer.flush();

            // Read Response
            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        response.append(line);
                    }
                    return parseJsonResponse(response.toString());
                }
            } else {
                return "Error: Server returned response code " + responseCode;
            }
        }
    }

    // ✅ Improved JSON Parsing with Proper Error Handling
    private String parseJsonResponse(String jsonResponse) {
        try {
            JSONObject jsonObject = new JSONObject(jsonResponse);
            if (jsonObject.has("emotion")) {
                return "Predicted Emotion: " + jsonObject.getString("emotion");
            } else if (jsonObject.has("error")) {
                return "Server Error: " + jsonObject.getString("error");
            } else {
                return "Unexpected response from server.";
            }
        } catch (Exception e) {
            return "Error parsing server response: " + jsonResponse;
        }
    }

    // 🔹 Method to Validate Image File Type
    private boolean isValidImage(String imagePath) {
        List<String> validExtensions = List.of("jpg", "jpeg", "png");
        String fileExtension = imagePath.substring(imagePath.lastIndexOf(".") + 1).toLowerCase();
        return validExtensions.contains(fileExtension);
    }

    public static void main(String[] args) {
        new EmotionDetectionPage();
    }
}
