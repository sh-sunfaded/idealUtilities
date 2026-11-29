# Ideal Utilities — SPEC(プロトタイプ版)

学マス 1stシングル曲カードの固有Pアイテム13種をモチーフにした Minecraft mod。
この文書はプロトタイプの実装範囲と仕様を定める。数値の正本は `ideal_utilities_spec_v1.toml`(以下 spec_v1)とし、本書と食い違う場合は本書を優先して spec_v1 を更新する。

- 「(仮)」は未確認の初期値。
- 時間は tick(20 tick = 1秒)。

---

## 0. 進捗(2026-11-30 仕上げ後)

| # | アイテム | 状態 | 主な実装 |
|---|---|---|---|
| 1 | 共に戦うタオル | ✅ 効果・身体表示 | `item/TowelItem` |
| 2 | 自分を守るイヤホン | ✅ 効果・身体表示 | `event/EarphonesHandler` |
| 3 | 内なる光の耳飾り | ✅ 効果・身体表示 | `item/EarringsItem` |
| 4 | ゲーセンの戦利品 | ✅ 効果・身体表示 | `item/ArcadePrizeItem` |
| 5 | 等身大のレディリップ | ✅ 効果・身体表示 | `event/LipstickHandler` |
| 6 | ピッグドリーム貯金箱 | ✅ ブロック・出し入れ | `block/PiggyBank*` |
| 7 | みちくさ研究ノート | ✅ お絵かき・16ページ・額縁に飾る | `item/NotebookItem`、`notebook/PixelArt`、`client/screen/NotebookScreen`、`network/SavePixelArtPayload` |
| 8 | 夢へのライフログ | ✅ 記録・一覧画面 | `event/LifeLogHandler`、`lifelog/*`、`item/LifeLogItem`、`client/screen/LifeLogScreen` |
| 9 | ひみつ特訓カーデ | ✅ 効果・服レイヤー | `event/CardiganHandler` |
| 10 | 転がり続ける元気の源 | ✅ 効果・身体表示・HUD | `mixin/FoodDataMixin`、`event/OnigiriHandler` |
| 11 | 新しい、私 | ✅ 剣・金床 | `event/ANewMeHandler` |
| 12 | いつもの持ち物 | ✅ 効果・身体表示 | `item/BelongingsItem`、`menu/BelongingsMenu`、`network/OpenBelongingsPayload` |
| 13 | ふさわしい、私 | ✅ 発射体・反応 | `item/MegaphoneItem`、`entity/SoundWave`、`entity/MegaphoneReactions` |

残り: 実装はなし(13アイテムすべて実装済み。入手方法 = 宝箱・考古学 §5.2)。§8 の完了条件のうち自動で確かめられるものは確認済み(§8.1)。キー・画面・クライアント2台が要る確認は `docs/MANUAL_CHECK.md` の手順で人が行う。利用者向けの説明は `README.md`。

---

## 1. 基本情報

| 項目 | 値 |
|---|---|
| mod_id | `idealutilities` |
| 表示名 | Ideal Utilities |
| パッケージ | `org.sunfaded.idealutilities` |
| 作者 | sh_sunfaded |
| Minecraft | 1.21.1 |
| ローダー | NeoForge 21.1.268(ModDevGradle) |
| Java | 21 |
| 説明文 | `gradle.properties` の `mod_description`(英語。Gradle が ISO-8859-1 で読むので ASCII だけにした)。利用者向けの説明・アイテム一覧は `README.md`(日本語+英語) |
| ライセンス | コードは MPL 2.0(`LICENSE`)。アイテム名・モチーフ・それをもとにしたテクスチャは『学園アイドルマスター』の二次創作で、原作の権利は原作の権利者に帰属し、公式とは無関係(README に明記) |

### 依存mod

| mod | 区分 | バージョン | 用途 |
|---|---|---|---|
| NeoForge | 必須 | 21.1.268 以上 | ローダー(Mixin 同梱) |
| Curios API | 必須 | 9.6.1+1.21.1 以上 | 装備スロット・装備時の描画 |
| AppleSkin | 任意 | — | 満腹度上限変更時の表示連携(要検討) |

Curios の Maven: `top.theillusivec4.curios:curios-neoforge`(リポジトリ `https://maven.theillusivec4.top/`)。
コンパイル時は `:api` 分類子を `compileOnly`、実行時は本体を `runtimeOnly`。

---

## 2. プロトタイプの目的と範囲

**目的**: 13アイテムが登録され、Curios 装備品が身体に表示され、各効果が最低限動くことを確認する。

| 区分 | 範囲 |
|---|---|
| 含める | アイテム・ブロック登録、テクスチャ、lang(ja/en)、Curios スロット設定、**装備品の身体表示**、全13アイテムの効果 |
| 含めない | レシピ(入手は §5.2 の宝箱・考古学だけ)、ツールチップ文章の作り込み、効果のバランス調整、他mod連携 |

入手は §5.2 の宝箱・考古学(レシピなし)。クリエイティブタブにも並ぶ。

---

## 3. アイテム一覧

| # | ID | 日本語名 | 種別 | スロット | 身体表示 |
|---|---|---|---|---|---|
| 1 | `towel_that_fights_with_me` | 共に戦うタオル | Curios | necklace | 首(胸の前に垂らす) |
| 2 | `earphones_that_shield_me` | 自分を守るイヤホン | Curios | head | 両耳 |
| 3 | `earrings_of_inner_light` | 内なる光の耳飾り | Curios | head | 両耳の下 |
| 4 | `arcade_prize` | ゲーセンの戦利品 | Curios | charm | 腰のチャーム位置 |
| 5 | `true_to_self_lady_lipstick` | 等身大のレディリップ | Curios | charm | 腰のチャーム位置 |
| 6 | `pig_dream_piggy_bank` | ピッグドリーム貯金箱 | ブロック | — | — |
| 7 | `detour_research_notebook` | みちくさ研究ノート | アイテム | — | — |
| 8 | `life_log_to_the_dream` | 夢へのライフログ | アイテム | — | — |
| 9 | `secret_training_cardigan` | ひみつ特訓カーデ | Curios | body | 胴・両腕(服として重ねる) |
| 10 | `ever_rolling_source_of_energy` | 転がり続ける元気の源 | Curios | charm | 腰のチャーム位置 |
| 11 | `a_new_me` | 新しい、私 | 剣 | — | (手持ちはバニラ通り) |
| 12 | `everyday_belongings` | いつもの持ち物 | Curios | belt | 腰の後ろ |
| 13 | `the_me_who_deserves_it` | ふさわしい、私 | アイテム | — | — |

### Curios スロット

標準スロットのみ使用(新しいスロットは作らない)。

| スロット | 枠数 | 入るアイテム |
|---|---|---|
| head | 2 | 2, 3 |
| charm | 3 | 4, 5, 10 |
| necklace | 1 | 1 |
| body | 1 | 9 |
| belt | 1 | 12 |

- 枠数は `data/idealutilities/curios/slots/*.json`、プレイヤーへの付与は `data/idealutilities/curios/entities/players.json`。
- スロット割り当ては `data/curios/tags/item/<slot>.json`。
- 同じアイテムの重複装備は不可(`ICurioItem#canEquip` で判定)。

