# PCL: FileDictionarySource

- 対象クラス: `core/src/main/java/cherry/pnamegen/core/dictionary/FileDictionarySource.java`
- テストクラス: `core/src/test/java/cherry/pnamegen/core/dictionary/FileDictionarySourceTest.java`
- モード: JUNIT_TO_MATRIX(C01〜C11)、DIFF_SYNC(C12〜C17を追加)、DIFF_SYNC(C09の検証内容を更新)
- 概要: 辞書ファイル(UTF-8)を`load()`の都度読み直して辞書エントリ群を返す`DictionarySource`実装。拡張子からの形式判定付き生成(`of`)、BOM除去、不正UTF-8の行番号付きエラー化を担う。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[生成(of)に渡すパスの拡張子]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `.properties`(`dict.properties`) | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ `.csv`(`dict.csv` / `missing.csv`) |  | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-1.3 | └ `.tsv`(`dict.tsv`) |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ サポート対象外(`dict.txt`) |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ (`of`を使わず)公開コンストラクタで形式`TSV`を指定して生成(パスの拡張子は`.txt`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[ファイルの状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ファイルが存在する |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ ファイルが存在しない(生成後に消えた想定) |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ 1回目の`load()`後にファイル内容を書き換え(`顧客,customer`→`顧客,client`)、同一インスタンスで再度`load()` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[ファイルの内容(バイト列)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ **[文字コード]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1.1 |  └ UTF-8(BOMなし) |  |  |  |  | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-3.1.2 |  └ UTF-8で先頭にBOM(U+FEFF) |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1.3 |  └ 1行目UTF-8、2行目のみShift_JIS(`名,name`) |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1.4 |  └ 2行目末尾のマルチバイト文字(`名`)が途中で切れている(ファイル末尾) |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.1.5 |  └ 1行目のみのShift_JIS(`名,name`) |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.1.6 |  └ 1行目の先頭にUTF-8のどの位置にも現れないバイト`0xFF` |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.1.7 |  └ BOM(`EF BB BF`)のみ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.1.8 |  └ 空ファイル(0バイト) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.2 | └ **[改行コード]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2.1 |  └ CRLF |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1 | **[生成(of)の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ `format()`が`PROPERTIES` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ `format()`が`CSV` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ `format()`が`TSV` |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.4 | └ `PhysicalNameConversionException`がスローされる |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[load()の正常結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ ファイル内容どおりのエントリ一覧が返る |  |  |  |  | ◯ |  | ◯ |  |  | ◯ |  |  |  |  |  |  | ◯ |
| OU | OU-2.2 | └ 2回目の`load()`で書き換え後の内容(`顧客→client`)が返る |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ BOMが見出し語に含まれない(`顧客`として読める) |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ CRが英語表記に残らない(`customer` / `name`) |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 空リストが返る |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-3 | **[load()の異常結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ `PhysicalNameConversionException`がスローされる |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-3.2 | └ メッセージに`UTF-8として解釈できないバイト列があります(2行目)`を含む |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ メッセージに行番号`(2行目)`を含む |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ メッセージにファイルパスを含む |  |  |  |  |  |  |  | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.5 | └ メッセージに形式の表示名(`CSV形式`)を含む |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.6 | └ 原因例外(cause)が`NoSuchFileException` |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.7 | └ 原因例外(cause)が付かない(`null`) |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.8 | └ メッセージに行番号`(1行目)`を含む |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.9 | └ メッセージ全文が`辞書ファイル(CSV形式)にUTF-8として解釈できないバイト列があります(2行目)。文字コードをUTF-8にしてください: {パス}`と一致する |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `FileDictionarySourceTest#ofResolvesFormatFromExtension`（`dict.properties`） — 拡張子から形式PROPERTIESを判定
- C02: `FileDictionarySourceTest#ofResolvesFormatFromExtension`（`dict.csv`） — 拡張子から形式CSVを判定
- C03: `FileDictionarySourceTest#ofResolvesFormatFromExtension`（`dict.tsv`） — 拡張子から形式TSVを判定
- C04: `FileDictionarySourceTest#ofThrowsForUnsupportedExtension` — 非対応拡張子で例外
- C05: `FileDictionarySourceTest#loadReadsTheFileAsUtf8` — UTF-8ファイルを読み込める
- C06: `FileDictionarySourceTest#loadReflectsTheLatestFileContentOnEveryCall` — `load()`のたびに最新内容を読み直す(連続シナリオ)
- C07: `FileDictionarySourceTest#loadSkipsLeadingByteOrderMark` — 先頭BOMを読み飛ばす
- C08: `FileDictionarySourceTest#loadRejectsNonUtf8ContentWithLineNumber` — 非UTF-8を行番号・パス付きエラーにする
- C09: `FileDictionarySourceTest#loadRejectsTruncatedMultiByteSequenceAtEndOfFile` — 末尾の不完全なマルチバイト列を、不正バイト列と同じ形式(形式表示名・行番号・パス付き)のエラーにする(メッセージ全文を照合)
- C10: `FileDictionarySourceTest#loadAcceptsCrLfLineTerminators` — CRLF改行を受け付ける
- C11: `FileDictionarySourceTest#loadWrapsIoFailureInConversionException` — 読み込み失敗(ファイルなし)を変換例外で通知
- C12: `FileDictionarySourceTest#ioFailureMessageContainsFormatAndPathAndKeepsTheCause` — 読み込み失敗時のメッセージに形式表示名・パスを含み、原因例外を連鎖する
- C13: `FileDictionarySourceTest#malformedContentErrorHasNoCause` — 不正UTF-8のエラーには例外の連鎖を付けない
- C14: `FileDictionarySourceTest#loadRejectsInvalidByteOnTheFirstLine` — 1行目の不正バイトを`(1行目)`として通知
- C15: `FileDictionarySourceTest#loadReturnsEmptyListForFileWithOnlyByteOrderMark` — BOMのみのファイルは空リスト
- C16: `FileDictionarySourceTest#loadReturnsEmptyListForEmptyFile` — 空ファイルは空リスト
- C17: `FileDictionarySourceTest#constructorUsesTheGivenFormatRegardlessOfExtension` — 公開コンストラクタで指定した形式で読み込む(拡張子によらない)

## 3. 変換メモ・抜け漏れ/要確認事項
- `ofResolvesFormatFromExtension`は入力の異なる3つのassertを3列(C01〜C03)に分割した。`loadReflectsTheLatestFileContentOnEveryCall`は「読込→書換→再読込」の後段が前段に依存する連続シナリオのため1列(C06)とした。
- 今回追加したテストで解消: IOException時のメッセージの形式表示名・パスと原因例外(cause)の連鎖(C12)、不正UTF-8時に例外連鎖を付けないこと(C13)。なお`読み込みに失敗しました`の文言自体は検証していない。
- 今回追加したテストで解消: 1行目での不正バイト(C14)、BOMのみ/空ファイル(C15・C16)、公開コンストラクタ`new FileDictionarySource(path, format)`の直接利用(C17)。
- 未網羅: BOMが先頭以外にある場合、パッケージプライベートの`decodeUtf8`単体はテストがない。
- C09は「切り詰められた2行目」の行番号が`(2行目)`となることのみ確認しており、メッセージ全文はC08でのみ確認していた点 → 解消: C09のアサーションをメッセージ全文の一致(`辞書ファイル(CSV形式)にUTF-8として解釈できないバイト列があります(2行目)。文字コードをUTF-8にしてください: {パス}`)に変更し、末尾不完全時も不正バイト列の場合と同じ形式(形式表示名・行番号・パスを含む)であることを確認した(OU-3.2・OU-3.4・OU-3.5・OU-3.9)。
- DIFF_SYNC(差分反映): 既存列C01〜C11は番号を維持し、追加6メソッドをC12〜C17として追加した。行はIN-1.5・IN-3.1.5〜IN-3.1.8・OU-2.5・OU-3.5〜OU-3.8を追加した。
- DIFF_SYNC(差分反映)(2回目): 列の追加なし(C01〜C17は番号・対応テストとも維持)。C09のアサーション強化(メッセージ全文の照合)を反映し、行OU-3.9を追加、C09にOU-3.2・OU-3.4・OU-3.5・OU-3.9の◯を追加した。C09の対応表の説明を更新した。要確認事項(末尾不完全時のメッセージ形式)を解消として記載した。
