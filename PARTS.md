# Ideal Utilities — プロトタイプ用パーツ

`src/main/resources/` をそのままリポジトリに重ねればよい構成。

## 中身

| 種類 | パス | 内容 |
|---|---|---|
| アイテムテクスチャ | `assets/idealutilities/textures/item/*.png` | 16×16 手描き13枚(ファイル名 = ID) |
| アイテムモデル | `assets/idealutilities/models/item/*.json` | 13個。剣は `item/handheld`、他は `item/generated` |
| ブロックモデル | `assets/idealutilities/models/block/pig_dream_piggy_bank.json` | 豚の貯金箱。胴(芯+1pxの板4枚で段差の丸み)・鼻・耳2・緑のリボン・しっぽ・脚4。編集用は `art/models/pig_dream_piggy_bank.bbmodel` |
| ブロックステート | `assets/idealutilities/blockstates/pig_dream_piggy_bank.json` | `facing`(north/east/south/west)で向きを回転 |
| ブロックテクスチャ | `assets/idealutilities/textures/block/pig_dream_piggy_bank.png` | 32×32 アトラス(面ごとに自動配置。上面に投入口と金貨、顔に目・ほお) |
| 身体表示テクスチャ | `assets/idealutilities/textures/models/curios/secret_training_cardigan.png` | 64×32、防具レイヤーと同じ配置(胴・両腕、左腕は右腕の反転)。ミントの陰影・Vネック(透明=下の服が見える)・白い前立てとボタン・ポケット・リブ編みの裾と袖口・袖口の底は開口 |
| 装備品の3Dモデル | `assets/idealutilities/models/curio/<id>.json` | Curios 装備品7種の身体表示用モデル(Java Block/Item 形式)。座標は下の「身体表示モデルの座標」 |
| 装備品の3Dモデルのテクスチャ | `assets/idealutilities/textures/curio/<id>.png` | 7枚、各16×16 |
| ブロックアトラス追加 | `assets/minecraft/atlases/blocks.json` | `textures/curio/` をブロックアトラスに入れる(これが無いと curio モデルのテクスチャが紫黒になる) |
| 画面テクスチャ | `assets/idealutilities/textures/gui/detour_research_notebook.png`, `life_log.png` | 256×256 アトラス。座標は下の「画面テクスチャの座標」 |
| 翻訳 | `assets/idealutilities/lang/ja_jp.json` / `en_us.json` | アイテム・ブロック名、クリエイティブタブ、キー割り当て、各画面の文言、ツールチップ(効果説明 `tooltip.idealutilities.<id>.<n>`、n=1〜2。`client/TooltipHandler` がキーのある分だけ名前の下に灰色で表示)、字幕 |
| 音 | `assets/idealutilities/sounds.json` | 拡声器・貯金箱の音(バニラの音ファイルを参照) |
| Curios スロット割り当て | `data/curios/tags/item/*.json` | head / charm / necklace / body / belt |
| Curios 枠数 | `data/idealutilities/curios/slots/head.json`, `charm.json` | head 2枠、charm 3枠(SET) |
| Curios プレイヤー付与 | `data/idealutilities/curios/entities/players.json` | 使う5スロットをプレイヤーに付与 |
| ドロップ | `data/idealutilities/loot_table/blocks/pig_dream_piggy_bank.json` | 壊すと中身(`idealutilities:stored_xp`)を保ったまま落ちる |
| 採掘ツール | `data/minecraft/tags/block/mineable/pickaxe.json` | 貯金箱はツルハシで速く壊せる |

## リポジトリ直下の制作用ファイル(`src/` の外)

