# core ユニット 機能設計計画(Functional Design Plan)

## スコープ
Unit: core(`aidlc-docs/inception/application-design/unit-of-work.md` 参照)。日本語論理名から物理名への変換ロジック本体(辞書アクセス、単語分割、複数候補解決、ローマ字フォールバック、ケース整形)の詳細な業務ロジックを設計する。技術非依存(インフラ関心事は含まない)。

対応する機能要件: FR1(論理名変換コアロジック)、FR2(辞書)

## タスク

- [x] `business-logic-model.md` を生成する(業務ロジック・アルゴリズムの詳細、PBT対象プロパティの特定を含む)
- [x] `business-rules.md` を生成する(判定ルール・制約)
- [x] `domain-entities.md` を生成する(ドメインモデル: DictionaryEntry, Segment, CaseStyle 等)

## 確認質問

以下の質問にご回答ください。各質問に A, B, C... の記号で回答し、[Answer]: タグの後に記入してください。該当する選択肢がない場合は最後の「Other」を選び、内容を記述してください。

### 業務ロジックのモデリング

## Question 1: 未一致部分のセグメント化ルール
辞書にヒットしない文字が連続する場合、同じ文字種(日本語 or 英数字)が続く間はまとめて1つのSegmentとし、文字種が変わったタイミングで区切る、という理解でよいですか?(1文字ずつ個別のSegmentにはしない)

A) はい、その理解でよい(同一文字種の連続はまとめて1つのSegmentにする)

B) いいえ、異なるルールを希望する

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### ドメインモデル

## Question 2: 辞書エントリの優先順位の決定方法
複数候補時に使用する`DictionaryEntry`の優先順位(priority)は、どのように決定しますか?

A) 辞書ファイル内の記載順(上から順に優先度が高い)。複数の`DictionarySource`を束ねる場合は、`Dictionary`に渡すソースの指定順を優先する

B) 辞書ファイルに明示的な優先度カラム/フィールドを持たせ、利用者が数値で指定する

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 7: 辞書の英語側(targetTerm)の形式
辞書の英語側(targetTerm)は、単一の英単語(スペース等の区切り文字を含まない)であることを前提としますか、それとも複数語のフレーズを許容しますか?

A) 単一の英単語のみを前提とする(複数語で表現したい場合は辞書側を複数エントリ・複数見出し語に分けて登録する)

B) 複数語のフレーズ(例: "customer name")を許容し、CaseFormatterがさらに単語分割する

X) Other (please describe after [Answer]: tag below)

[Answer]: B

### 統合ポイント・実現可能性

## Question 3: ローマ字フォールバックの対象範囲
ひらがな・カタカナは決定的にローマ字変換可能ですが、漢字は読みが一意に定まらないため、追加の形態素解析(読み推定)ライブラリなしには正確なローマ字化ができません。どう対応しますか?

A) ひらがな・カタカナのみ決定的にローマ字変換する。辞書にない漢字はローマ字化せずそのまま(未変換)で出力する

B) 形態素解析ライブラリ(例: Kuromoji)を追加導入し、漢字の読みを推定してローマ字変換する

C) 辞書にない漢字を含む場合は変換エラーとし、辞書への追加を利用者に促す

X) Other (please describe after [Answer]: tag below)

[Answer]: B

## Question 4: デフォルト辞書の内蔵とマージ方針
coreはデフォルトの辞書ファイルをリソースとして内蔵しますか?また、利用者が追加の辞書ファイルを指定した場合、内蔵辞書とマージしますか?

A) デフォルト辞書を内蔵し、利用者指定の追加辞書があればマージする(同じ見出し語がある場合は追加辞書を優先)

B) デフォルト辞書は内蔵せず、利用者が指定した辞書ファイルのみを使用する

X) Other (please describe after [Answer]: tag below)

[Answer]: B

### 業務ルール

## Question 5: 辞書マッチングの大文字小文字の扱い
辞書の見出し語が英数字を含む場合(例:「ID」)、マッチングは大文字小文字を区別しますか?

A) 区別する(「ID」と「id」は別エントリとして扱う)

B) 区別しない(大文字小文字を無視してマッチングする)

X) Other (please describe after [Answer]: tag below)

[Answer]: X (B + 全角・半角も区別しない。全角英数字と半角英数字は同一視してマッチングする)

## Question 6: パススルーされる英数字部分のケース変換での扱い
辞書にない英数字をそのまま出力する場合、CaseFormatterでのケース変換(camelCase等)において、その部分の大文字小文字はどう扱いますか?

A) 元の入力文字列のまま保持する(例:「ID」は常に「ID」のまま。camelCaseでも"customerID"のようになる)

B) 他の単語と同様にケーススタイルの大文字小文字規則を適用する(例: 全体を一度小文字化してから各ケースの規則で組み立てる)

X) Other (please describe after [Answer]: tag below)

[Answer]: X (B + 全角英数字も半角英数字に変換して出力する)

### エラーハンドリング

## Question 8: 空文字列・null入力の扱い
変換対象の入力が空文字列、またはnullの場合、どう扱いますか?

A) 空文字列の入力に対しては空文字列を返す。nullは許容せず例外をスローする

B) 空文字列・nullのいずれも例外をスローする

C) 空文字列・nullのいずれも許容し、空文字列を返す

X) Other (please describe after [Answer]: tag below)

[Answer]: X (空文字列の入力には空文字列を返し、null入力に対してはnullを返す。いずれも例外はスローしない)
