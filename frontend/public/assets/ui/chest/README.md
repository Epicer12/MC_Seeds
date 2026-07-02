# Chest loot picker assets

## Uploaded files

| File | Native size | UI role |
|------|-------------|---------|
| `chest_background.png` | **1250×483** | Full-width chest row background |
| `slot.png` | **1920×1920** source art | Scaled to ~**139×139** px when bg is full width (1250÷9 per slot) |
| `slot_highlighted.png` | same as slot | Selected slot highlight |

## Layout math (implemented in `src/lib/chestLayout.ts`)

- 9 columns × 3 rows, **square** slots
- Slot display size: `(1250 − 200) / 9 ≈ 116.67 px` with **100 px padding** left & right
- Grid: **1050×350 px**, centered horizontally and vertically on the background
- The 1920×1920 slot PNG is **not** shown at native resolution — CSS scales it to fit each grid cell
