# PCL: ConvertFormController

- 対象クラス: `web/src/main/java/cherry/pnamegen/web/ConvertFormController.java`, `web/src/main/java/cherry/pnamegen/web/ConvertFormModel.java`, `web/src/main/resources/templates/convert.html`(関連: `web/src/main/resources/static/css/convert.css`)
- テストクラス: `web/src/test/java/cherry/pnamegen/web/ConvertFormControllerTest.java`, `web/src/test/java/cherry/pnamegen/web/ConvertFormControllerLogicTest.java`, `web/src/test/java/cherry/pnamegen/web/ConvertFormControllerPropertyTest.java`
- モード: DIFF_SYNC(差分反映)
- 概要: WEB UI(Thymeleaf)。`GET /convert`でフォーム表示、`POST /convert`で複数行の論理名を一括変換して画面表示、`POST /convert/download`で同じ結果をファイルダウンロードする。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `GET /convert` | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ `POST /convert`(CSRFトークン付き) |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |
| IN | IN-1.3 | └ `POST /convert/download`(CSRFトークン付き) |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-1.4 | └ `resolveDelimiter`直接呼出し |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ `convertAll`直接呼出し |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ CSRFトークンなしのPOST |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[前提: 辞書]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ `sample.properties`(顧客=customer、名=name) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |  | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ インメモリ辞書(顧客=customer) |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-3 | **[inputText]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 1行「顧客名」 |  |  | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-3.2 | └ 1行「入力内容を保持」 |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 100,000文字ちょうど(半角"a"、上限の境界) |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 100,001文字(半角"a") |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 66,560文字(半角"a"、フォームボディがJSON APIの上限64KBを超える) |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 複数行(LF区切り)「顧客\n検索」 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ 改行混在・空行・末尾改行「顧客\r\n\r検索\n」 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.8 | └ 生成値: 「顧客名検索abcABC123」の文字から成る1〜10文字の1行 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.9 | └ 空 `""` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.10 | └ 複数行(CRLF区切り)「顧客名\r\n検索」 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4 | **[caseToken]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ `snake_case` |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ `camelCase`(直接呼出しでは`LOWER_CAMEL_CASE`) |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |
| IN | IN-4.3 | └ 不正トークン `not-a-case` |  |  |  | ◯ | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.4 | └ 空文字 `""`(未入力) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-5 | **[delimiter]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 空文字 `""` |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-5.2 | └ `,` |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  | ◯ | ◯ | ◯ |  | ◯ |  | ◯ | ◯ |  |
| IN | IN-5.3 | └ タブ `\t` |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-5.4 | └ 生成値: `,` / `\t` / `;` / `\|` のいずれか |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-5.5 | └ `null` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[HTTPステータス]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200 OK | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |  | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ [仕様変更] 400 Bad Request(旧仕様: ダウンロードの入力検証エラー。現在はフォーム画面を再表示 → OU-1.1・OU-3.4) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[画面表示内容]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 「論理名」ラベルを含む | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 選択肢`camelCase`が既定で選択(`selected`)されている |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 選択肢`KEBAB-CASE`が表示される |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 変換結果「顧客名,customer_name」を表示 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ エラーメッセージ「不正なケーススタイルです」を表示 |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ エラーメッセージ「論理名は全体で100000文字以内で入力してください」を表示 |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ エラー時に入力内容を保持する(入力欄に再表示) |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.8 | └ エラー時に変換結果を表示しない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.9 | └ エラーメッセージの要素に`class="error-message"`が付く(インラインスタイルではなく外部CSSで装飾) |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.10 | └ 上限ちょうどでは文字数超過のエラー(「文字以内で入力してください」)を表示しない |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.11 | └ 64KB超のフォーム送信でも変換結果(「,」+入力)を表示する(JSON APIのボディ上限は適用されない) |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.12 | └ エラーメッセージを表示しない(`errorMessage`が`null`、`class="error-message"`の要素なし) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.13 | └ 変換結果が空文字(`resultText` = `""`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.14 | └ エラーメッセージ「ケーススタイルを指定してください」を表示(`ConvertFormModel.caseToken`の`@NotBlank`) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-3 | **[ダウンロード応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ `Content-Disposition`に`attachment`を含む |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 本文 =「顧客名\tcustomerName」 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ `filename="result.txt"`、`Content-Type: text/plain;charset=UTF-8` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ 入力検証エラー時はファイルを返さない(`Content-Disposition`ヘッダなし、フォーム画面を表示) |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.5 | └ 本文 =「顧客名\tcustomerName\n検索\tkensaku」(入力の行終端がCRLFでも、サーバOSに関わらずLFで連結) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4 | **[区切り文字の解決(`resolveDelimiter`)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ タブ`\t`を返す |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-4.2 | └ 指定値`,`をそのまま返す |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-5 | **[一括変換(`convertAll`)]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ [仕様変更] 各行「論理名+区切り+物理名」を`System.lineSeparator()`で連結(「顧客,customer」「検索,kensaku」)(旧仕様: 改行がサーバOSに依存。現在はLFに固定 → OU-5.4) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.2 | └ CRLF/CR/LFを行終端として扱い、空行は「,」、末尾改行の後ろに空行を出力しない |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-5.3 | └ [性質] 出力 = 論理名 + 区切り + `converter.convert(論理名, LOWER_CAMEL_CASE)` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-5.4 | └ 各行「論理名+区切り+物理名」をLF(`\n`)で連結(サーバOSに依存しない)(「顧客,customer」「検索,kensaku」) |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-5.5 | └ 出力の行区切りはLF(`\n`)(入力の行終端がCRLF/CRでも) |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `ConvertFormControllerTest#showsEmptyForm` — フォーム画面を表示
- C02: `ConvertFormControllerTest#offersAllCaseStylesAsOptions` — ケーススタイルの選択肢と既定選択
- C03: `ConvertFormControllerTest#convertsAndDisplaysResult` — 変換結果を画面に表示
- C04: `ConvertFormControllerTest#showsErrorForInvalidCaseToken` — 不正トークンで画面にエラー表示(200)
- C05: `ConvertFormControllerTest#keepsInputAndShowsErrorWhenValidationFails` — 検証エラー時に入力内容を保持し、`class="error-message"`の要素でエラーを表示
- C06: `ConvertFormControllerTest#showsErrorForTooLongInputText` — 入力上限超過で画面にエラー表示(200)
- C07: `ConvertFormControllerTest#acceptsInputTextOfExactlyTheMaximumLength` — 100,000文字ちょうどは受理し、文字数超過のエラーを表示しない
- C08: `ConvertFormControllerTest#bodySizeLimitOfJsonApiDoesNotApplyToTheForm` — JSON API向けのボディ上限(64KB)を超えるフォーム送信も受理して変換
- C09: `ConvertFormControllerTest#downloadsResultAsAttachment` — 変換結果を添付ファイルとして返す
- C10: `ConvertFormControllerTest#downloadShowsFormWithErrorForTooLongInputText` — ダウンロードで入力上限超過は、ファイルを返さずフォーム画面(200)に上限超過のエラーを表示
- C11: `ConvertFormControllerTest#downloadShowsFormWithErrorForInvalidCaseToken` — ダウンロードで不正トークンは、ファイルを返さず入力内容を保持したフォーム画面(200)にエラーと選択肢を表示
- C12: `ConvertFormControllerLogicTest#emptyDelimiterResolvesToTab` — 空の区切り文字はタブに解決
- C13: `ConvertFormControllerLogicTest#nonEmptyDelimiterIsKeptAsIs` — 指定された区切り文字はそのまま
- C14: `ConvertFormControllerLogicTest#convertsMultipleLinesJoinedByLineSeparator` — 複数行を変換してLF(`\n`)で連結
- C15: `ConvertFormControllerLogicTest#acceptsAnyLineTerminatorAndIgnoresTrailingOne` — 任意の行終端・末尾改行の扱い(出力の行区切りはLF)
- C16: `ConvertFormControllerPropertyTest#outputLineIsOriginalPlusDelimiterPlusPhysicalName` — 1行入力の出力形式の不変条件(jqwik `@Property`、ランダム生成・既定1,000回試行)
- C17: `ConvertFormControllerTest#convertsEmptyInputTextToEmptyResultWithoutError` — 入力が空のフォーム送信は200で、エラーを表示せず変換結果は空文字
- C18: `ConvertFormControllerLogicTest#nullDelimiterResolvesToTab` — 区切り文字`null`はタブに解決
- C19: `ConvertFormControllerTest#showsErrorForBlankCaseToken` — ケーススタイルが空の送信は200で、画面に「ケーススタイルを指定してください」を表示
- C20: `ConvertFormControllerTest#downloadShowsFormWithErrorForBlankCaseToken` — ダウンロードでケーススタイルが空の場合は、ファイルを返さず入力内容を保持したフォーム画面(200)に「ケーススタイルを指定してください」を表示
- C21: `ConvertFormControllerTest#downloadJoinsLinesWithLfRegardlessOfServerOs` — CRLF区切りの入力でも、ダウンロード結果はサーバOSに関わらずLFで連結

## 3. 変換メモ・抜け漏れ/要確認事項
- 3テストクラスを統合した。各`@Test`/`@Property`は単一の入力パターンのため1メソッド=1列とした。C02は1リクエストに対する2つの`andExpect`(OU-2.2/2.3)で、同一の組合せとして1列にまとめた。C05も1リクエストに対する2つの`andExpect`(OU-2.7/2.9)で1列。
- C16はプロパティベーステスト。入力ドメイン(IN-3.8/IN-5.4)は生成器の定義、OU-5.3は期待値をテスト内で同じ`PhysicalNameConverter#convert`から求める不変条件であり、物理名そのものの正しさは検証しない(coreの分担)。
- 上限の境界値100,000文字ちょうど(IN-3.3)が受理されることは今回追加したテストで解消(C07)。ただしC07は200と文字数超過エラーの非表示のみを確認し、変換結果の内容は確認していない。入力が空(IN-3.9)、区切り文字`null`(IN-5.5、`resolveDelimiter`の分岐)は今回追加したテストで解消(C17、C18)。C17はモデル属性`form`の`errorMessage`が`null`・`resultText`が空文字であることと、画面にエラー要素がないことを確認する。
- C08はフォームを`application/x-www-form-urlencoded`の本文として直接送信し(他の列は`.param`)、JSON API向けの`RequestBodySizeLimitFilter`が`/api/*`以外に適用されないことを確認する(`RequestBodySizeLimitFilter`のPCLのC06としても対応付け)。MockMvcのためTomcatの`maxPostSize`は経由しない。
- フォーム経由で区切り文字を空欄にした場合にタブで出力される結合テストは未作成(C12の単体テストと、C09のタブ明示指定のみ)。
- エラー時に入力内容を保持すること(OU-2.7)は今回追加したテストで解消(C05)。`resultText`を消去して変換結果を表示しないこと(OU-2.8、コード上のコメント)は引き続き未確認。C05はエラー要素の`class`のみを確認し、メッセージ本文は確認していない(本文はC04で確認)。C04はメッセージの前半「不正なケーススタイルです」のみを部分一致で確認しており、トークン一覧の表示は未確認。
- `convert.html`の修正: エラーメッセージの`style="color:red;"`(CSP`default-src 'self'`でブロックされていた)を削除して`class="error-message"`とし、スタイルを`static/css/convert.css`へ移動した。C05でクラスの付与を確認。インラインスタイルがないこと・CSSの配信は`SecurityConfig`のPCL(C04/C05)で確認。
- ダウンロード応答の`filename="result.txt"`とContent-Type(OU-3.3)は未確認。ダウンロードの400応答(C10/C11)の本文は未確認で、`GlobalApiExceptionHandler`は`@RestController`のみが対象のためSpring既定のエラー応答となる(ダウンロードの検証エラー時の応答本文・形式の期待値が未決だった)。
  - → 解消(仕様変更): ダウンロード時に入力検証エラーがある場合は400を返さず、`POST /convert`と同じく入力内容を保持したフォーム画面(200、HTML)にエラーメッセージを表示する(`Content-Disposition`なし、ケーススタイルの選択肢も表示)。`download`で`BindingResult`を受け取り、`InvalidFormException`を送出して`@ExceptionHandler`の`showFormWithError`で画面を返す(例外ハンドラでは`@ModelAttribute`メソッドが呼ばれないため選択肢を明示的に設定)。`web/README.md`にも明記。テストは`downloadReturns400For...`の3件が`downloadShowsFormWithErrorFor...`に置き換えられ、C10/C11/C20を対応付け直した。OU-3.3(`filename`・Content-Type)は引き続き未確認。
- 改行コードは`System.lineSeparator()`で連結するため、画面表示・ダウンロードの改行がサーバOSに依存する(Windowsでは CRLF)。C14/C15もこれを前提に期待値を組み立てている(ダウンロードファイルの改行コードをOS非依存にすべきかが未決だった)。
  - → 解消(仕様変更): 変換結果(画面表示・ダウンロード)は、サーバOSに関わらずLFで連結する(`convertAll`が`Collectors.joining("\n")`)。`ConvertFormControllerLogicTest`の期待値は`\n`に変更され(C14/C15、OU-5.4/OU-5.5)、CRLF入力のダウンロードがLFで連結されることを新規テストで確認(C21、OU-3.5)。旧行OU-5.1は「[仕様変更]」として◯を外して残した。`web/README.md`には、改行コードはLFであること、入力欄の空行は区切り文字のみの行になること、フォーム送信全体にTomcatの既定の上限(2MB)が適用されることも明記された。
- CSRFトークンなしPOST(IN-1.6)の拒否は`SecurityConfig`の分担で、`SecurityConfigTest#rejectsFormSubmissionWithoutCsrfToken`(`POST /convert`で403)により検証されるようになった(本PCLでは◯なし)。選択肢は先頭`camelCase`と末尾`KEBAB-CASE`のみ確認し、残り4種は未確認。
- DIFF_SYNC(差分反映): 列C05(`keepsInputAndShowsErrorWhenValidationFails`)、C07(`acceptsInputTextOfExactlyTheMaximumLength`)、C08(`bodySizeLimitOfJsonApiDoesNotApplyToTheForm`)を追加し、旧C05→C06、旧C06〜C13→C09〜C16に振り直した。行IN-3.2(「入力内容を保持」)、IN-3.5(66,560文字)、OU-2.8〜2.11を追加し、旧OU-2.7を「入力内容の保持」(OU-2.7)と「変換結果の非表示」(OU-2.8)に分割。inputTextの行を論理的な順に並べ替えた(旧IN-3.2〜3.7→IN-3.4、3.3、3.6〜3.9)。
- ケーススタイルが空(IN-4.4)の扱い: 仕様を決定し実装(今回のテストで検証)。空文字・空白のみは「未入力」として扱い、`ConvertFormModel.caseToken`に追加した`@NotBlank(message = "ケーススタイルを指定してください")`のみが違反となる(`@CaseStyleToken`は未入力を有効とし、必須チェックに委ねる)。画面ではこのメッセージを表示し(C19)、ダウンロードは400(C20、その後の仕様変更でフォーム画面の再表示に変更)。空白のみ(`"  "`)のフォーム送信は未テスト(`ConvertRequest`での空白のみの扱いは`CaseStyleTokenValidator`のPCLのC14で確認)。C20の400応答の本文は、C10/C11と同様に未確認だった(仕様変更により解消、上記参照)。
- DIFF_SYNC(差分反映): 列C17(`ConvertFormControllerTest#convertsEmptyInputTextToEmptyResultWithoutError`)、C18(`ConvertFormControllerLogicTest#nullDelimiterResolvesToTab`)を追加。行OU-2.12(エラー非表示)、OU-2.13(変換結果が空文字)を追加し、IN-3.9の記述を`空 ""`に具体化した(既存の列の振り直しはなし)。
- DIFF_SYNC(差分反映): 列C19(`showsErrorForBlankCaseToken`)、C20(`downloadReturns400ForBlankCaseToken`)を追加。行IN-4.4(`caseToken`が空文字)、OU-2.14(「ケーススタイルを指定してください」を表示)を追加した(既存の列の振り直しはなし)。
- DIFF_SYNC(差分反映): ダウンロード時の入力検証エラーの仕様変更に伴い、置き換えられたテストへ列C10(`downloadShowsFormWithErrorForTooLongInputText`)、C11(`downloadShowsFormWithErrorForInvalidCaseToken`)、C20(`downloadShowsFormWithErrorForBlankCaseToken`)をその場で対応付け直し、◯をOU-1.2(400)からOU-1.1(200)・OU-3.4(ファイルを返さない)・各エラーメッセージの行へ移した(C11は入力をIN-3.2に変更し、OU-2.3・OU-2.7を追加。C20はOU-2.7を追加)。OU-1.2は「[仕様変更]」とした。改行コードのLF固定に伴い、列C21(`downloadJoinsLinesWithLfRegardlessOfServerOs`)を追加し、行IN-3.10(CRLF区切り)、OU-3.4、OU-3.5、OU-5.4、OU-5.5を追加、OU-5.1を「[仕様変更]」とした(行の削除なし)。
