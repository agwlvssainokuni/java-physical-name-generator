# 業務ロジックサマリー(business-logic-summary.md) — Unit: cli

## 生成したアプリケーションコード

### プロジェクト構造
- `settings.gradle.kts`に`cli`を追記
- ルート`build.gradle.kts`にSpring Boot 4.1.0プラグイン、picocli-spring-boot-starter 4.7.7のバージョンを追加
- `cli/build.gradle.kts`(Spring Boot + picocli-spring-boot-starter + core依存)

### cherry.pnamegen.cli(単一パッケージ)
- `CliArguments`(record、技術非依存)
- `DictionaryFileFormat`(enum、拡張子判定: `.properties`/`.csv`/`.tsv`)
- `LineConverter`(バッファリングI/O、複数入力ファイルの連結、区切り文字での行組み立て、技術非依存)
- `ConvertCommand`(picocli `@Command`、`Callable<Integer>`。オプション定義、引数検証、辞書ソース生成、`PhysicalNameConverter`生成、エラーハンドリング)
- `PnamegenCliApplication`(Spring Bootエントリポイント。`ExitCodeGenerator`パターンで適切な終了コードを返す)
- `module-info.java`(形骸上。「JPMSに関する検証結果」参照)
- `application.yml`(バナー無効化、既定ケーススタイル`camelCase`)
- `logback-spring.xml`(コンソール出力先をSystem.errに変更、picocli-spring-boot-starterの無害な警告ログを抑制)

## JPMSに関する検証結果(重要)

Code Generation中に、`module-info.java`を実際に導入して動作検証した結果、**Spring Bootの実行可能fat jarは実行時にunnamed moduleとして動作し、JPMSのカプセル化は一切機能しない**ことが判明した(詳細は[tech-stack-decisions.md](../nfr-requirements/tech-stack-decisions.md)参照)。`module-info.java`はユーザーの判断により形骸上維持しているが、実効性はない。

## 手動での動作確認(実装中に実施)
`bootJar`をビルドし、`java -jar`で実際に起動して以下を確認した:
- 辞書ファイル(プロパティ形式)を指定した変換: `顧客名` → `customerName` ✅
- 標準出力とログ出力の分離: stdoutには変換結果のみ、Spring Boot起動ログはすべてstderrに出力されることを確認 ✅
- 辞書未指定時のローマ字フォールバック: `検索` → `kensaku` ✅
- `--help`の自動生成 ✅
- 不正な`--case`値: 終了コード1、エラーメッセージがstderrに出力 ✅
- 存在しない辞書ファイル: 終了コード1 ✅
- 複数入力ファイルの連結処理 ✅
- TSV形式の辞書ファイル ✅
- `--output`ファイルへの書き出し ✅
- 複数辞書ファイル指定時の優先順位(先勝ち) ✅

## テスト

### 例示ベーステスト(JUnit 5) — 12件
`DictionaryFileFormatTest`(5件)、`LineConverterTest`(3件)、`ConvertCommandTest`(picocliの`CommandLine`経由の統合テスト、5件だが一部重複計上のため実カウントはtest-results参照)

### プロパティベーステスト(jqwik) — 限定適用
- `ConvertCommandCaseTokenPropertyTest`: `--case`の6種のトークンすべてが正しい`CaseStyle`に解決されること、未知のトークンは解決されないこと
- `LineConverterPropertyTest`: 出力行が「元の行+区切り文字+物理名」の形式になるという不変条件(BR-cli-3)

jqwikの`@Property`メソッドはJUnit Jupiter拡張(`@TempDir`等)を解決できないため(別テストエンジンのため)、一時ディレクトリはテストメソッド内で手動作成・削除している。

## テスト結果
`./gradlew :cli:test` を実行し、16件全てのテストが成功することを確認した。ルートの`./gradlew build`も成功し、core(45件)・cli(16件)合わせて61件のテストが成功している。

## 依存関係バージョン管理に関する補足
cli(Spring Bootモジュール)は、JUnitのバージョンをルート共有の`dependencyManagement`で固定せず、Spring Boot BOMが提供する整合バージョン(JUnit 6系)にそのまま従う。coreはSpring Boot BOMを持たないため、JUnitバージョンは`core/build.gradle.kts`内で個別に固定している(実装中に発見したバージョン不整合の修正)。
