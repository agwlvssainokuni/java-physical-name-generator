# PCL: ConvertFormController

- 対象クラス: `web/src/main/java/cherry/pnamegen/web/ConvertFormController.java`, `web/src/main/java/cherry/pnamegen/web/ConvertFormModel.java`, `web/src/main/resources/templates/convert.html`
- テストクラス: `web/src/test/java/cherry/pnamegen/web/ConvertFormControllerTest.java`, `web/src/test/java/cherry/pnamegen/web/ConvertFormControllerLogicTest.java`, `web/src/test/java/cherry/pnamegen/web/ConvertFormControllerPropertyTest.java`
- モード: JUNIT_TO_MATRIX(全列)
- 概要: WEB UI(Thymeleaf)。`GET /convert`でフォーム表示、`POST /convert`で複数行の論理名を一括変換して画面表示、`POST /convert/download`で同じ結果をファイルダウンロードする。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `GET /convert` | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ `POST /convert`(CSRFトークン付き) |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ `POST /convert/download`(CSRFトークン付き) |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.4 | └ `resolveDelimiter`直接呼出し |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-1.5 | └ `convertAll`直接呼出し |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-1.6 | └ CSRFトークンなしのPOST |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[前提: 辞書]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ `sample.properties`(顧客=customer、名=name) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.2 | └ インメモリ辞書(顧客=customer) |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-3 | **[inputText]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 1行「顧客名」 |  |  | ◯ | ◯ |  | ◯ |  | ◯ |  |  |  |  |  |
| IN | IN-3.2 | └ 100,001文字(半角"a") |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.3 | └ 100,000文字ちょうど |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 複数行(LF区切り)「顧客\n検索」 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.5 | └ 改行混在・空行・末尾改行「顧客\r\n\r検索\n」 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.6 | └ 生成値: 「顧客名検索abcABC123」の文字から成る1〜10文字の1行 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.7 | └ 空 |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[caseToken]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ `snake_case` |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ `camelCase`(直接呼出しでは`LOWER_CAMEL_CASE`) |  |  |  |  | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-4.3 | └ 不正トークン `not-a-case` |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-5 | **[delimiter]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 空文字 `""` |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-5.2 | └ `,` |  |  | ◯ | ◯ | ◯ |  | ◯ |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-5.3 | └ タブ `\t` |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |
| IN | IN-5.4 | └ 生成値: `,` / `\t` / `;` / `\|` のいずれか |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-5.5 | └ `null` |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[HTTPステータス]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200 OK | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 400 Bad Request |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-2 | **[画面表示内容]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 「論理名」ラベルを含む | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 選択肢`camelCase`が既定で選択(`selected`)されている |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 選択肢`KEBAB-CASE`が表示される |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 変換結果「顧客名,customer_name」を表示 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ エラーメッセージ「不正なケーススタイルです」を表示 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ エラーメッセージ「論理名は全体で100000文字以内で入力してください」を表示 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ エラー時に入力内容を保持し、変換結果は表示しない |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[ダウンロード応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ `Content-Disposition`に`attachment`を含む |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 本文 =「顧客名\tcustomerName」 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ `filename="result.txt"`、`Content-Type: text/plain;charset=UTF-8` |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[区切り文字の解決(`resolveDelimiter`)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ タブ`\t`を返す |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-4.2 | └ 指定値`,`をそのまま返す |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-5 | **[一括変換(`convertAll`)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 各行「論理名+区切り+物理名」を`System.lineSeparator()`で連結(「顧客,customer」「検索,kensaku」) |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-5.2 | └ CRLF/CR/LFを行終端として扱い、空行は「,」、末尾改行の後ろに空行を出力しない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-5.3 | └ [性質] 出力 = 論理名 + 区切り + `converter.convert(論理名, LOWER_CAMEL_CASE)` |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `ConvertFormControllerTest#showsEmptyForm` — フォーム画面を表示
- C02: `ConvertFormControllerTest#offersAllCaseStylesAsOptions` — ケーススタイルの選択肢と既定選択
- C03: `ConvertFormControllerTest#convertsAndDisplaysResult` — 変換結果を画面に表示
- C04: `ConvertFormControllerTest#showsErrorForInvalidCaseToken` — 不正トークンで画面にエラー表示(200)
- C05: `ConvertFormControllerTest#showsErrorForTooLongInputText` — 入力上限超過で画面にエラー表示(200)
- C06: `ConvertFormControllerTest#downloadsResultAsAttachment` — 変換結果を添付ファイルとして返す
- C07: `ConvertFormControllerTest#downloadReturns400ForTooLongInputText` — ダウンロードで入力上限超過は400
- C08: `ConvertFormControllerTest#downloadReturns400ForInvalidCaseToken` — ダウンロードで不正トークンは400
- C09: `ConvertFormControllerLogicTest#emptyDelimiterResolvesToTab` — 空の区切り文字はタブに解決
- C10: `ConvertFormControllerLogicTest#nonEmptyDelimiterIsKeptAsIs` — 指定された区切り文字はそのまま
- C11: `ConvertFormControllerLogicTest#convertsMultipleLinesJoinedByLineSeparator` — 複数行を変換して行区切りで連結
- C12: `ConvertFormControllerLogicTest#acceptsAnyLineTerminatorAndIgnoresTrailingOne` — 任意の行終端・末尾改行の扱い
- C13: `ConvertFormControllerPropertyTest#outputLineIsOriginalPlusDelimiterPlusPhysicalName` — 1行入力の出力形式の不変条件(jqwik `@Property`、ランダム生成・既定1,000回試行)

## 3. 変換メモ・抜け漏れ/要確認事項
- 3テストクラスを統合した。各`@Test`/`@Property`は単一の入力パターンのため1メソッド=1列とした。C02は1リクエストに対する2つの`andExpect`(OU-2.2/2.3)で、同一の組合せとして1列にまとめた。
- C13はプロパティベーステスト。入力ドメイン(IN-3.6/IN-5.4)は生成器の定義、OU-5.3は期待値をテスト内で同じ`PhysicalNameConverter#convert`から求める不変条件であり、物理名そのものの正しさは検証しない(coreの分担)。
- 上限の境界値100,000文字ちょうど(IN-3.3)が受理されることはテスト未作成(超過側の100,001文字のみ確認)。入力が空(IN-3.7)、区切り文字`null`(IN-5.5、`resolveDelimiter`の分岐)もテスト未作成。
- フォーム経由で区切り文字を空欄にした場合にタブで出力される結合テストは未作成(C09の単体テストと、C06のタブ明示指定のみ)。
- エラー時に入力内容を保持し`resultText`を消去する仕様(OU-2.7、コード上のコメント)はテスト未作成。C04はメッセージの前半「不正なケーススタイルです」のみを部分一致で確認しており、トークン一覧の表示は未確認。
- ダウンロード応答の`filename="result.txt"`とContent-Type(OU-3.3)は未確認。ダウンロードの400応答(C07/C08)の本文は未確認で、`GlobalApiExceptionHandler`は`@RestController`のみが対象のためSpring既定のエラー応答となる。[要確認: ダウンロードの検証エラー時の応答本文・形式の期待値]
- 改行コードは`System.lineSeparator()`で連結するため、画面表示・ダウンロードの改行がサーバOSに依存する(Windowsでは CRLF)。C11/C12もこれを前提に期待値を組み立てている。[要確認: ダウンロードファイルの改行コードをOS非依存にすべきか]
- CSRFトークンなしPOST(IN-1.6)の拒否は`SecurityConfig`の分担(テスト未作成)。選択肢は先頭`camelCase`と末尾`KEBAB-CASE`のみ確認し、残り4種は未確認。
