import torch
from PIL import Image
from transformers import CLIPProcessor, CLIPModel
import numpy as np

CATEGORIES = [
    "tshirt", "shirt", "hoodie", "sweatshirt", "jacket",
    "dress", "jeans", "pants", "shorts",
    "sneakers", "heels", "boots", "sandals"
]

class FashionCLIP:
    def __init__(self):
        print("Loading CLIP model...")
        
        # Load model WITH force_download to avoid corruption
        self.model = CLIPModel.from_pretrained(
            "openai/clip-vit-base-patch32",
            force_download=True
        )
        
        self.processor = CLIPProcessor.from_pretrained(
            "openai/clip-vit-base-patch32",
            force_download=True
        )

        print("Model loaded successfully!")

    def get_embedding(self, image: Image.Image):
        inputs = self.processor(images=image, return_tensors="pt")
        with torch.no_grad():
            features = self.model.get_image_features(**inputs)
        return features[0].numpy().tolist()

    def classify_category(self, image: Image.Image):
        inputs = self.processor(
            text=CATEGORIES,
            images=image,
            return_tensors="pt",
            padding=True
        )
        outputs = self.model(**inputs)
        logits = outputs.logits_per_image
        probs = logits.softmax(dim=1)
        idx = probs.argmax().item()
        return CATEGORIES[idx]