# NFR設計パターン(nfr-design-patterns.md) — Unit: core

## パフォーマンスパターン

### Pattern: Trie(トライ木)による最長一致検索
`Dictionary`の内部実装として、正規化済みの`sourceTerm`をキーとするTrie(トライ木)を構築する。`longestMatch(text, fromIndex)`は、`fromIndex`からTrieをたどりながら、最後に一致したノード(かつエントリが存在するノード)を最長一致として返す。線形探索(候補を長い方から順に試す方式)と比べ、辞書規模が増えても効率的に検索できる(NFR Design Q1=B)。

### Pattern: キャッシュなし
変換結果のキャッシュは導入しない。小規模データを前提としており(要件定義書NFR2)、都度計算のコストが問題にならないため、キャッシュによる複雑性の増加を避ける(NFR Design Q2=A)。

## レジリエンスパターン

### Pattern: Fail-Fast(リトライなし)
Kuromojiのトークナイザ初期化に失敗した場合はリトライを行わず、直ちに例外をスローする(fail-fast)。設定不備やリソース欠落等は決定的な失敗であり、再試行しても解消しないため、リトライによる遅延・複雑化を避ける(NFR Design Q3=A、NFR Requirements NFR-core-3と整合)。

## セキュリティパターン(SECURITY-15関連)

### Pattern: 専用の非チェック例外クラス
`PhysicalNameConversionException`(`RuntimeException`のサブクラス)を定義し、core内で発生するすべての変換関連エラー(Kuromoji初期化失敗、想定外の内部エラー等)をこの例外でラップしてスローする。呼び出し側(cli/web)は、この専用例外を捕捉することでcore由来のエラーを明確に判別できる(NFR Design Q4=A)。標準のJava例外(`IllegalArgumentException`等)は、引数の事前条件違反(例: `style`がnullの場合、business-rules.md BR8)など、呼び出し側のプログラミングエラーに対してのみ使用し、実行時の変換処理エラーとは区別する。

## 並行処理・一貫性パターン

### Pattern: イミュータブルスナップショット + アトミック参照差し替え
辞書のリロード(NFR Requirements Q5=B)は、以下の手順で実現する:
1. 新しい`DictionarySource`群から、新しい(イミュータブルな)`Dictionary`インスタンス(内部Trieを含む)を構築する
2. 構築が完了したら、`AtomicReference<Dictionary>`(または同等の仕組み)を用いて、現在参照されている`Dictionary`インスタンスを新インスタンスに一括で差し替える

この方式により、リロード処理の実行中でも、他スレッドからの`convert`呼び出しは常に「差し替え前の完全な辞書」または「差し替え後の完全な辞書」のどちらか一方を一貫して参照し、中間状態(一部だけ更新された辞書)を参照することはない(NFR Design Clarification Q2=A)。リロードは呼び出し側が明示的にAPIを呼び出すことでのみ起動され、coreはファイル変更の自動検知を行わない(NFR Design Clarification Q1=A)。
