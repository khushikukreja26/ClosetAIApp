from PIL import Image
import numpy as np
from sklearn.cluster import KMeans
from collections import Counter
import cv2

# Predefined color names with their RGB values
COLOR_NAMES = {
    "Red": (255, 0, 0),
    "Orange": (255, 165, 0),
    "Yellow": (255, 255, 0),
    "Green": (0, 128, 0),
    "Blue": (0, 0, 255),
    "Purple": (128, 0, 128),
    "Pink": (255, 192, 203),
    "Brown": (165, 42, 42),
    "Black": (0, 0, 0),
    "White": (255, 255, 255),
    "Gray": (128, 128, 128),
    "Navy": (0, 0, 128),
    "Teal": (0, 128, 128),
    "Cyan": (0, 255, 255),
    "Lime": (0, 255, 0),
    "Maroon": (128, 0, 0),
    "Olive": (128, 128, 0),
    "Coral": (255, 127, 80),
    "Beige": (245, 245, 220),
    "Tan": (210, 180, 140),
    "Indigo": (75, 0, 130),
    "Magenta": (255, 0, 255),
    "Turquoise": (64, 224, 208),
    "Gold": (255, 215, 0),
    "Silver": (192, 192, 192),
    "Burgundy": (128, 0, 32),
    "Khaki": (240, 230, 140),
    "Lavender": (230, 230, 250),
    "Mint": (189, 252, 201),
    "Salmon": (250, 128, 114),
    "Crimson": (220, 20, 60),
    "Forest Green": (34, 139, 34),
    "Royal Blue": (65, 105, 225),
    "Sky Blue": (135, 206, 235),
    "Dark Blue": (0, 0, 139),
    "Light Blue": (173, 216, 230),
    "Light Gray": (211, 211, 211),
    "Dark Gray": (64, 64, 64),
    "Dark Green": (0, 100, 0),
    "Dark Red": (139, 0, 0),
    "Dark Purple": (75, 0, 130),
}

def rgb_to_color_name(r, g, b):
    """Convert RGB to closest color name using Euclidean distance"""
    min_dist = float('inf')
    closest_color = "Beige"
    
    for color_name, (cr, cg, cb) in COLOR_NAMES.items():
        # Calculate Euclidean distance
        dist = np.sqrt((r - cr)**2 + (g - cg)**2 + (b - cb)**2)
        if dist < min_dist:
            min_dist = dist
            closest_color = color_name
    
    return closest_color

def remove_background_advanced(img_array):
    """
    Advanced background removal using edge detection and center focus
    """
    h, w = img_array.shape[:2]
    
    # Focus on center 60% of image (clothing is usually centered)
    center_h_start = int(h * 0.2)
    center_h_end = int(h * 0.8)
    center_w_start = int(w * 0.2)
    center_w_end = int(w * 0.8)
    
    # Create mask for center region (higher weight)
    center_mask = np.zeros((h, w), dtype=bool)
    center_mask[center_h_start:center_h_end, center_w_start:center_w_end] = True
    
    # Edge detection to find object boundaries
    gray = cv2.cvtColor(img_array, cv2.COLOR_RGB2GRAY)
    edges = cv2.Canny(gray, 50, 150)
    
    # Dilate edges to create a mask
    kernel = np.ones((5, 5), np.uint8)
    edge_mask = cv2.dilate(edges, kernel, iterations=2) > 0
    
    # Combine center focus and edge detection
    combined_mask = center_mask | edge_mask
    
    return combined_mask

