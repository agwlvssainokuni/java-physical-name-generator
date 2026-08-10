# NFR設計パターン(nfr-design-patterns.md) — Unit: cli

## レジリエンスパターン

### Pattern: Fail-Fast(リトライなし)
ファイル読み書き、core呼び出しを含むcliの処理全体を通じて、リトライは行わない。coreの方針(fail-fast、NFR設計core-Q3)と統一する(NFR Design Q1=A)。

## パフォーマンスパターン

### Pattern: バッファリングされたI/O
入力ファイル/stdinの読み込みには`BufferedReader`、出力ファイル/stdoutへの書き込みには`BufferedWriter`を使用し、1文字/1行単位の未バッファ処理によるオーバーヘッドを避ける(NFR Design Q2=A)。

## 論理コンポーネント構成の見直し(picocli採用に伴う変更)

### Pattern: picocli `@Command`クラスへの統合
Application Design時点で想定していた`CliArgumentParser`(引数解析)と`CliRunner`(エントリポイント)を、picocliの`@Command`アノテーション付きクラス`ConvertCommand`(`Callable<Integer>`実装)に統合する(NFR Design Q3=A)。

- `ConvertCommand`は`@Option`/`@Parameters`アノテーションでオプション・位置引数を宣言的に定義する(picocliが解析・型変換・検証の一部を担う)
- `call()`メソッド内で、picocliが解析したフィールド値から`CliArguments`(技術非依存のドメインオブジェクト)を組み立て、`LineConverter`に処理を委譲する
- `CliArguments`・`LineConverter`は技術非依存のまま維持し、picocliへの依存は`ConvertCommand`に閉じ込める(単体テスト時、`LineConverter`はpicocliなしでテスト可能)

## セキュリティパターン(SECURITY-09関連)

### Pattern: ユーザー向けメッセージとログの分離
`ConvertCommand.call()`内で例外を捕捉し、以下の2系統に分離して出力する(NFR Design Q4=A):
- **SLF4J(ERRORレベル)**: スタックトレースを含む詳細なログ。ログの実際の出力先はLogback設定に従う(NFR-cli-1により既定でstderr)
- **標準エラー出力(ユーザー向け)**: スタックトレースを含まない、簡潔で分かりやすいメッセージのみ

`call()`は、正常終了時は`0`、エラー時は`0`以外の整数を返す。picocliはこの戻り値をプロセスの終了コードにマッピングする(BR-cli-11と整合)。