| 種類 | パス | 内容 |
|---|---|---|
| 生成スクリプト | `tools/art/*.py` | Python 3 + Pillow + numpy。`python3 tools/art/<スクリプト>` で再生成 |
| ├ 共通 | `tools/art/mcmodel.py` | 箱モデル定義・UV 自動配置(同じ絵の面は共有)・Java JSON / .bbmodel 書き出し・プレビュー描画 |
| ├ 装備品モデル | `tools/art/gen_curio_models.py` | 7種のモデル・テクスチャ・.bbmodel・プレビュー。引数で ID を絞れる |
| ├ カーディガン | `tools/art/gen_cardigan.py` | 服レイヤーのテクスチャ(`--out DIR` で別の場所へ書き出し) |
| ├ 貯金箱 | `tools/art/gen_piggy_bank.py` | ブロックモデル・テクスチャ・.bbmodel(`--out DIR` 可) |
| ├ 画面 | `tools/art/gen_gui.py` | 2つの GUI アトラス(`--table` で下の座標表を出力) |
| └ ノートのページ | `tools/art/gen_drawing_page.py` | `textures/item/drawing_page.png`(白紙の紙。破片用) |
| Blockbench | `art/models/<id>.bbmodel` | 装備品7種+貯金箱。テクスチャ埋め込み済み。装備品は非表示・書き出し対象外の `_reference_player` グループ(立ったプレイヤーの箱)付き |
| プレビュー | `art/previews/*.png` | 拡大図。`curio_<id>.png`(テクスチャ+単体4方向+プレイヤー装着)、`cardigan.png`、`pig_dream_piggy_bank.png`、`gui_<name>.png`(各スプライトの枠と番号) |

※ `.bbmodel` から Blockbench で書き出すと UV がスクリプトの配置と変わることがある。スクリプトとどちらを正本にするか決めてから編集すること(現状はスクリプトが正本)。

## 身体表示モデルの座標

すべての装備品モデルは **Blockbench 上で立っているプレイヤーに着せた座標**で作ってある。

- 足元が y=0、プレイヤーの中心が x=z=8、顔は北(-Z)向き。**+X がプレイヤーの右手側**。
- 頭 (4,24,4)–(12,32,12)、胴 (4,12,6)–(12,24,10)、右腕 (12,12,6)–(16,24,10)、左腕 (0,12,6)–(4,24,10)。
- **首の点 (8, 24, 8) が head・body 両方の ModelPart の原点**。描画側はここを部位原点に合わせる。
- 1px = 1単位、テクスチャも 1単位 = 1テクセル(バニラ防具と同じ密度)。半透明なし(cutout で描画)。

描画は `client/renderer/curio/CurioModelRenderer.java`(実装済み)。要点:

```java
// ModelEvent.RegisterAdditional で ModelResourceLocation.standalone(idealutilities:curio/<id>) を登録済み
pose.pushPose();
humanoid.body.translateAndRotate(pose);           // 頭の装備品は humanoid.head(親モデルの部位をそのまま使う)
pose.mulPose(Axis.ZP.rotationDegrees(180));       // Blockbench(y上・+x右) → モデル空間(y下)
pose.translate(-0.5, -1.5, -0.5);                 // (8,24,8)/16 を原点へ。BakedModel の頂点は 1/16 済み
// charm は枠ごとのずらし、タオルは胸当て着用時に z −1px
modelRenderer.renderModel(pose.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), null, baked,
    1f, 1f, 1f, light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
pose.popPose();
```

親モデル(`RenderLayerParent#getModel()` の `HumanoidModel`)の部位をそのまま使うので、しゃがみ・頭の向き・歩行の揺れは自動で反映される(`translateIfSneaking` / `followBodyRotations` は不要)。

| # | モデル | 追従部位 | 主なパーツの位置(Blockbench 座標) | 備考 |
|---|---|---|---|---|
| 1 | `curio/towel_that_fights_with_me` | body | 胸の前に両端 (4,15,5)–(7,24,6) / (9,15,5)–(12,24,6)、首の後ろ (4,21,10)–(12,24,11) | 胸当て着用時は外へ 1px(z −1)ずらす |
| 2 | `curio/earphones_that_shield_me` | head | 右 (12,26,7)–(14,30,9)、左 (2,26,7)–(4,30,9)。耳の位置=頭の側面の上下中央より少し下 | 頭の側面から 1.5px 出る(帽子レイヤーより外) |
| 3 | `curio/earrings_of_inner_light` | head | 右 (12.5,24,7.5)–(13.5,27,9.5)、左 (2.5,24,7.5)–(3.5,27,9.5)。頭の下端に下がる | イヤホンの軸 (z 7–8) と重ならないよう z 8–9 側に付ける |
| 4 | `curio/arcade_prize` | body | (9,8,3.5)–(12,15,5.5) | charm 枠0の位置で作成(右前の腰) |
| 5 | `curio/true_to_self_lady_lipstick` | body | (9,8,3.5)–(13,15,5.5) | 同上 |
| 10 | `curio/ever_rolling_source_of_energy` | body | (8,8,3.5)–(12,15,5.5) | 同上 |
| 12 | `curio/everyday_belongings` | body | ベルト (3.5,12,5.5)–(12.5,13,10.5)、ポーチ (5,11,10.5)–(11,15,12.5)、タオル (6,15,10.5)–(10,17,12.5) | ベルトは胴の下端を一周、ポーチは腰の後ろ |

