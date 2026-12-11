# web ユニット NFR要件計画(NFR Requirements Plan)

## スコープ
Unit: web の非機能要件を確認し、技術スタックを選定する。webはcli/coreと異なり、実際にHTTPで外部公開されるコンポーネント(WEB UI・JSON API)を持つため、security-baseline拡張の適用可否がより広範囲に関わる。

## 該当なし(N/A)と判断したカテゴリ
- **スケーラビリティ要件**: 要件定義書NFR2で「小規模」と確定済み。複数インスタンスでの負荷分散等は対象外。
- **可用性要件**: resiliency-baseline拡張は適用外と決定済み(Requirements Analysis)。稼働率・DR等は対象外。

## タスク

- [x] `nfr-requirements.md` を生成する(非機能要件の確認結果)
- [x] `tech-stack-decisions.md` を生成する(技術スタックの決定事項)

## 確認質問

以下の質問にご回答ください。各質問に A, B, C... の記号で回答し、[Answer]: タグの後に記入してください。該当する選択肢がない場合は最後の「Other」を選び、内容を記述してください。

### 技術スタック選定

## Question 1: WEB UI・JSON APIの実装スタック
`spring-boot-starter-web` + `spring-boot-starter-thymeleaf`を使う、という理解でよいですか?

A) はい、その理解でよい

B) 異なるスタックを希望する

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 2: JSON APIの入力検証ライブラリ
JSON APIリクエスト(`ConvertRequest`)の入力検証(`input`/`case`の欠如チェック等)は、どう実装しますか?

A) `spring-boot-starter-validation`(Jakarta Bean Validation)のアノテーション(`@NotBlank`等)を使う

B) コントローラ内で手動チェックする(追加ライブラリなし)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 3: 辞書リロードエンドポイントの実現方式
Functional Design(BR-web-4)で「reload()をweb経由で呼び出せるようにする」と決定済みですが、具体的にどう実現しますか?

A) 専用のREST APIエンドポイント(例: `POST /admin/reload`)を自前で実装する

B) Spring Boot Actuatorを導入し、カスタムActuatorエンドポイントとして実装する

X) Other (please describe after [Answer]: tag below)

[Answer]: X(A+B。詳細は web-nfr-requirements-clarification-questions.md で確認)

## Question 4: 辞書リロードエンドポイントの保護
要件定義書NFR3.1で「WEB UI・JSON APIへの認証は不要」と決定済みですが、リロードエンドポイントも同様に無認証でよいですか?(誰でも呼び出せると、連続呼び出しによる負荷や、意図しないタイミングでの辞書切り替えが起こり得ます)

A) 無認証のままでよい(社内利用ツールの想定を踏襲)

B) リロードエンドポイントだけは何らかの保護(例: localhost以外からのアクセス拒否)を入れたい

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### セキュリティ要件(security-baseline拡張)

## Question 5: HTTPセキュリティヘッダの実装方式(SECURITY-04)
HTML提供エンドポイント(WEB UI)には、CSP・HSTS・X-Content-Type-Options等のセキュリティヘッダの付与がsecurity-baseline拡張で必須とされています。認証機構(Spring Security)を導入せずに、これらのヘッダを付与する軽量な方式(例: `OncePerRequestFilter`によるレスポンスヘッダ追加)でよいですか?

A) はい、Spring Securityは導入せず、フィルタでヘッダを追加する軽量な方式でよい

B) Spring Securityを導入し、そのヘッダ機能を使う(認証機能自体は無効化する)

X) Other (please describe after [Answer]: tag below)

[Answer]: B

## Question 6: JSON APIのCORSポリシー
JSON API(`/api/convert`)へのクロスオリジンリクエストを許可しますか?

A) 許可しない(既定のまま、同一オリジンのみ。CORS設定は行わない)

B) 特定のオリジンからのアクセスを許可するCORS設定を入れる

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 7: エラーレスポンスのハードニング(SECURITY-09)
Spring Bootの既定のエラーハンドリング(スタックトレースを含めない設定)をそのまま利用しますか、それともカスタムのエラーハンドラ(`@ControllerAdvice`等)を実装しますか?

A) `@ControllerAdvice`でカスタムのエラーハンドラを実装し、JSON APIは常に統一されたエラー形式(BR-web-9)を返すようにする。WEB UI側はSpring Bootの既定のエラーページ機構を使う

B) Spring Bootの既定のエラーハンドリングのみに任せる

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### 信頼性要件

## Question 8: プロパティベーステスト(PBT)の適用範囲
cliと同様、webの`resolveCaseStyle`(cliとロジック共通化を検討中)や出力行フォーマットの不変条件に、jqwikを限定適用する、という理解でよいですか?

A) はい、cliと同様の限定適用でよい

B) 異なる適用範囲にしたい

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 9: エラー発生時のログ記録
cliと同様、SLF4Jで詳細ログ(ERRORレベル、スタックトレース含む)を記録する一方、HTTPレスポンス(JSON APIのエラーボディ、WEB UIのエラーメッセージ)にはスタックトレースを含めない、という方針でよいですか?

A) はい、その方針でよい

B) 異なる方針にしたい

X) Other (please describe after [Answer]: tag below)

[Answer]: A
