# PCL: LookupTermsTool

- 対象クラス: `mcp/src/main/java/cherry/pnamegen/mcp/LookupTermsTool.java`
- テストクラス: `mcp/src/test/java/cherry/pnamegen/mcp/LookupTermsToolTest.java`
- モード: JUNIT_TO_MATRIX(C01〜C16)
- 概要: MCPのツール`lookup_terms`。検索する語ごとに、見出し語(日本語)または訳語(英語)がその語を含むエントリを、完全一致・短いもの・優先する辞書のものの順に返す。`usedInConversion`で、変換に実際に使われる訳語かどうかを示す。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[辞書]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `finance`(`中途解約` / `解約=cancellation` / `口座=account`)、`common`(`解約=termination` / `口座=account` / `郵便番号` / `メール` / `区分`)の順 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ `name` を含む訳語を持つ4件(`user full name` / `file name` / `name` / `alias name` の順) |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.3 | └ `項目` を含む見出し語を持つ25件 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2 | **[検索する語(terms)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 見出し語 `解約`(両方の辞書にあり、訳語が異なる) | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 訳語 `cancellation` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 見出し語 `口座`(両方の辞書にあり、訳語が同じ) |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ `postal code` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ `postal_code` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ `POSTAL-CODE` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ `ｐｏｓｔａｌ　ｃｏｄｅ` |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ ` postal  code ` |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ `ﾒｰﾙ` |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ `name` |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.11 | └ `項目` |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.12 | └ 該当なし |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.13 | └ 半角空白のみ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.14 | └ 全角空白のみ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.15 | └ `_`(区切り文字のみ) |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.16 | └ `区分` / `解約` / `区分` の3件(重複を含む) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[上限(limit)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 省略 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3.2 | └ `3` |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1 | **[一致したエントリ(matches)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 見出し語が一致・部分一致するエントリを、すべての辞書から返す | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 訳語が一致・部分一致するエントリを返す |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 大文字・小文字、全角・半角(カタカナを含む)、区切り文字(空白・`_`・`-`)の違いを区別せず、完全一致とする |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 空の配列、`totalMatches` は0 |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-2 | **[並び順]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 完全一致、部分一致の順 | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ 同順位では、優先する辞書のものが先 | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 部分一致は、一致した見出し語・訳語の短い順(`file name` → `alias name` → `user full name`) |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.4 | └ 結果は検索する語と同じ順序・同じ件数 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[変換に使われるか(usedInConversion)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 優先する辞書の訳語は `true`、隠れている訳語は `false` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 訳語が同じ場合は、どちらの辞書のものも `true` |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[件数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ `matches` は既定で20件まで、`totalMatches` は全件数(25) |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4.2 | └ `matches` は指定した3件まで、`totalMatches` は全件数(25) |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `LookupTermsToolTest#findsAllTranslationsOfATermAcrossDictionariesAndShowsWhichOneIsUsed` — 複数の辞書にある訳語をすべて返し、変換に使われるものを示す
- C02: `LookupTermsToolTest#findsJapaneseTermsFromAnEnglishWord` — 英単語から見出し語を逆引きする
- C03: `LookupTermsToolTest#sameTranslationInSeveralDictionariesIsShownAsUsedForEach` — 複数の辞書に同じ訳語がある場合
- C04: `LookupTermsToolTest#ignoresDifferencesInCaseWidthAndSeparators` — `postal code`(パラメータ化テストの1ケース目)
- C05: `LookupTermsToolTest#ignoresDifferencesInCaseWidthAndSeparators` — `postal_code`(パラメータ化テストの2ケース目)
- C06: `LookupTermsToolTest#ignoresDifferencesInCaseWidthAndSeparators` — `POSTAL-CODE`(パラメータ化テストの3ケース目)
- C07: `LookupTermsToolTest#ignoresDifferencesInCaseWidthAndSeparators` — `ｐｏｓｔａｌ　ｃｏｄｅ`(パラメータ化テストの4ケース目)
- C08: `LookupTermsToolTest#ignoresDifferencesInCaseWidthAndSeparators` — ` postal  code `(パラメータ化テストの5ケース目)
- C09: `LookupTermsToolTest#ignoresDifferencesInCaseWidthAndSeparators` — `ﾒｰﾙ`(パラメータ化テストの6ケース目)
- C10: `LookupTermsToolTest#ordersExactMatchesFirstThenShorterOnes` — 完全一致、短いものの順に並べる
- C11: `LookupTermsToolTest#limitsTheNumberOfMatchesPerTermAndReportsTheTotal` — 上限の件数まで返し、全件数を示す(省略時・指定時)
- C12: `LookupTermsToolTest#returnsNoMatchesForAnUnknownOrBlankTerm` — 該当なし(パラメータ化テストの1ケース目)
- C13: `LookupTermsToolTest#returnsNoMatchesForAnUnknownOrBlankTerm` — 半角空白のみ(パラメータ化テストの2ケース目)
- C14: `LookupTermsToolTest#returnsNoMatchesForAnUnknownOrBlankTerm` — 全角空白のみ(パラメータ化テストの3ケース目)
- C15: `LookupTermsToolTest#returnsNoMatchesForAnUnknownOrBlankTerm` — `_`(区切り文字のみ)(パラメータ化テストの4ケース目)
- C16: `LookupTermsToolTest#returnsResultsInTheOrderOfTerms` — 複数の語の結果を入力順に返す

## 3. 変換メモ・抜け漏れ/要確認事項
- `usedInConversion`は、辞書の優先順位・照合の規則を再現せず、見出し語を実際に変換して判定する。同梱の辞書の全見出し語について、各辞書単独・全辞書を指定した場合のいずれでも「最初に現れるエントリの訳語」と一致することを、実装時に手作業で確認した(7,877件、不一致0件)。
- 区切り文字のみの語は、すべてのエントリに一致させず、一致なしとする。空文字列は入力スキーマで拒否する([PnamegenMcpServer](PnamegenMcpServer.md))。
