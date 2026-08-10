# 論理コンポーネント(logical-components.md) — Unit: cli

Functional Design時点のコンポーネント構成([business-logic-model.md](../functional-design/business-logic-model.md)の`CliArgumentParser`)を、picocli採用に伴い以下の通り具体化する。

## コンポーネント一覧

### ConvertCommand(新規、picocli `@Command`)
- **目的**: cliの唯一のエントリポイント。Functional Design時点の`CliArgumentParser`と`CliRunner`を統合する
- **責務**:
  - `@Option`/`@Parameters`でオプション(`--dictionary`, `--output`, `--case`, `--delimiter`)と位置引数(入力ファイル群)を宣言する
  - `--case`未指定時は、`application.yml`の`pnamegen.cli.default-case-style`(Spring `@Value`または`@ConfigurationProperties`で注入)を用いて解決する(BR-cli-5)
  - 解析結果から`CliArguments`を組み立てる
  - 辞書ファイルの拡張子判定(`DictionaryFileFormat`)を行い、対応する`DictionarySource`実装(core)を生成する
  - `PhysicalNameConverter`(core)を1度だけ生成し、`LineConverter`に渡す
  - `LineConverter#convert`を呼び出し、例外発生時はSLF4Jログ出力+ユーザー向けメッセージ表示+エラー終了コードの返却を行う(nfr-design-patterns.mdのセキュリティパターン参照)

### CliArguments(技術非依存、Functional Designから変更なし)
### LineConverter(技術非依存、Functional Designから変更なし)

## 更新されたコンポーネント依存関係

```mermaid
flowchart TD
    CC["ConvertCommand(picocli @Command)"]
    CA["CliArguments"]
    LC["LineConverter"]
    DS["core: DictionarySource実装群"]
    PNC["core: PhysicalNameConverter"]

    CC -->|組み立て| CA
    CC -->|拡張子判定して生成| DS
    CC -->|1度だけ生成| PNC
    CC -->|委譲| LC
    LC --> CA
    LC --> PNC
```

### テキスト代替表現
```
ConvertCommand(picocli @Command)
  --組み立て--> CliArguments
  --拡張子判定して生成--> core: DictionarySource実装群
  --1度だけ生成--> core: PhysicalNameConverter
  --委譲--> LineConverter(CliArguments, PhysicalNameConverterを使用)
```

## Application Design/Functional Designからの変更点サマリー
- `CliArgumentParser`という独立クラスは設けず、その責務をpicocliの`ConvertCommand`に統合する
- `CliRunner`(Spring Boot `CommandLineRunner`)という独立クラスも設けず、`ConvertCommand`(picocli経由でSpring Bootから起動される)がエントリポイントを兼ねる
- `CliArguments`・`LineConverter`は技術非依存のまま変更なし(単体テストがpicocliに依存しない)
