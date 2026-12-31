# PCL: RomajiConverter

- 対象クラス: `core/src/main/java/cherry/pnamegen/core/translate/RomajiConverter.java`(+ パッケージプライベート `core/src/main/java/cherry/pnamegen/core/translate/KanaRomajiTable.java`)
- テストクラス: `core/src/test/java/cherry/pnamegen/core/translate/RomajiConverterTest.java`, `core/src/test/java/cherry/pnamegen/core/translate/RomajiConverterPropertyTest.java`
- モード: JUNIT_TO_MATRIX(C01〜C37)、DIFF_SYNC(C38〜C51を追加)、DIFF_SYNC(C52〜C62を追加)、DIFF_SYNC(C63〜C66を追加)、DIFF_SYNC(C67〜C71を追加)
- 概要: 日本語文字列をNFKC正規化後にKuromojiで形態素解析し、物理名として自然な粒度の単語(接頭詞・接尾辞の結合、数詞の結合、助詞・助動詞の除去。ただし、ひらがなのみの文字列は形態素で分けず表記どおり1語とし、全体が助詞・助動詞のみなら0語)に分け、各単語の読みを`KanaRomajiTable`でヘボン式ローマ字(小文字)に変換する。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 | C32 | C33 | C34 | C35 | C36 | C37 | C38 | C39 | C40 | C41 | C42 | C43 | C44 | C45 | C46 | C47 | C48 | C49 | C50 | C51 | C52 | C53 | C54 | C55 | C56 | C57 | C58 | C59 | C60 | C61 | C62 | C63 | C64 | C65 | C66 | C67 | C68 | C69 | C70 | C71 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力の文字種]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 漢字のみ(`検索機能`, `顧客名`, `検索`, `東京都` 等) | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  |  |
| IN | IN-1.2 | └ 漢字+ひらがな(`処理済み`, `商品の価格`) |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ カタカナ(長音含む)+漢字(`ユーザー情報`) |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ ひらがなのみ(`の`, `さとう`, `からの`, `てがみ`, `しょうひんのかかく` 等) |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ 全角カタカナのみ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 半角カタカナ(半角濁点を含む)(`ｶﾅ`, `ｶﾞｲﾄﾞ`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.7 | └ 踊り字`々`を含む漢字(`佐々木`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 形態素解析辞書に読みのない漢字`𠮷`を含む(`𠮷野家`) |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.9 | └ ランダム生成: ひらがな(清音・`を`・`ん`)・`カタカナ`・`検索顧客名前`から1〜6文字(jqwik) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ カタカナ+対応表にない記号(`ア・イ`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ ランダム生成: ひらがな(清音・濁音・半濁音・`を`・`ん`・小書きの`ゃゅょっ`)と長音記号`ー`から1〜8文字(jqwik) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[形態素の構成]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 名詞の連続(`検索機能`, `社員番号`, `最終更新日時`, `ユーザー情報`) | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 名詞+接尾辞(`顧客名`, `取引先担当者`, `東京都`, `処理済み`) |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 接頭詞+名詞(`未処理`, `旧住所`) |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.4 | └ 接頭詞+連続する数詞+名詞(`第一営業部`) |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 名詞+助詞+名詞(`商品の価格`) |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.6 | └ 助詞のみ(`の`) |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 後続の語がない接頭詞のみ(`未`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.8 | └ 名詞+接尾辞+助動詞(`削除済みです`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 名詞+助動詞+名詞(`必要な項目`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 接頭詞+連続する数詞(`第十二`: `第`/`十`/`二`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ 形態素解析辞書に読みのない未知語(表記をカタカナ化して読みとする: `ヴ`, `マッ`, `カッオ`, `アンー`, `ア・イ`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.12 | └ 複数の助詞の連続のみ(`からの`, `での`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.13 | └ ひらがなのみの語で、修正前は一部が助詞・助動詞と判定され壊れていたもの(`てがみ`, `にもつ`, `ほんや`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.14 | └ ひらがなのみの語(その他: `もとや`, `やおや`, `ふりがな`, `さとう`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.15 | └ ひらがなのみで助詞を含む句(`しょうひんのかかく`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[カナ表記の特徴]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 長音記号`ー`(`ユーザー`, `フォーム`, `パーティー`, `ツァー`, `クォーツ`) |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 小書きの母音字との組み合わせ(外来語音: `ファ` `フォ` `ウィ` `ウェ` `ヴァ` `ディ` `ティ` `チェ` `シェ` `ジェ` `ツァ` `クォ`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 促音`ッ`+`チ`系(`マッチ`, `キッチン`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 促音`ッ`+その他の子音(`チェック`, `ジェット`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 単独で現れた小書きの仮名(`ァ`, `ュ`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 拗音(`キャ`, `ショ`, `リョ`, `ニュ`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ `ヲ` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ `ヴ`単独 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.9 | └ 語末の促音(`マッ`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.10 | └ 母音の前の促音(`カッオ`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.11 | └ `ン`の後の長音記号(`アンー`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.12 | └ 対応表にない文字(中黒`・`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.13 | └ `ン`の後に母音・ヤ行が続く(`金融`, `千円`, `原因`, `単位`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1 | **[単語分割(戻り値のList)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 名詞ごとに別の単語になる(`[kensaku, kinou]`, `[shain, bangou]`, `[saishuu, koushin, nichiji]`, `[yuuzaa, jouhou]`) | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 接尾辞は先行する語につながる(`[kokyakumei]`, `[torihikisaki, tantousha]`, `[toukyouto]`, `[shorizumi]`) |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 接頭詞は後続の語につながる(`[mishori]`, `[kyuujuusho]`) |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.4 | └ 連続する数詞は1語にまとまる(`[daiichi, eigyoubu]`) |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 助詞は除去され単語の区切りになる(`[shouhin, kakaku]`) |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.6 | └ 助詞のみの入力は空リスト(複数の助詞の連続を含む) |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 読みを推定できない文字は除かれ、他の語は残る(`[noya]`) |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 後続の語がない接頭詞はそれ自体が1語になる(`[mi]`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.9 | └ 助動詞は除去され単語の区切りになる(`[sakujozumi]`, `[hitsuyou, koumoku]`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.10 | └ 接頭詞と3つ以上の形態素の数詞が1語にまとまる(`[daijuuni]`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.11 | └ ひらがなのみの入力は形態素で分けず1語になる(`[tegami]`, `[nimotsu]`, `[honya]` 等) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.12 | └ ひらがなのみの入力では助詞も除去されず語に含まれる(`[shouhinnokakaku]`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[ローマ字表記(単語を連結した結果)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ ひらがなをヘボン式に変換(`satou`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 漢字は推定した読みで変換(`kensaku`, `sasaki`, `toukyouto`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ 外来語音を表記(`fairu` `foomu` `windou` `webu` `vaiorin` `disuku` `paatii` `chekku` `shea` `jetto` `tsaa` `kwootsu`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 長音は直前の母音を重ねる(`yuuzaa`, `foomu`, `paatii`, `tsaa`, `kwootsu`) |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 促音は後続の子音を重ねる(`chekku`, `jetto`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ `チ`系の前の促音は`t`とする(`matchi`, `kitchin`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ 単独の小書きの仮名を落とさない(`a`, `yu`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.8 | └ 半角カタカナを正規化してから変換(`kana`, `gaido`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.9 | └ 拗音を表記(`kyanseru`, `shou`, `ryou`, `nyuusu`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.10 | └ `ヲ`→`o`、`ヴ`→`vu` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.11 | └ 後続に子音がない促音は何も重ねない(`ma`, `kao`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.12 | └ `ン`の後の長音は何も加えない(`an`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.13 | └ 対応表にない文字は読み飛ばす(`ai`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.14 | └ ひらがなのみの語を表記どおりヘボン式に変換(`tegami`, `nimotsu`, `honya`, `motoya`, `yaoya`, `furigana`, `satou`, `shouhinnokakaku`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.15 | └ `ン`は母音・ヤ行の前でもアポストロフィで区別せず`n`と表記する(`kinyuu`, `senen`, `genin`, `tani`。読みが曖昧になるのは仕様) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-3 | **[不変条件(プロパティ)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ すべての単語が空でない英小文字のみ(`[a-z]+`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ ひらがなのみの入力は、全体のローマ字表記(`KanaRomajiTable.toHepburn(Characters.toKatakana(text))`)1語か空リストのいずれか |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[単語の表記(`Word#text`)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 接頭詞・接尾辞をつなげた語全体の表記になり、助詞は含まない(`未処理`, `取引先`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-4.2 | └ ひらがなのみの語・単独の接頭詞は入力の表記のまま(`てがみ`, `未`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-4.3 | └ NFKC正規化後の表記になる(`ｶﾅ`→`カナ`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4.4 | └ 読みを推定できない語は、表記を保ったままローマ字が空文字列になる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `RomajiConverterTest#splitsIntoWordsByMorpheme`（`検索機能`）— →`[kensaku, kinou]`
- C02: `RomajiConverterTest#splitsIntoWordsByMorpheme`（`社員番号`）— →`[shain, bangou]`
- C03: `RomajiConverterTest#splitsIntoWordsByMorpheme`（`最終更新日時`）— →`[saishuu, koushin, nichiji]`
- C04: `RomajiConverterTest#splitsIntoWordsByMorpheme`（`ユーザー情報`）— →`[yuuzaa, jouhou]`
- C05: `RomajiConverterTest#splitsIntoWordsByMorpheme`（`顧客名`）— →`[kokyakumei]`
- C06: `RomajiConverterTest#splitsIntoWordsByMorpheme`（`取引先担当者`）— →`[torihikisaki, tantousha]`
- C07: `RomajiConverterTest#splitsIntoWordsByMorpheme`（`東京都`）— →`[toukyouto]`
- C08: `RomajiConverterTest#splitsIntoWordsByMorpheme`（`処理済み`）— →`[shorizumi]`
- C09: `RomajiConverterTest#splitsIntoWordsByMorpheme`（`未処理`）— →`[mishori]`
- C10: `RomajiConverterTest#splitsIntoWordsByMorpheme`（`旧住所`）— →`[kyuujuusho]`
- C11: `RomajiConverterTest#splitsIntoWordsByMorpheme`（`第一営業部`）— →`[daiichi, eigyoubu]`
- C12: `RomajiConverterTest#splitsIntoWordsByMorpheme`（`商品の価格`）— →`[shouhin, kakaku]`
- C13: `RomajiConverterTest#particleOnlyTextProducesNoWords`（`の`）— →`[]`
- C14: `RomajiConverterTest#unreadableCharacterIsDroppedWithoutBreakingOtherWords` — `𠮷野家`→`[noya]`
- C15: `RomajiConverterTest#convertsHiraganaToHepburnRomaji` — `さとう`→`satou`
- C16: `RomajiConverterTest#convertsKanjiViaEstimatedReading` — `検索`→`kensaku`
- C17: `RomajiConverterTest#convertsForeignSoundsWrittenWithSmallKana`（`ファイル`）— →`fairu`
- C18: `RomajiConverterTest#convertsForeignSoundsWrittenWithSmallKana`（`フォーム`）— →`foomu`
- C19: `RomajiConverterTest#convertsForeignSoundsWrittenWithSmallKana`（`ウィンドウ`）— →`windou`
- C20: `RomajiConverterTest#convertsForeignSoundsWrittenWithSmallKana`（`ウェブ`）— →`webu`
- C21: `RomajiConverterTest#convertsForeignSoundsWrittenWithSmallKana`（`ヴァイオリン`）— →`vaiorin`
- C22: `RomajiConverterTest#convertsForeignSoundsWrittenWithSmallKana`（`ディスク`）— →`disuku`
- C23: `RomajiConverterTest#convertsForeignSoundsWrittenWithSmallKana`（`パーティー`）— →`paatii`
- C24: `RomajiConverterTest#convertsForeignSoundsWrittenWithSmallKana`（`チェック`）— →`chekku`
- C25: `RomajiConverterTest#convertsForeignSoundsWrittenWithSmallKana`（`シェア`）— →`shea`
- C26: `RomajiConverterTest#convertsForeignSoundsWrittenWithSmallKana`（`ジェット`）— →`jetto`
- C27: `RomajiConverterTest#convertsForeignSoundsWrittenWithSmallKana`（`ツァー`）— →`tsaa`
- C28: `RomajiConverterTest#convertsForeignSoundsWrittenWithSmallKana`（`クォーツ`）— →`kwootsu`
- C29: `RomajiConverterTest#geminateConsonantBeforeChIsWrittenAsT`（`マッチ`）— →`matchi`
- C30: `RomajiConverterTest#geminateConsonantBeforeChIsWrittenAsT`（`キッチン`）— →`kitchin`
- C31: `RomajiConverterTest#lonelySmallKanaIsNotDropped`（`ァ`）— →`a`
- C32: `RomajiConverterTest#lonelySmallKanaIsNotDropped`（`ュ`）— →`yu`
- C33: `RomajiConverterTest#normalizesHalfWidthKatakanaBeforeConversion`（`ｶﾅ`）— →`kana`
- C34: `RomajiConverterTest#normalizesHalfWidthKatakanaBeforeConversion`（`ｶﾞｲﾄﾞ`）— →`gaido`
- C35: `RomajiConverterTest#convertsKanjiWithIterationMark` — `佐々木`→`sasaki`
- C36: `RomajiConverterTest#convertsMultiKanjiWordViaEstimatedReading` — `東京都`→`toukyouto`
- C37: `RomajiConverterPropertyTest#everyWordIsNonEmptyLowercaseAsciiLetters`（jqwik @Property）— 全単語が`[a-z]+`
- C38: `RomajiConverterTest#prefixWithoutFollowingWordBecomesAWordByItself` — `未`→`[mi]`
- C39: `RomajiConverterTest#auxiliaryVerbIsRemovedAndSeparatesWords`（`削除済みです`）— →`[sakujozumi]`
- C40: `RomajiConverterTest#auxiliaryVerbIsRemovedAndSeparatesWords`（`必要な項目`）— →`[hitsuyou, koumoku]`
- C41: `RomajiConverterTest#joinsPrefixAndConsecutiveNumeralsIntoOneWord` — `第十二`→`[daijuuni]`
- C42: `RomajiConverterTest#convertsYoonDigraphs`（`キャンセル`）— →`kyanseru`
- C43: `RomajiConverterTest#convertsYoonDigraphs`（`ショウ`）— →`shou`
- C44: `RomajiConverterTest#convertsYoonDigraphs`（`リョウ`）— →`ryou`
- C45: `RomajiConverterTest#convertsYoonDigraphs`（`ニュース`）— →`nyuusu`
- C46: `RomajiConverterTest#convertsWoAndVu`（`ヲ`）— →`o`
- C47: `RomajiConverterTest#convertsWoAndVu`（`ヴ`）— →`vu`
- C48: `RomajiConverterTest#geminateMarkWithoutFollowingConsonantDoublesNothing`（`マッ`）— →`ma`
- C49: `RomajiConverterTest#geminateMarkWithoutFollowingConsonantDoublesNothing`（`カッオ`）— →`kao`
- C50: `RomajiConverterTest#longVowelMarkAfterSyllabicNAddsNothing` — `アンー`→`an`
- C51: `RomajiConverterTest#skipsCharactersNotInTheTable` — `ア・イ`→`ai`
- C52: `RomajiConverterTest#particleOnlyTextProducesNoWords`（`からの`）— →`[]`
- C53: `RomajiConverterTest#particleOnlyTextProducesNoWords`（`での`）— →`[]`
- C54: `RomajiConverterTest#hiraganaOnlyTextBecomesASingleWordAsWritten`（`てがみ`）— →`[tegami]`
- C55: `RomajiConverterTest#hiraganaOnlyTextBecomesASingleWordAsWritten`（`にもつ`）— →`[nimotsu]`
- C56: `RomajiConverterTest#hiraganaOnlyTextBecomesASingleWordAsWritten`（`ほんや`）— →`[honya]`
- C57: `RomajiConverterTest#hiraganaOnlyTextBecomesASingleWordAsWritten`（`もとや`）— →`[motoya]`
- C58: `RomajiConverterTest#hiraganaOnlyTextBecomesASingleWordAsWritten`（`やおや`）— →`[yaoya]`
- C59: `RomajiConverterTest#hiraganaOnlyTextBecomesASingleWordAsWritten`（`ふりがな`）— →`[furigana]`
- C60: `RomajiConverterTest#hiraganaOnlyTextBecomesASingleWordAsWritten`（`さとう`）— →`[satou]`
- C61: `RomajiConverterTest#hiraganaOnlyTextIsNotSplitEvenIfItContainsParticles` — `しょうひんのかかく`→`[shouhinnokakaku]`
- C62: `RomajiConverterPropertyTest#hiraganaOnlyTextBecomesItsFullRomanizationOrNothing`（jqwik @Property）— ひらがなのみの入力は全体のローマ字表記1語か空リスト
- C63: `RomajiConverterTest#syllabicNBeforeVowelOrYIsWrittenAsPlainN`（`金融`）— →`kinyuu`
- C64: `RomajiConverterTest#syllabicNBeforeVowelOrYIsWrittenAsPlainN`（`千円`）— →`senen`
- C65: `RomajiConverterTest#syllabicNBeforeVowelOrYIsWrittenAsPlainN`（`原因`）— →`genin`
- C66: `RomajiConverterTest#syllabicNBeforeVowelOrYIsWrittenAsPlainN`（`単位`）— →`tani`
- C67: `RomajiConverterTest#eachWordKeepsItsOriginalText`（`未処理の取引先`）— →`未処理`/`mishori`、`取引先`/`torihikisaki`
- C68: `RomajiConverterTest#eachWordKeepsItsOriginalText`（`てがみ`）— →`てがみ`/`tegami`
- C69: `RomajiConverterTest#eachWordKeepsItsOriginalText`（`未`）— →`未`/`mi`
- C70: `RomajiConverterTest#eachWordKeepsItsOriginalText`（`ｶﾅ`）— →`カナ`/`kana`
- C71: `RomajiConverterTest#unreadableWordIsKeptWithEmptyRomaji` — `𠮷`→`𠮷`/空文字列

## 3. 変換メモ・抜け漏れ/要確認事項
- 列分割: `@CsvSource`の各行(C01〜C12, C17〜C28)、および複数の独立した`assertEquals`を持つ`@Test`(C29〜C34)は入力値ごとに列を分割した。C15〜C36のうち`romaji()`ヘルパー経由のテストは単語を連結した結果のみを検証しており、単語分割は確認対象外(OU-2のみに◯)。
- C37はjqwikのプロパティベーステスト(入力はランダム生成、既定1000回試行)。不変条件は単語の形式(`[a-z]+`)のみで、読み・単語分割の正しさは確認していない。
- 重複: C07(`splitsIntoWordsByMorpheme`の`東京都`)とC36(`convertsMultiKanjiWordViaEstimatedReading`)は同一入力で、C36は連結結果のみの確認のためC07に包含される。
- 修正済み(今回のテストで検証): ひらがなのみの語が、形態素解析で助詞・助動詞と判定された部分の除去により壊れる不具合(従来の要確認事項。例: `てがみ`→`mi`、`にもつ`→`motsu`、`ほんや`→`hon`)。ひらがなのみの文字列は形態素で分けず表記どおり1語とし、全体が助詞・助動詞のみの場合は0語とする仕様とした(C52〜C61)。C62(jqwik)で、ひらがなのみの任意の入力が全体のローマ字表記1語か空リストのいずれかになる(語の一部が失われない)ことを確認した。
- 残る制約(仕様として記録、今回は修正しない): ひらがなのみの句に含まれる助詞では分割しない(`しょうひんのかかく`→`[shouhinnokakaku]`。C61でこの挙動を固定)。また、ひらがなのみの判定は`toWords`に渡された文字列全体に対して行うため、辞書語の直後に続くひらがなの並びは先頭の助詞を含めて1語になる(`PhysicalNameConverter`で辞書に`顧客`がある場合の`顧客のてがみ`→`customer_notegami`。テストなし)。
- 今回追加したテストで解消: 後続の語がない接頭詞を単独の1語とする分岐(`finish()`、C38)、助動詞の除去(C39・C40)、Javadoc例`第十二→daijuuni`(C41)、未知語の読みを表記のカタカナ化で代用する分岐(`readingOf`、C47〜C51。いずれもKuromojiの読みが`*`となる入力であることを確認済み)。
- 今回追加したテストで解消(`KanaRomajiTable`): 拗音(C42〜C45)、`ヲ`→`o`・`ヴ`単独(C46・C47)、促音が語末・母音の前にある場合(C48・C49)、長音が`ン`の後に来る場合(C50)、表にない文字の読み飛ばし(C51)。
- 未網羅(`KanaRomajiTable`): `ヂ`/`ヅ`・`ヰ`/`ヱ`のテストがない。
- 仕様の決定(撥音の表記): `ン`は母音・ヤ行の前でもアポストロフィ(`n'`)で区別せず常に`n`と表記する(アポストロフィは識別子に使えないため)。そのため読みが曖昧になる場合がある(例: `金融`→`kinyuu`は`きにゅう`とも読める、`原因`→`genin`、`単位`→`tani`)が、仕様として許容する。長音は直前の母音を重ねて表記し、マクロンは使わない(OU-2.4)。この仕様は`KanaRomajiTable`のJavadocと`core/README.md`に記載されており、C63〜C66で固定した。
- 意図的にテストしない: Kuromojiトークナイザの初期化失敗時に`PhysicalNameConversionException`を送出する経路(クラス初期化の失敗を単体テストで再現するにはクラスローダ操作が必要で、テストの複雑さに見合わないため)、共有トークナイザのスレッドセーフ性(Kuromojiのライブラリ側の保証に依存し、単体テストでの再現が不安定になるため)。
- 意図的にテストしない: 既知の不具合(ひらがなのみの語の助詞除去による破損)は、修正方針(期待値)が未決定のため、現状の誤った出力をテストで固定しない。→ 修正済み(今回のテストで検証、C52〜C62)。
- 期待値の決め方: 拗音・促音・長音のケース(C42〜C51)は、Kuromojiの読みがそのまま(または表記のカタカナ化で)使われるカタカナ語を入力とし、ヘボン式の規則と`KanaRomajiTable`の表の意味から期待値を定めた。撥音は表のとおり常に`n`とするため(例: `キャンプ`→`kyanpu`、伝統的ヘボン式の`kyampu`とは異なる)、拗音の例には`p`/`b`/`m`の前の撥音を含まない`キャンセル`を用いた。
- DIFF_SYNC(差分反映): 既存列C01〜C37は番号を維持し、追加8メソッドをC38〜C51として追加した(`@CsvSource`の各行・入力ごとの`assertEquals`を1列ずつに分割)。行はIN-1.10・IN-2.7〜IN-2.11・IN-3.6〜IN-3.12・OU-1.8〜OU-1.10・OU-2.9〜OU-2.13を追加した。
- DIFF_SYNC(差分反映)(2回目): 既存列C01〜C51は番号を維持し、`particleOnlyTextProducesNoWords`に追加されたアサーション2件をC52・C53、追加メソッド`hiraganaOnlyTextBecomesASingleWordAsWritten`の`@CsvSource`7行をC54〜C60、`hiraganaOnlyTextIsNotSplitEvenIfItContainsParticles`をC61、`RomajiConverterPropertyTest#hiraganaOnlyTextBecomesItsFullRomanizationOrNothing`をC62として追加した。行はIN-1.11・IN-2.12〜IN-2.15・OU-1.11・OU-1.12・OU-2.14・OU-3.2を追加し、IN-1.4・OU-1.6の文言を更新した。

- DIFF_SYNC(差分反映)(3回目): 既存列C01〜C62は番号を維持し、追加メソッド`syllabicNBeforeVowelOrYIsWrittenAsPlainN`の`@CsvSource`4行をC63〜C66として追加した(1行=1列)。`romaji()`ヘルパー経由で連結結果のみを検証するため、OUはOU-2(ローマ字表記)のみに◯を付けた。行はIN-3.13・OU-2.15を追加した。
- DIFF_SYNC(差分反映)(4回目): `toRomajiWords`(ローマ字の列)を`toWords`(表記とローマ字の対の列)に変更し、読みを推定できない語を捨てずに空のローマ字で返すようにした(辞書にない語として検出できるようにするため。物理名から除くのは`TranslationResolver`の責務)。既存列C01〜C66は番号を維持し、テストのヘルパー`romajiWords()`(ローマ字のみを取り出し、空を除く)経由の検証とした。そのためOU-1.7・OU-3.1は、空のローマ字を除いた列に対する確認である。追加2メソッドをC67〜C71として追加した(`eachWordKeepsItsOriginalText`は入力ごとに分割)。行はOU-4を追加した。
