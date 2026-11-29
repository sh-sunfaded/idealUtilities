# Ideal Utilities — プロトタイプ用パーツ

`src/main/resources/` をそのままリポジトリに重ねればよい構成。

## 中身

| 種類 | パス | 内容 |
|---|---|---|
| アイテムテクスチャ | `assets/idealutilities/textures/item/*.png` | 16×16 手描き13枚(ファイル名 = ID) |
| アイテムモデル | `assets/idealutilities/models/item/*.json` | 13個。剣は `item/handheld`、他は `item/generated` |
| ブロックモデル | `assets/idealutilities/models/block/pig_dream_piggy_bank.json` | 豚の貯金箱(胴・鼻・耳2・脚4の箱を組んだもの)。Blockbench で開いて編集可 |
| ブロックステート | `assets/idealutilities/blockstates/pig_dream_piggy_bank.json` | `facing`(north/east/south/west)で向きを回転 |
| ブロックテクスチャ | `assets/idealutilities/textures/block/pig_dream_piggy_bank.png` | 16×16 アトラス(側面・前後・上面+投入口・鼻・脚・耳・底面) |
| 身体表示テクスチャ | `assets/idealutilities/textures/models/curios/secret_training_cardigan.png` | 64×32、防具レイヤーと同じ配置(胴・両腕)。ミント+白い前立て・ボタン・袖口・ポケット |
| 翻訳 | `assets/idealutilities/lang/ja_jp.json` / `en_us.json` | アイテム・ブロック名、クリエイティブタブ、キー割り当て、各画面の文言、ツールチップ、字幕 |
| 音 | `assets/idealutilities/sounds.json` | 拡声器・貯金箱の音(バニラの音ファイルを参照) |
| Curios スロット割り当て | `data/curios/tags/item/*.json` | head / charm / necklace / body / belt |
| Curios 枠数 | `data/idealutilities/curios/slots/head.json`, `charm.json` | head 2枠、charm 3枠(SET) |
| Curios プレイヤー付与 | `data/idealutilities/curios/entities/players.json` | 使う5スロットをプレイヤーに付与 |
| ドロップ | `data/idealutilities/loot_table/blocks/pig_dream_piggy_bank.json` | 壊すと中身(`idealutilities:stored_xp`)を保ったまま落ちる |
| 採掘ツール | `data/minecraft/tags/block/mineable/pickaxe.json` | 貯金箱はツルハシで速く壊せる |

## コード側で合わせる名前

| 名前 | 用途 |
|---|---|
| `idealutilities:stored_xp` | 貯金箱のデータコンポーネント(ルートテーブルが参照) |
| `idealutilities:pixel_art` | 研究ノートのデータコンポーネント |
| `idealutilities:life_log` | ライフログのデータアタッチメント |
| `idealutilities:sound_wave` | 拡声器の発射体エンティティ |
| `idealutilities:item.megaphone.shout` / `block.piggy_bank.deposit` | サウンドイベント |
| `key.idealutilities.open_belongings` | ポーチを開くキー(初期 B) |
| `facing` | 貯金箱ブロックの向きプロパティ(`HorizontalDirectionalBlock.FACING`) |

## まだ無いもの(プロトタイプでは不要)

- 装備品の専用3Dモデル(Blockbench)── プロトタイプはアイテムテクスチャを板として身体に描画するため不要
- 拡声器の発射体のテクスチャ ── 見えないエンティティ+音符パーティクルで表現するため不要
- 研究ノート・ライフログの画面テクスチャ ── コードで描画(枠はバニラの本・GUI素材を流用)
- ポーチの画面 ── バニラのホッパー画面を流用
- レシピ ── 入手方法は未決定
