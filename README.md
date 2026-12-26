# Ideal Utilities

English | [日本語](README.ja.md)

A Minecraft mod that adds 13 wearables and tools based on the P-items from the *Gakuen iDOLM@STER* 1st single song cards. Towels, earphones and other wearables also show on your body.

> This is an unofficial fan work, not affiliated with the rights holders.

## Requirements

| | Version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.268 or later |
| [Curios API](https://www.curseforge.com/minecraft/mc-mods/curios) | 9.6.1+1.21.1 or later (required) |

## Items

There are no recipes. Items turn up now and then in structure chests, or when you brush suspicious sand or gravel. They are also in the creative tab "Ideal Utilities".

| Item | Slot | Effect | Where to find it |
|---|---|---|---|
| Towel That Fights with Me | necklace | Speed +10%, jump about 1.25 → about 1.54 blocks | village houses (plains, desert, savanna, snowy, taiga), mineshafts |
| Earphones That Shield Me | head | Blocks one projectile hit, then 30 s recharge | ancient cities |
| Earrings of Inner Light | head | Night Vision while worn | buried treasure, big ocean ruins chests, ocean ruin suspicious gravel (archaeology) |
| Arcade Prize | charm | Looting +1, Fortune +1 | trial chamber vaults (normal & ominous), woodland mansions |
| True-to-Self Lady Lipstick | charm | Villager & wandering trader trades like Hero of the Village I | desert & plains village houses, woodland mansions |
| Pig Dream Piggy Bank | block | Stores up to 1395 XP points (level 30 equivalent); keeps them when broken | village houses (5 kinds), buried treasure |
| Detour Research Notebook | — | 16×16 drawing with 16 dye colors + transparent, 16 pages. Copy a page onto paper to hang in an item frame | cartographer houses, stronghold libraries, trail ruins (rare suspicious gravel) |
| Life Log to the Dream | — | Records first spawn, deaths and beds; right-click to view | shipwreck map chests, stronghold libraries |
| Secret Training Cardigan | body | Picked-up XP orbs ×1.5 | shepherd houses, snowy village houses |
| Ever-Rolling Source of Energy | charm | Max hunger and saturation 24 (12 icons) | village houses (5 kinds), shipwreck supply chests |
| A New Me | — (sword) | Better than netherite: 9 damage, 1.6 attack speed, 2500 durability, 22 enchantability; fire-proof; repair with netherite ingots. No enchantment count/combination limits at the anvil, cost capped at 39 | end cities, bastion treasure rooms, ancient cities |
| Everyday Belongings | belt | 5-slot pouch, opens with B | shipwreck supply chests, mineshafts, desert pyramids |
| The Me Who Deserves It | — | Sound wave on right-click (range 32 blocks, cooldown 5 s). The mob it hits targets you (no damage, works on bosses) | pillager outposts, woodland mansions, ancient cities |

- Effect values are still being tuned and may change.
- You cannot wear two of the same item.
- Drop chances are listed in [SPEC.md](SPEC.md), section 5.2 (Japanese), and can be changed with a data pack.
- Getting each item for the first time earns an advancement.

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

## Development

```sh
./gradlew build       # builds the jar into build/libs/
./gradlew runClient   # starts the development client
```

See [SPEC.md](SPEC.md) for the specification and [PARTS.md](PARTS.md) for the file list (both Japanese).

## License

- Source code: [Mozilla Public License 2.0](LICENSE)
- Item names, motifs, and textures based on them are fan work derived from *Gakuen iDOLM@STER*; all rights to the original work belong to its rights holders. Not official.
