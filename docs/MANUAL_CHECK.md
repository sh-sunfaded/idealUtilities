# Ideal Utilities 手動確認の手順書

SPEC.md §8 のうち、キー入力・画面操作・クライアント2台が必要で自動では確かめられなかった項目を、人が手で確認するための手順。自動で確認済みの項目は SPEC.md §8.1 を参照。

- 各項目は「準備(コマンド例)→ 操作 → 期待する結果」。結果欄の `[ ]` を `[x]`(OK)か `[!]`(NG、下にメモ)にする。
- コマンドの `Dev` は開発用クライアントのプレイヤー名。2台目は `Dev2`。
- 確認した日付・確認した人: ____________________

## 0. 準備

| | 内容 |
|---|---|
| 1台で確認 | `./gradlew runClient` → シングルプレイでワールドを作る(チート ON)。`/gamemode survival` |
| 専用サーバー | `run/eula.txt` に `eula=true`、`run/server.properties` に `online-mode=false`。`./gradlew runServer` → `./gradlew runClient` でマルチプレイの `localhost` に接続。サーバーのコンソールで `op Dev` |
| 2台目のクライアント | IntelliJ の実行構成「Client」を複製し、プログラム引数に `--username Dev2` を足して、並列実行を許可して起動(同じ `run/` を使うのでログが混ざるのは無視してよい) |
| 時間・天気 | `/time set noon`、`/weather clear` |

## 1. 12 いつもの持ち物(ポーチ)

| # | 準備 | 操作 | 期待する結果 | 結果 |
|---|---|---|---|---|
| 1-1 | `/curios replace belt 0 Dev with idealutilities:everyday_belongings` | 画面を何も開いていない状態で **B** | ホッパーと同じ見た目の5マスの画面「いつもの持ち物」が開く | [ ] |
| 1-2 | `/curios clear Dev belt` | **B** | 何も開かない | [ ] |
| 1-3 | `/give Dev idealutilities:everyday_belongings` | 手に持って右クリック | 同じ画面が開く。持っているポーチの枠はクリック・シフトクリック・数字キー・**F**(オフハンドと入れ替え)で動かせない | [ ] |
| 1-4 | 1-1 の状態 | 石などを入れて閉じる → もう一度 **B** | 中身が残っている | [ ] |
| 1-5 | 1-4 の状態 | Curios の画面でポーチを外して手に持ち、右クリック | 同じ中身が入っている(外しても中身は残る) | [ ] |
| 1-6 | 1-1 の状態で **B** で開いておく | サーバーのコンソール(または別の人)で `curios clear Dev belt` | 画面がすぐ閉じる。取り出した物・ポーチの中身が増えていない(複製されない) | [ ] |
| 1-7 | `/give Dev minecraft:shulker_box`、`/give Dev idealutilities:everyday_belongings` | 開いた画面にシュルカーボックスと、もう1つのポーチをクリック・シフトクリックで入れる | どちらも入らない | [ ] |

## 2. 8 夢へのライフログ(一覧画面)

| # | 準備 | 操作 | 期待する結果 | 結果 |
|---|---|---|---|---|
| 2-1 | `/kill Dev` を2回、ベッドを置いて右クリック(夜なら寝る)、`/give Dev idealutilities:life_log_to_the_dream` | ライフログを右クリック | 一覧が新しい順に出る。各行に種類のアイコン・種類・「N日目」・座標、死亡は死因の文、右に「ここから N ブロック」 | [ ] |
| 2-2 | 2-1 | 見出しのタブ(すべて/はじまり/死亡/就寝)を順に押す | その種類だけが出る。下の件数が変わる。タブにマウスを乗せると名前が出る | [ ] |
| 2-3 | `/kill Dev` を合わせて7回以上 | ホイールを回す、右のつまみをドラッグ | 6行より多い分がスクロールで見える。つまみの位置が追従する | [ ] |
| 2-4 | `/execute in minecraft:the_nether run tp Dev 0 100 0` | ライフログを開く | オーバーワールドの記録は距離の代わりに「オーバーワールド」と出る | [ ] |
| 2-5 | 2-1 | 行にマウスを乗せる | 種類・日数・ディメンション・座標・距離・(死亡なら)死因がツールチップで出る | [ ] |
| 2-6 | 2台目(`Dev2`)でもライフログを開く | | `Dev2` 自身の記録だけが出る(他人の記録は見えない) | [ ] |

## 3. 7 みちくさ研究ノート

