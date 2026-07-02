# UI assets — upload guide

**Base URL in the app:** `/assets/...`

## Status

| Folder | Status |
|--------|--------|
| `ui/chest/` | Done |
| `ui/panels/` | Done (`panel.png`) |
| `structures/` | Done (see `structures/README.md` for renames) |
| `ui/buttons/` | Done — no 9-slice file needed |
| `ui/backgrounds/` | Later |
| `ui/branding/` | Later |
| `items/` | Optional overrides only |

## Quick reference

```
assets/
├── ui/chest/          chest_background.png, slot.png, slot_highlighted.png
├── ui/panels/         panel.png
├── ui/buttons/        button*.png (stretch UI, no nineslice.txt)
├── ui/backgrounds/    (later)
├── ui/branding/       (later)
├── structures/        {structure_id}.png
└── items/             optional {item_id}.png overrides
```

## General rules

- PNG, lowercase `snake_case` filenames
- Pixel art: UI uses `image-rendering: pixelated`
