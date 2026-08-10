# コンポーネント依存関係(component-dependency.md)

## 依存関係マトリクス

| モジュール | 依存先 | 備考 |
|---|---|---|
| core | なし | 他モジュールに依存しない、最も基盤となるモジュール |
| cli | core | coreの`PhysicalNameConverter`のみを利用する |
| web | core | coreの`PhysicalNameConverter`のみを利用する |

cliとwebは互いに依存しない(Application Design Q5=A)。共通処理はすべてcoreに置く方針とする。

## モジュール依存グラフ

```mermaid
flowchart TD
    CORE["core"]
    CLI["cli"]
    WEB["web"]

    CLI --> CORE
    WEB --> CORE
```

### テキスト代替表現
```
cli --> core
web --> core
(cli と web の間に依存関係はない)
```

## コンポーネント間の通信パターン

- **core内部**: `PhysicalNameConverter` が `WordSegmenter` → `TranslationResolver` → `CaseFormatter` の順にインプロセスのメソッド呼び出しでオーケストレーションする。`WordSegmenter` は `Dictionary` を、`TranslationResolver` は `RomajiConverter` を、それぞれインプロセスで呼び出す。`Dictionary` は起動時に `DictionarySource`(`PropertiesDictionarySource` または `CsvDictionarySource`)からエントリを読み込む。
- **cli→core**: `CliRunner` が `CliArgumentParser` で引数を解析し、`LineConverter` を介して `PhysicalNameConverter.convert(...)` をインプロセスで同期呼び出しする。
- **web→core**: `ConvertFormController` および `ConvertApiController` が、HTTPリクエスト受信時に `PhysicalNameConverter.convert(...)` をインプロセスで同期呼び出しする。
- すべての呼び出しは同一JVM内のメソッド呼び出しであり、ネットワーク通信やメッセージキューは介在しない。

## データフロー(例: WEB UI経由の変換)

```mermaid
flowchart TD
    A["利用者がフォームに論理名を複数行入力"] --> B["ConvertFormController が1行ずつ取り出す"]
    B --> C["PhysicalNameConverter.convert が呼び出される"]
    C --> D["WordSegmenter が最長一致法で分割"]
    D --> E["TranslationResolver が英単語列に変換"]
    E --> F["CaseFormatter が指定ケースの物理名文字列に整形"]
    F --> G["ConvertFormController が各行に物理名を追記して画面表示"]
```

### テキスト代替表現
```
1. 利用者がフォームに論理名を複数行入力
2. ConvertFormController が1行ずつ取り出す
3. PhysicalNameConverter.convert を呼び出す
4. WordSegmenter が最長一致法で分割
5. TranslationResolver が英単語列に変換(辞書ヒット/ローマ字/そのまま)
6. CaseFormatter が指定ケースの物理名文字列に整形
7. ConvertFormController が各行に物理名を追記して画面表示
```
