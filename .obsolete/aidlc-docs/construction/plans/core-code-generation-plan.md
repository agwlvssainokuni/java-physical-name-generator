# core ユニット コード生成計画(Code Generation Plan)

## ユニットコンテキスト
- **ユニット**: core(`aidlc-docs/inception/application-design/unit-of-work.md`)
- **対応する機能要件**: FR1(論理名変換コアロジック)、FR2(辞書)
- **依存ユニット**: なし(coreは他ユニットに依存しない、最も基盤となるユニット)
- **利用者ユニット**: cli, web(いずれも今後のCode Generationでcoreに依存する)
- **設計インプット**:
  - `aidlc-docs/construction/core/functional-design/`(業務ロジック、業務ルール、ドメインエンティティ、PBT対象プロパティ)
  - `aidlc-docs/construction/core/nfr-requirements/`(技術スタック決定)
  - `aidlc-docs/construction/core/nfr-design/`(設計パターン、論理コンポーネント)

## コード配置
- **ワークスペースルート**: `.`(`aidlc-docs/aidlc-state.md`参照)
- **構成パターン**: Greenfieldマルチユニット(Gradleマルチモジュール)。`core/src/main/java/...`、`core/src/test/java/...`
- **ドキュメント**: `aidlc-docs/construction/core/code/`(マークダウンのみ)

## パッケージ構成(本計画で確定する)
`cherry.pnamegen.core`をベースに、責務ごとに以下のサブパッケージへ分割する:

| パッケージ | 内容 | JPMS公開 |
|---|---|---|
| `cherry.pnamegen.core` | `PhysicalNameConverter`(公開ファサード)、`CaseStyle`、`PhysicalNameConversionException` | ○ 公開(exports) |
| `cherry.pnamegen.core.dictionary` | `DictionaryEntry`, `DictionarySource`, `PropertiesDictionarySource`, `CsvDictionarySource`, `DictionaryIndex`(package-private), `Dictionary`, `DictionaryHolder` | ○ 公開(exports) |
| `cherry.pnamegen.core.segment` | `Segment`, `WordSegmenter` | × 非公開 |
| `cherry.pnamegen.core.translate` | `RomajiConverter`, `TranslationResolver` | × 非公開 |
| `cherry.pnamegen.core.format` | `CaseFormatter` | × 非公開 |

**改訂**: 当初は`cherry.pnamegen.core`のみをexportsする計画だったが、`PhysicalNameConverter`の公開コンストラクタが`List<DictionarySource>`を引数に取るため、`DictionarySource`(および実装クラス、`DictionaryEntry`)を利用者が参照できる必要があると判明した。レビューで指摘を受け、`cherry.pnamegen.core.dictionary`パッケージ全体をexportsに変更した(`DictionaryIndex`はpackage-privateのため、export後も外部からは不可視のまま)。

## ステップ一覧

### Step 1: プロジェクト構造セットアップ(リポジトリ全体、初回ユニットのため)
- [x] `settings.gradle.kts`(ルート)を作成し、`core`をインクルードする(cli/webは各ユニットのCode Generation時に追記)
- [x] ルート`build.gradle.kts`を作成し、共通設定(Javaツールチェーン25、`io.spring.dependency-management`プラグイン適用、共通リポジトリ、`dependencyManagement`ブロックでのバージョン一元管理)を行う
- [x] `core/build.gradle.kts`を作成する(`java-library`プラグイン、JPMS対応、依存関係: Kuromoji, SLF4J API, JSpecify、テスト依存: JUnit5, jqwik)
- [x] Gradle Wrapperを生成する(`gradle wrapper --gradle-version 9.6.1`)
- [x] ルート`.gitignore`に`build/`、`.gradle/`等のGradleビルド生成物を追記する(既存の内容は変更しない)

