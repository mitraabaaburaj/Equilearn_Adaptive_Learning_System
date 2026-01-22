from flask import Flask, request, jsonify
import cv2
import numpy as np
import tensorflow as tf

# ✅ Load the trained model
model = tf.keras.models.load_model("trained_emotion_model.h5")

app = Flask(__name__)

@app.route('/predict', methods=['POST'])
def predict():
    data = request.json  # Receive JSON input
    image_path = data.get("image_path")  # Extract image path
    
    # ✅ Read and preprocess the image
    image = cv2.imread(image_path)
    image = cv2.resize(image, (224, 224))
    image = image / 255.0
    image = np.expand_dims(image, axis=0)

    # ✅ Get prediction
    prediction = model.predict(image)
    result = "Face Detected" if prediction[0][0] > 0.5 else "No Face Detected"

    return jsonify({"prediction": result})  # Return as JSON response

if __name__ == "__main__":
    app.run(debug=True)  # Start Flask
