# PCL: AsciiTransliterator

- 対象クラス: `core/src/main/java/cherry/pnamegen/core/translate/AsciiTransliterator.java`
- テストクラス: `core/src/test/java/cherry/pnamegen/core/translate/AsciiTransliteratorTest.java`
- モード: JUNIT_TO_MATRIX(C01〜C24)、DIFF_SYNC(OU-3.2を追加)、DIFF_SYNC(C25〜C28を追加)、DIFF_SYNC(C27を差し替え先テストに再対応付け、C29〜C39を追加)
- 概要: 日本語以外の英数字の並びを、NFKC正規化・ギリシャ文字の名前への置換(対応表にない文字はUnicodeの文字名から名前を作る)・ICU4Jの翻字(`Any-Latin; Latin-ASCII`)によりASCII英数字の単語列に変換する。翻字で生じた引用符は除去し、残った英数字以外は単語の区切りとする。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 | C32 | C33 | C34 | C35 | C36 | C37 | C38 | C39 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ASCII・互換文字]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ASCII英数字のみ(`ID123`) | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 全角英数字(`ＩＤ１２３`) |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 合字(`ﬁle`) |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[ASCII以外のラテン文字]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ダイアクリティカルマーク付き(`café`, `Zürich`, `Łódź`) |  |  |  | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 特殊な字形(`ß`, `Æ`, `Ł`, `Ø`) |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[キリル文字]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 硬音記号・軟音記号を含まない(`Москва`) |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 硬音記号`ъ`・軟音記号`ь`を含む(`Объём`, `Мысль`) |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[ハングル]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ `한국` |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ 翻字結果にハイフンを含む(`한국어`→ICUの翻字で`hangug-eo`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5 | **[ギリシャ文字]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 小文字1文字(`α`) |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.2 | └ 大文字(`Δ`, `Ω`, `Σ`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.3 | └ ギリシャ文字の連続(`αβ`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.4 | └ ASCII英字と隣接(`ΔT`, `xΣy`, `µm`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.5 | └ 変種(`ϑ`, `ϕ`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.6 | └ 終止形(`ς`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.7 | └ アクセント付き(`ά`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.8 | └ マイクロ記号`µ`(U+00B5) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.9 | └ 変種`ϵ`(U+03F5、NFKC正規化で`ε`になる) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.10 | └ 古代のギリシャ文字 サン(`ϻ` U+03FB。修正前は名前の対応表になかった) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.11 | └ 古代のギリシャ文字(小文字)(`ϝ` U+03DD, `ϡ` U+03E1, `ϛ` U+03DB, `ϸ` U+03F8, `ͱ` U+0371) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-5.12 | └ 古代のギリシャ文字(大文字)(`Ϝ` U+03DC) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-5.13 | └ 同じ名前の古代文字の異体の連続(`ϙϟ`: U+03D9 ARCHAIC KOPPA + U+03DF KOPPA) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-5.14 | └ 名前の対応表にないギリシャ文字(`ϳ` U+03F3 YOT, `ϗ` U+03D7 KAI SYMBOL) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-5.15 | └ `nameFromUnicodeName`への直接入力(`ϙ`、Unicode名「GREEK SMALL LETTER ARCHAIC KOPPA」) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-5.16 | └ 用字がGREEKの文字(`Character.isLetter`)のうちNFKC正規化後も文字を含むもの全数(U+0000〜U+10FFFFを走査。U+037A `ͺ`等を除く) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-6 | **[複数の用字の混在]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.1 | └ ギリシャ文字・アラビア文字・ハングル・ASCIIの混在(`Ελλάδαمرحبا서울Ωmega`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-7 | **[空文字列]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-7.1 | └ `""` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[単語列の構成]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 1つのASCII単語になる | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ ギリシャ文字1文字が名前1語に置き換わる |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| OU | OU-1.3 | └ ギリシャ文字の前後で単語が分かれる(`[delta, T]`, `[alpha, beta]`, `[x, sigma, y]`, `[mu, m]`, `[koppa, koppa]`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 翻字結果の英数字以外の文字(ハイフン)の位置で単語が分かれる(`[hangug, eo]`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 空リストが返る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[正規化・翻字の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ ASCII部分は大文字小文字を含めそのまま(`ID123`, `T`, `x`, `y`, `m`) | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ NFKC正規化で半角化・合字分解(`ID123`, `file`) |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ ダイアクリティカルマーク除去・字形展開(`cafe`, `Zurich`, `Strasse`, `AEON`, `Lodz`, `Orsted`) |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ キリル文字・ハングルをラテン文字に翻字(`Moskva`, `hangug`) |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 翻字で生じた引用符は除去され単語を分断しない(`Obem`, `Mysl`) |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 大文字のギリシャ文字も小文字の名前になる(`delta`, `omega`, `sigma`, `digamma`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ 変種・終止形・アクセント付きは基本字の名前になる(`theta`, `phi`, `sigma`, `alpha`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.8 | └ `µ`はNFKC正規化でギリシャ文字`μ`となり`mu`になる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.9 | └ [廃止] 名前の表にないギリシャ文字はICU4Jの翻字にフォールバックする(今回の修正でUnicode文字名からの名前に変更したため検証対象なし。OU-2.12を参照) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.10 | └ 古代のギリシャ文字は名前の対応表の名前になる(`digamma`, `koppa`, `sampi`, `stigma`, `san`, `sho`, `heta`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-2.11 | └ 名前が同じ異体(`ϙ`・`ϟ`)はいずれも同じ名前になる(`[koppa, koppa]`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.12 | └ 名前の対応表にないギリシャ文字は、Unicodeの文字名から名前を作る(`yot`, `kai`, `archaickoppa`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| OU | OU-2.13 | └ 文字名から用字名`GREEK`・`SMALL`/`CAPITAL`/`LETTER`/`SYMBOL`等を除き、英小文字・数字のみを連結する(`archaickoppa`、`kai`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| OU | OU-3 | **[不変条件]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ すべての単語が`[A-Za-z0-9]+`に一致 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.2 | └ 単語列が空でない(`assertFalse(words.isEmpty())`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `AsciiTransliteratorTest#transliteratesToASingleAsciiWord`（`ID123`）— →`[ID123]`
- C02: `AsciiTransliteratorTest#transliteratesToASingleAsciiWord`（`ＩＤ１２３`）— →`[ID123]`
- C03: `AsciiTransliteratorTest#transliteratesToASingleAsciiWord`（`ﬁle`）— →`[file]`
- C04: `AsciiTransliteratorTest#transliteratesToASingleAsciiWord`（`café`）— →`[cafe]`
- C05: `AsciiTransliteratorTest#transliteratesToASingleAsciiWord`（`Zürich`）— →`[Zurich]`
- C06: `AsciiTransliteratorTest#transliteratesToASingleAsciiWord`（`Straße`）— →`[Strasse]`
- C07: `AsciiTransliteratorTest#transliteratesToASingleAsciiWord`（`ÆON`）— →`[AEON]`
- C08: `AsciiTransliteratorTest#transliteratesToASingleAsciiWord`（`Łódź`）— →`[Lodz]`
- C09: `AsciiTransliteratorTest#transliteratesToASingleAsciiWord`（`Ørsted`）— →`[Orsted]`
- C10: `AsciiTransliteratorTest#transliteratesToASingleAsciiWord`（`Москва`）— →`[Moskva]`
- C11: `AsciiTransliteratorTest#transliteratesToASingleAsciiWord`（`Объём`）— →`[Obem]`
- C12: `AsciiTransliteratorTest#transliteratesToASingleAsciiWord`（`Мысль`）— →`[Mysl]`
- C13: `AsciiTransliteratorTest#transliteratesToASingleAsciiWord`（`한국`）— →`[hangug]`
- C14: `AsciiTransliteratorTest#replacesEachGreekLetterWithItsNameAsASeparateWord`（`α`）— →`[alpha]`
- C15: `AsciiTransliteratorTest#replacesEachGreekLetterWithItsNameAsASeparateWord`（`ΔT`）— →`[delta, T]`
- C16: `AsciiTransliteratorTest#replacesEachGreekLetterWithItsNameAsASeparateWord`（`αβ`）— →`[alpha, beta]`
- C17: `AsciiTransliteratorTest#replacesEachGreekLetterWithItsNameAsASeparateWord`（`Ω`）— →`[omega]`
- C18: `AsciiTransliteratorTest#replacesEachGreekLetterWithItsNameAsASeparateWord`（`xΣy`）— →`[x, sigma, y]`
- C19: `AsciiTransliteratorTest#handlesGreekVariantsAccentsAndMicroSign`（`ϑ`）— →`[theta]`
- C20: `AsciiTransliteratorTest#handlesGreekVariantsAccentsAndMicroSign`（`ϕ`）— →`[phi]`
- C21: `AsciiTransliteratorTest#handlesGreekVariantsAccentsAndMicroSign`（`ς`）— →`[sigma]`
- C22: `AsciiTransliteratorTest#handlesGreekVariantsAccentsAndMicroSign`（`ά`）— →`[alpha]`
- C23: `AsciiTransliteratorTest#handlesGreekVariantsAccentsAndMicroSign`（`µm`）— →`[mu, m]`
- C24: `AsciiTransliteratorTest#producesOnlyAsciiAlphanumericWords` — 混在文字列の単語列が空でなく、全単語がASCII英数字
- C25: `AsciiTransliteratorTest#replacesGreekVariantEpsilonWithItsName` — `ϵ`→`[epsilon]`
- C26: `AsciiTransliteratorTest#emptyTextProducesNoWords` — `""`→`[]`
- C27: `AsciiTransliteratorTest#replacesArchaicGreekLettersWithTheirNames`（`ϻ`）— →`[san]`（旧`greekLetterWithoutANameFallsBackToTransliteration`から再対応付け）
- C28: `AsciiTransliteratorTest#splitsWordsAtNonAlphanumericsProducedByTransliteration` — `한국어`→`[hangug, eo]`
- C29: `AsciiTransliteratorTest#replacesArchaicGreekLettersWithTheirNames`（`ϝ`）— →`[digamma]`
- C30: `AsciiTransliteratorTest#replacesArchaicGreekLettersWithTheirNames`（`Ϝ`）— →`[digamma]`
- C31: `AsciiTransliteratorTest#replacesArchaicGreekLettersWithTheirNames`（`ϙϟ`）— →`[koppa, koppa]`
- C32: `AsciiTransliteratorTest#replacesArchaicGreekLettersWithTheirNames`（`ϡ`）— →`[sampi]`
- C33: `AsciiTransliteratorTest#replacesArchaicGreekLettersWithTheirNames`（`ϛ`）— →`[stigma]`
- C34: `AsciiTransliteratorTest#replacesArchaicGreekLettersWithTheirNames`（`ϸ`）— →`[sho]`
- C35: `AsciiTransliteratorTest#replacesArchaicGreekLettersWithTheirNames`（`ͱ`）— →`[heta]`
- C36: `AsciiTransliteratorTest#namesGreekLettersMissingFromTheTableFromTheirUnicodeNames`（`ϳ`）— →`[yot]`
- C37: `AsciiTransliteratorTest#namesGreekLettersMissingFromTheTableFromTheirUnicodeNames`（`ϗ`）— →`[kai]`
- C38: `AsciiTransliteratorTest#namesGreekLettersMissingFromTheTableFromTheirUnicodeNames`（`nameFromUnicodeName('ϙ')`）— →`archaickoppa`
- C39: `AsciiTransliteratorTest#neverDropsAnyGreekLetter` — 対象のギリシャ文字すべてで単語列が空でなく、全単語がASCII英数字(全数走査のため1列)

## 3. 変換メモ・抜け漏れ/要確認事項
- 列分割: `@CsvSource`の各行(C01〜C13)、および入力ごとに独立した`assertEquals`を持つ`@Test`(C14〜C18, C19〜C23)は入力値ごとに列を分割した。C24は空でないことの確認とループ内の`assertEquals`から成るが、入力は1つのためまとめて1列とした。
- C24が空リストでも成功してしまう点(従来の要確認事項)は、今回追加した`assertFalse(words.isEmpty())`(OU-3.2)で解消。ただし単語数・各単語の内容は引き続き検証しておらず、アラビア文字`مرحبا`等の期待される翻字結果は未規定。
- 今回追加したテストで解消: 翻字後に残った英数字以外の文字で単語が分かれる分岐(`NON_ALPHANUMERIC`による分割)。ICUの翻字結果にハイフンが生じる`한국어`(→`hangug-eo`)で確認した(C28)。
- 今回追加したテストで解消: 変種`ϵ`(→`epsilon`、C25)、空文字列入力(→空リスト、C26)、名前の表にないギリシャ文字がICU翻字にフォールバックする挙動(`ϻ`、C27。今回の修正でこの挙動は廃止し、C27は`ϻ`→`san`の確認に再対応付けた。OU-2.9は[廃止]として行のみ残す)。
- 未網羅: ASCIIのみの入力でICU翻字器を生成しない(遅延初期化)ことのテストがない。
- `ϵ`(U+03F5)・`ϕ`(U+03D5)はNFKC正規化で`ε`・`φ`になるため、名前の表の`ϵ`・`ϕ`のエントリは実際には参照されていなかった。今回の修正でこれらのエントリを表から削除した。C25・C20は引き続き`ε`・`φ`のエントリで`epsilon`・`phi`になることを確認している。
- 修正済み(今回のテストで検証): 名前の表にないギリシャ文字のうち、ICUの翻字でもASCIIにならない文字(例: 古代文字`ϝ` U+03DD、`ϙ` U+03D9、`ϡ` U+03E1)が黙って消える不具合(従来の要確認事項。`toAsciiWords("ϝ")`→`[]`、`ϝ係数`→`keisuu`)。古代文字(ϝ/Ϝ/ͷ・ϛ・ϙ/ϟ・ϡ/ͳ・ϻ・ϸ・ͱ)を名前の表に追加し(C27・C29〜C35)、表にない文字はUnicodeの文字名から名前を作るようにした(C36〜C38)。どのギリシャ文字も消えないことを全数走査で確認した(C39)。
- C39(`neverDropsAnyGreekLetter`)の全数走査は、用字がGREEKかつ`Character.isLetter`の文字のうち、NFKC正規化後に文字を1つも含まないもの(例: U+037A `ͺ` イオタ下書き→空白+結合記号)を対象外とする。これらは文字ではなく付加記号として扱われ、単語を生成しないことは仕様とする(テストで固定はしていない)。また、全数走査は単語の形式(空でない・ASCII英数字)のみを検証し、個々の名前の妥当性は確認しない。
- 未網羅: `ͷ`(U+0377)・`ͳ`(U+0373)の名前の表のエントリは個別の期待値テストがない(C39で単語が得られることのみ確認)。`nameFromUnicodeName`の文字名が空になる場合の既定値`greek`はテストしていない(ギリシャ文字には文字名があるため通常到達しない)。
- 意図的にテストしない: ICU4Jの翻字器の初期化失敗時に`PhysicalNameConversionException`を送出する経路(クラス初期化の失敗を単体テストで再現するにはクラスローダ操作が必要で、テストの複雑さに見合わないため)、共有翻字器の排他(スレッドセーフ性。単体テストでの再現が不安定になるため)。
- DIFF_SYNC(差分反映): 列の追加・番号変更はなし。C24のテスト変更(空でないことの確認)に合わせてOU-3.2を追加した。
- DIFF_SYNC(差分反映)(2回目): 既存列C01〜C24は番号を維持し、追加4メソッドをC25〜C28として追加した。行はIN-4.2・IN-5.9・IN-5.10・IN-7(IN-7.1)・OU-1.4・OU-1.5・OU-2.9を追加した。
- DIFF_SYNC(差分反映)(3回目): 差し替えられた`greekLetterWithoutANameFallsBackToTransliteration`の列C27は、削除せず差し替え先`replacesArchaicGreekLettersWithTheirNames`の`ϻ`→`[san]`のアサーションに再対応付けた(OU-2.9・OU-3.1・OU-3.2の◯を外し、OU-1.2・OU-2.10に◯)。既存列C01〜C28は番号を維持し、追加分をC29〜C39として追加した(`replacesArchaicGreekLettersWithTheirNames`の残り7件をC29〜C35、`namesGreekLettersMissingFromTheTableFromTheirUnicodeNames`の3件をC36〜C38、`neverDropsAnyGreekLetter`をC39)。行はIN-5.11〜IN-5.16・OU-2.10〜OU-2.13を追加し、IN-5.10・OU-1.3・OU-2.6の文言を更新、OU-2.9は挙動の廃止に伴い[廃止]として行のみ残した(◯なし)。
