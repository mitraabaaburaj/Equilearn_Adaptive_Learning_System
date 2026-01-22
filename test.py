import requests

url = "http://127.0.0.1:5000/predict"
data = {"image_path": "C:/Users/mitra/OneDrive/Desktop/Test jupyter/emotion6.png"}

response = requests.post(url, json=data)
print(response.json())
