# PCL: Dictionary

- 対象クラス: `core/src/main/java/cherry/pnamegen/core/lookup/Dictionary.java`(委譲先: `core/src/main/java/cherry/pnamegen/core/lookup/DictionaryIndex.java`)
- テストクラス: `core/src/test/java/cherry/pnamegen/core/lookup/DictionaryTest.java`, `core/src/test/java/cherry/pnamegen/core/lookup/DictionaryPropertyTest.java`
- モード: JUNIT_TO_MATRIX(C01〜C08)、DIFF_SYNC(C09〜C13を追加)、DIFF_SYNC(C14〜C16を追加)
- 概要: 複数の`DictionarySource`から構築するイミュータブルな辞書。Trie(`DictionaryIndex`)により、大文字小文字・全角半角を区別しない正規化比較で指定位置からの最長一致検索を提供し、正規化後の重複は先に現れたエントリを優先する。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[辞書の構築(ソース・エントリ)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ **[ソース数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1.1 |  └ 単一ソース | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.1.2 |  └ 複数ソース(1つ目`名→title`、2つ目`名→name`) |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1.3 |  └ ソースなし(空リスト) |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ **[エントリ構成]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2.1 |  └ 前方一致(包含)関係にある見出し語(`顧客` / `顧客名`) | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2.2 |  └ 英字の見出し語(`ID`) |  | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2.3 |  └ 同一ソース内で正規化後に同一となる見出し語の重複(`名→name`,`名→title` / `ID`,`id`) |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2.4 |  └ ソース間で同一の見出し語が重複 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2.5 |  └ 全角英字の見出し語(`ＩＤ`) |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.2.6 |  └ 全角スペース(U+3000)を含む見出し語(`顧客　名`) |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.2.7 |  └ `顧客名`のみ(`顧客`のエントリはない) |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-1.2.8 |  └ `顧客→customer`のみ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[検索文字列(text)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 見出し語と表記まで完全一致(`顧客名` / `ID` / `名`) | ◯ |  | ◯ |  | ◯ |  | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 見出し語の小文字表記(`id`) |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.3 | └ 見出し語の全角表記(`ＩＤ`) |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 一致する見出し語がない(`注文` / 辞書が空の状態で`顧客`) |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 既知の見出し語(`顧客`,`顧客名`,`名`,`ID`,`id`,`ｉｄ`)と雑音文字(`検索機能ABC`から0〜3文字)を1〜4個連結した任意の文字列 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 半角スペースを含む(`顧客 名`) |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.7 | └ 見出し語の途中で文字列が終わる(`顧客`) |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.8 | └ 見出し語の途中から別の文字に分かれる(`顧客番号`) |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3 | **[検索開始位置(fromIndex)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 先頭(`0`) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-3.2 | └ 文字列中の全位置(`0`〜`length-1`) |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 文字列の末尾(`text.length()`、`顧客`に対して`2`) |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.4 | └ 負(`-1`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.5 | └ `text.length()`を超える(`顧客`に対して`3`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[longestMatchの結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ より長い一致(`顧客名`)のエントリが返る | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 一致エントリが返る(present) |  | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.3 | └ 同一ソース内で先に登録されたエントリ(`name`)が返る |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 先に指定したソースのエントリ(`title`)が返る |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 空(`Optional.empty()`)が返る |  |  |  |  |  | ◯ |  |  | ◯ |  |  | ◯ | ◯ | ◯ |  |  |
| OU | OU-1.6 | └ 全エントリを線形走査する素朴な実装(オラクル: 最長・同長は先勝ち)と`targetTerm`が一致する |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 返るエントリの見出し語は辞書の表記のまま(`ＩＤ`) |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2 | **[例外]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ `IndexOutOfBoundsException`が送出される |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `DictionaryTest#prefersLongestMatchOverShorterMatch` — 短い一致より最長一致を優先
- C02: `DictionaryTest#matchingIsCaseAndWidthInsensitive`（`"id"`） — 小文字表記でも一致
- C03: `DictionaryTest#matchingIsCaseAndWidthInsensitive`（`"ID"`） — 同一表記で一致
- C04: `DictionaryTest#matchingIsCaseAndWidthInsensitive`（`"ＩＤ"`） — 全角表記でも一致
- C05: `DictionaryTest#firstEntryByPriorityWinsOnDuplicateNormalizedKey` — 同一ソース内の重複は先勝ち
- C06: `DictionaryTest#returnsEmptyWhenNoEntryMatches` — 一致なしで空
- C07: `DictionaryTest#combinesMultipleSourcesInGivenOrderForPriority` — 複数ソースは指定順で優先
- C08: `DictionaryPropertyTest#matchesNaiveOracleImplementation`（@Property） — Trie実装とオラクル実装の結果が全開始位置で一致
- C09: `DictionaryTest#returnsEmptyWhenThereAreNoSources` — ソースなしでは一致しない
- C10: `DictionaryTest#normalizesSourceTermOnTheDictionarySideToo` — 辞書側の全角見出し語`ＩＤ`に`id`で一致
- C11: `DictionaryTest#fullWidthSpaceInSourceTermMatchesHalfWidthSpace` — 見出し語の全角スペースが半角スペースに一致
- C12: `DictionaryTest#returnsEmptyWhenTextIsOnlyAPrefixOfAnEntry`（`顧客`） — Trieの途中ノード(エントリなし)で文字列が終わると空
- C13: `DictionaryTest#returnsEmptyWhenTextIsOnlyAPrefixOfAnEntry`（`顧客番号`） — Trieの途中ノード(エントリなし)で経路が途切れると空
- C14: `DictionaryTest#searchingFromTheEndOfTextFindsNothing` — `fromIndex`が`text.length()`(文字列の末尾)の場合は空
- C15: `DictionaryTest#rejectsSearchPositionOutOfRange`（`-1`） — 負の`fromIndex`は`IndexOutOfBoundsException`
- C16: `DictionaryTest#rejectsSearchPositionOutOfRange`（`3`） — `text.length()`を超える`fromIndex`は`IndexOutOfBoundsException`

## 3. 変換メモ・抜け漏れ/要確認事項
- `matchingIsCaseAndWidthInsensitive`は入力の異なる3つのassertを3列(C02〜C04)に分割した。
- C08はjqwikの`@Property`によるプロパティベーステスト(入力はランダム生成、既定1000回試行)。オラクル比較(PBT-05)であり、期待値は固定値ではなくテスト内の素朴実装`naiveLongestMatch`で算出される。
- `fromIndex`が負・`length`以上の場合(`length`以上は空、負は`charAt`で例外となる実装)を確認するテストがなかった点 → 解消(仕様決定とコード修正): `Dictionary#longestMatch`は`0 <= fromIndex <= text.length()`を要求し(`Objects.checkFromToIndex`)、範囲外は`IndexOutOfBoundsException`を送出、`text.length()`の場合は空を返す仕様とし、Javadocに明記した。追加テストで確認(C14: 末尾 → 空、C15: `-1`・C16: `3` → 例外)。空のソースリストは今回追加したテスト(C09)で解消。エントリ0件のソースは未検証。
- 今回追加したテストで解消: 辞書側の見出し語が全角の場合(見出し語`ＩＤ`を`id`で検索、C10)、全角スペース(U+3000)の正規化(C11)。
- 今回追加したテストで解消: Trie上で経路は存在するがエントリがない途中ノードで検索文字列が終わる/途切れるケース(C12・C13)。
- `returnsEmptyWhenTextIsOnlyAPrefixOfAnEntry`は「文字列が途中で終わる」と「途中で別の文字に分かれる」という独立した2つのassertを2列(C12・C13)に分割した。
- DIFF_SYNC(差分反映): 既存列C01〜C08は番号を維持し、追加4メソッドをC09〜C13として追加した。行はIN-1.1.3・IN-1.2.5〜IN-1.2.7・IN-2.6〜IN-2.8・OU-1.7を追加し、IN-2.4の文言に辞書が空の場合を加えた。
- DIFF_SYNC(差分反映): 既存列C01〜C13は番号を維持し、`searchingFromTheEndOfTextFindsNothing`をC14、`rejectsSearchPositionOutOfRange`の入力の異なる2つのassert(`-1` / `3`)をC15・C16として追加した。行はIN-1.2.8・IN-3.3〜IN-3.5・OU-2・OU-2.1を追加した(既存行の削除・文言変更なし)。要確認事項(`fromIndex`範囲外時の仕様)を解消として記載した。