def detect_dominant_color(img: Image.Image):
    """
    Optimized color detection that focuses ONLY on the clothing item
    Returns color name directly (NO RGB codes)
    """
    # Convert PIL to numpy array
    img_array = np.array(img.convert('RGB'))
    h, w = img_array.shape[:2]
    
    # Resize for faster processing but keep enough detail
    if h > 400 or w > 400:
        scale = min(400 / h, 400 / w)
        new_h, new_w = int(h * scale), int(w * scale)
        img_array = cv2.resize(img_array, (new_w, new_h), interpolation=cv2.INTER_AREA)
        h, w = new_h, new_w
    
    # STRATEGY 1: Focus on center 70% of image (clothing is usually centered)
    center_h_start = int(h * 0.15)
    center_h_end = int(h * 0.85)
    center_w_start = int(w * 0.15)
    center_w_end = int(w * 0.85)
    center_region = img_array[center_h_start:center_h_end, center_w_start:center_w_end]
    center_arr = center_region.reshape(-1, 3).astype(np.float32)
    
    # Filter center region pixels
    brightness = center_arr.mean(axis=1)
    saturation = center_arr.max(axis=1) - center_arr.min(axis=1)
    
    # Remove background-like pixels from center
    # Keep pixels that are not too bright (white background), not too dark (shadows), and have some color
    valid_mask = (brightness > 25) & (brightness < 235) & (saturation > 20)
    
    if valid_mask.sum() > 200:
        filtered_arr = center_arr[valid_mask]
    else:
        # If too many filtered, relax constraints slightly
        valid_mask = (brightness > 20) & (brightness < 240) & (saturation > 15)
        filtered_arr = center_arr[valid_mask] if valid_mask.sum() > 100 else center_arr
    
    if len(filtered_arr) < 100:
        # Fallback: use entire center region
        filtered_arr = center_arr
    
    # STRATEGY 2: Use K-means to find dominant color clusters
    # Use more clusters to find the actual clothing color
    n_clusters = min(6, max(2, len(filtered_arr) // 150))
    if n_clusters < 1:
        n_clusters = 1
    
    try:
        kmeans = KMeans(n_clusters=n_clusters, random_state=42, n_init=10, max_iter=300)
        kmeans.fit(filtered_arr)
        
        centers = kmeans.cluster_centers_
        labels = kmeans.labels_
        cluster_counts = Counter(labels)
        
        # Analyze all clusters, not just top 3
        all_clusters = cluster_counts.most_common(n_clusters)
        
        best_cluster = None
        best_score = -1
        
        for cluster_idx, count in all_clusters:
            r, g, b = centers[cluster_idx]
            r = max(0, min(255, int(r)))
            g = max(0, min(255, int(g)))
            b = max(0, min(255, int(b)))
            
            # Calculate color properties
            brightness = (r + g + b) / 3
            max_val = max(r, g, b)
            min_val = min(r, g, b)
            saturation = (max_val - min_val) / 255.0 if max_val > 0 else 0
            
            # Calculate hue to identify color family
            delta = max_val - min_val
            if delta == 0:
                hue_score = 0  # Gray
            else:
                if max_val == r:
                    hue = ((g - b) / delta) % 6
                elif max_val == g:
                    hue = (b - r) / delta + 2
                else:
                    hue = (r - g) / delta + 4
                hue = hue * 60  # Convert to degrees
            
            # Scoring system: prefer colorful, medium brightness clothing
            # Brightness score: best at 80-180 (clothing range)
            if 80 <= brightness <= 180:
                brightness_score = 1.0
            elif brightness < 80:
                brightness_score = brightness / 80.0  # Diminish as it gets darker
            else:
                brightness_score = max(0, 1.0 - (brightness - 180) / 75.0)  # Diminish as it gets lighter
            
            # Saturation score: higher is better (more colorful)
            saturation_score = saturation
            
            # Size weight: larger clusters are more important
            size_weight = count / len(filtered_arr)
            
            # Combined score: prioritize saturation (colorfulness) and brightness (clothing range)
            score = (saturation_score * 0.6 + brightness_score * 0.4) * (1 + size_weight * 0.3)
            
            if score > best_score:
                best_score = score
                best_cluster = cluster_idx
        
        if best_cluster is not None:
            dominant_rgb = centers[best_cluster].astype(int)
        else:
            # Fallback to largest cluster
            dominant_rgb = centers[all_clusters[0][0]].astype(int)
        
        dominant_rgb = np.clip(dominant_rgb, 0, 255)
        
    except Exception as e:
        # Fallback: use median color of filtered pixels
        dominant_rgb = np.median(filtered_arr, axis=0).astype(int)
        dominant_rgb = np.clip(dominant_rgb, 0, 255)
    
    # Convert RGB to color name and return ONLY the color name
    r, g, b = int(dominant_rgb[0]), int(dominant_rgb[1]), int(dominant_rgb[2])
    color_name = rgb_to_color_name(r, g, b)
    
    return color_name  # Returns ONLY color name, NO RGB codes