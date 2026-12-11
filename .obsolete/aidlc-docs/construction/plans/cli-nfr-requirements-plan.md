# cli ユニット NFR要件計画(NFR Requirements Plan)

## スコープ
Unit: cli の非機能要件を確認し、技術スタックを選定する。

## 該当なし(N/A)と判断したカテゴリ
- **スケーラビリティ要件**: cliはコマンドライン実行の都度起動・終了するプロセスであり、要件定義書NFR2で「小規模」と確定済み。
- **可用性要件**: 常駐サービスではなくバッチ的に実行されるコマンドのため、稼働率・DR等は対象外(resiliency-baseline拡張も適用外)。

## タスク

- [x] `nfr-requirements.md` を生成する(非機能要件の確認結果)
- [x] `tech-stack-decisions.md` を生成する(技術スタックの決定事項)

## 確認質問

以下の質問にご回答ください。各質問に A, B, C... の記号で回答し、[Answer]: タグの後に記入してください。該当する選択肢がない場合は最後の「Other」を選び、内容を記述してください。

### 技術スタック選定

## Question 1: コマンドライン引数解析ライブラリ
`--dictionary`(繰り返し可)、`--output`、`--case`、`--delimiter`、位置引数といった引数解析には、どのライブラリ/方式を使いますか?

A) picocli(`picocli-spring-boot-starter`)を使う。オプション定義・検証・`--help`自動生成が可能で、Spring Bootとの統合実績も豊富

B) Spring Bootの`ApplicationArguments`を使い、自前でパース・検証ロジックを実装する(追加ライブラリなし)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 2: 標準出力へのSpring Boot起動ログ・バナーの混入対策
Spring Bootは既定でバナーやINFOログを標準出力(stdout)に出力しますが、これはCLIの変換結果(1行1件)と混ざってしまいます。どう対策しますか?

A) バナーを無効化し(`spring.main.banner-mode=off`)、ログの出力先を標準エラー出力(stderr)に変更する、またはログレベルを`WARN`以上に抑制することで、stdoutには変換結果のみが出力されるようにする

B) 特に対策しない(ログ混入を許容する)

X) Other (please describe after [Answer]: tag below)

[Answer]: A(Logbackの`ConsoleAppender`で`<target>System.err</target>`を指定し、`spring.main.banner-mode=off`と組み合わせる)

## Question 3: `--help`・`--version`オプション
`--help`(使い方表示)や`--version`(バージョン表示)オプションを提供しますか?

A) 提供する(picocli採用の場合は自動生成される`--help`/`-h`をそのまま使う)

B) 提供しない(最小限の機能に留める)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### 信頼性要件

## Question 4: プロパティベーステスト(PBT)の適用範囲
cliの業務ロジック(引数解析、行の入出力)に対して、property-based-testing拡張(jqwik)をどの程度適用しますか?

A) 限定的に適用する(例: 有効な`--case`トークン6種すべてが正しく`CaseStyle`に解決されること、任意の入力行に対して出力行が`元の行+区切り文字+物理名`の形式になっていること、等の不変条件のみ)

B) 適用しない(引数解析・I/O処理は手続き的でありPBTに適さないため、JUnit5の例示ベーステストのみとする)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 5: coreの`PhysicalNameConversionException`発生時のログ
BR-cli-8で「標準エラー出力にメッセージを表示」と定めていますが、SLF4J等でのログ記録(スタックトレース等)も別途行いますか?

A) 標準エラー出力へのユーザー向けメッセージ表示のみとする(スタックトレースは表示しない。SLF4Jログも出さない)

B) ユーザー向けメッセージに加え、SLF4Jでスタックトレースを含む詳細ログも出力する(ログレベルはERROR)

X) Other (please describe after [Answer]: tag below)

[Answer]: B
