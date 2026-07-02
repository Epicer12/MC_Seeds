# Structure icons

Icons for the structure dropdown. Filename = platform id + `.png` (lowercase `snake_case`).

## Uploaded — canonical names

These match the API and work as-is:

- `desert_pyramid.png`
- `jungle_pyramid.png`
- `swamp_hut.png`
- `ocean_monument.png`
- `woodland_mansion.png`
- `buried_treasure.png`
- `pillager_outpost.png`
- `igloo.png`
- `shipwreck.png`
- `ocean_ruin.png`
- `mineshaft.png`
- `stronghold.png`
- `ruined_portal_nether.png`
- `end_city.png`
- `fortress.png`
- `nether_fossil.png`

## Uploaded — please rename (optional but cleaner)

| Current file | Rename to |
|--------------|-----------|
| `bastion_remenant.png` | `bastion_remnant.png` (either works — UI tries both) |
| `Overworld_Portal_1.png` | `ruined_portal.png` |

The UI tries **both** filenames automatically (`bastion_remnant.png` then `bastion_remenant.png`).

## Not in platform (ignored unless we add support)

- `Monster_Room.png` — not a searchable structure type today

## Still missing (dropdown shows text fallback)

- `village.png`

Suggested size: **32×32** or **48×48** px.