---

## 4. 装備品の身体表示

### 4.1 方式

- Curios の `ICurioRenderer` を実装し、クライアント起動時(`FMLClientSetupEvent`)に `CuriosRendererRegistry.register(item, supplier)` で登録する(`client/ClientSetup.java`)。
  - 3Dモデルの7種は共通の `CurioModelRenderer`(部位・charm かどうか・胸当て時のずらしを引数で指定)、カーディガンは `CardiganRenderer`。
- 描画は親モデル(`HumanoidModel`)の部位(`head` / `body`、カーディガンは `body` / `rightArm` / `leftArm`)の変換をそのまま使う。しゃがみ・頭の向きは部位の姿勢に含まれるため、`followBodyRotations` / `translateIfSneaking` は使わない。
- 見た目の表現は2段階で進める。

| 段階 | 表現 | 対象 |
|---|---|---|
| プロトタイプ(本書) | **アイテムのテクスチャを厚み付きの板として描画**(`ItemRenderer` + `ItemDisplayContext.FIXED`)。カーディガンのみ服レイヤー | 1, 2, 3, 4, 5, 10, 12 / 9 |
| 本実装 | Blockbench で作った専用3Dモデルに置き換え(**モデル・テクスチャ・描画コード実装済み**)。4.5 参照 | 1, 2, 3, 4, 5, 10, 12 |

### 4.2 部位ごとの配置(プロトタイプ)

座標はモデルの部位原点からのオフセット(単位: 1/16 ブロック = 1px)、スケールはアイテム描画に対する倍率。数値はすべて(仮)で、実機で調整する。

| # | アイテム | 追従部位 | 位置 | 回転 | スケール | 備考 |
|---|---|---|---|---|---|---|
| 1 | タオル | body | 首元の前面(y=+1, z=-2.2) | 前に垂れるよう X 軸 0° | 0.55 | 胸当て装備時は z を外側へ 1px |
| 2 | イヤホン | head | 左右の耳(x=±4.2, y=-3.5) | 外向き Y 軸 ±90° | 0.20 | 左右2つ描画 |
| 3 | イヤリング | head | 左右の耳の下(x=±4.2, y=-1.5) | 外向き Y 軸 ±90° | 0.18 | 左右2つ描画。ヘルメット着用時も表示 |
| 4・5・10 | チャーム | body | 腰の右側(x=+3.5, y=+11, z=-2.2) から前→左へ並べる | Z 軸 10° | 0.30 | 装備している charm の枠順に配置位置を割り当て(最大3) |
| 9 | カーディガン | body / rightArm / leftArm | 服レイヤー | — | 1.0 | 4.3 参照 |
| 12 | ポーチ | body | 腰の後ろ(y=+10.5, z=+2.3) | Y 軸 180° | 0.45 | |

### 4.3 カーディガン(服レイヤー)

- バニラ防具と同じ仕組みで、`HumanoidModel`(膨らみ 0.25)にテクスチャ `textures/models/curios/secret_training_cardigan.png`(64×32、防具レイヤーと同じ配置)を貼って描画する。
- 胴体と両腕を覆い、胸当て(チェストプレート)を着ていてもその下に見える厚み(仮)とする。
- テクスチャは作成済み(ミントの陰影、Vネック、白い前立てとボタン、ポケット、リブ編みの裾・袖口)。外側レイヤーは作らない(膨らみ 0.25 の1枚)。

### 4.4 表示のルール

| 条件 | 挙動 |
|---|---|
| Curios の表示切り替え(スロットの目のボタン)がオフ | 描画しない(Curios 標準機能) |
| 透明化の効果中 | 描画しない |
| 一人称視点 | 描画しない(三人称・他プレイヤーからのみ見える) |
| 防具立て | 対象外(プレイヤーのみ) |
| マルチプレイ | 他プレイヤーにも見える(Curios の同期を利用) |

### 4.5 3Dモデル(本実装)

プロトタイプの板表示を置き換える専用モデル。座標の決まり・描画側の変換コード・charm の枠ごとのずらしは `PARTS.md`「身体表示モデルの座標」を正とする。

- 形式: Java Block/Item モデル `assets/idealutilities/models/curio/<id>.json`(テクスチャ `textures/curio/<id>.png`、16×16)。`ModelEvent.RegisterAdditional` で `ModelResourceLocation.standalone` として登録し、`ModelBlockRenderer#renderModel`(cutout)で描く。
- `textures/curio/` は `assets/minecraft/atlases/blocks.json` でブロックアトラスに追加済み。
- 座標: Blockbench 上の立ったプレイヤー基準(足元 y=0、中心 x=z=8、北向き、+X = 右手側)。**首の点 (8,24,8) を head / body 部位の原点**に合わせる。1px = 1単位なのでスケールは 1.0(4.2 のスケールは板表示用)。
- 編集用: `art/models/<id>.bbmodel`。生成スクリプト: `tools/art/gen_curio_models.py`。

| # | アイテム | 部位 | 形 | 位置(Blockbench 座標の範囲) |
|---|---|---|---|---|
| 1 | タオル | body | 首から胸の前に垂れる水色の両端(先に赤白紺の縦ライン)+首の後ろ | (4,15,5)–(12,24,11) |
| 2 | イヤホン | head | 白い完全ワイヤレス、左右対称の2パーツ(本体2×2×2+軸) | (2,26,7)–(14,30,9) |
| 3 | イヤリング | head | 銀の金具+紫のしずく型の宝石、左右対称 | (2.5,24,7.5)–(13.5,27,9.5) |
| 4 | ゲーセンの戦利品 | body(charm) | ピンクのネイル瓶+青い輪のストラップ | (9,8,3.5)–(12,15,5.5) |
| 5 | リップ | body(charm) | 金のリップ+キャップ+金の鎖 | (9,8,3.5)–(13,15,5.5) |
| 10 | おにぎり | body(charm) | 海苔付きおにぎり+赤い紐 | (8,8,3.5)–(12,15,5.5) |
| 12 | ポーチ | body | 透明ポーチ(薄い水色の不透明で表現)+黄色いタオルロール+胴を一周する青いベルト | (3.5,11,5.5)–(12.5,17,12.5) |

- charm 3種は枠0(右前の腰)の位置で作成。枠1・2 は描画側でずらす(仮: 枠1 = x −5、枠2 = (−2.5, −1, −1))。
- 9 カーディガンは 4.3 の服レイヤーのまま(3Dモデルなし)。

---

## 5. 効果仕様

詳細な数値は spec_v1 を参照。ここでは実装の要点のみ記す。