### Step 2: 業務ロジック生成(Business Logic Generation)
- [x] `core/src/main/java/module-info.java`(JPMS、`cherry.pnamegen.core`のみexports)
- [x] `cherry.pnamegen.core.dictionary`パッケージ: `DictionaryEntry`, `DictionarySource`, `PropertiesDictionarySource`, `CsvDictionarySource`, `DictionaryIndex`(Trie実装), `Dictionary`, `DictionaryHolder`, `package-info.java`(`@NullMarked`)
- [x] `cherry.pnamegen.core.segment`パッケージ: `Segment`, `WordSegmenter`, `package-info.java`
- [x] `cherry.pnamegen.core.translate`パッケージ: `RomajiConverter`(Kuromoji利用、ヘボン式ローマ字化), `TranslationResolver`, `package-info.java`
- [x] `cherry.pnamegen.core.format`パッケージ: `CaseFormatter`, `package-info.java`
- [x] `cherry.pnamegen.core`パッケージ: `CaseStyle`, `PhysicalNameConversionException`, `PhysicalNameConverter`(公開ファサード、`convert`/`reload`), `package-info.java`
- 実装は`business-rules.md`(BR1〜BR9)、`business-logic-model.md`(アルゴリズム疑似コード)、`nfr-design-patterns.md`(Trie、Fail-Fast、専用例外、アトミック差し替え)、`logical-components.md`(DictionaryHolder等)に厳密に従う

### Step 3: 業務ロジック単体テスト(Business Logic Unit Testing)
- [x] テスト用辞書フィクスチャ(`core/src/test/resources/dictionary/`配下にプロパティファイル・CSVファイルのサンプルを配置。例: 顧客=customer, 名=name, 顧客名=customer name 等)
- [x] JUnit5による例示ベーステスト(各クラスにつき1テストクラス。例: `PhysicalNameConverterTest`で「顧客名」→ 6ケーススタイルそれぞれの期待値を検証)
- [x] jqwikによるプロパティベーステスト(`business-logic-model.md`の"Testable Properties"章に列挙した各プロパティを実装):
  - `WordSegmenter`: 分割の不変条件(連結一致)、空セグメントなし
  - `Dictionary.longestMatch`: 最長性、オラクル(素朴実装)との一致
  - `RomajiConverter`: 出力がASCII小文字のみ
  - `CaseFormatter`: 先頭大文字小文字の不変条件、SCREAMING系とlower系の関係、区切り文字と文字集合の不変条件
  - `TranslationResolver`: 非空Segment列→非空単語列
  - `PhysicalNameConverter`: null/空文字列の不変条件

### Step 4: 業務ロジックサマリー(Business Logic Summary)
- [x] `aidlc-docs/construction/core/code/business-logic-summary.md`を作成し、生成したクラス一覧・テスト一覧をまとめる

## 対象外(N/A)のステップ
- **APIレイヤー生成/テスト/サマリー**: N/A — coreはHTTP APIを持たない(JSON APIはwebユニットの責務)
- **リポジトリレイヤー生成/テスト/サマリー**: N/A — coreは永続データストアを持たない
- **フロントエンドコンポーネント生成/テスト/サマリー**: N/A — coreはUIを持たない
- **データベースマイグレーションスクリプト**: N/A — データモデル(DB)を持たない
- **デプロイ成果物生成**: N/A — coreはcli/webから利用されるライブラリであり、単体でデプロイされない

### Step 5: ドキュメント生成(Documentation Generation)
- [x] `core/README.md`(モジュール概要、公開API`PhysicalNameConverter`の使い方の簡単な例)を作成する

## ストーリートレーサビリティ
User Storiesステージはスキップしているため、`unit-of-work-story-map.md`の機能要件対応表に基づく:
- FR1(論理名変換コアロジック)→ Step 2, 3で実装
- FR2(辞書)→ Step 2( `dictionary`パッケージ)、Step 3(テスト辞書フィクスチャ)で実装

## 本計画の位置づけ
本計画は、coreユニットのCode Generation(Part 2: Generation)における単一の実行仕様(source of truth)である。実行時は本計画のステップ番号順に、チェックボックスを更新しながら進める。
