# pnamegen

[![CI](https://github.com/agwlvssainokuni/java-physical-name-generator/actions/workflows/ci.yml/badge.svg)](https://github.com/agwlvssainokuni/java-physical-name-generator/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/agwlvssainokuni/java-physical-name-generator)](https://github.com/agwlvssainokuni/java-physical-name-generator/releases/latest)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue)](LICENSE)
[![Java](https://img.shields.io/badge/Java-25%2B-orange)](https://openjdk.org/projects/jdk/25/)

日本語の論理名(例: 「顧客名」)を、DB物理名やJavaのクラス名・メソッド名・変数名として使える物理名に変換するツールです。辞書ベースの単語分割と、未知語のローマ字変換フォールバックにより、以下の6種類のケーススタイルで出力できます。

- `camelCase`
- `CamelCase`
- `snake_case`
- `SNAKE_CASE`
- `kebab-case`
- `KEBAB-CASE`

```
顧客名 -> customerName (camelCase)
注文日時 -> OrderDateTime (CamelCase)
検索 -> kensaku (ローマ字フォールバック)
検索機能 -> kensaku_kinou (snake_case、形態素ごとに単語化)
```

## モジュール構成

Gradleマルチモジュール構成(Kotlin DSL)、Java 25対応です。

| モジュール | 内容 | 詳細 |
|---|---|---|
| [`core`](core/README.md) | 変換ロジック本体のJavaライブラリ | 辞書読込・単語分割・ローマ字変換・ケース整形 |
| [`cli`](cli/README.md) | コマンドラインツール(picocli) | ファイル/標準入出力による一括変換 |
| [`web`](web/README.md) | WEB UI + JSON API(Spring Boot + Thymeleaf) | ブラウザからの変換、JSON APIとしての利用 |
| [`mcp`](mcp/README.md) | MCPサーバ(MCP Java SDK) | AIエージェントからの変換・辞書の検索 |

`cli`・`web`・`mcp`はいずれも`core`にのみ依存し、相互に依存しません。

## ビルド

```sh
./gradlew build
```

全モジュールのコンパイル・テスト実行・成果物(core: ライブラリjar、cli/web/mcp: 実行可能jar)の生成を行います。

コンパイル時には[Error Prone](https://errorprone.info/)と[NullAway](https://github.com/uber/NullAway)による静的解析を行います。
mainのコードは全パッケージが[JSpecify](https://jspecify.dev/)の`@NullMarked`(既定で非null)であり、
null許容箇所には`@Nullable`を明示します。null安全性の違反はコンパイルエラーになります(テストコードは対象外)。
コンパイラの警告(Error Proneの警告を含む)もエラーとして扱います(`-Werror`)。

また、[ArchUnit](https://www.archunit.org/)によるテスト(各モジュールの`ArchitectureTest`)で、パッケージ間の依存の向き・循環依存の有無・coreの公開APIに内部実装の型が現れないこと・cli/web/mcpがcoreの公開APIのみを利用することを検証します。

テストの実行後、[JaCoCo](https://www.jacoco.org/jacoco/)によるテストカバレッジのレポートを`<モジュール>/build/reports/jacoco/test/`に出力します。モジュールごとの集計は次のコマンドで表示できます(CIではジョブのサマリーに表示します)。

```sh
python3 scripts/coverage_summary.py
```

テストと[PCL(プログラムチェックリスト)](docs/pcl/README.md)の整合性は`python3 scripts/check_pcl.py`で検査します(CIでも実行します)。

セキュリティの静的解析として、[CodeQL](https://codeql.github.com/)をmainへのpush・Pull Request・毎週の定期実行で行います(`.github/workflows/codeql.yml`)。結果はGitHubの「Security」→「Code scanning」に表示されます。依存ライブラリの更新は、Dependabotが週次でPull Requestを作成します(`.github/dependabot.yml`)。

## リリース

バージョンのタグ(例: `v1.2.3`)をpushすると、GitHub Actionsがビルド・全テストを行い、GitHub Releaseを作成して次のファイルを添付します。

- `pnamegen-cli-<バージョン>.jar`、`pnamegen-web-<バージョン>.jar`、`pnamegen-mcp-<バージョン>.jar`(実行可能jar)、`pnamegen-core-<バージョン>.jar`(ライブラリ)
- `SHA256SUMS`(各jarのSHA-256)

```sh
git tag v1.2.3
git push origin v1.2.3
```

バージョンはタグから取り、jarのマニフェストとcli・mcpの`-V`の表示に用います。`gradle.properties`の`version`(`0.0.0`)は、タグを付けずにビルドした場合(開発中)のバージョンです。

## クイックスタート

### 辞書ファイルの用意

```properties
# dictionary/basic.properties
顧客=customer
名=name
日時=date time
```

プロパティファイル(`.properties`)、CSV(`.csv`)、TSV(`.tsv`)のいずれかの形式(UTF-8)に対応しています。詳細は[core/README.md](core/README.md)を参照してください。

### CLIで変換する

```sh
./gradlew :cli:bootJar
echo "顧客名" | java -jar cli/build/libs/cli.jar \
    --dictionary dictionary/basic.properties --case camelCase
```

### WEB UI/JSON APIで変換する

```sh
./gradlew :web:bootJar
java -jar web/build/libs/web.jar \
    --dictionary dictionary/basic.properties
```

ブラウザで `http://localhost:8080/convert` を開くか、JSON APIを呼び出します。

```sh
curl -X POST http://localhost:8080/api/convert \
    -H "Content-Type: application/json" \
    -d '{"input":"顧客名","case":"camelCase"}'
```

### AIエージェントから利用する

MCPサーバとして、Claude Code等のAIエージェントに変換と辞書の検索をツールとして提供します。

```sh
./gradlew :mcp:bootJar
claude mcp add pnamegen -- java -jar "$PWD/mcp/build/libs/mcp.jar" \
    --dictionary "$PWD/dictionary/basic.properties"
```

詳細は[mcp/README.md](mcp/README.md)を参照してください。

### ライブラリとして利用する

```java
List<DictionarySource> sources = List.of(
        FileDictionarySource.of(Path.of("dictionary/basic.properties")));
PhysicalNameConverter converter = new PhysicalNameConverter(sources);
String physicalName = converter.convert("顧客名", CaseStyle.LOWER_CAMEL_CASE);
```

詳細は[core/README.md](core/README.md)を参照してください。

## ライセンス

[Apache License 2.0](LICENSE)
