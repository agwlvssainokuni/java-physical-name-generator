# NFR要件(nfr-requirements.md) — Unit: web

## 対象外(N/A)と判断したカテゴリ
| カテゴリ | 判断 | 理由 |
|---|---|---|
| スケーラビリティ | N/A | 要件定義書NFR2で「小規模」と確定済み |
| 可用性 | N/A | resiliency-baseline拡張は適用外と決定済み |

## 技術スタック選定

### NFR-web-1: 実装スタック
`spring-boot-starter-web` + `spring-boot-starter-thymeleaf`を採用する(NFR Requirements Q1)。

### NFR-web-2: JSON APIの入力検証
`spring-boot-starter-validation`(Jakarta Bean Validation)を採用し、`ConvertRequest`に`@NotBlank`等のアノテーションを付与する(NFR Requirements Q2)。

### NFR-web-3: 辞書リロードエンドポイント
以下の**両方**を実装する(NFR Requirements Q3、ユーザー指示による改訂):
- **専用REST APIエンドポイント**(`POST /admin/reload`): 実際の運用で使用する本命の実装
- **Spring Boot Actuatorのカスタムエンドポイント**: 実装方法を確認するための参考実装として別途用意する

いずれも認証は行わない(NFR Requirements Q4、要件定義書NFR3.1の無認証方針を踏襲)。

## セキュリティ要件(security-baseline拡張)

### NFR-web-4: HTTPセキュリティヘッダ(SECURITY-04)
Spring Securityを導入し、そのヘッダ機能(`HeadersConfigurer`)を用いてCSP・HSTS・X-Content-Type-Options・X-Frame-Options・Referrer-Policyを付与する。認証機能自体は無効化し、すべてのリクエストを許可する(`permitAll`)構成とする(NFR Requirements Q5)。

### NFR-web-5: CORSポリシー
JSON API(`/api/convert`)へのCORS設定は行わない(既定のまま、同一オリジンのみ)(NFR Requirements Q6)。

### NFR-web-6: エラーレスポンスのハードニング(SECURITY-09)
`@ControllerAdvice`によるカスタムエラーハンドラを実装し、JSON APIは常に統一されたエラー形式(`{"error": "<メッセージ>"}`、BR-web-9)を返す。WEB UI側はSpring Bootの既定のエラーページ機構を使う(NFR Requirements Q7)。

### security-baselineルールの適用状況サマリー
| ルール | 適用状況 | 備考 |
|---|---|---|
| SECURITY-01(暗号化) | N/A | データストアを持たない |
| SECURITY-02(アクセスログ) | N/A | ロードバランサ等の中継コンポーネントを持たない |
| SECURITY-03(アプリケーションログ) | 適用 | NFR-web-8参照 |
| SECURITY-04(HTTPセキュリティヘッダ) | 適用 | NFR-web-4参照 |
| SECURITY-05(入力検証) | 適用 | NFR-web-2参照 |
| SECURITY-06(最小権限) | N/A | IAM等の対象ではない |
| SECURITY-07(ネットワーク制限) | N/A | ネットワーク構成の対象ではない |
| SECURITY-08(アプリケーションアクセス制御) | N/A | 要件定義書NFR3.1で無認証と決定済み。保護対象リソースを持たない |
| SECURITY-09(セキュリティハードニング) | 適用 | NFR-web-6参照 |
| SECURITY-10(ソフトウェアサプライチェーン) | 適用 | プロジェクト全体の方針(`io.spring.dependency-management`) |
| SECURITY-11(セキュアデザイン) | N/A | 認証・決済等のセキュリティクリティカルなロジックを含まない |
| SECURITY-12(認証・資格情報管理) | N/A | 認証機構を持たない |
| SECURITY-13(データ完全性) | N/A | 外部からの安全でないデシリアライズを行わない(JSON APIの入力はBean Validationで検証) |
| SECURITY-14(アラート・監視) | N/A | 監視基盤の対象は運用フェーズ(将来検討) |
| SECURITY-15(例外処理とフェイルセーフ) | 適用 | NFR-web-6、起動時fail-fast(BR-web-2)と整合 |

## 信頼性要件

### NFR-web-7: プロパティベーステスト(PBT)の適用範囲
cliと同様、限定的に適用する。対象は`resolveCaseStyle`の解決不変条件、出力行フォーマットの不変条件など(NFR Requirements Q8)。

### NFR-web-8: エラー発生時のログ記録
SLF4Jで詳細ログ(ERRORレベル、スタックトレース含む)を記録する一方、HTTPレスポンス(JSON APIのエラーボディ、WEB UIのエラーメッセージ)にはスタックトレースを含めない(NFR Requirements Q9、cliと統一方針)。