| # | 効果 | 実装 |
|---|---|---|
| 1 | 移動速度 +10%(仮)、ジャンプ力 +0.05(高さ 約1.54ブロック) | `ICurioItem#getAttributeModifiers`(`generic.movement_speed` / `generic.jump_strength`) |
| 2 | 飛び道具のダメージを1回無効化。以後 600 tick(30秒)は無効化しない | `LivingIncomingDamageEvent` で `DamageTypeTags.IS_PROJECTILE` をキャンセル、`ItemCooldowns` |
| 3 | 暗視(常時) | `curioTick` で 100 tick ごとに 400 tick の暗視を付与、外したら解除 |
| 4 | ドロップ増加 +1、幸運 +1 | `ICurioItem#getLootingLevel` / `getFortuneLevel` |
| 5 | 村人・行商人の取引で村の英雄 I 相当の値引き(仮) | `PlayerInteractEvent.EntityInteract` で `MerchantOffer#specialPriceDiff` を調整 |
| 6 | 経験値を貯めるブロック。右クリックで1レベル預け、しゃがみ右クリックで引き出す(仮)。上限 1395 ポイント(仮) | `Block` + `BlockEntity` + `BlockItem`、データコンポーネント `idealutilities:stored_xp` |
| 7 | 右クリックで 16×16・16色(仮)のお絵かき画面。絵をアイテムに保存 | 独自 `Screen`、データコンポーネント `idealutilities:pixel_art`、C→S パケット |
| 8 | 初回スポーン・死亡・就寝の地点を時系列で記録し、右クリックで一覧表示 | データアタッチメント `idealutilities:life_log`(`copyOnDeath`)、S→C パケット |
| 9 | 拾う経験値 ×1.5(仮)、端数は確率で切り上げ | `PlayerXpEvent.PickupXp` |
| 10 | 満腹度・隠し満腹度の上限 24。20〜24 はバニラの満腹と同じ扱い | Mixin(`FoodData`)、HUD に2アイコン追加 |
| 11 | ネザライトの剣の上位互換: 攻撃力 9 / 攻撃速度 1.6 / 耐久 2500 / エンチャント力 22(仮)、溶岩・火で燃えない、修理はネザライトインゴット。エンチャントの数・組み合わせ制限なし | 独自 `Tier` + `SwordItem`、`AnvilUpdateEvent` |
| 12 | Bキーで5マスの持ち物画面(手持ち右クリックでも可(仮)) | `KeyMapping` → C→S パケット → メニュー、`minecraft:container` コンポーネント |
| 13 | 右クリックで音の弾(射程 32、クールタイム 100 tick(仮))。命中したモブを「殴られた状態」にする(ダメージなし)。ボスにも有効 | 独自発射体エンティティ、`setLastHurtByMob` / `setTarget`、ボスは個別処理 |

### 5.1 補足

- **7 研究ノート**(実装済み): 右クリックでクライアントがお絵かき画面(`client/screen/NotebookScreen`)を開く。16×16・染料16色+透明(仮)、**16ページ**(仮、`ItemValues.NOTEBOOK_PAGES`)。道具はペン・消しゴム・塗りつぶし(4方向)・スポイト・**元に戻す**(Ctrl+Z も可、最大64手。ページをめくると履歴は消える。アトラスにアイコンがあったので追加)・全部消す。ページはタイトル行のバニラの本と同じページ送りボタンでめくる。
  - 保存: **ページをめくったとき**と「完了」で、そのページに変更があれば C→S `SavePixelArtPayload`(手 + ページ番号 + 絵)を送り、サーバーがその手にノートがあること・ページ番号が範囲内であることを確かめて書き込む。Esc は今のページの未保存の変更だけを捨てて閉じる(めくって保存済みのページは残る)。
  - ページは `idealutilities:notebook_pages`(`notebook/NotebookPages`: ページ番号 → 絵。白紙のページは持たない。Codec / StreamCodec でページ番号の範囲と重複を検証)。ページ機能より前に保存したノート(`idealutilities:pixel_art` が1つ)は1ページ目として読み、次に保存したときに `notebook_pages` へ移す。
  - `notebook/PixelArt`: 256 個の色番号(0 = 透明、1〜16 = 染料の id + 1)。保存用 Codec・通信用 StreamCodec のどちらも「256 個・0〜16」以外を拒否する(サーバー側でもう一度確認)。全部透明の絵を保存するとコンポーネントを外す(白紙に戻る)。
  - **額縁に飾る**: 画面の「このページを写す」で C→S `CopyNotebookPagePayload`(手 + ページ番号)を送り、サーバーが**保存済みの**そのページから `idealutilities:drawing_page`(`item/DrawingPageItem`、絵 = `pixel_art`)を作って渡す(持ち物がいっぱいなら足元に落とす)。紙を1枚使う(クリエイティブは無料)。ノートの絵は残る。白紙のページ・紙がないときはアクションバーで知らせる。押したときに今のページに未保存の変更があれば先に保存を送る(同じ接続のペイロードは順番通りに処理される)。
  - ページのアイテムは `client/renderer/DrawingPageRenderer` が「紙(1px の縁)+絵」の 18×18 の動的テクスチャを貼った1枚の板として描く(持ち物のアイコン・手・地面)。テクスチャは `client/renderer/DrawingPageTextures` で絵ごとに作り、最大 256 個(仮、`ItemValues.DRAWING_PAGE_TEXTURE_CACHE`)を残す。各テクスチャは最後に描いたフレーム番号を持ち、上限を超えたら使った順の古いものから解放するが、**今のフレームで描いたものは解放しない**。同時に画面に映る絵が上限より多いときは一時的に上限を超えてよい(毎フレーム作り直さないことを優先)。次のフレームの始めに、前のフレームで描かなかったものを上限まで解放する。ワールドを抜けたとき(`ClientPlayerNetworkEvent.LoggingOut`)は全部解放する。
  - **額縁には地図と同じ貼り方で、塗っていない部分は何もない**(`client/renderer/DrawingPageFrameRenderer`、`RenderItemInFrameEvent`): 額縁の面いっぱい(1×1)に、縁なし 16×16 の絵を地図と同じ変換・同じ頂点・同じ描画方法(`RenderType.text`、向きによる陰影なし)で描く。塗っていないマスは完全に透明で、**額縁そのものも描かない**(額縁のモデルを中身のない `idealutilities:frame/empty` に替えるクライアント Mixin `mixin/ItemFrameRendererMixin`)ので、壁に塗ったマスだけが乗って見える。位置はバニラの透明な額縁と同じく壁にぴったり(額縁が見えないのに 1/16 浮かないように)。回転は地図と同じ 90° 刻み(額縁の回転 0〜7 を `% 4` で4段階に)。輝く額縁では地図と同じく常に明るい。額縁の当たり判定は 1.21.1 では地図も他のアイテムも同じなので変えていない。白紙のページを入れた額縁は何も見えない(白紙は写せないので通常は起きない)。
  - 確認(専用サーバー + クライアント、自動スクリーンショット): 額縁が見えず塗ったマスだけが壁に乗る・塗っていないマスから壁が見える・回転 0〜3 で 90° ずつ・絵の向き・夜に輝く額縁だけ明るい・ほかのアイテムの額縁はふつうのまま、ホットバーのアイコン(紙つきのまま)、写す(紙あり → 1枚減ってページが増える / 紙なし・白紙 → 増えない)、旧形式のノートが1ページ目として読まれ保存時に移る、画面の見た目。
  - **一人称で手に持った表示**(2026-11-30 確認): メインハンド・オフハンドとも、ふつうのアイテム(紙)と同じ位置・傾き・大きさで持ち、絵は正しい向き(鏡写しにならない)、明るさもふつうのアイテムと同じ陰影。表示位置(`models/item/drawing_page.json` の display、バニラの `item/generated` と同じ値)は変えていない。確認方法: 専用サーバー + クライアントの自動スクリーンショットで、ページと紙を両手に持って比べた。テスト環境のウィンドウが縦長(936×1083)で、手の描画は縦の視野角 70° 固定のため左右の手が画面の外に出てしまうので、確認のときだけ手の視野角を 110° に広げて撮った(ページと紙は同じ条件)。
  - ツールチップに、絵のある最初のページの縮小プレビュー(1マス 2px、`client/ClientPixelArtTooltip`)と「絵のあるページ: N / 16」。
  - **仕様にない判断**: 道具ボタンはアトラスのボタン置き場(50×18)に収まらないので、パレットの右に縦1列(x=186)に並べ、「完了」の文字ボタンを (151,143) に置いた(PARTS.md の座標表に反映)。複製レシピ(`copy_recipe`)は今回は作らない(未実装)。
