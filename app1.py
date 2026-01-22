from flask import Flask, request, jsonify
import speech_recognition as sr
from gtts import gTTS
import os

app = Flask(__name__)

# 🎤 Speech to Text API
@app.route("/speech_to_text", methods=["POST"])
def speech_to_text():
    if "file" not in request.files:
        return jsonify({"error": "No file provided"}), 400

    file = request.files["file"]
    file_path = "temp_audio.wav"
    file.save(file_path)

    recognizer = sr.Recognizer()
    with sr.AudioFile(file_path) as source:
        audio = recognizer.record(source)

    try:
        text = recognizer.recognize_google(audio)
        return jsonify({"text": text})
    except sr.UnknownValueError:
        return jsonify({"error": "Could not understand audio"}), 400
    except sr.RequestError:
        return jsonify({"error": "Could not connect to Google API"}), 500


# 📢 Text to Speech API
@app.route("/text_to_speech", methods=["POST"])
def text_to_speech():
    data = request.get_json()
    text = data.get("text")
    language = data.get("language", "en")

    if not text:
        return jsonify({"error": "No text provided"}), 400

    tts = gTTS(text=text, lang=language)
    file_path = "output.mp3"
    tts.save(file_path)

    return jsonify({"message": "Text converted to speech!", "file": file_path})


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000, debug=True)
