# web ユニット NFR設計計画(NFR Design Plan)

## スコープ
`aidlc-docs/construction/web/nfr-requirements/` の内容を、設計パターン・論理コンポーネントに落とし込む。

## 該当なし(N/A)と判断したカテゴリ
- **スケーラビリティパターン**: NFR Requirementsで対象外と確定済み。

## タスク

- [x] `nfr-design-patterns.md` を生成する(設計パターンの適用)
- [x] `logical-components.md` を生成する(論理コンポーネント)

## 確認質問

以下の質問にご回答ください。各質問に A, B, C... の記号で回答し、[Answer]: タグの後に記入してください。該当する選択肢がない場合は最後の「Other」を選び、内容を記述してください。

### レジリエンスパターン

## Question 1: リトライ方針
web全体を通じて、リトライは行わない(fail-fast、core/cliと同じ方針)という理解でよいですか?

A) はい、リトライは行わない

B) 一部の処理にはリトライを入れたい

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### パフォーマンスパターン

## Question 2: 変換結果のキャッシュ
coreと同様、変換結果のキャッシュは導入しない、という理解でよいですか?

A) はい、キャッシュは導入しない

B) webではキャッシュを導入したい

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### 論理コンポーネント

## Question 3: cli/web間のロジック重複排除(DRY)
Functional Designで申し送りとなっていた、辞書形式判定(拡張子判定)と`resolveCaseStyle`のロジック重複について、どう対応しますか?

A) coreに共通ユーティリティ(例: `DictionarySources.fromPath(Path): DictionarySource`、`CaseStyleTokens.resolve(String): Optional<CaseStyle>`)を追加し、cliもこれを使うようリファクタリングする

B) 今回は追加せず、webでも独自に実装する(重複を許容する。将来的な課題とする)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### セキュリティパターン

## Question 4: Spring Securityの設定パターン
Spring Securityは、`SecurityFilterChain`Beanで全リクエストを`permitAll`(認証なし)としつつ、レスポンスヘッダ(CSP/HSTS/X-Content-Type-Options/X-Frame-Options/Referrer-Policy)のみを設定する、という構成でよいですか?

A) はい、その構成でよい

B) 異なる構成にしたい

X) Other (please describe after [Answer]: tag below)

[Answer]: A
