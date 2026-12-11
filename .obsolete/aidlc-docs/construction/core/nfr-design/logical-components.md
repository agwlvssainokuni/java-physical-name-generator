# 論理コンポーネント(logical-components.md) — Unit: core

Application Designで定義したコンポーネント構成([components.md](../../../inception/application-design/components.md))を、NFR設計の結果に基づき以下の通り具体化する。

## 新規・具体化する論理コンポーネント

### DictionaryIndex(Dictionary内部の実装詳細)
- **目的**: 最長一致検索の効率化
- **責務**: 正規化済み`sourceTerm`をキーとするTrie(トライ木)を保持し、指定位置からの最長一致検索を提供する
- **位置づけ**: `Dictionary`の内部実装であり、公開APIとしては`Dictionary#longestMatch`を通じてのみ利用される(公開コンポーネントの追加ではなく、既存`Dictionary`コンポーネントの内部設計の具体化)

### DictionaryHolder(新規論理コンポーネント)
- **目的**: 辞書のリロード機能を実現するための、辞書参照の保持と一括差し替え
- **責務**:
  - 構築時に受け取った`List<DictionarySource>`を保持する
  - `current(): Dictionary` — 現在有効な`Dictionary`インスタンス(イミュータブルなスナップショット)を返す
  - `reload(): void` — 保持している`DictionarySource`群から新しい`Dictionary`を構築し、`AtomicReference`等を用いて現在の参照をアトミックに差し替える
- **利用者**: `WordSegmenter`は`Dictionary`を直接保持するのではなく、`DictionaryHolder`を保持し、検索の都度`current()`を呼び出して最新のスナップショットを参照する
- **位置づけ**: Application Design時点では想定していなかった、NFR設計(辞書リロード要件)に基づく新規コンポーネント

### PhysicalNameConversionException(新規例外クラス)
- **目的**: core内で発生する変換関連エラーの統一的な通知
- **責務**: `RuntimeException`を継承し、Kuromoji初期化失敗等、core内部で発生した回復不能なエラーをラップして呼び出し側に伝播する
- **利用者**: `RomajiConverter`(Kuromoji初期化)、`DictionaryHolder`(リロード失敗時)等、内部で回復不能なエラーが発生しうる箇所

## 更新されたコンポーネント依存関係

```mermaid
flowchart TD
    PNC["PhysicalNameConverter"]
    WS["WordSegmenter"]
    DH["DictionaryHolder"]
    DICT["Dictionary(Trie内蔵)"]
    TR["TranslationResolver"]
    RC["RomajiConverter(Kuromoji)"]
    CF["CaseFormatter"]
    EX["PhysicalNameConversionException"]

    PNC --> WS
    PNC --> TR
    PNC --> CF
    PNC -->|reload委譲| DH
    WS --> DH
    DH -->|current| DICT
    DH -.->|再構築| DICT
    TR --> RC
    RC -.->|初期化失敗時| EX
    DH -.->|リロード失敗時| EX
```

### テキスト代替表現
```
PhysicalNameConverter --> WordSegmenter, TranslationResolver, CaseFormatter
PhysicalNameConverter --reload委譲--> DictionaryHolder
WordSegmenter --> DictionaryHolder --current()--> Dictionary(Trie内蔵)
DictionaryHolder --reload()時に再構築--> Dictionary(Trie内蔵)
TranslationResolver --> RomajiConverter(Kuromoji)
RomajiConverter, DictionaryHolder --エラー時--> PhysicalNameConversionException
```

## Application Designからの変更点サマリー
- `WordSegmenter`のコンストラクタ引数は`Dictionary`から`DictionaryHolder`に変更する
- `PhysicalNameConverter`は新たに`reload(): void`メソッドを公開し、内部で`DictionaryHolder#reload()`に委譲する
- キャッシュ関連のコンポーネントは追加しない(NFR設計Q2=Aにより不要と判断)