- **1 タオル**(実装済み、`item/TowelItem`): `ICurioItem#getAttributeModifiers` で移動速度 +10%(add_multiplied_base)・ジャンプ力 +0.05(add_value)。付け外しは Curios が自動で行い、ツールチップにも「首に装備時:」として表示される。
- **2 イヤホン**(実装済み、`event/EarphonesHandler`): Curios に装備中、`minecraft:is_projectile` のダメージ(0 より大きいもの。雪玉などは対象外)を1回キャンセルし、イヤホンに 600 tick の `ItemCooldowns` を付ける(Curios 欄のアイコンも暗くなる)。盾で防いだ音+アクションバーに「イヤホンが守ってくれた!」。ダメージ自体を無効にするのでノックバックも起きず、矢は跳ね返る。クールタイムは再ログイン・死亡でリセットされる(バニラの ItemCooldowns の仕様)。
- **3 イヤリング**(実装済み、`item/EarringsItem`): `curioTick` で 100 tick ごと(と効果が無いとき)に暗視 400 tick(粒子なし・アイコンあり・ambient)を付け直す。外したときは、イヤリングが付けた暗視(ambient かつ残り 400 tick 以下)だけを消し、暗視のポーションは残す。
- **4 ゲーセンの戦利品**(実装済み、`item/ArcadePrizeItem`): `ICurioItem#getLootingLevel` / `getFortuneLevel` で 1 を返す。Curios が NeoForge の `EnchantedEntityLootEvent` / `EnchantedBlockLootEvent` でルートテーブルのエンチャントレベルに加算するので、道具のドロップ増加・幸運と足し算になる(素手で掘ったときに効くかは実機で要確認)。シルクタッチ時はルートテーブルが幸運を読まない分岐に入るため効果なし。
- **5 リップ**(実装済み、`event/LipstickHandler`): 取引画面が開いたとき(`PlayerContainerEvent.Open`。オファーの送信より前に発火する)に、各オファーへ村の英雄 I と同じ式 `max(1, floor(0.3 × 元の値段))` の値引きを加える。村人は閉じるとバニラが値引きを全部リセットするので**加算だけ**(評判・村の英雄の効果と重なる)。行商人はバニラがリセットしないので、開くたびに 0 に戻してから付け直す(重ならない・途中切断でも残らない)。効果アイコン・贈り物はなし。spec_v1 の `EntityInteract` は画面が開かない場合にも発火して値引きが積み重なるため使わない。
- **6 貯金箱**(実装済み): 右クリックで1レベル分を預ける(Lv.N → Lv.N−1、経験値バーの割合はそのまま。Lv.0 ならバーの分だけ)。しゃがみ右クリックで次のレベルに上がる分だけ引き出す。どちらも上限・残量の範囲まで。しゃがみ時に手に物を持っているとバニラの仕様でブロック操作が飛ばされるため、引き出しは**素手**で行う。結果はアクションバーに表示(貯めた量 / いっぱい / 空 / 預ける経験値なし)。音は預ける=`idealutilities:block.piggy_bank.deposit`、引き出す=経験値オーブ。コンパレーター出力は貯めた量の割合(0〜15、1ポイントでも入っていれば1以上)。壊すと中身は `idealutilities:stored_xp` としてアイテムに移り、置くとブロックに戻る。
- **8 ライフログ**(実装済み): 記録はプレイヤーのデータアタッチメント `idealutilities:life_log`(`registry/ModAttachments`、`copyOnDeath`、Codec で保存)。アイテムを持っていなくても全プレイヤーを記録する(`event/LifeLogHandler`)。件数上限なし(仮)・削除なし(仮)・他人の記録は見られない(自分の分しか送らない)。
  - 1件(`lifelog/LifeLogEntry`): 種類(first_spawn / death / sleep)、ディメンション、ブロック座標、日数(オーバーワールドの dayTime / 24000 + 1。最初の日を「1日目」)、死亡のみ死因の**翻訳キー**と相手の名前。
  - 初回スポーン: `PlayerLoggedInEvent` で記録が空なら現在地を記録。**仕様にない判断**: mod 導入前から遊んでいたプレイヤーは、導入後の最初のログイン地点が「はじまりの地点」になる(本当の初回地点は取れないため)。
  - 死亡: `LivingDeathEvent`(優先度 LOWEST、他の mod にキャンセルされた死亡は記録しない)。死因はバニラの `DamageSource#getLocalizedDeathMessage` と同じ規則で翻訳キー(`death.attack.<msgId>`、攻撃者がいなくてキルクレジットがあるときは `.player`)と相手の名前(その時点の表示名の文字列)を保存し、画面で翻訳する(%1$s = 見ている本人)。名前付き武器の `.item` 版と、落下の細かい死因文(`death.fell.*`)は使わない。
  - 就寝: `PlayerSetSpawnEvent` で、設定された地点のブロックが `#minecraft:beds` のときだけ。**仕様にない判断**: リスポーンアンカーと、ベッド以外の地点への `/spawnpoint` は記録しない(地点のブロックで判定するので、ベッドの位置への `/spawnpoint` は就寝として記録される)。直前の記録が同じベッドの就寝なら記録しない(同じベッドで寝直す・リスポーン時の再設定をまとめる)。
  - 一覧: 右クリックでサーバーが S→C `LifeLogPayload`(本人の全記録)を送り、`client/screen/LifeLogScreen` を開く。新しい順、タブで絞り込み(すべて / はじまり / 死亡 / 就寝)、1行目 = 種類・日数・右に「ここから N ブロック」(別ディメンションならディメンション名)、2行目 = 座標+死因。行にマウスを乗せると全項目をツールチップで表示。ホイールとつまみのドラッグでスクロール。
