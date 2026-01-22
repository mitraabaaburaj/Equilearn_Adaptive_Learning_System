import java.net.HttpURLConnection;
import java.net.URL;
import java.io.OutputStream;
import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;

public class Main {
    public static void main(String[] args) {
        String jsonData = "{\"image\": \"BASE64_ENCODED_IMAGE_DATA\"}";
        String emotion = sendImageToFlask(jsonData);
        System.out.println("Predicted Emotion: " + emotion);
    }

    private static String sendImageToFlask(String jsonData) {
        try {
            URL url = new URL("http://127.0.0.1:5000/predict");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            // Send JSON data
            OutputStream os = conn.getOutputStream();
            os.write(jsonData.getBytes(StandardCharsets.UTF_8));
            os.flush();
            os.close();

            // Read response
            StringBuilder response = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                String line;
                while ((line = br.readLine()) != null) {
                    response.append(line);
                }
            }

            // Parse JSON response manually
            return parseJsonResponse(response.toString());

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static String parseJsonResponse(String json) {
        int start = json.indexOf("\"emotion\":\"") + 10; // Locate start of "emotion" value
        int end = json.indexOf("\"", start); // Locate end of "emotion" value
        if (start > 9 && end > start) {
            return json.substring(start, end);
        }
        return "Error parsing emotion";
    }
}
