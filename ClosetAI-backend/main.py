from fastapi import FastAPI, File, UploadFile
from fastapi.staticfiles import StaticFiles
from PIL import Image
import json, os
import uuid
from pathlib import Path

from model.fashion_clip import FashionCLIP
from utils.color_utils import detect_dominant_color
from utils.outfit_ai import score_outfit

app = FastAPI()
model = FashionCLIP()

DB_PATH = "database/clothes_db.json"
IMAGES_DIR = Path("database/images")
IMAGES_DIR.mkdir(parents=True, exist_ok=True)

# Serve images statically
app.mount("/images", StaticFiles(directory=str(IMAGES_DIR)), name="images")

def load_db():
    with open(DB_PATH, "r") as f:
        return json.load(f)

def save_db(data):
    with open(DB_PATH, "w") as f:
        json.dump(data, f, indent=4)


# --------------------------------------------------------
# 1) GET ALL ITEMS
# --------------------------------------------------------
@app.get("/items")
async def get_items():
    db = load_db()
    return db

# --------------------------------------------------------
# 2) ADD ITEM
# --------------------------------------------------------
@app.post("/add-item")
async def add_item(image: UploadFile = File(...)):
    try:
        # Read file content
        contents = await image.read()
        
        # Validate file is not empty
        if not contents:
            return {"error": "Empty file uploaded"}
        
        # Open image from bytes
        from io import BytesIO
        img = Image.open(BytesIO(contents)).convert("RGB")

        category = model.classify_category(img)
        color_name = detect_dominant_color(img)  # Returns color name directly
        embedding = model.get_embedding(img)

        # Generate unique ID and save image
        item_id = str(uuid.uuid4())
        file_extension = image.filename.split(".")[-1] if "." in image.filename else "jpg"
        image_filename = f"{item_id}.{file_extension}"
        image_path = IMAGES_DIR / image_filename
        
        # Save image
        img.save(image_path, "JPEG" if file_extension.lower() in ["jpg", "jpeg"] else "PNG")
        
        # Image URL for frontend
        image_url = f"/images/{image_filename}"

        item = {
            "id": item_id,
            "category": category,
            "color": color_name,  # Now returns color name directly
            "embedding": embedding,
            "image_url": image_url
        }

        db = load_db()
        db.append(item)
        save_db(db)

        return item
    except Exception as e:
        return {"error": f"Failed to process image: {str(e)}"}


# --------------------------------------------------------
# 3) AI OUTFIT SUGGESTION
# --------------------------------------------------------
@app.post("/suggest-outfit")
async def suggest_outfit():
    db = load_db()

    tops = [x for x in db if x["category"] in ["tshirt","shirt","hoodie","sweatshirt","jacket","dress"]]
    bottoms = [x for x in db if x["category"] in ["jeans","pants","shorts"]]
    shoes = [x for x in db if x["category"] in ["sneakers","boots","heels","sandals"]]

    if not tops or not bottoms or not shoes:
        return {"error": "Add a top, bottom & shoes"}

    best = None
    best_score = -1

    for t in tops:
        for b in bottoms:
            for s in shoes:
                score = score_outfit(t, b, s)
                if score > best_score:
                    best_score = score
                    best = {"top": t, "bottom": b, "shoes": s, "score": best_score}

    return best