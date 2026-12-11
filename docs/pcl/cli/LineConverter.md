# PCL: LineConverter

- 対象クラス: `cli/src/main/java/cherry/pnamegen/cli/LineConverter.java`
- テストクラス: `cli/src/test/java/cherry/pnamegen/cli/LineConverterTest.java`、`cli/src/test/java/cherry/pnamegen/cli/LineConverterPropertyTest.java`
- モード: JUNIT_TO_MATRIX(C01〜C04)、DIFF_SYNC(C05〜C06を追加)、DIFF_SYNC(C07を追加)、DIFF_SYNC(C08を追加)
- 概要: 入力(ファイル群または標準入力)から1行ずつ論理名を読み込み、`PhysicalNameConverter#convertLine`で「元の行 + 区切り文字 + 物理名」に変換して、出力(ファイルまたは標準出力)にUTF-8で書き出す。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力元]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 入力ファイル1件 | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-1.2 | └ 入力ファイル2件(in1, in2の順で指定) |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.3 | └ 入力ファイル0件(標準入力から読込む) |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.4 | └ 存在しない・読込めない入力ファイル |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[入力行の内容]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 辞書登録語 `顧客` の1行(各ファイル) | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 空行1行のみ |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ 文字集合 `顧客名検索abcABC123` から成る長さ1〜10のランダム文字列1行 |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.4 | └ 1ファイル内に複数行(`顧客` / `顧客名` / `検索` の3行) |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.5 | └ 最終行に改行がない / CRLF改行 |  |  |  |  | ◯ |  |  |  |
| IN | IN-3 | **[区切り文字(CliArguments.delimiter)]** |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ `,` | ◯ |  | ◯ |  |  | ◯ |  | ◯ |
| IN | IN-3.2 | └ タブ |  | ◯ |  |  | ◯ |  |  |  |
| IN | IN-3.3 | └ `,` / タブ / `;` / `\|` のいずれか(ランダム) |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.4 | └ 2文字以上の区切り文字 |  |  |  |  |  |  | ◯ |  |
| IN | IN-4 | **[出力先(CliArguments.outputFile)]** |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 出力ファイルを指定(新規作成) | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  |
| IN | IN-4.2 | └ 未指定(標準出力) |  |  |  |  |  |  |  | ◯ |
| IN | IN-4.3 | └ 既存ファイルを指定(上書き) |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.4 | └ 書き込めないパス |  |  |  |  |  |  |  |  |
| IN | IN-5 | **[変換条件]** |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ ケーススタイル `LOWER_CAMEL_CASE`、辞書 `顧客=customer` | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |
| IN | IN-5.2 | └ ケーススタイル `SNAKE_CASE`(`LOWER_CAMEL_CASE` 以外)、辞書 `顧客=customer` |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[出力ファイルの内容]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ `顧客,customer` + 改行 | ◯ |  |  |  |  | ◯ |  |  |
| OU | OU-1.2 | └ `顧客<TAB>customer` + 改行 が入力ファイル順に2行連結される |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ `,` + 改行(区切り文字のみの行) |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ `元の行 + 区切り文字 + PhysicalNameConverter#convert(元の行, LOWER_CAMEL_CASE)` + 改行(不変条件) |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ 行末は `System.lineSeparator()` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-1.6 | └ UTF-8で書き出される(UTF-8で読み戻して日本語が一致) | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-1.7 | └ `顧客<TAB>customer`・`顧客名<TAB>customer_na`・`検索<TAB>kensaku` の3行がそれぞれ改行付きで出力される(CRは残らず、改行のない最終行にも改行が付く) |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.8 | └ 既存の内容(`古い内容` 2行)は残らず、変換結果のみで上書きされる |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.9 | └ `顧客 => customer` + 改行(2文字以上の区切り文字 ` => ` がそのまま挿入される) |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[標準出力]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 変換結果が標準出力にUTF-8で書き出される |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.2 | └ 標準出力に `顧客,customer` + `System.lineSeparator()` が書き出される |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.3 | └ 変換後も標準入力(`System.in`)・標準出力(`System.out`)はクローズされない(標準出力はフラッシュのみ) |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[例外]** |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 入出力失敗時に `IOException` を送出する |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[テスト後処理]** |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 一時ファイル(in.txt / out.txt)と一時ディレクトリが削除される(finally) |  |  |  | ◯ |  |  |  |  |
| OU | OU-4.2 | └ `System.in` / `System.out` が元のストリームに復元される(finally) |  |  |  |  |  |  |  | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `LineConverterTest#appendsPhysicalNameWithDelimiter` — 区切り文字`,`で物理名が追記される
- C02: `LineConverterTest#concatenatesMultipleInputFilesInOrder` — 複数入力ファイルの結果が指定順に連結される
- C03: `LineConverterTest#blankLineProducesDelimiterOnlyLine` — 空行は区切り文字のみの行になる
- C04: `LineConverterPropertyTest#outputLineIsOriginalPlusDelimiterPlusPhysicalName` — 出力行が「元の行 + 区切り文字 + 物理名」になる不変条件(プロパティベーステスト)
- C05: `LineConverterTest#convertsEveryLineAcceptingCrLfAndMissingFinalNewline` — CRLF改行・最終行改行なしの複数行をすべて変換する(`SNAKE_CASE`、区切り文字タブ)
- C06: `LineConverterTest#overwritesExistingOutputFile` — 既存の出力ファイルを変換結果で上書きする
- C07: `LineConverterTest#appendsPhysicalNameWithMultiCharacterDelimiter` — 2文字以上の区切り文字` => `がそのまま挿入される
- C08: `LineConverterTest#doesNotCloseStandardInputAndOutput` — 入力ファイル0件・出力先未指定で標準入力`顧客`を標準出力へ変換し、標準入力・標準出力をクローズしない

