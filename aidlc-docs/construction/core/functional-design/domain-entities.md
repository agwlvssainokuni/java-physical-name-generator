# ドメインエンティティ(domain-entities.md) — Unit: core

## DictionaryEntry(値オブジェクト)
| 属性 | 型 | 説明 |
|---|---|---|
| sourceTerm | String | 見出し語(日本語または英数字)。マッチング時は正規化(大文字小文字・全角半角を無視)して比較するが、この属性自体は元の表記を保持する |
| targetTerm | String | 対応する英語表記。単一の英単語、またはスペース区切りの複数語フレーズ(例: "customer name")を許容する |
| priority | int | 複数候補時の優先順位。値が小さいほど優先度が高い。辞書ファイル内の記載順、および複数`DictionarySource`を束ねる場合のソース指定順から、読み込み時に自動的に採番される(利用者が明示的に指定するものではない) |

## Segment(coreモジュール内部のデータ型)
| 属性 | 型 | 説明 |
|---|---|---|
| text | String | 入力文字列から分割された部分文字列(元の表記そのまま。正規化は行わない) |
| matchedEntry | Optional&lt;DictionaryEntry&gt; | 辞書にヒットした場合のエントリ |
| isJapanese | boolean | `text`が日本語(漢字・ひらがな・カタカナ)かどうか。日本語以外(英数字・記号等)は`false` |

`matchedEntry`が存在する場合は`isJapanese`の値によらず辞書の`targetTerm`が優先される。`matchedEntry`が存在しない場合、`isJapanese`が`true`ならローマ字変換、`false`ならパススルー(正規化のみ)の対象となる。

## CaseStyle(列挙型)
| 列挙子 | 表記例 | 説明 |
|---|---|---|
| LOWER_CAMEL_CASE | customerName | camelCase |
| UPPER_CAMEL_CASE | CustomerName | CamelCase(PascalCase) |
| SNAKE_CASE | customer_name | snake_case |
| SCREAMING_SNAKE_CASE | CUSTOMER_NAME | SNAKE_CASE |
| KEBAB_CASE | customer-name | kebab-case |
| SCREAMING_KEBAB_CASE | CUSTOMER-NAME | KEBAB-CASE |

## エンティティ間の関係

```mermaid
flowchart LR
    DS["DictionarySource"] -->|load| DE["DictionaryEntry(複数)"]
    DE --> DICT["Dictionary"]
    DICT -->|longestMatch| SEG["Segment(複数)"]
    SEG --> WORDS["英単語List&lt;String&gt;"]
    WORDS --> CS["CaseStyle"]
    CS --> RESULT["物理名(String)"]
```

### テキスト代替表現
```
DictionarySource --load--> DictionaryEntry(複数) --> Dictionary
Dictionary --longestMatch--> Segment(複数) --> 英単語List<String>
英単語List<String> + CaseStyle --> 物理名(String)
```