| # | 準備 | 操作 | 期待する結果 | 結果 |
|---|---|---|---|---|
| 3-1 | `/give Dev idealutilities:detour_research_notebook` | 右クリックで開き、ペンで描く・色を選ぶ・「透明」を選んで描く | 選んだ色で塗れる。透明で塗ったマスは市松模様に戻る | [ ] |
| 3-2 | 3-1 | 消しゴム・塗りつぶし・スポイト(マスを押すとその色になりペンに戻る)・全部消す | それぞれ期待どおり。道具にマウスを乗せると名前が出る | [ ] |
| 3-3 | 3-1 | 元に戻すボタン、**Ctrl+Z** | 1手ずつ戻る | [ ] |
| 3-4 | 3-1 | タイトル行の右のページ送り | 1ページ目は「戻る」が無い、16ページ目は「進む」が無い。表示が「N / 16」 | [ ] |
| 3-5 | 1ページ目に描く | 「進む」→「戻る」 | 1ページ目の絵が残っている。元に戻すの履歴はめくると消える | [ ] |
| 3-6 | 何ページかに描く | 右下の ✓(完了)→ もう一度開く | 全部残っている。ノートのツールチップに最初の絵のプレビューと「絵のあるページ: N / 16」 | [ ] |
| 3-7 | 開いて描く | **Esc** → もう一度開く | 今のページの保存していない分だけ消えている(めくって保存したページは残る) | [ ] |
| 3-8 | `/give Dev minecraft:paper 2`、絵のあるページを開く | 右下の額縁のアイコン(このページを写す) | 紙が1枚減り「研究ノートのページ」が1枚増える。アクションバーに「Nページ目を写した」 | [ ] |
| 3-9 | 紙を持っていない / 白紙のページ | 写す | 「紙がありません」/「白紙のページは写せません」が出て何も増えない。クリエイティブでは紙が無くても写せる | [ ] |
| 3-10 | 壁に額縁を置く | 写したページを持って額縁を右クリック → 額縁を何回か右クリック | 額縁が見えなくなり、塗ったマスだけが壁に乗る(塗っていないマスは壁が見える)。右クリックで 90° ずつ回る(4回で1周) | [ ] |
| 3-11 | 輝く額縁(`/give Dev minecraft:glow_item_frame`)にページ | `/time set midnight` | 輝く額縁の絵だけが明るい | [ ] |
| 3-12 | 3-10 | 額縁(見えない)を叩く | ページがアイテムとして出てくる。もう一度叩くと額縁も壊れる | [ ] |

## 4. 13 ふさわしい、私(拡声器)

| # | 準備 | 操作 | 期待する結果 | 結果 |
|---|---|---|---|---|
| 4-1 | `/give Dev idealutilities:the_me_who_deserves_it` | 右クリック | 拡声器の音(ベル)が鳴り、音符のパーティクルがまっすぐ飛んで 32 ブロックほどで消える。5秒間アイテムが暗くなり使えない(クールタイム) | [ ] |
| 4-2 | `/summon minecraft:cow ~ ~ ~5` | ウシに当てる | ウシが逃げる。当たったところに音符と怒りのパーティクル | [ ] |
| 4-3 | `/summon minecraft:zombified_piglin ~ ~ ~6`(サバイバル) | 当てる | 使用者に向かってくる(ダメージは受けていない) | [ ] |
| 4-4 | `/summon minecraft:zombie ~ ~ ~8`、その近くに `/summon minecraft:villager ~ ~ ~10` | ゾンビが村人を追っている間に当てる | ゾンビが使用者に切り替える | [ ] |
| 4-5 | 村人・2台目のプレイヤーを間に立たせる | その後ろのモブを撃つ | 村人・プレイヤーはすり抜け、後ろのモブに当たる | [ ] |

## 5. 表示切り替えボタン・透明化・しゃがみ(1台)

| # | 準備 | 操作 | 期待する結果 | 結果 |
|---|---|---|---|---|
| 5-1 | 8種を装備(下の「装備コマンド」) | **F5** で三人称にする | 頭(イヤホン・イヤリング)、胸(タオル)、腰の前(チャーム3つ)、服(カーディガン)、腰の後ろ(ポーチ)が見える | [ ] |
| 5-2 | 5-1 | Curios の画面で各スロットの目のボタンを押す | 押したスロットの装備だけ表示が消え、効果は残る。もう一度押すと戻る | [ ] |
| 5-3 | 5-1 | **Shift** でしゃがむ | 装備が体の傾きについてくる | [ ] |
| 5-4 | 5-1 | `/effect give Dev minecraft:invisibility 30` | 体と一緒に装備も見えなくなる | [ ] |

装備コマンド:

```
/curios replace necklace 0 Dev with idealutilities:towel_that_fights_with_me
/curios replace head 0 Dev with idealutilities:earphones_that_shield_me
/curios replace head 1 Dev with idealutilities:earrings_of_inner_light
/curios replace charm 0 Dev with idealutilities:arcade_prize
/curios replace charm 1 Dev with idealutilities:true_to_self_lady_lipstick
/curios replace charm 2 Dev with idealutilities:ever_rolling_source_of_energy
/curios replace body 0 Dev with idealutilities:secret_training_cardigan
/curios replace belt 0 Dev with idealutilities:everyday_belongings
```

## 6. クライアント2台(専用サーバー)

