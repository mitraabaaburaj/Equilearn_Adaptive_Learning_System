import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONObject;

public class MultiLanguageDetection extends JFrame {

    public MultiLanguageDetection() {
        setTitle("Multilingual Detection");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // Background Image
        ImageIcon bgIcon = new ImageIcon("language.jpeg"); // Ensure image exists
        Image bgImage = bgIcon.getImage().getScaledInstance(800, 500, Image.SCALE_SMOOTH);
        JLabel background = new JLabel(new ImageIcon(bgImage));
        background.setBounds(0, 0, 800, 500);
        add(background);

        // Title Label
        JLabel titleLabel = new JLabel("Multilingual Detection", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(200, 20, 400, 50);
        background.add(titleLabel);

        // Speech-to-Text Button
        JButton speechToTextButton = new JButton("Speech to Text");
        speechToTextButton.setFont(new Font("Arial", Font.BOLD, 18));
        speechToTextButton.setBounds(250, 150, 300, 50);
        background.add(speechToTextButton);

        // Text-to-Speech Button
        JButton textToSpeechButton = new JButton("Text to Speech");
        textToSpeechButton.setFont(new Font("Arial", Font.BOLD, 18));
        textToSpeechButton.setBounds(250, 250, 300, 50);
        background.add(textToSpeechButton);

        // Back Button
        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("Arial", Font.BOLD, 16));
        backButton.setBounds(350, 400, 100, 40);
        background.add(backButton);

        // Button Actions
        speechToTextButton.addActionListener(e -> uploadAudioForSTT());
        textToSpeechButton.addActionListener(e -> convertTextToSpeech());
        backButton.addActionListener(e -> goBackToHome());

        setVisible(true);
    }

    // 📢 Speech to Text: Upload audio & call API
    private void uploadAudioForSTT() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select an audio file");
        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            try {
                String response = sendAudioToFlask(selectedFile);
                JOptionPane.showMessageDialog(this, "Transcribed Text: " + response);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }

    // 🔊 Text to Speech: Get user input & call API
    private void convertTextToSpeech() {
        String text = JOptionPane.showInputDialog(this, "Enter text to convert to speech:");
        if (text != null && !text.isEmpty()) {
            try {
                sendTextToFlask(text);
                JOptionPane.showMessageDialog(this, "Text converted to speech successfully!");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }

    // 🎤 Send Audio File to Flask
    private String sendAudioToFlask(File file) throws Exception {
        URL url = new URL("http://127.0.0.1:5000/speech_to_text");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=---JavaBoundary");

        OutputStream os = conn.getOutputStream();
        FileInputStream fis = new FileInputStream(file);
        byte[] buffer = new byte[4096];
        int bytesRead;

        while ((bytesRead = fis.read(buffer)) != -1) {
            os.write(buffer, 0, bytesRead);
        }

        os.flush();
        os.close();
        fis.close();

        return readResponse(conn);
    }

    // 🔊 Send Text to Flask for TTS
    private void sendTextToFlask(String text) throws Exception {
        URL url = new URL("http://127.0.0.1:5000/text_to_speech");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json");

        JSONObject json = new JSONObject();
        json.put("text", text);
        json.put("language", "en");

        OutputStream os = conn.getOutputStream();
        os.write(json.toString().getBytes());
        os.flush();
        os.close();

        readResponse(conn);
    }

    // 📜 Read API Response
    private String readResponse(HttpURLConnection conn) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        String inputLine;
        StringBuilder response = new StringBuilder();

        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();
        return response.toString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MultiLanguageDetection::new);
    }
}
