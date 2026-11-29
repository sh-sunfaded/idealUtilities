"""Generate the loot data (chests + archaeology) from one table.

The table below is the source of truth for where each item is found and how likely it is. The chance is
"the probability that one roll of that loot table contains one of this item" (all provisional / 仮).
Edit it here and re-run; the JSON files are overwritten.

Output (src/main/resources/data/):
  idealutilities/loot_table/inject/<id>.json          one pool, one entry, minecraft:random_chance
  idealutilities/loot_modifiers/chests/<id>.json      neoforge:add_table + neoforge:loot_table_id
  idealutilities/loot_modifiers/archaeology/<id>.json idealutilities:replace_with_chance
  neoforge/loot_modifiers/global_loot_modifiers.json  the list of the modifiers above

Usage: python3 tools/data/gen_loot.py [--table]   (--table prints the markdown tables for the docs)
"""
import json
import os
import sys

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
DATA = os.path.join(ROOT, "src/main/resources/data")
NS = "idealutilities"

HOUSES = [f"chests/village/village_{v}_house" for v in ("plains", "desert", "savanna", "snowy", "taiga")]

# id: (chance, [chest loot tables], [archaeology loot tables])   -- all IDs in the minecraft namespace
LOOT = {
    "towel_that_fights_with_me": (0.05, HOUSES + ["chests/abandoned_mineshaft"], []),
    "earphones_that_shield_me": (0.03, ["chests/ancient_city"], []),
    "earrings_of_inner_light": (0.05, ["chests/buried_treasure", "chests/underwater_ruin_big"],
                                ["archaeology/ocean_ruin_warm", "archaeology/ocean_ruin_cold"]),
    "arcade_prize": (0.04, ["chests/trial_chambers/reward", "chests/trial_chambers/reward_ominous",
                            "chests/woodland_mansion"], []),
    "true_to_self_lady_lipstick": (0.05, ["chests/village/village_desert_house",
                                          "chests/village/village_plains_house", "chests/woodland_mansion"], []),
    "pig_dream_piggy_bank": (0.06, HOUSES + ["chests/buried_treasure"], []),
    "detour_research_notebook": (0.05, ["chests/village/village_cartographer", "chests/stronghold_library"],
                                 ["archaeology/trail_ruins_rare"]),
    "life_log_to_the_dream": (0.05, ["chests/shipwreck_map", "chests/stronghold_library"], []),
    "secret_training_cardigan": (0.06, ["chests/village/village_shepherd", "chests/village/village_snowy_house"], []),
    "ever_rolling_source_of_energy": (0.06, HOUSES + ["chests/shipwreck_supply"], []),
    "a_new_me": (0.02, ["chests/end_city_treasure", "chests/bastion_treasure", "chests/ancient_city"], []),
    "everyday_belongings": (0.05, ["chests/shipwreck_supply", "chests/abandoned_mineshaft",
                                   "chests/desert_pyramid"], []),
    "the_me_who_deserves_it": (0.03, ["chests/pillager_outpost", "chests/woodland_mansion",
                                      "chests/ancient_city"], []),
}


def table_condition(tables):
    terms = [{"condition": "neoforge:loot_table_id", "loot_table_id": f"minecraft:{t}"} for t in tables]
    return terms[0] if len(terms) == 1 else {"condition": "minecraft:any_of", "terms": terms}


def write(path, data):
    path = os.path.join(DATA, path)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as fp:
        json.dump(data, fp, indent=2)
        fp.write("\n")


def main():
    entries = []
    for item, (chance, chests, archaeology) in LOOT.items():
        if chests:
            write(f"{NS}/loot_table/inject/{item}.json", {
                "type": "minecraft:chest",
                "pools": [{
                    "rolls": 1,
                    "entries": [{"type": "minecraft:item", "name": f"{NS}:{item}"}],
                    "conditions": [{"condition": "minecraft:random_chance", "chance": chance}],
                }],
            })
            write(f"{NS}/loot_modifiers/chests/{item}.json", {
                "type": "neoforge:add_table",
                "conditions": [table_condition(chests)],
                "table": f"{NS}:inject/{item}",
            })
            entries.append(f"{NS}:chests/{item}")
        if archaeology:
            write(f"{NS}/loot_modifiers/archaeology/{item}.json", {
                "type": f"{NS}:replace_with_chance",
                "conditions": [table_condition(archaeology)],
                "item": f"{NS}:{item}",
                "chance": chance,
            })
            entries.append(f"{NS}:archaeology/{item}")
    write("neoforge/loot_modifiers/global_loot_modifiers.json", {"replace": False, "entries": entries})
    print(f"wrote {len(entries)} modifiers")
    if "--table" in sys.argv:
        print_tables()


def print_tables():
    print("| # | id | チェスト | 考古学 | 確率 |")
    print("|---|---|---|---|---|")
    for n, (item, (chance, chests, archaeology)) in enumerate(LOOT.items(), 1):
        c = "、".join(f"`{t}`" for t in chests) or "—"
        a = "、".join(f"`{t}`" for t in archaeology) or "—"
        print(f"| {n} | `{item}` | {c} | {a} | {chance * 100:g}% |")


if __name__ == "__main__":
    main()
