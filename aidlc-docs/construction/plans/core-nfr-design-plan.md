# core ユニット NFR設計計画(NFR Design Plan)

## スコープ
`aidlc-docs/construction/core/nfr-requirements/` の内容を、設計パターン・論理コンポーネントに落とし込む。

## 該当なし(N/A)と判断したカテゴリ
- **スケーラビリティパターン**: NFR Requirementsで「小規模、特別な性能要件なし」と確定済み。スケーリング機構(水平分割、負荷分散等)は不要なため、質問は行わない。

## タスク

- [ ] `nfr-design-patterns.md` を生成する(設計パターンの適用)
- [ ] `logical-components.md` を生成する(論理コンポーネント)

## 確認質問

以下の質問にご回答ください。各質問に A, B, C... の記号で回答し、[Answer]: タグの後に記入してください。該当する選択肢がない場合は最後の「Other」を選び、内容を記述してください。

### パフォーマンスパターン

## Question 1: 辞書検索のデータ構造
`Dictionary`の最長一致検索は、どのようなデータ構造・アプローチで実装しますか?

A) シンプルな実装で十分とする(正規化した見出し語をキーとする`Map`を用い、入力の部分文字列を長い方から順に引いて最長一致を求める)。小規模辞書(数百〜数千語)のため、この程度で十分な性能が出る

B) Trie(トライ木)構造を用いて、より効率的な最長一致検索を実装する

X) Other (please describe after [Answer]: tag below)

[Answer]: B

## Question 2: 変換結果のキャッシュ
バッチ処理では同じ論理名が繰り返し出現するケースが想定されます(例: 複数テーブルで同じカラム名「ID」等)。変換結果のキャッシュは導入しますか?

A) キャッシュは導入しない(小規模データのため、都度計算で十分)

B) `PhysicalNameConverter`内に、入力(論理名+ケーススタイル)をキーとする簡易なインメモリキャッシュ(例: `ConcurrentHashMap`)を導入する

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### レジリエンスパターン

## Question 3: Kuromoji初期化失敗時のリトライ
Kuromojiのトークナイザ初期化に失敗した場合、リトライは行いますか?

A) リトライは行わない(fail-fast。設定不備やリソース欠落等の決定的な失敗であり、再試行しても解消しないため)

B) 一定回数リトライする

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### セキュリティパターン

## Question 4: エラー通知のための例外設計
NFR要件(NFR-core-3)で「非チェック例外をスローする」と決定済みですが、専用の例外クラスを設けますか?

A) 専用の非チェック例外クラス(例: `PhysicalNameConversionException extends RuntimeException`)を定義し、原因を明確にする

B) 標準のJava例外(`IllegalArgumentException`、`IllegalStateException`等)をそのまま使用し、専用クラスは設けない

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### 論理コンポーネント

## Question 5: 辞書のライフサイクル
`Dictionary`の構築(辞書ファイルの読み込み)は`PhysicalNameConverter`の初期化時に1度だけ行われ、以降はイミュータブルなオブジェクトとして扱う、という理解でよいですか?(実行中に辞書ファイルを再読み込みするリロード機能は持たない)

A) はい、初期化時に1度だけ読み込み、以降イミュータブルとして扱う。リロード機能は持たない

B) 実行中の辞書リロード機能が必要

X) Other (please describe after [Answer]: tag below)

[Answer]: B(トリガー方式の詳細は core-nfr-design-clarification-questions.md で確認)
