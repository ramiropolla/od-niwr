#!/usr/bin/env python3
import json
import multiprocessing
import os
import re
import subprocess
import sys
from PIL import Image, PngImagePlugin

script_dir = os.path.dirname(os.path.abspath(__file__))
js_path = os.path.join(script_dir, "od_niwr.js")
out_dir = os.path.join(script_dir, "png")

with open(js_path, "r") as f:
    content = f.read().strip()

content = re.sub(r"^const od_niwr\s*=\s*", "", content).rstrip(";")
data = json.loads(content)

os.makedirs(out_dir, exist_ok=True)

for i, entry in enumerate(data):
    date   = entry["date"]
    fbid   = entry["fbid"]
    title  = entry["title"]
    colors = entry["data"]

    rows = len(colors)
    cols = len(colors[0])

    img = Image.new("P", (cols, rows))

    palette = []
    pixels = []
    color_index = {}
    for row in colors:
        for hex_color in row:
            if hex_color not in color_index:
                color_index[hex_color] = len(palette) // 3
                r = int(hex_color[1:3], 16)
                g = int(hex_color[3:5], 16)
                b = int(hex_color[5:7], 16)
                palette.extend([r, g, b])
            pixels.append(color_index[hex_color])

    palette += [0] * (768 - len(palette))
    img.putpalette(palette)
    img.putdata(pixels)

    info = PngImagePlugin.PngInfo()
    info.add_itxt("Title",         title)
    info.add_itxt("Author",        "Od Niwr (Lloyd Newell)")
    info.add_itxt("Creation Time", date)
    info.add_itxt("Source",        f"https://www.facebook.com/photo/?fbid={fbid}")

    filename = date.replace(" ", "_").replace(":", "").replace("-", "") + ".png"
    out_path = os.path.join(out_dir, filename)
    img = img.resize((560, 560), Image.Resampling.NEAREST)
    img.save(out_path, "PNG", pnginfo=info, compress_level=9, optimize=True)

    if (i + 1) % 100 == 0 or (i + 1) == len(data):
        print(f"{i + 1}/{len(data)}", end="\r", flush=True)

print(f"\nDone. {len(data)} PNGs written to {out_dir}/")

png_files = [os.path.join(out_dir, f) for f in os.listdir(out_dir) if f.endswith(".png")]
ncpu = multiprocessing.cpu_count()
print(f"Optimizing with optipng using {ncpu} parallel jobs...")
subprocess.run(
    ["xargs", "-P", str(ncpu), "-n", "1", "optipng", "-o7", "-quiet"],
    input="\n".join(png_files),
    text=True,
    check=True,
)
print("Optimization done.")