## 3. 変換メモ・抜け漏れ/要確認事項
- 列分割: 各テストメソッドは単一の入力パターンのため1メソッド=1列とした。C05は3行(登録語・部分一致・未登録語)を1ファイルにまとめた1回の変換で、CRLF・最終行改行なしと不可分のため1列とした。C04はjqwikの`@Property`(ランダム生成、既定1000回試行。`junit-platform.properties`等による試行回数の変更なし)で、ジェネレータの入力ドメイン(IN-2.3、IN-3.3)を1列にまとめ、不変条件をOU-1.4とした。
- 未網羅(本クラスのテストとして): 入力ファイル0件時の標準入力からの読込み(IN-1.3)と、出力先未指定時の標準出力への書出し(IN-4.2 → OU-2.1)は`LineConverterTest`にはない。ただし`CliProcessTest`(別プロセス起動)で標準入力→標準出力の変換が確認されている(`docs/pcl/cli/ConvertCommand.md`のC16〜C19)。
  - → 今回追加したテストで解消: `System.in`/`System.out`を差し替えたC08で、標準入力からの読込みと標準出力へのUTF-8書出し(IN-1.3・IN-4.2 → OU-2.1・OU-2.2)を確認した。
- 今回追加したテストで解消: 1ファイル内の複数行(IN-2.4)、最終行改行なし/CRLF(IN-2.5)、`LOWER_CAMEL_CASE`以外のケーススタイル(IN-5.2、`SNAKE_CASE`)はC05、既存出力ファイルの上書き(IN-4.3)はC06。
- 今回追加したテストで解消(2回目のDIFF_SYNC): 2文字以上の区切り文字(IN-3.4 → OU-1.9、C07)。
- 未網羅: 入出力失敗時の`IOException`送出(IN-1.4、IN-4.4 → OU-3.1)。なお`ConvertCommand`経由では出力先がディレクトリの場合の入出力エラーを`docs/pcl/cli/ConvertCommand.md`のC06で確認している。
- 意図的にテストしない項目: 標準入力の読込み中の`IOException`(`System.in`を読込み失敗させる手段がテストから用意できないため)。
- 標準入力・標準出力を使う場合に、try-with-resourcesにより`System.in`と`System.out`が`convert`終了時にクローズされていた点 → 解消(コード修正): `LineConverter`は開いたファイルのみを閉じ、標準入力・標準出力は閉じない(標準出力はフラッシュのみ行う)よう変更し、クラスのJavadocに明記した。C08(OU-2.3)でクローズされないことを確認しており、同一JVM内で再度`convert`を呼んでも標準入出力は使用可能な状態に保たれる。
- C04の期待値を`PhysicalNameConverter#convert`で算出し、実装が`convertLine`を呼んでいる点 → 解消(位置付けの明確化): 本プロパティが検証するのは「`LineConverter`が入力1行ごとに`convertLine`の結果を書き出すこと」であり、期待値の式「論理名 + 区切り文字 + convert結果」は`PhysicalNameConverter#convertLine`のJavadocで定義されたcore側の仕様である。テストは実装の再実装ではなく仕様式との照合であるため、許容とする。
- 空行入力(C03)で物理名部分が空文字となり、区切り文字のみの行を出力する仕様の根拠 → 解消: cli/README.mdの注意事項(「入力の空行は、区切り文字のみの行として出力します(入力と出力の行を1対1に対応させるため)」)と`LineConverter`のクラスJavadocに明記された。
- OU-4.1はテスト側の後処理(一時ファイルの削除)であり、プロダクションコードの振る舞いではないが、事後状態として記載した。
- DIFF_SYNC(差分反映): 既存列C01〜C04は番号を維持し、`LineConverterTest`の追加2メソッドをC05・C06として追加した。行はOU-1.7・OU-1.8を追加し、IN-2.4・IN-5.2の文言を具体化した。
- DIFF_SYNC(差分反映): 既存列C01〜C06は番号を維持し、`LineConverterTest`の追加1メソッドをC07として追加した。行はOU-1.9を追加した(既存行の削除・文言変更なし)。
- DIFF_SYNC(差分反映): 既存列C01〜C07は番号を維持し、`LineConverterTest`の追加1メソッドをC08として追加した。行はOU-2.2・OU-2.3・OU-4.2を追加した(既存行の削除・文言変更なし)。要確認事項3件(標準入出力のクローズ、C04の期待値の位置付け、空行の仕様根拠)を解消として記載した。
