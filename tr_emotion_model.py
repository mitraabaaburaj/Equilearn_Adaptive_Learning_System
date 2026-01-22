import numpy as np
import tensorflow as tf
from tensorflow.keras.preprocessing.image import ImageDataGenerator
from tensorflow.keras.applications import MobileNetV2
from tensorflow.keras.layers import GlobalAveragePooling2D, Dense, Dropout
from tensorflow.keras.models import Model
from sklearn.utils.class_weight import compute_class_weight
import os

# Define dataset paths
train_dir = r"C:/Users/mitra/OneDrive/Desktop/Test jupyter/archive (3)/train"  
test_dir = r"C:/Users/mitra/OneDrive/Desktop/Test jupyter/archive (3)/test"    

# Define emotion labels
emotion_labels = ["angry", "disgust", "fear", "happy", "sad", "surprise", "neutral"]

# Data Augmentation & Preprocessing
datagen = ImageDataGenerator(
    rescale=1./255, 
    validation_split=0.2
)

# Load Training Data
train_data = datagen.flow_from_directory(
    train_dir,
    target_size=(64, 64),  
    batch_size=64,
    color_mode="rgb",  
    class_mode="categorical",
    subset="training"
)

# Load Validation Data
val_data = datagen.flow_from_directory(
    train_dir,
    target_size=(64, 64),
    batch_size=64,
    color_mode="rgb",
    class_mode="categorical",
    subset="validation"
)

# Compute Class Weights (Balance Dataset)
class_weights = compute_class_weight(
    class_weight="balanced",
    classes=np.unique(train_data.classes),
    y=train_data.classes
)
class_weights = dict(enumerate(class_weights))

# Load Pretrained MobileNetV2 Model
base_model = MobileNetV2(input_shape=(64, 64, 3), include_top=False, weights="imagenet")

# Freeze Base Model Weights
for layer in base_model.layers:
    layer.trainable = False

# Add Custom Layers
x = GlobalAveragePooling2D()(base_model.output)
x = Dense(128, activation="relu")(x)
x = Dropout(0.5)(x)  
output = Dense(len(emotion_labels), activation="softmax")(x)  

# Define Model
model = Model(inputs=base_model.input, outputs=output)

# Compile Model
model.compile(optimizer=tf.keras.optimizers.Adam(learning_rate=0.0001),
              loss="categorical_crossentropy",
              metrics=["accuracy"])

# Train Model
print("Training the model...")
model.fit(train_data, epochs=5, validation_data=val_data, class_weight=class_weights)

# Save Model
model.save("emotion_model_mobilenet1.h5")
print("Model saved as emotion_model_mobilenet1.h5")