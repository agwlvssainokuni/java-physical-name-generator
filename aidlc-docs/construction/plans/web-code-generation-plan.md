# web ユニット コード生成計画(Code Generation Plan)

## ユニットコンテキスト
- **ユニット**: web(`aidlc-docs/inception/application-design/unit-of-work.md`)。最後のユニット
- **対応する機能要件**: FR4(WEB UI)、FR5(JSON API)
- **依存ユニット**: core(Gradleプロジェクト間依存)
- **設計インプット**:
  - `aidlc-docs/construction/web/functional-design/`(フォーム仕様、業務ルール、ドメインモデル、画面構造)
  - `aidlc-docs/construction/web/nfr-requirements/`(技術スタック、security-baseline適用状況)
  - `aidlc-docs/construction/web/nfr-design/`(設計パターン、論理コンポーネント、coreへのDRY拡張)

## コード配置
- **ワークスペースルート**: `.`
- **構成パターン**: Greenfieldマルチユニット(Gradleマルチモジュール)。`web/src/main/java/...`、`web/src/main/resources/templates/...`
- **ドキュメント**: `aidlc-docs/construction/web/code/`(マークダウンのみ)

## パッケージ構成
`cherry.pnamegen.web`(単一パッケージ。cliと同様、実行可能アプリケーションでありJPMSのexports対象を持たない)

## ステップ一覧

### Step 0: coreへのDRYユーティリティ追加、cliのリファクタリング(NFR Design Q3の実装)
- [x] coreに`cherry.pnamegen.core.dictionary.DictionarySources`(拡張子判定ファクトリ)を追加する
- [x] coreに`cherry.pnamegen.core.CaseStyleTokens`(ケーススタイル文字列解決)を追加する
- [x] coreの単体テスト・プロパティベーステストを追加する
- [x] cliの`DictionaryFileFormat`・`ConvertCommand.resolveCaseStyle`を、coreの新規ユーティリティ呼び出しに置き換える(不要になった`DictionaryFileFormat`/`DictionaryFileFormatTest`/`ConvertCommandCaseTokenPropertyTest`は削除)
- [x] core・cliの既存テストがすべて成功することを確認する(リグレッション確認、core 53件・cli 9件、`./gradlew build`成功)

### Step 1: プロジェクト構造セットアップ
- [x] `settings.gradle.kts`に`web`を追記する
- [x] `web/build.gradle.kts`を作成する(Spring Boot、Thymeleaf、Validation、Security、Actuator、JPMS対応、core依存)
- [x] ルート`build.gradle.kts`の`dependencyManagement`に必要なバージョンを追加する(picocli以外にweb固有の追加は基本的にSpring Boot BOM任せだが、Actuator等バージョン指定が必要なものがあれば追加)

### Step 2: 業務ロジック生成(Business Logic Generation)
- [x] `module-info.java`(JPMS、形骸上)
- [x] `WebDictionaryConfig`(起動時の辞書読み込み、`PhysicalNameConverter`のBean化)
- [x] `ConvertFormModel`、`ConvertRequest`、`ConvertResponse`、`ErrorResponse`
- [x] `ConvertFormController`(`GET/POST /convert`、`POST /convert/download`)
- [x] `ConvertApiController`(`POST /api/convert`)
- [x] `AdminReloadController`(`POST /admin/reload`、本命)
- [x] `ReloadActuatorEndpoint`(参考実装)
- [x] `GlobalApiExceptionHandler`(`@RestControllerAdvice`)
- [x] `SecurityConfig`(`SecurityFilterChain`、permitAll+ヘッダ)
- [x] `PnamegenWebApplication`(Spring Bootエントリポイント)
- [x] `convert.html`(Thymeleafテンプレート)
- [x] `application.yml`(`pnamegen.web.dictionary-files`等)
- 実装は`business-rules.md`(BR-web-1〜BR-web-12)、`business-logic-model.md`、`nfr-design-patterns.md`、`logical-components.md`に厳密に従う

### Step 3: 業務ロジック単体テスト(Business Logic Unit Testing)
- [x] テスト用辞書フィクスチャ
- [x] JUnit5による例示ベーステスト: `ConvertFormControllerTest`、`ConvertApiControllerTest`(`@SpringBootTest`+`MockMvc`)、`AdminReloadControllerTest`、`ConvertFormControllerLogicTest`(`GlobalApiExceptionHandler`の挙動は`ConvertApiControllerTest`のエラー系アサーションでカバー、別クラスは作成せず)
- [x] jqwikによるプロパティベーステスト(限定適用): 出力行フォーマットの不変条件等

### Step 4: 業務ロジックサマリー(Business Logic Summary)
- [x] `aidlc-docs/construction/web/code/business-logic-summary.md`を作成する

## 対象外(N/A)のステップ
- **リポジトリレイヤー生成/テスト/サマリー**: N/A — webは永続データストアを持たない
- **データベースマイグレーションスクリプト**: N/A

### Step 5: ドキュメント生成(Documentation Generation)
- [x] `web/README.md`(起動方法、エンドポイント一覧、`application.yml`設定例)を作成する

### Step 6: デプロイ成果物生成(Deployment Artifacts Generation)
- [x] `web/build.gradle.kts`にSpring Boot実行可能fat jarのビルド設定(`bootJar`)が含まれることを確認する

## ストーリートレーサビリティ
User Storiesステージはスキップしているため、`unit-of-work-story-map.md`の機能要件対応表に基づく:
- FR4(WEB UI)→ Step 2, 3で実装
- FR5(JSON API)→ Step 2, 3で実装

## 本計画の位置づけ
本計画は、webユニットのCode Generation(Part 2: Generation)における単一の実行仕様(source of truth)である。実行時は本計画のステップ番号順に、チェックボックスを更新しながら進める。Step 0はcore/cliへの遡及的な変更を含む点に注意。
