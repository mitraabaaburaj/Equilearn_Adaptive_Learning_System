from flask import Flask, jsonify
import cv2
import mediapipe as mp
import numpy as np
import threading
import time

app = Flask(__name__)

# Initialize MediaPipe FaceMesh
mp_face_mesh = mp.solutions.face_mesh
face_mesh = mp_face_mesh.FaceMesh()

# Facial landmark indices
LEFT_EYE = [33, 160, 158, 133, 153, 144]
RIGHT_EYE = [362, 385, 387, 263, 373, 380]
PUPIL_CENTER = [468, 469]

distraction_status = "FOCUSED ✅"  # Default status
camera_running = False  # Track camera state
cap = None  # Global variable for camera capture


def start_camera():
    """Starts the camera feed and processes distraction detection."""
    global distraction_status, camera_running, cap

    if camera_running:
        return  # Prevent multiple instances

    cap = cv2.VideoCapture(0)  # Open camera
    time.sleep(2)  # Small delay to ensure the camera initializes
    if not cap.isOpened():
        print("Error: Camera not detected.")
        return

    camera_running = True

    while camera_running:
        success, frame = cap.read()
        if not success:
            break

        frame_rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
        results = face_mesh.process(frame_rgb)

        height, width, _ = frame.shape
        distraction_status = "FOCUSED ✅"  # Default state

        if results.multi_face_landmarks:
            for face_landmarks in results.multi_face_landmarks:
                landmarks = np.array([[lm.x * width, lm.y * height] for lm in face_landmarks.landmark])

                # Detect gaze
                left_eye_center = np.mean(landmarks[LEFT_EYE], axis=0)
                right_eye_center = np.mean(landmarks[RIGHT_EYE], axis=0)
                eye_x_center = (left_eye_center[0] + right_eye_center[0]) / 2

                if len(landmarks) > max(PUPIL_CENTER):  # Avoid index errors
                    pupil_x = landmarks[PUPIL_CENTER[0]][0]
                else:
                    continue

                horizontal_ratio = (pupil_x - left_eye_center[0]) / (right_eye_center[0] - left_eye_center[0])

                if horizontal_ratio < 0.35:
                    distraction_status = "Looking Left ⬅"
                elif horizontal_ratio > 0.65:
                    distraction_status = "Looking Right ➡"

        # Display status
        cv2.putText(frame, f"Status: {distraction_status}", (50, 100), 
                    cv2.FONT_HERSHEY_SIMPLEX, 0.8, (0, 255, 0), 2)
        cv2.imshow("Distraction Detection", frame)

        if cv2.waitKey(1) & 0xFF == ord('q'):
            break

    cap.release()
    cv2.destroyAllWindows()
    camera_running = False


@app.route('/start_camera', methods=['GET'])
def api_start_camera():
    """API to start the camera."""
    global camera_running
    if not camera_running:
        threading.Thread(target=start_camera, daemon=True).start()
        return jsonify({"message": "Camera started"}), 200
    return jsonify({"message": "Camera already running"}), 400


@app.route('/stop_camera', methods=['GET'])
def api_stop_camera():
    """API to stop the camera."""
    global camera_running, cap
    camera_running = False
    if cap is not None:
        cap.release()
    cv2.destroyAllWindows()
    return jsonify({"message": "Camera stopped"}), 200


@app.route('/get_status', methods=['GET'])
def api_get_status():
    """API to get distraction status."""
    return jsonify({"status": distraction_status}), 200


if __name__ == '__main__':
    app.run(host="0.0.0.0", port=5001, debug=True)
