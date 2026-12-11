# cli ユニット 機能設計計画(Functional Design Plan)

## スコープ
Unit: cli(`aidlc-docs/inception/application-design/unit-of-work.md` 参照)。コマンドライン引数の解析、入力(ファイル/stdin)からの読み込み、core(`PhysicalNameConverter`)の呼び出し、出力(ファイル/stdout)への書き出しの詳細な業務ロジックを設計する。技術非依存(具体的な引数解析ライブラリの選定等はNFR Requirementsで扱う)。

対応する機能要件: FR3(CLI)

## 設計時の気づき
Application Design時点の`CliArguments`(`inputFiles()`, `outputFile()`, `caseStyle()`, `delimiter()`)には、**coreが必要とする辞書ファイルの指定方法が含まれていません**。coreはデフォルト辞書を内蔵しない設計(business-rules.md BR7)のため、cliから辞書ファイルパスを渡す手段が必須です。本計画で`CliArguments`に辞書ファイル指定を追加します。

## タスク

- [x] `business-logic-model.md` を生成する(引数解析・入出力処理のロジック)
- [x] `business-rules.md` を生成する(オプション仕様、デフォルト値、エラー処理ルール)
- [x] `domain-entities.md` を生成する(CliArguments等のドメインモデル)

## 確認質問

以下の質問にご回答ください。各質問に A, B, C... の記号で回答し、[Answer]: タグの後に記入してください。該当する選択肢がない場合は最後の「Other」を選び、内容を記述してください。

### 業務ロジックのモデリング

## Question 1: 辞書ファイルの指定方法
coreに渡す辞書ファイルは、CLIでどう指定しますか?

A) `--dictionary <path>` オプションを繰り返し指定することで複数ファイルを指定する(例: `--dictionary a.properties --dictionary b.csv`)

B) `--dictionary` オプションにカンマ区切りで複数パスを1つの引数として指定する

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 2: 辞書ファイルの形式判定
指定された辞書ファイルが、プロパティ形式かCSV形式かは、どのように判定しますか?

A) 拡張子で判定する(`.properties`→プロパティ形式、`.csv`→CSV形式。それ以外は不正として扱う)

B) 別途オプション(例: `--dictionary-format`)で明示的に指定する

X) Other (please describe after [Answer]: tag below)

[Answer]: A(TSVファイルにも対応して欲しい。`.tsv`→TSV形式を追加する。coreに`TsvDictionarySource`を新設する必要あり)

## Question 3: 出力行のフォーマット
1行の出力は「元の論理名 + 区切り文字 + 物理名」という理解でよいですか?(要件定義書FR3.4「各行の論理名に物理名を追記」の具体化)

A) はい、その理解でよい(例: 区切り文字がカンマなら `顧客名,customerName`)

B) 異なるフォーマットを希望する

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### ドメインモデル

## Question 4: `--case`オプションの値
`--case`オプションの値は、どのような表記にしますか?

A) 要件定義書の表記に合わせた文字列(`camelCase`, `CamelCase`, `snake_case`, `SNAKE_CASE`, `kebab-case`, `KEBAB-CASE`)

B) Javaのenum定数名(`LOWER_CAMEL_CASE`, `UPPER_CAMEL_CASE`, `SNAKE_CASE`, `SCREAMING_SNAKE_CASE`, `KEBAB_CASE`, `SCREAMING_KEBAB_CASE`)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 5: `--delimiter`オプションの既定値
区切り文字(`--delimiter`)が指定されなかった場合の既定値は何にしますか?

A) タブ文字(`\t`)

B) カンマ(`,`)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### 業務ルール

## Question 6: `--case`オプションの要否
`--case`オプションは必須ですか、それとも省略時のデフォルトケーススタイルがありますか?

A) 必須とする(未指定はエラー)

B) デフォルト値を設ける(Otherで具体的なデフォルト値を指定してください)

X) Other (please describe after [Answer]: tag below)

[Answer]: B(application.ymlでデフォルトのケーススタイルを設定できるようにしたい)

### データフロー

## Question 7: 複数入力ファイルの扱い
複数の入力ファイルが指定された場合、それぞれを連結した1つのストリームとして扱い、出力(1つの`--output`ファイルまたはstdout)にすべての行をまとめて書き出す、という理解でよいですか?(ファイル間の区切りマーカー等は挿入しない)

A) はい、その理解でよい

B) ファイルごとに何らかの区切りを入れたい

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### エラーハンドリング

## Question 8: 指定した入力ファイル・辞書ファイルが存在しない場合
指定した入力ファイルまたは辞書ファイルが存在しない場合、どう扱いますか?

A) エラーメッセージを標準エラー出力に表示し、0以外の終了コードでプロセスを終了する

B) 該当ファイルはスキップし、警告を出しつつ処理を継続する

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 9: 入力ファイル・stdinともに指定がない場合
入力ファイルが1つも指定されず、かつstdinからのデータもない(端末が対話的に待ち受け状態になる)場合の扱いは?

A) 通常のUnixコマンドと同様、stdinからの入力をブロックして待ち続ける(利用者がCtrl+Dで終了するまで待機)

B) stdinが端末(TTY)に接続されている場合はエラーとし、即座に終了する

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### 業務シナリオ

## Question 10: 空行・空白行の扱い
入力に空行(論理名が空文字列の行)が含まれる場合、どう扱いますか?

A) coreの`convert("")`が空文字列を返す仕様(business-rules.md BR8)通り、そのまま「(空)+ 区切り文字 + (空)」として出力する

B) 空行はスキップし、出力にも含めない

X) Other (please describe after [Answer]: tag below)

[Answer]: A