- **9 カーディガン**(実装済み、`event/CardiganHandler`): `PlayerXpEvent.PickupXp`(優先度 LOWEST、他でキャンセルされていなければ)で、オーブの値 × 0.5 をボーナスとして別に与える(端数はその確率で切り上げ。値1のオーブなら50%で+1)。オーブの値そのものは変えない(まとまったオーブは同じ値を回数分渡すため、変えると拾うたびに掛け算が重なる)。そのため修繕に使われるのは元の値だけで、ボーナスは常に経験値バーへ入る。オーブを拾ったときだけが対象で、/xp や貯金箱の引き出しには掛からない。
- **10 おにぎり**(実装済み): `mixin/FoodDataMixin` で FoodData ごとに上限を持たせ、食べたときの上限(`add`)と「食べられるか」(`needsFood`)の 20 を差し替える。回復の判定(`>= 20` / `>= 18`)はバニラのままなので 20〜24 は満腹と同じ扱い。隠し満腹度はバニラが満腹度以下に抑えるので最大 24。上限は `event/OnigiriHandler` が毎 tick(サーバー・クライアント両方。クライアントも上限を知らないと 20 以上で食べ始められない)装備を見て 24 / 20 に設定し、20 に戻すときは超過分を切り捨てる。HUD は `client/FoodHudOverlay` がバニラの満腹度の列の左に2アイコン(21〜24)を足す(空腹の効果・隠し満腹度0の揺れもバニラと同じ。上限24のときだけ表示)。
  - 再ログイン・死亡からの復活・ディメンション移動: プレイヤー(またはクライアント側のプレイヤー)が作り直されても、毎 tick の設定で上限 24 に戻る。**修正**: 作り直した直後のクライアントは Curios の中身をまだ受け取っておらず「装備なし」と判断して満腹度を 20 に切り捨てていた(サーバーは値が変わるまで送り直さないので、表示が 20 のままになる)。切り捨てはサーバーだけで行い、クライアントは上限だけを変える(`FoodCap#idealutilities$setMaxFood(max, trimExcess)`)。専用サーバーで確認済み: 24 → 死亡・復活後に再び 24 まで食べられる、ネザー往復後も 24、再ログイン後も 24。
- **11 剣**(実装済み): **ネザライトの剣の上位互換**。独自 Tier(NeoForge の `SimpleTier`。攻撃力表示 9 = 1 + 剣の 3 + Tier 5(ネザライト 8)、攻撃速度 1.6、耐久 2500(ネザライト 2031)、エンチャント力 22、採掘速度・壊せないブロックはネザライトと同じ、修理はネザライトインゴット。数値は仮)。`Item.Properties#fireResistant` で溶岩・火で燃えない(落としたアイテムも燃えない)。確認(専用サーバー、RCON): 持つと攻撃力 9.0・攻撃速度 1.6、`max_damage` 2500・`fire_resistant` を持つ、溶岩に落とすとダイヤの剣は燃えてこの剣は残る。金床(`event/ANewMeHandler`): 左にこの剣、右にエンチャントの本か同じ剣のとき、結果を自前で計算する。バニラとの違いは**同時に付かないエンチャントも全部付く**ことだけで、剣に付かないエンチャントは飛ばす・最大レベルはバニラのまま・費用はバニラの式(本は半額、耐久の合成 +2、名前変更 +1、右側の累積費用)で、上限 39(「高すぎる!」にならない)。この剣の金床の結果は、ダイヤでの修理・名前変更(これらはバニラが計算)も含めて、取り出すときに累積費用(`minecraft:repair_cost`)を 0 に戻すので、何度合成しても費用が上がらない。
- **12 ポーチ**(実装済み): B キー(`client/KeyBindings`)→ C→S `OpenBelongingsPayload` → サーバーが Curios の **belt** スロットのポーチを確認して `menu/BelongingsMenu` を開く。手に持って右クリックでも開く(`item/BelongingsItem`)。画面は独自メニュー(スロット配置はホッパーと同じ)+バニラのホッパーのテクスチャ(`client/screen/BelongingsScreen`)。中身は変更のたびにポーチのスタックの `minecraft:container` に書き戻すので、外しても残る。
  - 複製対策: ① メニューは開いた場所(`menu/PouchSource`: Curios の枠 / 手)を毎 tick 見直し、そこにあるのが開いたときと**同じスタックのオブジェクト**でなくなったら閉じる。② 手から開いたときは、そのインベントリ枠を開いている間ロックする(取れない・置けない・数字キー/オフハンドとの入れ替え不可)。
  - 入れられない物: ポーチ自身と、シュルカーボックス。**仕様からの変更**: バニラ 1.21.1 の `minecraft:shulker_boxes` はブロックのタグしかなくアイテムのタグが無いため、NeoForge の共通アイテムタグ `c:shulker_boxes` と「置くブロックが `minecraft:shulker_boxes` に入る BlockItem」の両方で判定する(他 mod のシュルカーボックスも弾ける)。
  - メニューを開いたまま B キーを押しても何もしない(画面を開いているときはキーを送らない。サーバー側も他の画面を開いていれば無視)。
- **13 拡声器**(実装済み): 右クリックで発射体 `idealutilities:sound_wave`(`entity/SoundWave`)を撃つ。まっすぐ・重力なし・貫通なし・ダメージなし、速度 2.0、32 ブロック進むと消える(16 tick)、クールタイム 100 tick(すべて仮、`ItemValues`)。発射音 `idealutilities:item.megaphone.shout`。エンティティ自体は描画しない(`NoopRenderer`)。判定はサーバーだけで行い、通り道と命中時の音符パーティクル(+命中したモブの頭上に怒りのパーティクル)をサーバーから送る。セーブされない。
  - 命中時の反応(`entity/MegaphoneReactions`)。**仕様からの確認結果**: 1.21.1 では `setLastHurtByMob` だけでは動物はパニックにならない(ゴール式の `PanicGoal` は「最後に受けたダメージの種類」`getLastDamageSource()` を見る)。そこで Mixin アクセサ(`mixin/LivingEntityAccessor`)で最後のダメージを player_attack にする(ダメージ・ノックバック・赤い点滅・無敵時間は起きない)。中立モブの `HurtByTargetGoal` は `lastHurtByMob` を見るのでそのまま怒る。ブレイン式のモブ(ヤギ・ウーパールーパー・ピグリン・ホグリンなど)は記憶 `HURT_BY` / `HURT_BY_ENTITY`(パニック)と、敵対するブレインなら `ATTACK_TARGET` / `ANGRY_AT` を設定する。
  - 敵対モブ(`Enemy`。エルダーガーディアンを含む)は `setTarget(使用者)` で追跡中の相手から切り替える。中立モブは怒りの対象と時間も設定。ウィザー=3つの頭すべての対象を使用者に、エンダードラゴン=使用者への突進フェーズ(当たり判定は部位なので本体に読み替える)、ウォーデン=使用者への怒りを最大(150)。
  - **仕様にない判断**: 村人(行商人を含む)とプレイヤーは対象外で、音の弾は**すり抜ける**(当たって消えると後ろのモブに届かないため)。

---

### 5.2 入手方法(宝箱・考古学)

Artifacts mod と同じ方針で、**レシピは作らない**。13種すべてをバニラの構造物のチェストと考古学(怪しい砂・砂利)だけで手に入れる。新しい構造物・ミミック・他 mod 連携はない。

確率は「そのルートテーブルが1回生成されたときに、そのアイテムが1個入る確率」(すべて仮)。同じチェストにこの mod のアイテムが複数入ってもよい(それぞれ独立に判定)。ルートテーブルの ID はすべて 1.21.1 のバニラのデータに実在することを確かめた(仕様どおりで変更なし)。

