# cli ユニット コード生成計画(Code Generation Plan)

## ユニットコンテキスト
- **ユニット**: cli(`aidlc-docs/inception/application-design/unit-of-work.md`)
- **対応する機能要件**: FR3(CLI)
- **依存ユニット**: core(Gradleプロジェクト間依存、`implementation(project(":core"))`)
- **設計インプット**:
  - `aidlc-docs/construction/cli/functional-design/`(引数仕様、業務ルール、ドメインモデル)
  - `aidlc-docs/construction/cli/nfr-requirements/`(picocli採用、標準出力汚染防止、技術スタック)
  - `aidlc-docs/construction/cli/nfr-design/`(ConvertCommandへの統合、バッファリングI/O、エラーハンドリングパターン)

## コード配置
- **ワークスペースルート**: `.`
- **構成パターン**: Greenfieldマルチユニット(Gradleマルチモジュール)。`cli/src/main/java/...`、`cli/src/test/java/...`
- **ドキュメント**: `aidlc-docs/construction/cli/code/`(マークダウンのみ)

## パッケージ構成
`cherry.pnamegen.cli`(単一パッケージ。cliは実行可能アプリケーションでありJPMSのexports対象コンポーネントを持たないため、coreのようなサブパッケージ分割は行わない)

## ステップ一覧

### Step 1: プロジェクト構造セットアップ
- [x] `settings.gradle.kts`に`cli`を追記する
- [x] `cli/build.gradle.kts`を作成する(Spring Bootプラグイン、`java-library`ではなく`org.springframework.boot`+`io.spring.dependency-management`、picocli-spring-boot-starter、JPMS対応、`implementation(project(":core"))`)
- [x] ルート`build.gradle.kts`の`dependencyManagement`にSpring Boot BOM、picocliのバージョンを追加する

### Step 2: 業務ロジック生成(Business Logic Generation)
- [x] `module-info.java`(JPMS。cliは他モジュールから利用されないため、公開パッケージなしのシンプルな構成とする)
- [x] `CliArguments`(record)
- [x] `DictionaryFileFormat`(enum)、拡張子判定ロジック
- [x] `LineConverter`(バッファリングI/O、複数入力ファイルの連結、区切り文字での行組み立て)
- [x] `ConvertCommand`(picocli `@Command`、`Callable<Integer>`。オプション定義、`CliArguments`組み立て、辞書ソース生成、`PhysicalNameConverter`生成、エラーハンドリング)
- [x] `PnamegenCliApplication`(Spring Bootのメインクラス、`@SpringBootApplication`)
- [x] `application.yml`(`spring.main.banner-mode: off`、Logbackのstderrリダイレクト設定、`pnamegen.cli.default-case-style: camelCase`)
- 実装は`business-rules.md`(BR-cli-1〜BR-cli-11)、`business-logic-model.md`、`nfr-design-patterns.md`、`logical-components.md`に厳密に従う

### Step 3: 業務ロジック単体テスト(Business Logic Unit Testing)
- [x] テスト用辞書フィクスチャ(プロパティ/CSV/TSV)、入力ファイルフィクスチャ
- [x] JUnit5による例示ベーステスト: `LineConverterTest`(複数ファイル連結、空行、区切り文字)、`DictionaryFileFormatTest`(拡張子判定)、`ConvertCommandTest`(picocliの`CommandLine`経由での統合テスト。正常系・異常系(ファイル不在、不正な`--case`値、不正な拡張子)を含む)
- [x] jqwikによるプロパティベーステスト(NFR Requirements Q4で決定した限定範囲): `--case`トークン6種の解決、出力行フォーマットの不変条件

### Step 4: 業務ロジックサマリー(Business Logic Summary)
- [x] `aidlc-docs/construction/cli/code/business-logic-summary.md`を作成する

## 対象外(N/A)のステップ
- **APIレイヤー生成/テスト/サマリー**: N/A — cliはHTTP APIを持たない
- **リポジトリレイヤー生成/テスト/サマリー**: N/A — cliは永続データストアを持たない
- **フロントエンドコンポーネント生成/テスト/サマリー**: N/A — cliはUIを持たない
- **データベースマイグレーションスクリプト**: N/A

### Step 5: ドキュメント生成(Documentation Generation)
- [x] `cli/README.md`(使い方、オプション一覧、実行例)を作成する

### Step 6: デプロイ成果物生成(Deployment Artifacts Generation)
- [x] `cli/build.gradle.kts`にSpring Boot実行可能fat jarのビルド設定(`bootJar`タスク)が含まれることを確認する(Step 1で設定済みの内容を検証)

## ストーリートレーサビリティ
User Storiesステージはスキップしているため、`unit-of-work-story-map.md`の機能要件対応表に基づく:
- FR3(CLI)→ Step 2, 3で実装

## 本計画の位置づけ
本計画は、cliユニットのCode Generation(Part 2: Generation)における単一の実行仕様(source of truth)である。実行時は本計画のステップ番号順に、チェックボックスを更新しながら進める。
