import os
import sys
import cv2
import numpy as np
import tensorflow as tf
from flask import Flask, request, jsonify

# Disable TensorFlow OneDNN warnings
os.environ["TF_ENABLE_ONEDNN_OPTS"] = "0"

# Load Pretrained Model
model = tf.keras.models.load_model("trained_emotion_model.h5")

# Initialize Flask App
app = Flask(__name__)

def predict(image_path):
    """ Process the image and predict using the model """
    try:
        image = cv2.imread(image_path)
        image = cv2.resize(image, (224, 224))  # Resize to match model input
        image = image / 255.0  # Normalize
        image = np.expand_dims(image, axis=0)

        prediction = model.predict(image)
        return "Face Detected" if prediction[0][0] > 0.5 else "No Face Detected"

    except Exception as e:
        return str(e)

@app.route('/predict', methods=['POST'])
def predict_api():
    """ API endpoint to receive image path and return prediction """
    try:
        data = request.get_json()
        image_path = data['image_path']
        result = predict(image_path)
        return jsonify(result=result)

    except Exception as e:
        return jsonify(error=str(e)), 400

if __name__ == "__main__":
    app.run(debug=True)
