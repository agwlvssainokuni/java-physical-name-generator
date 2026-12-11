# PCL: Dictionary

- 対象クラス: `core/src/main/java/cherry/pnamegen/core/lookup/Dictionary.java`(委譲先: `core/src/main/java/cherry/pnamegen/core/lookup/DictionaryIndex.java`)
- テストクラス: `core/src/test/java/cherry/pnamegen/core/lookup/DictionaryTest.java`, `core/src/test/java/cherry/pnamegen/core/lookup/DictionaryPropertyTest.java`
- モード: JUNIT_TO_MATRIX(全列)
- 概要: 複数の`DictionarySource`から構築するイミュータブルな辞書。Trie(`DictionaryIndex`)により、大文字小文字・全角半角を区別しない正規化比較で指定位置からの最長一致検索を提供し、正規化後の重複は先に現れたエントリを優先する。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[辞書の構築(ソース・エントリ)]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ **[ソース数]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1.1 |  └ 単一ソース | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-1.1.2 |  └ 複数ソース(1つ目`名→title`、2つ目`名→name`) |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.2 | └ **[エントリ構成]** |  |  |  |  |  |  |  |  |
| IN | IN-1.2.1 |  └ 前方一致(包含)関係にある見出し語(`顧客` / `顧客名`) | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-1.2.2 |  └ 英字の見出し語(`ID`) |  | ◯ | ◯ | ◯ |  |  |  | ◯ |
| IN | IN-1.2.3 |  └ 同一ソース内で正規化後に同一となる見出し語の重複(`名→name`,`名→title` / `ID`,`id`) |  |  |  |  | ◯ |  |  | ◯ |
| IN | IN-1.2.4 |  └ ソース間で同一の見出し語が重複 |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[検索文字列(text)]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 見出し語と表記まで完全一致(`顧客名` / `ID` / `名`) | ◯ |  | ◯ |  | ◯ |  | ◯ |  |
| IN | IN-2.2 | └ 見出し語の小文字表記(`id`) |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.3 | └ 見出し語の全角表記(`ＩＤ`) |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.4 | └ 一致する見出し語がない(`注文`) |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.5 | └ 既知の見出し語(`顧客`,`顧客名`,`名`,`ID`,`id`,`ｉｄ`)と雑音文字(`検索機能ABC`から0〜3文字)を1〜4個連結した任意の文字列 |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[検索開始位置(fromIndex)]** |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 先頭(`0`) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-3.2 | └ 文字列中の全位置(`0`〜`length-1`) |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[longestMatchの結果]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ より長い一致(`顧客名`)のエントリが返る | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 一致エントリが返る(present) |  | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 同一ソース内で先に登録されたエントリ(`name`)が返る |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.4 | └ 先に指定したソースのエントリ(`title`)が返る |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.5 | └ 空(`Optional.empty()`)が返る |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.6 | └ 全エントリを線形走査する素朴な実装(オラクル: 最長・同長は先勝ち)と`targetTerm`が一致する |  |  |  |  |  |  |  | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `DictionaryTest#prefersLongestMatchOverShorterMatch` — 短い一致より最長一致を優先
- C02: `DictionaryTest#matchingIsCaseAndWidthInsensitive`（`"id"`） — 小文字表記でも一致
- C03: `DictionaryTest#matchingIsCaseAndWidthInsensitive`（`"ID"`） — 同一表記で一致
- C04: `DictionaryTest#matchingIsCaseAndWidthInsensitive`（`"ＩＤ"`） — 全角表記でも一致
- C05: `DictionaryTest#firstEntryByPriorityWinsOnDuplicateNormalizedKey` — 同一ソース内の重複は先勝ち
- C06: `DictionaryTest#returnsEmptyWhenNoEntryMatches` — 一致なしで空
- C07: `DictionaryTest#combinesMultipleSourcesInGivenOrderForPriority` — 複数ソースは指定順で優先
- C08: `DictionaryPropertyTest#matchesNaiveOracleImplementation`（@Property） — Trie実装とオラクル実装の結果が全開始位置で一致

## 3. 変換メモ・抜け漏れ/要確認事項
- `matchingIsCaseAndWidthInsensitive`は入力の異なる3つのassertを3列(C02〜C04)に分割した。
- C08はjqwikの`@Property`によるプロパティベーステスト(入力はランダム生成、既定1000回試行)。オラクル比較(PBT-05)であり、期待値は固定値ではなくテスト内の素朴実装`naiveLongestMatch`で算出される。
- 未網羅: `fromIndex`が負・`length`以上の場合(`length`以上は空、負は`charAt`で例外となる実装)を確認するテストがない。[要確認: `fromIndex`範囲外時の仕様(例外か空か)]。空のソースリスト、エントリ0件のソースも未検証。
- 未網羅: 辞書側の見出し語が全角/大文字の場合(例: 見出し語`ＩＤ`を`id`で検索)はC08の`ｉｄ`が検索文字列側に限られるため例示テストがない。全角スペース(U+3000)の正規化も未検証。
- 未網羅: Trie上で経路は存在するがエントリがない途中ノードで検索文字列が終わる/途切れるケース(例: 見出し語`顧客名`のみで`顧客`を検索)を明示した例示テストがない(C08で偶発的に含まれ得るのみ)。
