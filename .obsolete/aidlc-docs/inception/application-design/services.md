# サービス定義(services.md)

## 設計方針(Application Design Q4=A)

本プロジェクトでは、CLI・WEB UI・JSON APIの3つの入口それぞれが、共通のアプリケーションサービス層を介さず、**coreモジュールの公開ファサードである`PhysicalNameConverter`を直接呼び出す**構成とする。

### 理由
- `PhysicalNameConverter.convert(String input, CaseStyle style): String` という単一のシンプルなAPIが、そのままサービス層としての役割を果たすため、別途オーケストレーション用のサービスモジュールを新設する必要がない。
- CLI・WEB UI・JSON APIそれぞれの入出力形式(区切り文字処理、行単位処理、HTTPリクエスト/レスポンス変換)は入口ごとに性質が異なり、無理に共通化すると抽象化のための抽象化になりやすい。
- 各入口固有の入出力処理は、それぞれのモジュール内(cli: `LineConverter`、web: `ConvertFormController` / `ConvertApiController`)に閉じて実装する。

## サービス一覧

### PhysicalNameConverter(core, 唯一のアプリケーションサービス)
- **責務**: 日本語論理名1件を受け取り、指定されたケーススタイルの物理名1件を返す変換サービス
- **オーケストレーション**: `WordSegmenter` → `TranslationResolver` → `CaseFormatter` の順に処理を委譲する
- **利用者**: `cli`モジュールの`LineConverter`、`web`モジュールの`ConvertFormController`と`ConvertApiController`が、それぞれ直接呼び出す

## サービス間の連携パターン

```mermaid
flowchart LR
    CLI["cli: LineConverter"] --> CORE["core: PhysicalNameConverter"]
    WEBFORM["web: ConvertFormController"] --> CORE
    WEBAPI["web: ConvertApiController"] --> CORE
```

### テキスト代替表現
```
cli (LineConverter)        --> core (PhysicalNameConverter)
web (ConvertFormController) --> core (PhysicalNameConverter)
web (ConvertApiController)  --> core (PhysicalNameConverter)
```

すべて同一JVM内でのメソッド呼び出し(インプロセス、同期呼び出し)であり、ネットワーク越しの通信やメッセージングは発生しない。