| # | id | チェスト | 考古学 | 確率 |
|---|---|---|---|---|
| 1 | `towel_that_fights_with_me` | `chests/village/village_plains_house`、`chests/village/village_desert_house`、`chests/village/village_savanna_house`、`chests/village/village_snowy_house`、`chests/village/village_taiga_house`、`chests/abandoned_mineshaft` | — | 5% |
| 2 | `earphones_that_shield_me` | `chests/ancient_city` | — | 3% |
| 3 | `earrings_of_inner_light` | `chests/buried_treasure`、`chests/underwater_ruin_big` | `archaeology/ocean_ruin_warm`、`archaeology/ocean_ruin_cold` | 5% |
| 4 | `arcade_prize` | `chests/trial_chambers/reward`、`chests/trial_chambers/reward_ominous`、`chests/woodland_mansion` | — | 4% |
| 5 | `true_to_self_lady_lipstick` | `chests/village/village_desert_house`、`chests/village/village_plains_house`、`chests/woodland_mansion` | — | 5% |
| 6 | `pig_dream_piggy_bank` | `chests/village/village_plains_house`、`chests/village/village_desert_house`、`chests/village/village_savanna_house`、`chests/village/village_snowy_house`、`chests/village/village_taiga_house`、`chests/buried_treasure` | — | 6% |
| 7 | `detour_research_notebook` | `chests/village/village_cartographer`、`chests/stronghold_library` | `archaeology/trail_ruins_rare` | 5% |
| 8 | `life_log_to_the_dream` | `chests/shipwreck_map`、`chests/stronghold_library` | — | 5% |
| 9 | `secret_training_cardigan` | `chests/village/village_shepherd`、`chests/village/village_snowy_house` | — | 6% |
| 10 | `ever_rolling_source_of_energy` | `chests/village/village_plains_house`、`chests/village/village_desert_house`、`chests/village/village_savanna_house`、`chests/village/village_snowy_house`、`chests/village/village_taiga_house`、`chests/shipwreck_supply` | — | 6% |
| 11 | `a_new_me` | `chests/end_city_treasure`、`chests/bastion_treasure`、`chests/ancient_city` | — | 2% |
| 12 | `everyday_belongings` | `chests/shipwreck_supply`、`chests/abandoned_mineshaft`、`chests/desert_pyramid` | — | 5% |
| 13 | `the_me_who_deserves_it` | `chests/pillager_outpost`、`chests/woodland_mansion`、`chests/ancient_city` | — | 3% |

- **正本は `tools/data/gen_loot.py` の表**。この表を直して実行すると、下の JSON がすべて作り直される。確率は JSON に書かれているので、データパックで上書きして調整できる(Java の `ItemValues` には置かない)。
- **チェスト**: NeoForge のグローバルルートモディファイア(登録ファイル `data/neoforge/loot_modifiers/global_loot_modifiers.json`)。アイテムごとに `data/idealutilities/loot_modifiers/chests/<id>.json` = 組み込みの `neoforge:add_table` で追加用テーブル `idealutilities:inject/<id>`(`data/idealutilities/loot_table/inject/<id>.json`、1プール1エントリ、確率は `minecraft:random_chance`)を足す。対象は `neoforge:loot_table_id`(複数なら `minecraft:any_of`)で絞る。
- **考古学**: 怪しい砂・砂利はルートテーブルの結果の**最初の1個しか使わない**ので、足しても出てこない。独自のモディファイア `idealutilities:replace_with_chance`(`loot/ReplaceWithChanceModifier`、`registry/ModLootModifiers`)で、確率で生成結果を**このアイテム1個に置き換える**(元の宝は出ない)。`data/idealutilities/loot_modifiers/archaeology/<id>.json` に `item` と `chance`。
- モディファイアが効く経路: チェスト(`LootTable#fill`)・怪しい砂利(`BrushableBlockEntity`)・試練の間の宝物庫(`VaultBlockEntity`)・`/loot` コマンドは、どれも同じ `LootTable#getRandomItems(LootContext)` を通り、そこで NeoForge がモディファイアを適用する(ソースで確認)。対象のテーブルは一番外側のテーブルの ID で判定されるので、`chests/trial_chambers/reward` の中で呼ばれる `reward_common` などには二重にはかからない。

#### 5.2.1 出現率の測定(2026-11-30)

`tools/test/loot_stats.py`: 専用サーバーに RCON でつなぎ、各テーブルを `/loot give Dev loot minecraft:<テーブル>` で N 回回し、`/clear Dev <アイテム> 0` でこの mod のアイテムが入った回数を数える(`/loot` は実際のチェスト・怪しい砂利・宝物庫と同じ経路でモディファイアが効く)。考古学のテーブルでは、この mod のアイテムが出た回に全体が1個だけかも数える。使い方はスクリプトの先頭に書いた。

1000回では 2.5σ ほどずれたもの(廃坑のポーチ 3.3%、試練の宝物庫(不吉)の戦利品 2.4% など)があったので 10000回でも測った。10000回では全項目が仕様の確率から ±2.2σ 以内(48項目)で、1000回のずれは偶然のばらつきだった。

