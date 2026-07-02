# Item icon overrides (optional)

Most icons load from [assets.mcasset.cloud](https://assets.mcasset.cloud/) (1.17.1). Add PNGs here for custom sprites or offline use.

## Naming = catalog item id

Filenames match **catalog ids** (loot JSON + loot-function variants), not always the raw `minecraft:` id:

| File | Used for |
|------|----------|
| `map.png` | Empty **Map** (shipwreck map pool 2) |
| `buried_treasure_map.png` | **Buried Treasure Map** (`exploration_map` on map) |
| `book.png` | Plain **Book** |
| `enchanted_book.png` | **Enchanted Book** (`enchant_randomly` on book) |

Other examples: `leather_helmet.png`, `diamond.png`, `sand.png`

Rules:

- Lowercase `snake_case`, **PNG only**, **32×32** recommended
- Do **not** use one file for multiple catalog ids

## Normalize uploads

```bash
python scripts/normalize-item-icons.py
```

Edit `RENAME_MAP` in that script for non-standard source filenames.

## Load order

1. `/assets/items/{catalog_item_id}.png`
2. CDN (with texture aliases, e.g. `filled_map` for buried treasure map)
3. Letter placeholder
