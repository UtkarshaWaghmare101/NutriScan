import math
from PIL import Image, ImageDraw

def render_option_1(size=1024):
    scale = 4
    dim = size * scale
    img = Image.new("RGBA", (dim, dim), (14, 18, 27, 255)) # Dark Graphite #0E121B
    draw = ImageDraw.Draw(img)
    cx, cy = dim // 2, dim // 2
    neon = (0, 230, 118, 255) # Electric Emerald

    # Apple-grade Leaf Lens: Smooth mathematical droplet
    pts = []
    for deg in range(360):
        rad = math.radians(deg)
        mod = 1.0 + 0.35 * math.sin(rad - math.pi/4) - 0.10 * math.cos(2 * rad)
        r = (dim * 0.35) * mod
        pts.append((cx + r * math.cos(rad), cy + r * math.sin(rad) - (dim * 0.03)))
    draw.polygon(pts, fill=neon)

    # Core knockout circle
    cr = int(dim * 0.18)
    oy = cy - int(dim * 0.03)
    draw.ellipse([cx - cr, oy - cr, cx + cr, oy + cr], fill=(14, 18, 27, 255))

    # Center focus point
    fr = int(dim * 0.065)
    draw.ellipse([cx - fr, oy - fr, cx + fr, oy + fr], fill=neon)

    return img.resize((size, size), Image.Resampling.LANCZOS)

def render_option_2(size=1024):
    # Apple Health / Modern biometric scan silhouette
    scale = 4
    dim = size * scale
    img = Image.new("RGBA", (dim, dim), (11, 15, 23, 255)) # Pure Deep Obsidian
    draw = ImageDraw.Draw(img)
    cx, cy = dim // 2, dim // 2
    neon = (16, 185, 129, 255) # Modern Jade Green #10B981

    # Thick bold continuous geometric ring
    r_out = int(dim * 0.36)
    r_in = int(dim * 0.24)
    draw.ellipse([cx - r_out, cy - r_out, cx + r_out, cy + r_out], fill=neon)
    draw.ellipse([cx - r_in, cy - r_in, cx + r_in, cy + r_in], fill=(11, 15, 23, 255))

    # Dynamic 45-degree scanner laser bar crossing smoothly
    bar_w = int(dim * 0.06)
    length = int(dim * 0.42)
    # Tilted bar
    cos45 = math.cos(math.pi/4)
    sin45 = math.sin(math.pi/4)
    
    # Draw central organic leaf cusp inside the ring
    leaf_pts = []
    for deg in range(360):
        rad = math.radians(deg)
        mod = 0.5 + 0.45 * math.sin(rad - math.pi/4)
        r = (dim * 0.16) * max(0.1, mod)
        leaf_pts.append((cx + r * math.cos(rad), cy + r * math.sin(rad)))
    draw.polygon(leaf_pts, fill=neon)

    return img.resize((size, size), Image.Resampling.LANCZOS)

def render_option_3(size=1024):
    # Apple Fitness inspired: Ultra bold dual-curve interlocking badge
    scale = 4
    dim = size * scale
    img = Image.new("RGBA", (dim, dim), (16, 20, 24, 255)) # Titanium Black
    draw = ImageDraw.Draw(img)
    cx, cy = dim // 2, dim // 2
    accent = (52, 211, 153, 255) # Clean Mint

    # A single bold, sweeping geometric organic curve
    w = int(dim * 0.09)
    r = int(dim * 0.28)
    
    # Draw smooth arc capsule
    draw.arc([cx - r, cy - r, cx + r, cy + r], start=30, end=300, fill=accent, width=w)
    
    # Bottom leaf cap
    leaf_r = int(dim * 0.14)
    draw.pieslice([cx + int(dim*0.05), cy + int(dim*0.05), cx + int(dim*0.05) + leaf_r*2, cy + int(dim*0.05) + leaf_r*2], 
                  start=180, end=270, fill=accent)

    # Center focus node
    nr = int(dim * 0.05)
    draw.ellipse([cx - nr, cy - nr, cx + nr, cy + nr], fill=accent)

    return img.resize((size, size), Image.Resampling.LANCZOS)

if __name__ == "__main__":
    render_option_1().save("Planning/Icon_Option_1_AppleLens.png")
    render_option_2().save("Planning/Icon_Option_2_ModernRing.png")
    render_option_3().save("Planning/Icon_Option_3_MintBadge.png")
    print("All 3 Apple-Style options rendered!")
