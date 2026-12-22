# Ideal Utilities

English | [日本語](README.ja.md)

A fan-made Minecraft mod based on the 13 unique P-items of the *Gakuen iDOLM@STER* 1st single song cards. Wearable items go into Curios slots, show on your body, and each has its own effect.

> **Notice**: This is an unofficial fan work, not affiliated with or endorsed by the rights holders of the original work.

## Requirements

| | Version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.268 or later |
| [Curios API](https://www.curseforge.com/minecraft/mc-mods/curios) | 9.6.1+1.21.1 or later (required) |

## How to get

There are no recipes. All 13 items are found now and then in **vanilla structure chests** and by **archaeology** (brushing suspicious sand / gravel). They are also in the creative tab "Ideal Utilities".

| # | Item | Where |
|---|---|---|
| 1 | Towel That Fights with Me | village houses (plains, desert, savanna, snowy, taiga), mineshafts |
| 2 | Earphones That Shield Me | ancient cities |
| 3 | Earrings of Inner Light | buried treasure, big ocean ruins chests, ocean ruin suspicious gravel (archaeology) |
| 4 | Arcade Prize | trial chamber vaults (normal & ominous), woodland mansions |
| 5 | True-to-Self Lady Lipstick | desert & plains village houses, woodland mansions |
| 6 | Pig Dream Piggy Bank | village houses (5 kinds), buried treasure |
| 7 | Detour Research Notebook | cartographer houses, stronghold libraries, trail ruins (rare suspicious gravel) |
| 8 | Life Log to the Dream | shipwreck map chests, stronghold libraries |
| 9 | Secret Training Cardigan | shepherd houses, snowy village houses |
| 10 | Ever-Rolling Source of Energy | village houses (5 kinds), shipwreck supply chests |
| 11 | A New Me | end cities, bastion treasure rooms, ancient cities |
| 12 | Everyday Belongings | shipwreck supply chests, mineshafts, desert pyramids |
| 13 | The Me Who Deserves It | pillager outposts, woodland mansions, ancient cities |

Exact loot tables and chances: [`SPEC.md`](SPEC.md) §5.2; they can be changed with a data pack (`data/idealutilities/loot_table/inject/`, `data/idealutilities/loot_modifiers/`).

## Items

Values marked (provisional) are being tuned.

| # | Item | Slot | Effect |
|---|---|---|---|
| 1 | Towel That Fights with Me | necklace | Speed +10% (provisional), jump about 1.25 → about 1.54 blocks |
| 2 | Earphones That Shield Me | head | Blocks one projectile hit, then 30 s recharge |
| 3 | Earrings of Inner Light | head | Night Vision while worn |
| 4 | Arcade Prize | charm | Looting +1, Fortune +1 |
| 5 | True-to-Self Lady Lipstick | charm | Villager & wandering trader trades like Hero of the Village I (provisional) |
| 6 | Pig Dream Piggy Bank | block | Stores up to 1395 XP points (level 30 equivalent, provisional); keeps them when broken |
| 7 | Detour Research Notebook | — | 16×16 drawing with 16 dye colors + transparent, 16 pages (provisional). Copy a page onto paper to hang in an item frame |
| 8 | Life Log to the Dream | — | Records first spawn, deaths and beds; right-click to view |
| 9 | Secret Training Cardigan | body | Picked-up XP orbs ×1.5 (provisional) |
| 10 | Ever-Rolling Source of Energy | charm | Max hunger and saturation 24 (12 icons) |
| 11 | A New Me | — (sword) | Better than netherite: 9 damage, 1.6 attack speed, 2500 durability, 22 enchantability (provisional); fire-proof; repair with netherite ingots. No enchantment count/combination limits at the anvil, cost capped at 39 |
| 12 | Everyday Belongings | belt | 5-slot pouch, opens with B |
| 13 | The Me Who Deserves It | — | Sound wave on right-click (range 32 blocks, cooldown 5 s, all provisional). The mob it hits targets you (no damage, works on bosses) |

Curios slots: head 2, charm 3, necklace 1, body 1, belt 1. The same item cannot be worn twice.

## Controls

### Pouch (Everyday Belongings)
- Wear it in the belt slot and press **B** (rebindable in settings "Ideal Utilities"), or right-click it while held.
- The pouch itself and shulker boxes cannot be inserted. Contents remain when removed.

### Notebook (Detour Research Notebook)
- Right-click to open the drawing screen. Tools: pen, eraser, fill, eyedropper, undo (Ctrl+Z), clear all.
- Turn pages with the arrows in the title row. Saved on **page turn** and on **✓ (done)**. Esc discards unsaved changes on the current page and closes.
- The item-frame icon (copy this page) uses **1 paper** to create a page item (not needed in creative). Hanging it in an item frame displays it like a map; unpainted parts are transparent. Right-click rotates 90°.

### Piggy bank (Pig Dream Piggy Bank)
- **Right-click**: deposit one level.
- **Sneak + right-click with empty hand**: withdraw up to the next level (empty hand because sneaking with an item in hand cannot operate blocks in vanilla).
- Read the contents with a comparator.

## Advancements

There is an "Ideal Utilities" tab in the advancements screen; one advancement is achieved for **obtaining** each of the 13 items (the tab appears after obtaining the first one).

| # | Advancement | Item |
|---|---|---|
| 1 | Just believe and go | Towel That Fights with Me |
| 2 | Hey, listen | Earphones That Shield Me |
| 3 | In my own nuance | Earrings of Inner Light |
| 4 | Future me, please too | Arcade Prize |
| 5 | A free good kid runs wild | True-to-Self Lady Lipstick |
| 6 | Reward? Close your eyes | Pig Dream Piggy Bank |
| 7 | Crumble, touch, tremble | Detour Research Notebook |
| 8 | Into the clear sky | Life Log to the Dream |
| 9 | One sound for the world | Secret Training Cardigan |
| 10 | Run on innocently | Ever-Rolling Source of Energy |
| 11 | Alone in my room | A New Me |
| 12 | The path goes on, I know tomorrow | Everyday Belongings |
| 13 | Until this voice reaches far ahead | The Me Who Deserves It |

## For developers

```sh
./gradlew build       # build (jar in build/libs/)
./gradlew runClient   # development client
./gradlew runServer   # development server (requires agreeing to run/eula.txt)
```

| Document | Content |
|---|---|
| [`SPEC.md`](SPEC.md) | Canonical specification (progress, effect implementation, completion conditions) |
| [`PARTS.md`](PARTS.md) | List and naming rules for files, textures, models, communication, etc. |
| [`docs/ideal_utilities_spec_v1.toml`](docs/ideal_utilities_spec_v1.toml) | List of numeric values |
| [`docs/MANUAL_CHECK.md`](docs/MANUAL_CHECK.md) | Manual verification procedure |
| `tools/art/` | Texture/model generation scripts (Python) |

## License

- Source code: [Mozilla Public License 2.0](LICENSE)
- Item names, motifs, and textures based on them are fan work derived from *Gakuen iDOLM@STER*; all rights to the original work belong to its rights holders. Not official.
