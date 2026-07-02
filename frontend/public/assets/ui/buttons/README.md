# Button assets

Custom skins for **Start search** and secondary buttons.

## You do NOT need a 9-slice file

**Skip `button.nineslice.txt` entirely.** The UI will stretch your PNGs to fit each button (`background-size: 100% 100%` with pixelated rendering). That works fine for most Minecraft-style button textures.

Only if stretching looks wrong later would we add 9-slice support — not required now.

## Filenames (uploaded)

| File | Purpose |
|------|---------|
| `button.png` | Default button |
| `button_hover.png` | Hover |
| `button_pressed.png` | Pressed / active |
| `button_disabled.png` | Disabled |
| `button_primary.png` | Green “Start search” |
| `button_primary_hover.png` | Primary hover |

Suggested size: about **200×20** px (any similar wide rectangle is fine).

If a file is missing, CSS `.mc-button` fallback is used for that state.