| テーブル | アイテム | 仕様 | 1000回 | 10000回 |
|---|---|---|---|---|
| `chests/village/village_plains_house` | `towel_that_fights_with_me` | 5% | 5.3% | 5.26% |
| `chests/village/village_plains_house` | `true_to_self_lady_lipstick` | 5% | 4.6% | 5.07% |
| `chests/village/village_plains_house` | `pig_dream_piggy_bank` | 6% | 6.6% | 6.24% |
| `chests/village/village_plains_house` | `ever_rolling_source_of_energy` | 6% | 5.1% | 6.23% |
| `chests/village/village_desert_house` | `towel_that_fights_with_me` | 5% | 4.8% | 5.06% |
| `chests/village/village_desert_house` | `true_to_self_lady_lipstick` | 5% | 4.5% | 5.00% |
| `chests/village/village_desert_house` | `pig_dream_piggy_bank` | 6% | 5.7% | 6.11% |
| `chests/village/village_desert_house` | `ever_rolling_source_of_energy` | 6% | 7.0% | 6.01% |
| `chests/village/village_savanna_house` | `towel_that_fights_with_me` | 5% | 4.2% | 5.15% |
| `chests/village/village_savanna_house` | `pig_dream_piggy_bank` | 6% | 7.8% | 6.00% |
| `chests/village/village_savanna_house` | `ever_rolling_source_of_energy` | 6% | 6.0% | 6.06% |
| `chests/village/village_snowy_house` | `towel_that_fights_with_me` | 5% | 5.6% | 4.52% |
| `chests/village/village_snowy_house` | `pig_dream_piggy_bank` | 6% | 5.6% | 6.31% |
| `chests/village/village_snowy_house` | `secret_training_cardigan` | 6% | 6.5% | 6.41% |
| `chests/village/village_snowy_house` | `ever_rolling_source_of_energy` | 6% | 6.6% | 6.05% |
| `chests/village/village_taiga_house` | `towel_that_fights_with_me` | 5% | 5.6% | 5.05% |
| `chests/village/village_taiga_house` | `pig_dream_piggy_bank` | 6% | 5.4% | 6.06% |
| `chests/village/village_taiga_house` | `ever_rolling_source_of_energy` | 6% | 6.6% | 6.11% |
| `chests/abandoned_mineshaft` | `towel_that_fights_with_me` | 5% | 5.4% | 5.00% |
| `chests/abandoned_mineshaft` | `everyday_belongings` | 5% | 3.3% | 5.32% |
| `chests/ancient_city` | `earphones_that_shield_me` | 3% | 3.1% | 2.89% |
| `chests/ancient_city` | `a_new_me` | 2% | 2.0% | 2.05% |
| `chests/ancient_city` | `the_me_who_deserves_it` | 3% | 3.5% | 2.66% |
| `chests/buried_treasure` | `earrings_of_inner_light` | 5% | 5.4% | 4.70% |
| `chests/buried_treasure` | `pig_dream_piggy_bank` | 6% | 7.3% | 5.61% |
| `chests/underwater_ruin_big` | `earrings_of_inner_light` | 5% | 4.7% | 5.03% |
| `archaeology/ocean_ruin_warm` | `earrings_of_inner_light` | 5% | 4.3% | 4.96% |
| `archaeology/ocean_ruin_cold` | `earrings_of_inner_light` | 5% | 4.6% | 4.75% |
| `chests/trial_chambers/reward` | `arcade_prize` | 4% | 3.6% | 3.88% |
| `chests/trial_chambers/reward_ominous` | `arcade_prize` | 4% | 2.4% | 4.03% |
| `chests/woodland_mansion` | `arcade_prize` | 4% | 3.9% | 4.20% |
| `chests/woodland_mansion` | `true_to_self_lady_lipstick` | 5% | 5.8% | 5.04% |
| `chests/woodland_mansion` | `the_me_who_deserves_it` | 3% | 3.4% | 3.17% |
| `chests/village/village_cartographer` | `detour_research_notebook` | 5% | 4.7% | 5.17% |
| `chests/stronghold_library` | `detour_research_notebook` | 5% | 4.8% | 5.15% |
| `chests/stronghold_library` | `life_log_to_the_dream` | 5% | 4.9% | 4.89% |
| `archaeology/trail_ruins_rare` | `detour_research_notebook` | 5% | 5.0% | 4.74% |
| `chests/shipwreck_map` | `life_log_to_the_dream` | 5% | 5.0% | 4.93% |
| `chests/village/village_shepherd` | `secret_training_cardigan` | 6% | 5.3% | 6.14% |
| `chests/shipwreck_supply` | `ever_rolling_source_of_energy` | 6% | 5.4% | 6.04% |
| `chests/shipwreck_supply` | `everyday_belongings` | 5% | 4.9% | 5.29% |
| `chests/end_city_treasure` | `a_new_me` | 2% | 2.1% | 2.03% |
| `chests/bastion_treasure` | `a_new_me` | 2% | 1.7% | 2.28% |
| `chests/desert_pyramid` | `everyday_belongings` | 5% | 5.0% | 5.19% |
| `chests/pillager_outpost` | `the_me_who_deserves_it` | 3% | 2.4% | 3.34% |

考古学で置き換えが起きた回(10000回×3テーブルのうち 1445 回)は、すべて結果がそのアイテム1個だけ(NG 0 回)。

## 6. ディレクトリ構成(予定)

```
src/main/java/org/sunfaded/idealutilities/
  Idealutilities.java            # @Mod エントリポイント
  registry/                      # ModItems, ModBlocks, ModBlockEntities, ModEntities,
                                 # ModDataComponents, ModAttachments, ModMenus, ModTabs
  item/                          # CurioPItem と各アイテムクラス
  block/                         # PiggyBankBlock, PiggyBankBlockEntity
  util/                          # XpMath(経験値ポイントの計算)
  entity/                        # SoundWaveProjectile
  event/                         # 効果のイベントハンドラ(EarphonesHandler など)
  network/                       # パケット
  mixin/                         # FoodData の上限変更(FoodDataMixin)
  food/                          # FoodCap(Mixin で FoodData に足す上限の口)
  client/
    ClientSetup.java             # 描画の登録(Curios レンダラー・追加モデル・カーディガンのレイヤー)
    TooltipHandler.java          # 効果説明のツールチップ(lang の tooltip.idealutilities.<id>.<n> を表示)
    renderer/curio/              # CurioModelRenderer(3Dモデル7種共通)、CardiganRenderer
    screen/                      # お絵かき画面、ライフログ画面、ポーチ画面
    KeyBindings.java
src/main/resources/
  assets/idealutilities/
    textures/item/               # 16×16 アイテムテクスチャ(作成済み)
    textures/models/curios/      # 服レイヤー用テクスチャ(カーディガン)
    textures/curio/  models/curio/  # 装備品の3Dモデルとテクスチャ
    textures/gui/                # 研究ノート・ライフログの画面アトラス
    models/item/  models/block/  blockstates/  lang/
  data/curios/tags/item/         # スロット割り当て
  data/idealutilities/curios/    # slots/, entities/
  assets/minecraft/atlases/blocks.json  # textures/curio/ をブロックアトラスへ
  idealutilities.mixins.json
src/main/templates/META-INF/neoforge.mods.toml
tools/art/                       # テクスチャ・モデルの生成スクリプト(Python)
art/models/  art/previews/       # Blockbench ファイルとプレビュー画像
```

---

## 7. 実装の順序

1. ✅ **土台**: MDK からプロジェクト作成、mod_id・パッケージ変更、Curios 依存、13アイテムの登録・テクスチャ・lang・スロット設定(既存の gakumasitems プロジェクトを移植)
2. ✅ **身体表示**: `ICurioRenderer` 共通基底クラス(アイテムを部位に貼る処理)→ 2・3(頭)→ 1・12(胴)→ 4・5・10(チャーム)→ 9(服レイヤー)
3. ✅ **単純な効果**: 1, 3, 4, 9, 11
4. 🔶 **イベント系**: 2, 5(済)、13(未)
5. 🔶 **データ保存系**: 6(済)、8, 12(未)
6. 🔶 **作り込み系**: 10(済)、7(未)

## 8. 完了条件(プロトタイプ)

- [x] `./gradlew runClient` で起動し、クリエイティブタブに13アイテムが並ぶ
- [x] Curios 装備品8種がそれぞれのスロットに装備でき、三人称で身体に表示される
- [ ] 表示切り替えボタン・透明化・しゃがみで表示が正しく変わる(透明化・しゃがみは確認済み。表示切り替えボタンは手で確認: `docs/MANUAL_CHECK.md` 5)
- [ ] 13アイテムすべての効果が §5 の通りに動く(1・2・3・9・10 と 7・8・12・13 のサーバー側は確認済み。画面・右クリックが要るものは手で確認: `docs/MANUAL_CHECK.md` 1〜4・7)
- [ ] 装備を外すと効果と表示が消える(表示は8種とも、効果は 1・2・3・9・10 を確認済み。4・5・12 は手で確認)
- [ ] サーバー(`runServer`)にクライアント2台で接続し、相手の装備が見え、8・12 のデータが再ログイン後も残る(再ログイン後に残ることは確認済み。2台は手で確認: `docs/MANUAL_CHECK.md` 6)

### 8.1 専用サーバーでの確認(2026-11-30、`runServer` + クライアント1台)

