# cli ユニット NFR設計計画(NFR Design Plan)

## スコープ
`aidlc-docs/construction/cli/nfr-requirements/` の内容を、設計パターン・論理コンポーネントに落とし込む。

## 該当なし(N/A)と判断したカテゴリ
- **スケーラビリティパターン**: NFR Requirementsで対象外と確定済み。

## タスク

- [x] `nfr-design-patterns.md` を生成する(設計パターンの適用)
- [x] `logical-components.md` を生成する(論理コンポーネント)

## 確認質問

以下の質問にご回答ください。各質問に A, B, C... の記号で回答し、[Answer]: タグの後に記入してください。該当する選択肢がない場合は最後の「Other」を選び、内容を記述してください。

### レジリエンスパターン

## Question 1: リトライ方針
cliの処理(ファイル読み書き、core呼び出し)全体を通じて、リトライは行わない(fail-fast、coreと同じ方針)という理解でよいですか?

A) はい、リトライは行わない

B) 一部の処理にはリトライを入れたい

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### パフォーマンスパターン

## Question 2: 入出力のバッファリング
入力ファイル/stdinの読み込み、出力ファイル/stdoutへの書き込みは、バッファリングされたI/O(`BufferedReader`/`BufferedWriter`相当)を使う、という理解でよいですか?

A) はい、バッファリングされたI/Oを使う

B) 特にバッファリングは意識しない

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### 論理コンポーネント

## Question 3: picocli採用に伴うコンポーネント構成の見直し
picocli採用(NFR Requirements Q1)に伴い、Application Design時点で想定していた`CliArgumentParser`(引数解析)と`CliRunner`(エントリポイント)を、picocliの`@Command`アノテーション付きクラス1つ(`ConvertCommand`、`Callable<Integer>`を実装)に統合し、その中で`CliArguments`を組み立てて`LineConverter`に委譲する、という構成に変更してよいですか?(`CliArguments`・`LineConverter`自体は技術非依存のまま維持します)

A) はい、`ConvertCommand`に統合してよい

B) `CliArgumentParser`/`CliRunner`は分離したままにしたい

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### セキュリティパターン

## Question 4: エラーハンドリングの実装パターン
`ConvertCommand.call()`内で例外を捕捉し、SLF4Jで詳細(スタックトレース含む、ERRORレベル)をログ出力する一方、標準エラー出力にはスタックトレースを含まないユーザー向けの簡潔なメッセージのみを表示し、`call()`の戻り値(picocliの終了コードにマッピングされる)で0以外を返す、という実装パターンでよいですか?

A) はい、そのパターンでよい

B) 異なる実装パターンを希望する

X) Other (please describe after [Answer]: tag below)

[Answer]: A
