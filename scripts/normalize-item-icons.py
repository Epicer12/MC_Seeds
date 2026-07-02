#!/usr/bin/env python3
"""Normalize loot item icons: correct filenames, PNG only, 32x32 pixel art."""

from __future__ import annotations

import os
import shutil
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ITEMS_DIR = ROOT / "frontend" / "public" / "assets" / "items"
TARGET_SIZE = 32

# source filename -> catalog item id (snake_case, matches loot JSON / ItemIcon lookup)
RENAME_MAP: list[tuple[str, str]] = [
    ("buried_treasure_map.png", "buried_treasure_map"),
    ("map.png", "map"),
    ("book.png", "book"),
    ("book.webp", "book"),
    ("enchanted_book.png", "enchanted_book"),
    ("enchanted_book.gif", "enchanted_book"),
    ("enchanted_golden_apple.gif", "enchanted_golden_apple"),
    ("golden_apple.png", "golden_apple"),
    ("gold_block.png", "gold_block"),
    ("leather_boots.png", "leather_boots"),
    ("leather_cap.png", "leather_helmet"),
    ("leather_pants.png", "leather_leggings"),
    ("leather_tunic.webp", "leather_chestplate"),
    ("light_weighted_pressure_plate.png", "light_weighted_pressure_plate"),
    ("obsidian.png", "obsidian"),
    ("pumpkin.png", "pumpkin"),
    ("sand.png", "sand"),
    ("tnt.png", "tnt"),
]


def load_image(path: Path) -> Image.Image:
    with Image.open(path) as im:
        if getattr(im, "n_frames", 1) > 1:
            im.seek(0)
        return im.convert("RGBA")


def normalize(im: Image.Image) -> Image.Image:
    if im.size == (TARGET_SIZE, TARGET_SIZE):
        return im
    return im.resize((TARGET_SIZE, TARGET_SIZE), Image.Resampling.NEAREST)


def main() -> None:
    if not ITEMS_DIR.is_dir():
        raise SystemExit(f"Missing items dir: {ITEMS_DIR}")

    staging = ITEMS_DIR / "_staging"
    if staging.exists():
        shutil.rmtree(staging)
    staging.mkdir()

    written: dict[str, Path] = {}
    skipped: list[str] = []

    for source_name, item_id in RENAME_MAP:
        source = ITEMS_DIR / source_name
        if not source.is_file():
            skipped.append(f"missing source: {source_name}")
            continue
        if item_id in written:
            skipped.append(f"duplicate target skipped: {source_name} -> {item_id}.png")
            continue

        im = normalize(load_image(source))
        dest = staging / f"{item_id}.png"
        im.save(dest, format="PNG", optimize=True)
        written[item_id] = dest
        print(f"  {source_name} -> {item_id}.png ({im.size[0]}x{im.size[1]})")

    # Remove old image/gif/webp files (keep README, .gitkeep)
    removed: list[str] = []
    for entry in ITEMS_DIR.iterdir():
        if not entry.is_file():
            continue
        if entry.suffix.lower() in {".png", ".gif", ".webp", ".jpg", ".jpeg"}:
            entry.unlink()
            removed.append(entry.name)
        if entry.name == "_staging":
            pass

    for item_id, staged in written.items():
        shutil.move(str(staged), str(ITEMS_DIR / f"{item_id}.png"))

    if staging.exists():
        staging.rmdir()

    print(f"\nWrote {len(written)} icons at {TARGET_SIZE}x{TARGET_SIZE} PNG.")
    if removed:
        print(f"Removed {len(removed)} old file(s).")
    if skipped:
        print("Skipped:")
        for line in skipped:
            print(f"  - {line}")


if __name__ == "__main__":
    main()
