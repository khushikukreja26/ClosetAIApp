import numpy as np
from sklearn.metrics.pairwise import cosine_similarity

# We only use color NAMES now, no "r,g,b" strings.
try:
    from utils.color_utils import COLOR_NAMES  # when running via main.py with package
except ImportError:
    from color_utils import COLOR_NAMES        # fallback for local tests


def name_to_rgb(name: str):
    """
    Convert a color NAME like 'Red', 'dark blue', 'Beige'
    to an (R, G, B) tuple using COLOR_NAMES.

    If unknown, returns neutral gray so we don't crash.
    """
    if not isinstance(name, str):
        return (128, 128, 128)

    # Normalize a bit: strip & Title Case
    normalized = name.strip().title()

    if normalized in COLOR_NAMES:
        return COLOR_NAMES[normalized]

    # If still not found, just return gray
    return (128, 128, 128)


def color_harmony_score(color1, color2):
    r1, g1, b1 = name_to_rgb(color1)
    r2, g2, b2 = name_to_rgb(color2)

    dist = np.sqrt((r1 - r2) ** 2 + (g1 - g2) ** 2 + (b1 - b2) ** 2)
    # Max distance in RGB space ≈ 441.67 → normalize
    return 1 - (dist / 442)


def compute_compatibility(a, b):
    embA = np.array(a["embedding"]).reshape(1, -1)
    embB = np.array(b["embedding"]).reshape(1, -1)
    return cosine_similarity(embA, embB)[0][0]


def score_outfit(top, bottom, shoes):
    # 1) CLIP embedding compatibility
    compatibility = (
        compute_compatibility(top, bottom)
        + compute_compatibility(top, shoes)
        + compute_compatibility(bottom, shoes)
    ) / 3

    # 2) Color harmony using ONLY color names
    color_score = (
        color_harmony_score(top["color"], bottom["color"])
        + color_harmony_score(top["color"], shoes["color"])
    ) / 2

    # 3) Final weighted score
    final = 0.6 * compatibility + 0.4 * color_score
    return final