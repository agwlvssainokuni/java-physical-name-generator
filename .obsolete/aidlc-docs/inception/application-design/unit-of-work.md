# ユニット定義(unit-of-work.md)

## 決定事項サマリー(Units Generation 確認質問への回答)

| # | 項目 | 決定内容 |
|---|---|---|
| 1 | ユニット分割の粒度 | core / cli / web の3ユニット(Application Designでの分割を踏襲) |
| 2 | ユニット間の連携方式 | Gradleのプロジェクト間依存(`implementation(project(":core"))`) |
| 3 | 開発体制 | 単一の開発セッションで順次進める |
| 4 | 各ユニットの配布形態 | core=ライブラリjar、cli/web=Spring Boot実行可能fat jar |
| 5 | Gradle DSL | Kotlin DSL(`build.gradle.kts`) |
| 6 | ディレクトリ構成 | 提案通り(下記参照) |

## ユニット一覧

### Unit 1: core
- **責務**: 日本語論理名から物理名への変換ロジックそのもの。辞書の読み込み、単語分割(最長一致法)、複数候補解決、ローマ字フォールバック、ケース整形をすべて含む
- **公開インターフェース**: `PhysicalNameConverter#convert(String input, CaseStyle style): String`(唯一の公開API)
- **配布形態**: ライブラリjar(単体では実行不可。cli/webから依存される)
- **依存先ユニット**: なし
- **対応する機能要件**: FR1(論理名変換コアロジック)、FR2(辞書)

### Unit 2: cli
- **責務**: コマンドライン引数の解析、入力ファイル/stdinからの読み込み、Unit 1(core)の呼び出し、区切り文字での結合、出力ファイル/stdoutへの書き出し
- **配布形態**: Spring Boot実行可能fat jar(`java -jar pnamegen-cli.jar ...`)
- **依存先ユニット**: core
- **対応する機能要件**: FR3(CLI)

### Unit 3: web
- **責務**: WEB UI(Thymeleafフォーム)の提供、JSON API(`POST /api/convert`)の提供。いずれもUnit 1(core)を呼び出す
- **配布形態**: Spring Boot実行可能fat jar(`java -jar pnamegen-web.jar`として起動、組み込みWebサーバーで待受)
- **依存先ユニット**: core
- **対応する機能要件**: FR4(WEB UI)、FR5(JSON API)

## 開発順序

Unit 1(core)を最初に完成させ、その後Unit 2(cli)とUnit 3(web)に進む。Unit 2とUnit 3は互いに依存しないため、順序はどちらが先でもよい(本プロジェクトは単一開発セッションのため、便宜上 core → cli → web の順で進める)。

## コード編成方針(Greenfield)

リポジトリのディレクトリ構成は以下の通り:

```
(リポジトリルート)
  settings.gradle.kts
  build.gradle.kts                 (ルートプロジェクト共通設定)
  core/
    build.gradle.kts
    src/main/java/cherry/pnamegen/core/...
    src/main/resources/dictionary/       (辞書ファイル: プロパティ/CSV)
    src/test/java/cherry/pnamegen/core/...
  cli/
    build.gradle.kts
    src/main/java/cherry/pnamegen/cli/...
    src/test/java/cherry/pnamegen/cli/...
  web/
    build.gradle.kts
    src/main/java/cherry/pnamegen/web/...
    src/main/resources/templates/        (Thymeleafテンプレート)
    src/test/java/cherry/pnamegen/web/...
```

- ベースパッケージ: `cherry.pnamegen`(Application Design Q2の決定を踏襲)
- サブパッケージ構成(例: `cherry.pnamegen.core.dictionary` 等への細分化)は、後続のCode Generationステージの実装計画時に決定する(Application Designレビュー時の申し送り事項)
- `settings.gradle.kts` で `core`, `cli`, `web` の3サブプロジェクトをインクルードする
- `cli`, `web` の `build.gradle.kts` は、それぞれ `implementation(project(":core"))` により core への依存を宣言する
