"""Generate the Ideal Utilities advancements (one tab: a root + one per item).

Every advancement is granted when the item is obtained (minecraft:inventory_changed). The root is
granted by any of the 13 items, so the tab appears with the first find. Titles are Japanese phrases
(ja_jp) with English translations (en_us); descriptions are 「<item name>」を手に入れる / Obtain <item name>.

Output: src/main/resources/data/idealutilities/advancement/{root,<id>}.json
        lang keys advancements.idealutilities.<root|id>.{title,description} in ja_jp / en_us
          (added or updated; other keys are left alone)
Usage : python3 tools/data/gen_advancements.py
"""
import json
import os

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
RES = os.path.join(ROOT, "src/main/resources")
NS = "idealutilities"
BACKGROUND = "minecraft:textures/block/pink_concrete_powder.png"

# SPEC §3 order: (item id, Japanese title, English title)
ADVANCEMENTS = [
    ("towel_that_fights_with_me", "信じて進むだけ", "Just believe and go."),
    ("earphones_that_shield_me", "あのね。", "Hey, listen."),
    ("earrings_of_inner_light", "自分らしいニュアンスで", "In my own nuance."),
    ("arcade_prize", "これからの私もよろしくね", "Future me, please too."),
    ("true_to_self_lady_lipstick", "自由型のいい子は好き放題", "A free good kid runs wild."),
    ("pig_dream_piggy_bank", "ご褒美は…目を閉じて？", "Reward? Close your eyes."),
    ("detour_research_notebook", "くずれて　ふれて　ふるえて", "Crumble, touch, tremble."),
    ("life_log_to_the_dream", "澄み渡った空に", "Into the clear sky."),
    ("secret_training_cardigan", "世界で一つ響かせたい", "One sound for the world."),
    ("ever_rolling_source_of_energy", "無邪気に駆け抜ければ", "Run on innocently."),
    ("a_new_me", "ひとりきりの部屋で", "Alone in my room."),
    ("everyday_belongings", "ミチハツヅキ　アスヲシルノ", "The path goes on—I know tomorrow."),
    ("the_me_who_deserves_it", "ずっと先もこの声が届くまで", "Until this voice reaches far ahead."),
]

ROOT_TEXT = {
    "ja_jp": ("Ideal Utilities", "Pアイテムをどれか1つ手に入れる"),
    "en_us": ("Ideal Utilities", "Obtain any of the P-items"),
}


def key(name, part):
    return f"advancements.{NS}.{name}.{part}"


def write_json(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as fp:
        json.dump(data, fp, indent=2, ensure_ascii=False)
        fp.write("\n")


def obtained(items):
    return {"trigger": "minecraft:inventory_changed",
            "conditions": {"items": [{"items": items}]}}


def main():
    adv_dir = os.path.join(RES, "data", NS, "advancement")
    all_items = [f"{NS}:{item}" for item, _, _ in ADVANCEMENTS]
    write_json(os.path.join(adv_dir, "root.json"), {
        "criteria": {"obtain_any": obtained(all_items)},
        "display": {
            "icon": {"id": f"{NS}:towel_that_fights_with_me"},
            "title": {"translate": key("root", "title")},
            "description": {"translate": key("root", "description")},
            "background": BACKGROUND,
            "show_toast": True,
            "announce_to_chat": False,
        },
        "requirements": [["obtain_any"]],
    })
    for item, _, _ in ADVANCEMENTS:
        write_json(os.path.join(adv_dir, f"{item}.json"), {
            "parent": f"{NS}:root",
            "criteria": {"obtain": obtained(f"{NS}:{item}")},
            "display": {
                "icon": {"id": f"{NS}:{item}"},
                "title": {"translate": key(item, "title")},
                "description": {"translate": key(item, "description")},
                "frame": "task",
                "show_toast": True,
                "announce_to_chat": True,
            },
            "requirements": [["obtain"]],
        })

    for lang in ("ja_jp", "en_us"):
        path = os.path.join(RES, "assets", NS, "lang", f"{lang}.json")
        with open(path, encoding="utf-8") as fp:
            data = json.load(fp)
        title, desc = ROOT_TEXT[lang]
        data[key("root", "title")] = title
        data[key("root", "description")] = desc
        for item, title_ja, title_en in ADVANCEMENTS:
            adv_title = title_ja if lang == "ja_jp" else title_en
            name = data[f"block.{NS}.{item}"] if item == "pig_dream_piggy_bank" and f"block.{NS}.{item}" in data \
                else data[f"item.{NS}.{item}"]
            data[key(item, "title")] = adv_title
            data[key(item, "description")] = f"「{name}」を手に入れる" if lang == "ja_jp" else f"Obtain {name}"
        with open(path, "w", encoding="utf-8") as fp:
            json.dump(data, fp, indent=2, ensure_ascii=False)
            fp.write("\n")
    print(f"wrote {len(ADVANCEMENTS) + 1} advancements and lang keys")


if __name__ == "__main__":
    main()
