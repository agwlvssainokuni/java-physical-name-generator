# 業務ルール(business-rules.md) — Unit: core

## BR1: 辞書エントリの優先順位(Functional Design Q2)
- `DictionaryEntry.priority`は、辞書ファイル内の記載順(上から順に高優先度)、および複数の`DictionarySource`を`Dictionary`に渡す場合はその指定順に基づき、読み込み時に自動採番する。
- 同一の`sourceTerm`(正規化後、BR3参照)が複数エントリに存在する場合、`priority`が最小のエントリを採用する。

## BR2: 辞書マッチングの正規化ルール(Functional Design Q5)
- 辞書検索(`Dictionary#longestMatch`)における`sourceTerm`と入力文字列の比較は、以下を無視して行う:
  - 大文字・小文字の違い
  - 全角・半角の違い(英数字)
- 比較用に正規化した文字列同士を比較するが、`Segment#text()`には入力文字列の元の表記(正規化前)をそのまま格納する。
- 正規化(大文字小文字統一・全角半角統一)は文字数を変えないため、正規化後の一致長は元の入力における一致長と等しい。

## BR3: 未一致部分のセグメント化(Functional Design Q1)
- 辞書にヒットしない文字が連続する場合、`Segment#isJapanese()`の値(文字種)が同じ間はまとめて1つの`Segment`とする。
- 文字種の判定は「日本語(漢字・ひらがな・カタカナ)」か「それ以外」かの二値とする(`Segment.isJapanese`と同じ基準)。
- 判定アルゴリズム: 現在位置から辞書への最長一致を試み、一致すればその長さ分を`Segment`として消費する。一致しない場合、現在位置の文字種と同じ文字種の文字が続く間(かつ、その間に辞書一致が新たに始まらない間)を1つの未一致`Segment`として消費する。

## BR4: 辞書ヒット時の変換(Functional Design Q7)
- `matchedEntry`が存在する`Segment`は、`targetTerm`を採用する。
- `targetTerm`がスペースを含む複数語フレーズの場合、スペースで分割し、それぞれを独立した単語として単語列に追加する(例: targetTerm="customer name" → ["customer", "name"])。

## BR5: 未知の日本語のローマ字フォールバック(Functional Design Q3)
- 辞書にヒットしない日本語の`Segment`は、`RomajiConverter`によりローマ字に変換し、1つの単語として単語列に追加する。
- ひらがな・カタカナは決定的な仮名→ローマ字対応表で変換する。
- 漢字を含む場合は、形態素解析ライブラリ(Kuromoji)を用いて読み(カタカナ)を推定し、その読みをローマ字変換する。
- **ローマ字化方式**: ヘボン式(Hepburn式)を採用する(業界の事実上の標準であり、明示的な指定がなかったための設計判断。異なる方式を希望する場合は今後変更可能)。
- 形態素解析による読み推定は完全に一意とは限らない(同形異音語等)。本設計では、Kuromojiが返す最尤の読みをそのまま採用し、複数候補からの選択ロジックは持たない。

## BR6: 辞書にない英数字等のパススルー(Functional Design Q6)
- 辞書にヒットせず、日本語でもない`Segment`(英数字・記号等)は、以下の処理を行い1つの単語として単語列に追加する:
  1. 全角英数字を半角英数字に変換する(全角半角の正規化)
  2. 大文字・小文字は元の表記を保持せず、`CaseFormatter`が他の単語と同様にケーススタイルの規則に従って変換する(例:「ＩＤ」→ 正規化で"ID" → camelCaseの非先頭語なら"Id"、SNAKE_CASEなら"ID"のまま大文字化 等、各ケーススタイルの規則をそのまま適用する)

## BR7: デフォルト辞書(Functional Design Q4)
- coreはデフォルト辞書をリソースとして内蔵しない。呼び出し側(cli/web)が明示的に指定した辞書ファイルのみを`DictionarySource`経由で使用する。
- `Dictionary`の構築には最低1つの`DictionarySource`が必要(0件の場合の扱いは、呼び出し側の責務とする。coreは空の`DictionarySource`リストを許容し、辞書エントリ0件のまま動作する — その場合、すべての入力が未知語として扱われる)。

## BR8: 空文字列・null入力の扱い(Functional Design Q8)
- `PhysicalNameConverter#convert(input, style)`:
  - `input`が`null`の場合、`null`を返す(例外はスローしない)。
  - `input`が空文字列の場合、空文字列を返す(例外はスローしない)。
  - `style`が`null`の場合は呼び出し側の誤りとみなし、`NullPointerException`をスローする(この点は明示的な質問はしていないが、Java標準の契約として妥当な扱いとする)。

## BR9: ケーススタイルの整形規則
各`CaseStyle`は、単語列(小文字化して比較・結合される)から以下の規則で物理名文字列を組み立てる:

| CaseStyle | 区切り文字 | 各単語の大文字小文字規則 |
|---|---|---|
| LOWER_CAMEL_CASE | なし | 先頭単語は全小文字、2語目以降は先頭文字のみ大文字化しそれ以外は小文字 |
| UPPER_CAMEL_CASE | なし | 全単語、先頭文字のみ大文字化しそれ以外は小文字 |
| SNAKE_CASE | `_` | 全単語を小文字化 |
| SCREAMING_SNAKE_CASE | `_` | 全単語を大文字化 |
| KEBAB_CASE | `-` | 全単語を小文字化 |
| SCREAMING_KEBAB_CASE | `-` | 全単語を大文字化 |

**注記**: 辞書ヒットによる`targetTerm`由来の単語(BR4)、ローマ字変換由来の単語(BR5)、パススルー由来の単語(BR6)のいずれも、`CaseFormatter`に渡る時点では同列の「単語」として扱われ、由来による特別扱いはしない。
