# アプリケーション設計(統合ドキュメント)

本ドキュメントは、`components.md`、`component-methods.md`、`services.md`、`component-dependency.md`の内容を1つにまとめたものです。個別ファイルも参照可能です。

## 設計方針サマリー(Application Design 確認質問への回答)

| # | 項目 | 決定内容 |
|---|---|---|
| 1 | coreの粒度 | 責務ごとに個別コンポーネントへ分割(DictionaryやWordSegmenter等を独立させる) |
| 2 | ベースパッケージ名 | `cherry.pnamegen` |
| 3 | coreの公開APIの入出力単位 | 単発変換のみ公開(`convert(String, CaseStyle): String`)。バッチはcli/web側でループ |
| 4 | サービスのオーケストレーション | 共通サービス層は設けない。coreの`PhysicalNameConverter`が唯一のサービス |
| 5 | cli/web間の依存 | 独立。どちらもcoreにのみ依存する |
| 6 | 辞書ローダーの抽象化 | `DictionarySource`インターフェースで抽象化し、プロパティ/CSVの実装を用意 |
| 7 | ケース変換の実装方式 | 単一の`CaseFormatter`クラス + `CaseStyle`列挙型 |

---

## 1. コンポーネント定義

(詳細は `components.md` を参照)

### coreモジュール(`cherry.pnamegen.core`)
- **DictionaryEntry**: 辞書1エントリの値オブジェクト(見出し語、英語表記、優先順位)
- **DictionarySource**(インターフェース): 辞書エントリ群の読み込み抽象
  - **PropertiesDictionarySource**: プロパティファイル実装
  - **CsvDictionarySource**: CSV実装
- **Dictionary**: 最長一致検索・複数候補解決を提供
- **WordSegmenter**: 入力文字列をSegment列に最長一致分割
- **RomajiConverter**: 未知の日本語断片をローマ字変換
- **TranslationResolver**: Segment列を英単語列に変換(辞書ヒット/ローマ字/そのまま)
- **CaseStyle**(列挙型): 6種のケーススタイル
- **CaseFormatter**: 英単語列を指定ケーススタイルの物理名文字列に整形
- **PhysicalNameConverter**(公開ファサード): 上記をオーケストレーションする唯一の公開API

### cliモジュール(`cherry.pnamegen.cli`)
- **CliArguments**: コマンドライン引数の解析結果
- **CliArgumentParser**: 引数解析
- **LineConverter**: 行単位の変換処理(入出力I/O + core呼び出し)
- **CliRunner**: Spring Boot `CommandLineRunner`のエントリポイント

### webモジュール(`cherry.pnamegen.web`)
- **ConvertFormController**: WEB UIフォーム画面(GET/POST)
- **ConvertFormModel**: フォームの入出力を保持するビューモデル
- **ConvertApiController**: JSON API(`POST /api/convert`)
- **ConvertRequest / ConvertResponse**: JSON APIのDTO

セキュリティヘッダ設定等のNFR対応コンポーネントは、後続の非機能設計(NFR Design)ステージで詳細化する。

---

## 2. コンポーネントメソッド

(詳細は `component-methods.md` を参照。主要シグネチャのみ抜粋)

```
core:
  Dictionary#longestMatch(String text, int fromIndex): Optional<DictionaryEntry>
  WordSegmenter#segment(String input): List<Segment>
  TranslationResolver#resolve(List<Segment> segments): List<String>
  CaseFormatter#format(List<String> words, CaseStyle style): String
  PhysicalNameConverter#convert(String input, CaseStyle style): String

cli:
  CliArgumentParser#parse(String[] args): CliArguments
  LineConverter#convert(CliArguments arguments): void

web:
  ConvertFormController#showForm(Model model): String
  ConvertFormController#handleSubmit(ConvertFormModel form, Model model): String
  ConvertApiController#convert(ConvertRequest request): ConvertResponse
```

---

## 3. サービス層

(詳細は `services.md` を参照)

共通のオーケストレーションサービス層は設けず、coreモジュールの`PhysicalNameConverter`が唯一のアプリケーションサービスとして機能する。cli(`LineConverter`)およびweb(`ConvertFormController`、`ConvertApiController`)は、それぞれこれを直接呼び出す。すべてインプロセス・同期呼び出しであり、ネットワーク通信やメッセージングは介在しない。

---

## 4. コンポーネント依存関係

(詳細は `component-dependency.md` を参照)

```mermaid
flowchart TD
    CORE["core"]
    CLI["cli"]
    WEB["web"]

    CLI --> CORE
    WEB --> CORE
```

- core: 他モジュールに依存しない
- cli: coreにのみ依存
- web: coreにのみ依存
- cli と web は互いに依存しない

---

## 5. 未解決事項・後続ステージへの申し送り

- セキュリティヘッダ・入力検証等のsecurity-baseline拡張ルールへの具体的対応は、NFR Requirements / NFR Design ステージで詳細化する。
- property-based-testing拡張に基づくプロパティ識別(PBT-01)は、Functional Designステージで行う(WordSegmenter、TranslationResolver、CaseFormatterが主な対象候補)。
- ユニット分割(core/cli/web)の正式化は、次のUnits Generationステージで行う。