charm(4・5・10)は3つとも**枠0(右前の腰、上端 y=15 でベルトから下がる)**の位置で作ってあり、装備している枠の順にずらす(仮・実機で調整):

| charm の枠 | ずらし (dx, dy, dz)(Blockbench 単位) | 位置 |
|---|---|---|
| 0 | (0, 0, 0) | 右前の腰 |
| 1 | (−5, 0, 0) | 左前の腰 |
| 2 | (−2.5, −1, −1) | 前の中央(少し下・手前に重ねる) |

※ charm の下端は y=8 で脚の前に掛かる。歩行時に脚が少しめり込むことがある(気になれば dy を +1〜2)。

## 画面テクスチャの座標

単位は px、(x, y) はアトラス上の左上。描画は `GuiGraphics#blit(texture, x, y, u, v, w, h)` で、u, v に下表の x, y を渡す。

#### `textures/gui/detour_research_notebook.png`(256×256)

| # | 名前 | x | y | 幅 | 高さ | メモ |
|---|---|---|---|---|---|---|
| 1 | `panel` | 0 | 0 | 212 | 166 | 画面全体。タイトルは (20,8) 付近に文字描画 |
| 2 | `canvas` | 21 | 21 | 128 | 128 | 16×16 マス × 8px。(21+8x, 21+8y) が (x,y) マス。市松 = 透明 |
| 3 | `palette` | 158 | 21 | 25 | 103 | 染料16色。色 i は (158+13*(i//8), 21+13*(i%8)) の 12×12。i = DyeColor id |
| 4 | `eraser_swatch` | 158 | 126 | 25 | 12 | 透明(消しゴム色) |
| 5 | `button_area` | 156 | 142 | 50 | 18 | (未使用。道具ボタンは x=186・y=21+20n に縦6個、下段にアイコンボタン「ページを写す」(166,143)・「完了」(186,143)。ページ送りはタイトル行の (102,5)・(158,5) にバニラの本のボタン。`NotebookScreen`) |
| 6 | `icon_button_normal` | 0 | 168 | 18 | 18 | アイコンボタン地 |
| 7 | `icon_button_hover` | 18 | 168 | 18 | 18 | アイコンボタン地 |
| 8 | `icon_button_pressed` | 36 | 168 | 18 | 18 | アイコンボタン地 |
| 9 | `text_button_normal` | 54 | 168 | 56 | 18 | 文字ボタン地 |
| 10 | `text_button_hover` | 110 | 168 | 56 | 18 | 文字ボタン地 |
| 11 | `text_button_disabled` | 166 | 168 | 56 | 18 | 文字ボタン地 |
| 12 | `swatch_selected` | 0 | 188 | 14 | 14 | 選択中の色の枠。色マスの (-1,-1) に重ねる |
| 13 | `swatch_hover` | 14 | 188 | 14 | 14 | カーソル下の色の枠 |
| 14 | `cell_cursor` | 28 | 188 | 10 | 10 | キャンバスのカーソル。マスの (-1,-1) に重ねる |
| 15 | `icon_pen` | 40 | 188 | 12 | 12 | ボタン地の (3,3) に重ねる |
| 16 | `icon_eraser` | 52 | 188 | 12 | 12 | ボタン地の (3,3) に重ねる |
| 17 | `icon_bucket` | 64 | 188 | 12 | 12 | ボタン地の (3,3) に重ねる |
| 18 | `icon_trash` | 76 | 188 | 12 | 12 | ボタン地の (3,3) に重ねる |
| 19 | `icon_save` | 88 | 188 | 12 | 12 | ボタン地の (3,3) に重ねる |
| 20 | `icon_undo` | 100 | 188 | 12 | 12 | ボタン地の (3,3) に重ねる |
| 21 | `icon_picker` | 112 | 188 | 12 | 12 | ボタン地の (3,3) に重ねる |
| 22 | `icon_copy_page` | 124 | 188 | 12 | 12 | ボタン地の (3,3) に重ねる(ページを写す) |

#### `textures/gui/life_log.png`(256×256)

| # | 名前 | x | y | 幅 | 高さ | メモ |
|---|---|---|---|---|---|---|
| 1 | `panel` | 0 | 0 | 224 | 184 | 画面全体。タイトルは (12,12) 付近に文字描画 |
| 2 | `header` | 8 | 8 | 208 | 20 | 見出し欄。右側 (118,9) から絞り込みタブを4つ並べる |
| 3 | `list_area` | 12 | 32 | 186 | 132 | 行 186×22 を6行(y = 32 + 22*n) |
| 4 | `scroll_track` | 202 | 32 | 8 | 132 | スクロールバーの溝 |
| 5 | `footer` | 8 | 165 | 208 | 10 | 件数などの文字欄 |
| 6 | `row_normal` | 0 | 186 | 186 | 22 | アイコン枠 (3,3) 16×16、文字は x=24 から |
| 7 | `row_alt` | 0 | 208 | 186 | 22 | アイコン枠 (3,3) 16×16、文字は x=24 から |
| 8 | `row_hover` | 0 | 230 | 186 | 22 | アイコン枠 (3,3) 16×16、文字は x=24 から |
| 9 | `icon_first_spawn` | 226 | 0 | 16 | 16 | 種類アイコン |
| 10 | `icon_death` | 226 | 16 | 16 | 16 | 種類アイコン |
| 11 | `icon_sleep` | 226 | 32 | 16 | 16 | 種類アイコン |
| 12 | `icon_all` | 226 | 48 | 16 | 16 | 絞り込み「すべて」 |
| 13 | `scroll_thumb_normal` | 226 | 64 | 8 | 15 |  |
| 14 | `scroll_thumb_hover` | 236 | 64 | 8 | 15 |  |
| 15 | `tab_normal` | 226 | 82 | 22 | 20 | アイコンを (3,2) に重ねる |
| 16 | `tab_selected` | 226 | 102 | 22 | 20 | アイコンを (3,2) に重ねる |

- 研究ノートのパレット色は染料16色(`DyeColor` の id 順、テクスチャの色は `DyeColor#getTextureDiffuseColor`)。コードで色を塗り直す場合は枠だけ使えばよい。

## コード側で合わせる名前

| 名前 | 用途 |
|---|---|
| `idealutilities:stored_xp` | 貯金箱のデータコンポーネント(ルートテーブルが参照)。ブロック側は BlockEntity `idealutilities:pig_dream_piggy_bank` の NBT `StoredXp` |
| `idealutilities:pixel_art` | 1枚の絵のデータコンポーネント(ノートのページを写したアイテムが持つ。下の「通信・画面・保存」参照) |
| `idealutilities:life_log` | ライフログのデータアタッチメント |
| `idealutilities:sound_wave` | 拡声器の発射体エンティティ |
| `idealutilities:item.megaphone.shout` / `block.piggy_bank.deposit` | サウンドイベント(`registry/ModSounds` で登録済み) |
| `message.idealutilities.piggy_bank.full` / `.empty` / `.no_xp` | 貯金箱のアクションバー表示 |
| `key.idealutilities.open_belongings` | ポーチを開くキー(初期 B) |
| `facing` | 貯金箱ブロックの向きプロパティ(`HorizontalDirectionalBlock.FACING`) |
| `item/ItemValues` | 効果と表示で共有する数値(タオルの移動速度 +10%・ジャンプ力 +0.05、貯金箱の上限 1395、イヤホンのクールタイム 600 tick、イヤリングの暗視 400 / 100 tick、戦利品のドロップ増加・幸運 +1、リップの値引き = 村の英雄 I、カーディガンの経験値 ×1.5、おにぎりの満腹度上限 24、剣の Tier(ネザライトの上位互換)と金床費用の上限 39)。spec_v1 を変えたらここも合わせる |

## 入手方法のデータ(宝箱・考古学)

`tools/data/gen_loot.py` の表から生成する(手で直さない)。場所と確率は SPEC.md §5.2。

| 種類 | パス | 内容 |
|---|---|---|
| 登録 | `data/neoforge/loot_modifiers/global_loot_modifiers.json` | `replace: false`、下の15個のモディファイアを列挙 |
| チェスト用モディファイア | `data/idealutilities/loot_modifiers/chests/<id>.json`(13個) | `neoforge:add_table`。条件 `neoforge:loot_table_id`(複数は `minecraft:any_of`)、`table` = `idealutilities:inject/<id>` |
| 追加用ルートテーブル | `data/idealutilities/loot_table/inject/<id>.json`(13個) | 1プール1エントリ、`minecraft:random_chance` で確率 |
| 考古学用モディファイア | `data/idealutilities/loot_modifiers/archaeology/<id>.json`(2個: 耳飾り・ノート) | `idealutilities:replace_with_chance`(`item`・`chance`)。確率で結果をそのアイテム1個に置き換える |
| モディファイアの種類 | `idealutilities:replace_with_chance`(`registry/ModLootModifiers`、`loot/ReplaceWithChanceModifier`) | `NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS` に登録、MapCodec(`conditions`・`item`・`chance`) |
| 生成スクリプト | `tools/data/gen_loot.py` | 表(正本)→ 上の JSON。`--table` で SPEC 用の表を出力 |
| 出現率の測定 | `tools/test/loot_stats.py` | RCON で `/loot give` を繰り返して出現率を数える(SPEC §5.2.1) |

## 通信・画面・保存(#7・8・12・13)

| 種類 | 名前 | 内容 |
|---|---|---|
| メニュー | `idealutilities:everyday_belongings`(`registry/ModMenus`) | ポーチの5マス。追加データ = ロックするインベントリ枠(VarInt、-1 = なし)。画面 `client/screen/BelongingsScreen` |
| ペイロード C→S | `idealutilities:open_belongings`(`network/OpenBelongingsPayload`) | 中身なし。B キーで送り、サーバーが belt のポーチを開く |
| キー | `key.idealutilities.open_belongings`(カテゴリ `key.categories.idealutilities`、初期 B) | `client/KeyBindings` |
| コンポーネント | `minecraft:container`(バニラ) | ポーチの中身(5枠) |
| アタッチメント | `idealutilities:life_log`(`registry/ModAttachments`) | プレイヤーのライフログ(`lifelog/LifeLog` = `LifeLogEntry` のリスト)。Codec で保存、`copyOnDeath` |
| ペイロード S→C | `idealutilities:life_log`(`network/LifeLogPayload`) | 本人の全記録。受け取ったクライアントが一覧画面を開く |
| コンポーネント | `idealutilities:pixel_art`(`registry/ModDataComponents`、`notebook/PixelArt`) | ノートの絵。256 バイト(0 = 透明、1〜16 = 染料 id + 1)、Codec / StreamCodec で検証 |
| コンポーネント | `idealutilities:notebook_pages`(`registry/ModDataComponents`、`notebook/NotebookPages`) | ノートの16ページ(ページ番号 → `PixelArt`、白紙は持たない)。旧形式の `pixel_art` 1つは1ページ目として読む |
| アイテム | `idealutilities:drawing_page`(`item/DrawingPageItem`) | ノートのページを写したもの。`pixel_art` を持つ。16個まで重なる。クリエイティブタブには出さない。アイテムとしての描画は `client/renderer/DrawingPageRenderer`(モデル `models/item/drawing_page.json` は親が `builtin/entity`)、額縁の中は地図と同じ描き方で `client/renderer/DrawingPageFrameRenderer`、テクスチャは `client/renderer/DrawingPageTextures` が共通で作る(アイテム用 = 紙と縁つき 18×18、額縁用 = 塗ったマスだけで残りは透明な 16×16)。`textures/item/drawing_page.png` は破片用 |
| Mixin(クライアント) | `mixin/ItemFrameRendererMixin` | ページを入れた額縁のモデルを中身のない `idealutilities:frame/empty`(`models/frame/empty.json`、`ModelEvent.RegisterAdditional` で登録)にして額縁を描かない |
| ペイロード C→S | `idealutilities:copy_notebook_page`(`network/CopyNotebookPagePayload`) | 手+ページ番号。サーバーに保存済みのそのページから `drawing_page` を作る(紙1枚、クリエイティブは無料) |
| 翻訳 | `item.idealutilities.drawing_page`、`screen.idealutilities.notebook.copy` / `.page`、`message.idealutilities.notebook.copied` / `.no_paper` / `.blank_page`、`tooltip.idealutilities.notebook.pages` | ページのアイテム名、写すボタン、ページ表示、結果のメッセージ、ノートのツールチップ |
| ペイロード C→S | `idealutilities:save_pixel_art`(`network/SavePixelArtPayload`) | 手(main / off)+ページ番号+絵。サーバーが手のノートのそのページに書き込む。ページ機能でペイロードのバージョンを 2 に上げた |
| ツールチップ | `notebook/PixelArtTooltip` → `client/ClientPixelArtTooltip` | 絵の縮小プレビュー(`RegisterClientTooltipComponentFactoriesEvent` で登録) |
| 翻訳 | `screen.idealutilities.notebook.done` / `.transparent` / `.tool.<pen\|eraser\|fill\|picker\|undo\|clear>` | 「完了」、透明、道具の名前 |
| エンティティ | `idealutilities:sound_wave`(`registry/ModEntities`、`entity/SoundWave`) | 拡声器の発射体。0.25×0.25、追跡範囲 4、保存しない、描画は `NoopRenderer` |
| Mixin | `mixin/LivingEntityAccessor` | `LivingEntity` の lastDamageSource / lastDamageStamp を設定する(動物のパニック用) |
| 翻訳 | `screen.idealutilities.life_log.all` / `.count` / `.dimension.<名前空間>.<パス>` | タブ「すべて」、件数、ディメンション名(無いディメンションは ID をそのまま表示) |

ペイロードは `network/ModPayloads` でまとめて登録(バージョン文字列 `ModPayloads.VERSION`、形式を変えたら上げる)。S→C の処理は `client/ClientAccess` をラムダの中から呼ぶ(専用サーバーでクライアント用クラスを読み込まないため)。

## まだ無いもの

- 拡声器の発射体のテクスチャ ── 見えないエンティティ(`NoopRenderer`)+サーバーから送る音符パーティクルで表現するため不要
- ポーチの画面テクスチャ ── バニラのホッパーのテクスチャ(`textures/gui/container/hopper.png`)をそのまま使う
- レシピ ── 入手方法は未決定
- カーディガンの外側レイヤー(`secret_training_cardigan_outer.png`)── 膨らみ 0.25 の1枚で足りるため作っていない。厚みを出したくなったら追加

## 実績(進捗)

| 種類 | パス | 内容 |
|---|---|---|
| 進捗 | `data/idealutilities/advancement/root.json` | ルート。13種のどれかを手に入れたら達成。背景 `minecraft:textures/block/pink_concrete_powder.png` |
| 進捗 | `data/idealutilities/advancement/<id>.json`(13個) | そのアイテムを手に入れたら達成(`minecraft:inventory_changed`)。親はルート |
| 翻訳 | `advancements.idealutilities.<root\|id>.title` / `.description` | タイトル(ja_jp = 日本語、en_us = 英訳)・説明 |
| 生成スクリプト | `tools/data/gen_advancements.py` | タイトルの表(日本語・英語の正本)→ JSON と lang のキー(他のキーはそのまま) |