コンソール(RCON)のコマンドと NBT で確認できたもの:

| 項目 | 結果 |
|---|---|
| クライアントの接続(ペイロード・メニュー・エンティティ・コンポーネントの登録の一致) | ✅ 切断・エラーなし |
| 8 ライフログ: 初回スポーン / `/kill` での死亡(`death.attack.genericKill`)/ ベッドの就寝、同じベッドの連続はまとめる、ベッド以外の `/spawnpoint` は記録しない、死亡後も記録が残る | ✅ |
| 10 おにぎり: 上限 24 が死亡・復活後、ネザー往復後、再ログイン後も有効 | ✅ |
| 13 拡声器(`/summon` で所有者付きの音の弾を撃って代用): ゾンビピグリンが使用者に怒る(AngryAt・AngerTime)、ウシが逃げる、ウォーデンの怒りが最大(148 = 150 − 自然減少) | ✅ |
| 7 ノート: 正しい絵はコンポーネントとして付き、クライアントにも届く。値 20 や長さ 10 の絵はコマンドの段階で拒否 | ✅ |
| 12 ポーチ: `minecraft:container` に中身を入れたポーチを belt に装備できる | ✅ |
| クリエイティブタブ(2026-11-30 仕上げ): タブの中身をクライアントのログに出力 → `idealutilities` の13アイテムが §3 の順に並ぶ | ✅ |
| Curios 8種の身体表示: RCON の `curios replace` で8種を装備し、三人称(前・後ろ)を自動スクリーンショット → 頭・胸・腰の前・服・腰の後ろに表示 | ✅ |
| しゃがみ・透明化: しゃがみキーをテスト用フックで押した状態 / `effect give ... invisibility` で自動スクリーンショット → 体の傾きについてくる / 装備も見えない | ✅ |
| 装備を外す(`curios clear`): 表示が8種とも消える(スクリーンショット)。効果は RCON で測定 — タオルの移動速度 0.11 → 0.10、おにぎりの満腹度 24 → 20、イヤリングの暗視(ambient)あり → なし、カーディガンは値10のオーブで +15 → +10、イヤホンは真上から落とした矢で体力 20 のまま(防いだ)→ 16 | ✅ |
| 再ログイン: クライアントを終了して入り直し、ポーチの中身(`minecraft:container`)とライフログの記録(NBT)が同じ | ✅ |
| 7 ページを一人称で持つ: 両手にページと紙を持って自動スクリーンショットで比べる → 同じ位置・大きさ、向き・明るさも正しい | ✅ |
| 7 絵のテクスチャキャッシュ: 違う絵のページ 300 枚を額縁で壁に並べて同時に映す → キャッシュ 300 枚のまま安定(作り直しを繰り返さない)→ 背を向けると 256 に戻る → キック(ログアウト)で 0 | ✅ |

確認の方法: 専用サーバー(RCON はローカルのみ)にクライアント1台を自動接続し、RCON のコマンドと NBT で値を確かめ、画面は**テスト用の一時的なクライアントのフック**(`run/` に置いた合図のファイルでスクリーンショット・カメラの切り替え・しゃがみキー・ログ出力を行うクラス。コミットしていない)で撮った。テスト環境のウィンドウが縦長(936×1083)のため、一人称の手を撮るときだけ手の視野角を広げた。

キー入力・画面操作・クライアント2台が要るため**手で確認するもの**は、手順書 `docs/MANUAL_CHECK.md`(準備のコマンド → 操作 → 期待する結果、結果のチェック欄つき)にまとめた: ポーチ、ライフログの画面、ノート(道具・ページ・写す・額縁)、拡声器を右クリックで撃つ、表示切り替えボタン・透明化・しゃがみ、クライアント2台、そのほかの効果(貯金箱・剣の金床・リップ・戦利品)。

## 9. 未決定事項

- 「(仮)」の数値の最終確認
- `docs/MANUAL_CHECK.md` による手での確認(§8 の残り)

## 10. 実績(進捗)

1つのタブ「Ideal Utilities」に、ルートと13個。**すべてアイテムを手に入れたとき**(`minecraft:inventory_changed`)に達成する。

- ルート `idealutilities:root`: 13種の**どれか1つ**を手に入れると達成(タブは最初の1つを見つけたときに出る)。アイコンはタオル、背景はピンクのコンクリートパウダー(`minecraft:textures/block/pink_concrete_powder.png`)。チャットには流さない。
- 13個: 親はルート、枠は通常(task)、トーストとチャットのお知らせあり。説明は「「アイテム名」を手に入れる」/ `Obtain <item name>`。
- タイトルは日本語のフレーズ(ja_jp)と、その英訳(en_us、作者の訳)。
- 正本は `tools/data/gen_advancements.py` の表(JSON `data/idealutilities/advancement/` と lang のキー `advancements.idealutilities.<root|id>.title/description` を作る)。

| # | タイトル | 英語 | アイテム |
|---|---|---|---|
| 1 | 信じて進むだけ | Just believe and go. | `towel_that_fights_with_me`(共に戦うタオル) |
| 2 | あのね。 | Hey, listen. | `earphones_that_shield_me`(自分を守るイヤホン) |
| 3 | 自分らしいニュアンスで | In my own nuance. | `earrings_of_inner_light`(内なる光の耳飾り) |
| 4 | これからの私もよろしくね | Future me, please too. | `arcade_prize`(ゲーセンの戦利品) |
| 5 | 自由型のいい子は好き放題 | A free good kid runs wild. | `true_to_self_lady_lipstick`(等身大のレディリップ) |
| 6 | ご褒美は…目を閉じて？ | Reward? Close your eyes. | `pig_dream_piggy_bank`(ピッグドリーム貯金箱) |
| 7 | くずれて　ふれて　ふるえて | Crumble, touch, tremble. | `detour_research_notebook`(みちくさ研究ノート) |
| 8 | 澄み渡った空に | Into the clear sky. | `life_log_to_the_dream`(夢へのライフログ) |
| 9 | 世界で一つ響かせたい | One sound for the world. | `secret_training_cardigan`(ひみつ特訓カーデ) |
| 10 | 無邪気に駆け抜ければ | Run on innocently. | `ever_rolling_source_of_energy`(転がり続ける元気の源) |
| 11 | ひとりきりの部屋で | Alone in my room. | `a_new_me`(新しい、私) |
| 12 | ミチハツヅキ　アスヲシルノ | The path goes on—I know tomorrow. | `everyday_belongings`(いつもの持ち物) |
| 13 | ずっと先もこの声が届くまで | Until this voice reaches far ahead. | `the_me_who_deserves_it`(ふさわしい、私) |

- 注意: `inventory_changed` はプレイヤーの持ち物が変わったときに判定する。ふつうの遊び方(チェスト・考古学で拾う)では必ず持ち物を通るので達成される。`/curios replace` などで持ち物を通さずに直接 Curios の枠に入れた場合は達成されない。
- 確認(専用サーバー + クライアント、2026-11-30): `advancement revoke` のあと13種を `give` → 13個とも達成(サーバーのログの「has made the advancement」、トースト)、ルートも達成、進捗画面のタブにタイトル・説明・背景が出る(自動スクリーンショット)。
