# アプリケーション設計計画(Application Design Plan)

## スコープ
`aidlc-docs/inception/requirements/requirements.md` の機能要件(FR1〜FR5)に基づき、高レベルのコンポーネント・サービス層を設計する。詳細な業務ロジック(単語分割アルゴリズムの内部処理など)は後続のFunctional Design(ユニットごと)で扱う。

## タスク

- [x] `components.md` を生成する(コンポーネント定義と責務)
- [x] `component-methods.md` を生成する(メソッドシグネチャ)
- [x] `services.md` を生成する(サービス定義とオーケストレーション)
- [x] `component-dependency.md` を生成する(依存関係・通信パターン)
- [x] 設計の完全性・一貫性を検証する
- [x] `application-design.md` として上記を統合する

## 確認質問

以下の質問にご回答ください。各質問に A, B, C... の記号で回答し、[Answer]: タグの後に記入してください。該当する選択肢がない場合は最後の「Other」を選び、内容を記述してください。

### コンポーネント識別

## Question 1: coreモジュール内のコンポーネント粒度
coreモジュール内の変換ロジック(辞書アクセス、単語分割、複数候補解決、ローマ字フォールバック、ケース整形)は、どの程度の粒度でコンポーネントに分割しますか？

A) 責務ごとに個別のコンポーネントに分割する(例: DictionaryRepository, WordSegmenter, RomajiConverter, CaseFormatter など)。それぞれ単体でテスト・差し替え可能にする

B) 変換ロジック全体を1つの大きなコンポーネント(PhysicalNameConverter)にまとめる。シンプルさを優先する

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 2: パッケージのベース名
Javaのベースパッケージ名は何にしますか？(例: `com.example.pnamegen` のような形式)

A) `net.osdn.pnamegen`(仮。実際の希望を Other でご指定ください)

X) Other (please describe after [Answer]: tag below)

[Answer]: X (cherry.pnamegen)

### コンポーネントメソッド

## Question 3: coreの公開API(ファサード)の入出力単位
CLI・WEB・APIから呼び出すcoreの公開メソッドは、1件の論理名を受け取り1件の物理名を返す単純な形にしますか、それとも複数件をまとめて処理するバッチ形式も公開しますか？

A) 単純な単発変換のみ公開する(`convert(String input, CaseStyle style): String`)。複数行処理はCLI/WEB側でループして呼び出す

B) 単発変換に加え、複数件をまとめて処理するバッチ用メソッドもcoreに公開する

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### サービス層設計

## Question 4: サービスのオーケストレーション
CLI・WEB(フォーム)・JSON APIの3つの入口は、それぞれ個別にcoreを呼び出しますか、それとも共通のアプリケーションサービス層(例: cli/web双方から利用する共通の「変換オーケストレーションサービス」)を別途設けますか？

A) 3つの入口はそれぞれ直接coreの公開APIを呼び出す(共通サービス層は設けない。coreの公開APIそのものがサービス層を兼ねる)

B) core・cli・webとは別に、入出力の共通処理(区切り文字処理、行単位処理など)を担う共通サービスモジュールを新設する

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### コンポーネント依存関係

## Question 5: cli・webモジュール間の依存
cliモジュールとwebモジュールは、互いに依存せずどちらもcoreモジュールにのみ依存する、という理解で問題ないですか？

A) はい、その理解で問題ない(cli・webは独立しており、共通処理はすべてcoreに置く)

B) いいえ、cli・web間で共有したい処理がある

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### 設計パターン

## Question 6: 辞書ローダーの抽象化
辞書は「プロパティファイル/CSV」の2形式を想定していますが、将来的な形式追加(例: YAML、DB)も見据えて、辞書読み込み部分を共通インターフェース(例: `DictionarySource`)で抽象化しますか？

A) はい、共通インターフェースで抽象化し、プロパティファイル用・CSV用の実装を用意する(将来の拡張が容易になる)

B) いいえ、プロパティファイルとCSVの読み込みをそれぞれ個別に実装する程度でよい(YAGNI優先)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 7: ケース変換の実装方式
6種のケーススタイル(camelCase, CamelCase, snake_case, SNAKE_CASE, kebab-case, KEBAB-CASE)への変換は、どのような設計にしますか？

A) 単語リスト(分割済みの英単語列)を受け取り、指定したケーススタイルの列挙型(Enum)に応じて文字列を組み立てる単一のフォーマッタークラスにする

B) ケーススタイルごとに個別の戦略(Strategyパターン)クラスを用意する

X) Other (please describe after [Answer]: tag below)

[Answer]: A