| # | 準備 | 操作 | 期待する結果 | 結果 |
|---|---|---|---|---|
| 6-1 | `Dev` が8種を装備(5 の装備コマンド) | `Dev2` から `Dev` を見る(前・後ろ・横) | 5-1 と同じ位置に全部見える | [ ] |
| 6-2 | 6-1 | `Dev` が Curios の目のボタンで表示を切る | `Dev2` からも見えなくなる | [ ] |
| 6-3 | 6-1 | `/effect give Dev minecraft:invisibility 30` | `Dev2` からも装備が見えない | [ ] |
| 6-4 | `Dev` が額縁にページを飾る | `Dev2` から見る | 同じ絵・同じ向きで見える | [ ] |
| 6-5 | `Dev` がポーチに物を入れ、ライフログを持つ | `Dev` が抜けて入り直す | ポーチの中身・ライフログの記録が残っている | [ ] |

## 7. そのほかの効果(§8「13アイテムすべての効果」の残り)

| # | 準備 | 操作 | 期待する結果 | 結果 |
|---|---|---|---|---|
| 7-1 | `/give Dev idealutilities:pig_dream_piggy_bank`、`/xp add Dev 10 levels` | 置いて右クリック → しゃがみ+素手で右クリック | 預けると1レベル下がり豚の鳴き声、引き出すと次のレベルまで上がり経験値の音。アクションバーに「貯めた経験値: N / 1395」 | [ ] |
| 7-2 | 7-1 | 壊して拾い、ツールチップを見て、置き直して引き出す | 中身がアイテムに残り、置き直しても引き出せる。横に置いたコンパレーターが中身に応じて光る | [ ] |
| 7-3 | `/give Dev idealutilities:a_new_me`、`/give Dev minecraft:anvil`、鋭さ・アンデッド特効・虫特効の本(`/give Dev minecraft:enchanted_book[stored_enchantments={levels:{"minecraft:sharpness":5}}]` など) | 金床で剣に本を順に合成 | 3つとも付く。費用は 39 を超えず「高すぎる!」にならない。何度合成しても費用が上がらない | [ ] |
| 7-4 | `/curios replace charm 0 Dev with idealutilities:true_to_self_lady_lipstick`、村人を出して職業ブロックを置く | 装備あり/なしで同じ村人の取引画面を開く | 装備ありの方が値段が下がる(村の英雄 I 相当)。行商人でも同じ | [ ] |
| 7-5 | `/curios replace charm 0 Dev with idealutilities:arcade_prize` | エンチャントなしのツルハシで石炭鉱石を何個か掘る / ゾンビを倒す | 装備なしより平均して多く落ちる。素手で砂利を掘ったときも増えるか(SPEC で要確認になっている点) | [ ] |

## 8. 入手方法(実際の構造物)

出現率は `tools/test/loot_stats.py` で確認済み(SPEC.md §5.2.1)。ここでは実際の構造物で出てくるかを見る。確率が低いので、テスト用には `/data merge` でチェストのルートテーブルを付け直して何度も開ける(手順の「くり返し」)。

| # | 準備 | 操作 | 期待する結果 | 結果 |
|---|---|---|---|---|
| 8-1 | 新しいワールド(チート ON)、`/gamemode creative` | `/locate structure minecraft:village_plains` → `/tp` → 家のチェストを開ける | バニラの中身に混ざって、ときどき(5〜6%)タオル・リップ・貯金箱・おにぎりが入っている | [ ] |
| 8-2 | 8-1 のチェストの前で | くり返し: `/data merge block <x> <y> <z> {LootTable:"minecraft:chests/village/village_plains_house"}` → 開ける、を20回ほど | 何回かに1回この mod のアイテムが入る。チェストが壊れたりエラーが出たりしない | [ ] |
| 8-3 | `/locate structure minecraft:ancient_city` → `/tp`(暗いので暗視 `/effect give @s minecraft:night_vision 999`) | チェストを開ける(8-2 のくり返しで `minecraft:chests/ancient_city`) | イヤホン・剣・拡声器がまれに入る | [ ] |
| 8-4 | `/locate structure minecraft:trial_chambers` → `/tp`、試練の鍵 `/give @s minecraft:trial_key` | 宝物庫(ボールト)に鍵を使う | 宝物庫から出てくる中に、まれにゲーセンの戦利品が混ざる | [ ] |
| 8-5 | `/locate structure minecraft:ocean_ruin_warm` → `/tp`、ブラシ `/give @s minecraft:brush` | 怪しい砂をブラシで掘る(何個も) | ときどき(5%)内なる光の耳飾りが1個だけ出る。そのときバニラの宝は出ない | [ ] |
| 8-6 | `/locate structure minecraft:trail_ruins` → `/tp`、ブラシ | 怪しい砂利を掘る(レアの場所) | ときどき研究ノートが1個だけ出る | [ ] |
| 8-7 | ほかの場所(`minecraft:mineshaft`、`minecraft:shipwreck`、`minecraft:stronghold`、`minecraft:mansion`、`minecraft:pillager_outpost`、`minecraft:desert_pyramid`、`minecraft:buried_treasure`、`minecraft:end_city`、`minecraft:bastion_remnant`) | 8-2 のくり返しで、それぞれのテーブル(SPEC §5.2)を開ける | 表どおりのアイテムが入ることがある | [ ] |
