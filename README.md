# 👗 ClosetAI – Smart Wardrobe & Outfit Recommendation App

ClosetAI is a **native Android app** with a **FastAPI backend** that helps users:

- Digitize their wardrobe 📸  
- Detect dominant colors of clothes 🎨  
- Get AI-powered outfit suggestions using **CLIP embeddings** + **color harmony** 🤖  

---

## 🌟 Features

### Android App (Frontend)
- **My Closet (Wardrobe) Screen**
  - View all saved clothes grouped into **Tops**, **Bottoms**, and **Shoes**
  - Each item shows:
    - Image
    - Category (T-Shirt, Jeans, Sneakers, etc.)
    - Dominant color (human-readable, e.g. *Light Blue*, *Beige*)
- **Add Clothing Screen**
  - Pick an image from **gallery** or use **camera**
  - Sends image to backend for analysis
  - Automatically detects:
    - Clothing category (Top/Bottom/Shoes)
    - Dominant color name
- **Outfit Suggestion Screen**
  - Tap **“Generate Outfit”** to get a suggested:
    - Top
    - Bottom
    - Shoes
  - Backend scores outfits using:
    - **Visual similarity** (CLIP embeddings)
    - **Color harmony** between items
- **Dark Mode**
  - Solid dark background with contrasting cards and labels
  - Designed for clarity and readability at night

---

## 🧠 Backend Intelligence (FastAPI)

The backend (in `ClosetAI-backend/`) handles:

- Image upload via `/add-item`
- Dominant color detection and mapping to named colors
- Generating **CLIP embeddings** for each clothing item
- Storing items in a lightweight JSON/DB
- Recommending outfits via `/suggest-outfit` using:
  - Embedding similarity (compatibility)
  - Color harmony scoring based on color names

---

## 🏗 Tech Stack

### 👨‍💻 Android App
- **Language:** Kotlin  
- **UI:** Jetpack Compose  
- **Networking:** Retrofit + OkHttp  
- **Architecture:** ViewModel + StateFlow

### 🐍 Backend
- **Framework:** FastAPI  
- **ML / CV:** CLIP, NumPy, OpenCV, custom color detection  
- **Model helpers:** `fashion_clip.py`, `color_utils.py`, `outfit_ai.py`  
- **Server:** Uvicorn (ASGI)

---

## 📁 Project Structure

```text
ClosetAIApp/
├── app/ or <Android project files>   # Android/Kotlin project (root)
├── ClosetAI-backend/                 # FastAPI backend
│   ├── main.py                       # FastAPI entrypoint
│   ├── requirements.txt
│   ├── fashion_clip.py
│   ├── color_utils.py
│   ├── outfit_ai.py
│   └── ...                           # other backend files
└── README.md
