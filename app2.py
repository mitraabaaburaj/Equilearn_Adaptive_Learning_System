from flask import Flask, request, jsonify
import cv2

app = Flask(__name__)

# Function to open the camera
def open_camera():
    cap = cv2.VideoCapture(0, cv2.CAP_DSHOW)  # Use CAP_DSHOW for Windows

    if not cap.isOpened():
        return "Error: Camera not accessible"

    while True:
        ret, frame = cap.read()
        if not ret:
            break
        cv2.imshow('Camera Feed', frame)

        # Press 'q' to exit
        if cv2.waitKey(1) & 0xFF == ord('q'):
            break

    cap.release()
    cv2.destroyAllWindows()
    return "Camera closed successfully"

# API Route to Handle Camera Open Request
@app.route('/open_camera', methods=['POST'])
def handle_camera():
    try:
        response_message = open_camera()
        return jsonify({"message": response_message})
    except Exception as e:
        return jsonify({"error": str(e)}), 500

if __name__ == '__main__':
    app.run(debug=True, threaded=False)
