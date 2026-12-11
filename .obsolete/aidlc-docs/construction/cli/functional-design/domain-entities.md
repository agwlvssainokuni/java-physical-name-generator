# ドメインエンティティ(domain-entities.md) — Unit: cli

## CliArguments(値オブジェクト)
| 属性 | 型 | 説明 |
|---|---|---|
| inputFiles | List&lt;Path&gt; | 位置引数で指定された入力ファイル群(0件の場合あり。0件の場合はstdinから読み込む) |
| dictionaryFiles | List&lt;Path&gt; | `--dictionary`オプションで指定された辞書ファイル群(0件の場合あり。0件なら空辞書として動作する) |
| outputFile | Optional&lt;Path&gt; | `--output`で指定された出力先ファイル(未指定ならstdoutに出力) |
| caseStyle | CaseStyle(core) | 出力する物理名のケーススタイル。コマンドラインで未指定の場合は、設定された既定値(business-rules.md BR-cli-5)に解決済みの値 |
| delimiter | String | 入出力の区切り文字。未指定の場合はタブ文字に解決済み |

`CliArguments`は`CliArgumentParser`によって、コマンドライン引数の生の値と、既定値解決ロジックの両方を経て構築される、解決済みの状態を表す。

## DictionaryFileFormat(内部の分類、列挙型)
| 列挙子 | 対応拡張子 | 対応するcoreの`DictionarySource`実装 |
|---|---|---|
| PROPERTIES | `.properties` | `PropertiesDictionarySource` |
| CSV | `.csv` | `CsvDictionarySource` |
| TSV | `.tsv` | `TsvDictionarySource` |

拡張子がこの3種のいずれにも一致しない場合はエラーとする(business-rules.md BR-cli-2)。

## エンティティ間の関係

```mermaid
flowchart LR
    ARGS["String[] args"] -->|CliArgumentParser.parse| CA["CliArguments"]
    CA -->|dictionaryFiles| DFF["DictionaryFileFormat判定"]
    DFF -->|拡張子ごとに変換| DS["core: DictionarySource(複数)"]
    DS --> PNC["core: PhysicalNameConverter"]
    CA -->|inputFiles/outputFile/delimiter/caseStyle| LC["LineConverter"]
    PNC --> LC
```

### テキスト代替表現
```
String[] args --CliArgumentParser.parse--> CliArguments
CliArguments.dictionaryFiles --拡張子判定--> core: DictionarySource(複数) --> core: PhysicalNameConverter
CliArguments(inputFiles/outputFile/delimiter/caseStyle) + PhysicalNameConverter --> LineConverter
```
