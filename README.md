# Ideal Utilities

『学園アイドルマスター』1stシングル曲カードの固有Pアイテム13種をモチーフにした、ファンメイドの Minecraft mod です。タオルやイヤホンなどの装備品は Curios のスロットに着けると体に表示され、それぞれ効果があります。

A fan-made Minecraft mod based on the 13 unique P-items of the *Gakuen iDOLM@STER* 1st single song cards. Wearable items go into Curios slots, show on your body, and each has its own effect.

> **注意 / Notice**: この mod は非公式の二次創作で、原作の権利者・公式とは一切関係ありません。
> This is an unofficial fan work, not affiliated with or endorsed by the rights holders of the original work.

## 動作環境 / Requirements

| | バージョン |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.268 以上 |
| [Curios API](https://www.curseforge.com/minecraft/mc-mods/curios) | 9.6.1+1.21.1 以上(必須) |

## 入手方法 / How to get

レシピはありません。13種すべて、**バニラの構造物のチェスト**と**考古学(怪しい砂・砂利をブラシで掘る)**で、まれに見つかります。クリエイティブタブ「Ideal Utilities」にも並んでいます。
There are no recipes. All 13 items are found now and then in **vanilla structure chests** and by **archaeology** (brushing suspicious sand / gravel). They are also in the creative tab "Ideal Utilities".

| # | アイテム / Item | 見つかる場所 / Where |
|---|---|---|
| 1 | 共に戦うタオル | 村の家(平原・砂漠・サバンナ・雪原・タイガ)、廃坑 / village houses, mineshafts |
| 2 | 自分を守るイヤホン | 古代都市 / ancient cities |
| 3 | 内なる光の耳飾り | 埋もれた宝、海底遺跡(大)のチェスト、暖かい・冷たい海底遺跡の怪しい砂利(考古学) / buried treasure, big ocean ruins, ocean ruin suspicious blocks |
| 4 | ゲーセンの戦利品 | 試練の間の宝物庫(ふつう・不吉)、森の洋館 / trial chamber vaults (normal & ominous), woodland mansions |
| 5 | 等身大のレディリップ | 村の家(砂漠・平原)、森の洋館 / desert & plains village houses, woodland mansions |
| 6 | ピッグドリーム貯金箱 | 村の家(5種)、埋もれた宝 / village houses, buried treasure |
| 7 | みちくさ研究ノート | 村の地図製作者の家、要塞の図書室、旅路の遺跡の怪しい砂利(レア、考古学) / cartographer houses, stronghold libraries, trail ruins (rare suspicious gravel) |
| 8 | 夢へのライフログ | 難破船の地図のチェスト、要塞の図書室 / shipwreck map chests, stronghold libraries |
| 9 | ひみつ特訓カーデ | 村の羊飼いの家、雪原の村の家 / shepherd houses, snowy village houses |
| 10 | 転がり続ける元気の源 | 村の家(5種)、難破船の補給のチェスト / village houses, shipwreck supply chests |
| 11 | 新しい、私 | エンドシティ、砦の遺跡の宝物部屋、古代都市 / end cities, bastion treasure rooms, ancient cities |
| 12 | いつもの持ち物 | 難破船の補給のチェスト、廃坑、砂漠の寺院 / shipwreck supply chests, mineshafts, desert pyramids |
| 13 | ふさわしい、私 | ピリジャーの前哨基地、森の洋館、古代都市 / pillager outposts, woodland mansions, ancient cities |

確率や対象のルートテーブルは [`SPEC.md`](SPEC.md) §5.2。データパックで変えられます(`data/idealutilities/loot_table/inject/`、`data/idealutilities/loot_modifiers/`)。
Exact loot tables and chances: SPEC.md §5.2; they can be changed with a data pack.

## アイテム一覧 / Items

数値の「(仮)」は調整中の値です。/ Values marked (仮) are provisional.

| # | アイテム / Item | スロット / Slot | 効果 / Effect |
|---|---|---|---|
| 1 | 共に戦うタオル / Towel That Fights with Me | necklace | 移動速度 +10%(仮)、ジャンプの高さ 約1.25 → 約1.54 ブロック / Speed +10%, jump about 1.54 blocks |
| 2 | 自分を守るイヤホン / Earphones That Shield Me | head | 飛び道具のダメージを1回無効化、その後30秒は無効化しない / Blocks one projectile hit, then 30 s recharge |
| 3 | 内なる光の耳飾り / Earrings of Inner Light | head | 装備中ずっと暗視 / Night Vision while worn |
| 4 | ゲーセンの戦利品 / Arcade Prize | charm | ドロップ増加 +1・幸運 +1 / Looting +1, Fortune +1 |
| 5 | 等身大のレディリップ / True-to-Self Lady Lipstick | charm | 村人・行商人の取引が村の英雄 I 相当に安くなる(仮)/ Trade discount like Hero of the Village I |
| 6 | ピッグドリーム貯金箱 / Pig Dream Piggy Bank | ブロック | 経験値を最大 1395 ポイント(レベル30相当、仮)まで貯める。壊しても中身は残る / Stores up to 1395 XP points; keeps them when broken |
| 7 | みちくさ研究ノート / Detour Research Notebook | — | 16×16・染料16色+透明のお絵かき、16ページ(仮)。ページを紙に写して額縁に飾れる / 16×16 drawing, 16 pages; copy a page to hang in an item frame |
| 8 | 夢へのライフログ / Life Log to the Dream | — | はじまりの地点・死亡・就寝の場所を記録し、右クリックで一覧 / Records first spawn, deaths and beds; right-click to view |
| 9 | ひみつ特訓カーデ / Secret Training Cardigan | body | 拾った経験値オーブの量が 1.5 倍(仮)/ Picked-up XP ×1.5 |
| 10 | 転がり続ける元気の源 / Ever-Rolling Source of Energy | charm | 満腹度・隠し満腹度の上限が 24 になる(アイコン12個)/ Max hunger and saturation 24 |
| 11 | 新しい、私 / A New Me | — (剣 / sword) | ネザライトの剣の上位互換: 攻撃力 9・攻撃速度 1.6・耐久 2500・エンチャント力 22(仮)、溶岩・火で燃えない、修理はネザライトインゴット。金床でエンチャントの数・組み合わせの制限なし、費用は最大 39 で上がらない / Better than netherite (9 damage, 2500 durability, fire-proof); no enchantment limits at the anvil, cost capped at 39 |
| 12 | いつもの持ち物 / Everyday Belongings | belt | 5マスの持ち物入れ。B キーで開く / 5-slot pouch, opens with B |
| 13 | ふさわしい、私 / The Me Who Deserves It | — | 右クリックで音の弾(射程 32 ブロック、クールタイム 5 秒、すべて仮)。当たったモブがこちらを狙う(ダメージなし、ボスにも効く)/ Sound wave: the mob it hits comes after you (no damage) |

Curios のスロット数: head 2・charm 3・necklace 1・body 1・belt 1。同じアイテムは2つ装備できません。
Curios slots: head 2, charm 3, necklace 1, body 1, belt 1. The same item cannot be worn twice.

## 操作 / Controls

### いつもの持ち物(ポーチ)/ Pouch
- belt スロットに装備して **B キー**で開く(キーは設定の「Ideal Utilities」で変更可)。手に持って右クリックでも開ける。
- ポーチ自身とシュルカーボックスは入れられない。外しても中身は残る。
- Wear it in the belt slot and press **B** (rebindable), or right-click it while held.

### みちくさ研究ノート / Notebook
- 右クリックでお絵かき画面。道具: ペン・消しゴム・塗りつぶし・スポイト・元に戻す(Ctrl+Z)・全部消す。
- タイトル行の矢印でページをめくる。**ページをめくったとき**と **✓(完了)**で保存。Esc は今のページの保存していない分を捨てて閉じる。
- 額縁のアイコン(このページを写す)で、**紙1枚**を使ってページのアイテムを作る(クリエイティブは不要)。額縁に入れると地図のように飾れて、塗っていない部分は透明。右クリックで 90° ずつ回る。
- Right-click to draw. Pages are saved when turned and on ✓. The frame icon copies the page onto an item (costs 1 paper) that you can hang in an item frame.

### ピッグドリーム貯金箱 / Piggy bank
- **右クリック**: 1レベル分を預ける。
- **しゃがみ + 素手で右クリック**: 次のレベルまで引き出す(手に物を持ってしゃがむとバニラの仕様でブロックを操作できないため、素手で)。
- コンパレーターで中身の量を読める。
- Right-click to deposit one level; sneak + right-click with an empty hand to withdraw.

## 実績 / Advancements

進捗の画面にタブ「Ideal Utilities」があり、13種それぞれを**手に入れたとき**に実績を達成します(タブは最初の1つを手に入れたときに出ます)。
An "Ideal Utilities" advancement tab: one advancement for obtaining each of the 13 items.

| # | 実績 | Advancement | アイテム / Item |
|---|---|---|---|
| 1 | 信じて進むだけ | Just believe and go. | 共に戦うタオル |
| 2 | あのね。 | Hey, listen. | 自分を守るイヤホン |
| 3 | 自分らしいニュアンスで | In my own nuance. | 内なる光の耳飾り |
| 4 | これからの私もよろしくね | Future me, please too. | ゲーセンの戦利品 |
| 5 | 自由型のいい子は好き放題 | A free good kid runs wild. | 等身大のレディリップ |
| 6 | ご褒美は…目を閉じて？ | Reward? Close your eyes. | ピッグドリーム貯金箱 |
| 7 | くずれて　ふれて　ふるえて | Crumble, touch, tremble. | みちくさ研究ノート |
| 8 | 澄み渡った空に | Into the clear sky. | 夢へのライフログ |
| 9 | 世界で一つ響かせたい | One sound for the world. | ひみつ特訓カーデ |
| 10 | 無邪気に駆け抜ければ | Run on innocently. | 転がり続ける元気の源 |
| 11 | ひとりきりの部屋で | Alone in my room. | 新しい、私 |
| 12 | ミチハツヅキ　アスヲシルノ | The path goes on—I know tomorrow. | いつもの持ち物 |
| 13 | ずっと先もこの声が届くまで | Until this voice reaches far ahead. | ふさわしい、私 |

## 開発者向け / For developers

```sh
./gradlew build       # ビルド(build/libs/ に jar)
./gradlew runClient   # 開発用クライアント
./gradlew runServer   # 開発用サーバー(run/eula.txt の同意が必要)
```

| 文書 | 内容 |
|---|---|
| [`SPEC.md`](SPEC.md) | 仕様の正本(進捗・効果の実装・完了条件) |
| [`PARTS.md`](PARTS.md) | ファイル・テクスチャ・モデル・通信などの一覧と命名規則 |
| [`docs/ideal_utilities_spec_v1.toml`](docs/ideal_utilities_spec_v1.toml) | 数値の一覧 |
| [`docs/MANUAL_CHECK.md`](docs/MANUAL_CHECK.md) | 手で確認する手順書 |
| `tools/art/` | テクスチャ・モデルの生成スクリプト(Python) |

## ライセンス / License

- ソースコード: [Mozilla Public License 2.0](LICENSE)
- アイテム名・モチーフ・それをもとにしたテクスチャなどは『学園アイドルマスター』の二次創作であり、原作に関する権利は原作の権利者に帰属します。公式とは関係ありません。
- Source code: MPL 2.0. Item names, motifs and the textures based on them are fan work derived from *Gakuen iDOLM@STER*; all rights to the original work belong to its rights holders. Not official.
