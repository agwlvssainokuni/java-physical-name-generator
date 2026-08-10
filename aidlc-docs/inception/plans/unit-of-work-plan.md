# ユニット分割計画(Unit of Work Plan)

## スコープ
`aidlc-docs/inception/application-design/` の内容(特にモジュール依存関係: core ← cli, core ← web)を踏まえ、システムをユニット・オブ・ワークに正式分割する。

**注記**: 本プロジェクトはUser Storiesステージをスキップしているため、`unit-of-work-story-map.md`はストーリーの代わりに機能要件(FR1〜FR5)をユニットにマッピングする形で作成する。

## タスク

- [x] `unit-of-work.md` を生成する(ユニット定義と責務、Greenfieldのコード編成方針を含む)
- [x] `unit-of-work-dependency.md` を生成する(依存関係マトリクス)
- [x] `unit-of-work-story-map.md` を生成する(機能要件とユニットの対応表)
- [x] ユニット境界・依存関係を検証する
- [x] すべての機能要件がいずれかのユニットに割り当てられていることを確認する

## 確認質問

以下の質問にご回答ください。各質問に A, B, C... の記号で回答し、[Answer]: タグの後に記入してください。該当する選択肢がない場合は最後の「Other」を選び、内容を記述してください。

### 要件のグルーピング

## Question 1: ユニット分割の粒度
Application Designで示した core / cli / web の3ユニット分割のままでよいですか？それとも、さらに分割・統合したいユニットがありますか?(例: 辞書関連を独立ユニットにする、cli/webを1ユニットに統合する 等)

A) core / cli / web の3ユニットのままでよい

B) さらに分割・統合したい(Otherで詳細を記述)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### 依存関係

## Question 2: ユニット間の連携方式
cli・webユニットからcoreユニットへの連携は、Gradleのプロジェクト間依存(`implementation project(':core')`)によるライブラリ依存という理解でよいですか？(ネットワーク越しの呼び出しなどは行わない)

A) はい、Gradleのプロジェクト間依存でよい

B) いいえ、別の連携方式を希望する

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### チーム編成

## Question 3: 開発体制
各ユニット(core/cli/web)は、単一の開発セッション(あなたとAI)で順次開発する想定ですか、それとも複数人・複数セッションが並行して各ユニットを担当する想定ですか？

A) 単一の開発セッションで順次(または対話的に)進める

B) 複数人・複数セッションが並行してユニットを担当する可能性がある

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### 技術的考慮事項

## Question 4: 各ユニットの配布形態
各ユニットの配布・実行形態について、以下の理解でよいですか？
- core: cli/webから利用されるライブラリjar(単体では実行しない)
- cli: 実行可能なSpring Boot fat jar(コマンドラインで`java -jar`実行)
- web: 実行可能なSpring Boot fat jar(Webサーバーとして`java -jar`実行)

A) はい、この理解でよい

B) いいえ、異なる配布形態を希望する

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 5: Gradleビルドスクリプトの記述言語
Gradleのビルドスクリプト(`build.gradle` / `build.gradle.kts`)は、Groovy DSLとKotlin DSLのどちらで記述しますか？

A) Groovy DSL(`build.gradle`)

B) Kotlin DSL(`build.gradle.kts`)

X) Other (please describe after [Answer]: tag below)

[Answer]: B

### コード編成(Greenfieldのディレクトリ構成)

## Question 6: リポジトリのディレクトリ構成
以下のディレクトリ構成でよいですか？

```
(リポジトリルート)
  settings.gradle(.kts)
  build.gradle(.kts)            (ルートプロジェクト共通設定)
  core/
    build.gradle(.kts)
    src/main/java/...
    src/main/resources/dictionary/   (辞書ファイル: プロパティ/CSV)
    src/test/java/...
  cli/
    build.gradle(.kts)
    src/main/java/...
    src/test/java/...
  web/
    build.gradle(.kts)
    src/main/java/...
    src/main/resources/templates/    (Thymeleafテンプレート)
    src/test/java/...
```

A) はい、この構成でよい

B) いいえ、異なる構成を希望する

X) Other (please describe after [Answer]: tag below)

[Answer]: A
