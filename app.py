from flask import Flask, request, jsonify
import numpy as np
import tensorflow as tf
import cv2
import os

app = Flask(__name__)

# Load Pretrained Emotion Model
MODEL_PATH = "emotion_model_mobilenet1.h5"
if not os.path.exists(MODEL_PATH):
    print("Error: Model file not found. Train the model first.")
    exit()

model = tf.keras.models.load_model(MODEL_PATH)
print("Model loaded successfully!")

# Define emotion labels
emotion_labels = ["angry", "disgust", "fear", "happy", "sad", "surprise", "neutral"]

# Define mappings for inferred emotions
emotion_mappings = {
    "confused": ["fear", "sad"],
    "stressed": ["angry", "sad"]
}

UPLOAD_FOLDER = "uploads"
if not os.path.exists(UPLOAD_FOLDER):
    os.makedirs(UPLOAD_FOLDER)

@app.route('/predict-emotion', methods=['POST'])
def predict_emotion():
    try:
        if 'image' not in request.files:
            return jsonify({"error": "No image uploaded"}), 400

        image_file = request.files['image']
        image_path = os.path.join(UPLOAD_FOLDER, image_file.filename)
        image_file.save(image_path)  

        # Load and preprocess the image
        img = cv2.imread(image_path)
        if img is None:
            return jsonify({"error": "Invalid image format"}), 400
        
        img = cv2.resize(img, (64, 64)) / 255.0
        img = np.expand_dims(img, axis=0)

        # Predict emotion
        predictions = model.predict(img)[0]
        top_indices = np.argsort(predictions)[-2:]  
        top_emotions = [emotion_labels[idx] for idx in reversed(top_indices)]

        # Check for inferred emotions
        inferred_emotion = None
        for new_emotion, components in emotion_mappings.items():
            if set(top_emotions) == set(components):
                inferred_emotion = new_emotion

        response = {
            "primary_emotion": top_emotions[0],
            "secondary_emotion": top_emotions[1],
            "inferred_emotion": inferred_emotion if inferred_emotion else "None"
        }
        return jsonify(response), 200

    except Exception as e:
        return jsonify({"error": str(e)}), 500

if __name__ == "__main__":
    app.run(debug=True, host="127.0.0.1", port=5000)
