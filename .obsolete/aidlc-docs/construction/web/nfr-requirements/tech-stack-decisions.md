# 技術スタック決定事項(tech-stack-decisions.md) — Unit: web

| 項目 | 決定内容 | 決定理由/根拠 |
|---|---|---|
| 言語/バージョン | Java 25 (LTS) | 要件定義書 NFR1.1、core/cliと統一 |
| ビルドツール | Gradle(Kotlin DSL) | Units Generation Q5 |
| フレームワーク | Spring Boot(実行可能fat jar) | 要件定義書、Units Generation Q4 |
| Web層 | `spring-boot-starter-web` + `spring-boot-starter-thymeleaf` | NFR Requirements Q1 |
| 入力検証 | `spring-boot-starter-validation`(Jakarta Bean Validation) | NFR Requirements Q2 |
| 辞書リロード | 専用REST APIエンドポイント(本命) + `spring-boot-starter-actuator`カスタムエンドポイント(参考実装)の両方 | NFR Requirements Q3(ユーザー指示による改訂) |
| HTTPセキュリティヘッダ | `spring-boot-starter-security`を導入し、認証は無効化(`permitAll`)、ヘッダ機能のみ利用 | NFR Requirements Q5 |
| CORS | 設定しない(同一オリジンのみ) | NFR Requirements Q6 |
| エラーハンドリング | `@ControllerAdvice`(JSON API)、Spring Boot既定のエラーページ(WEB UI) | NFR Requirements Q7 |
| null安全性 | JSpecify | プロジェクト全体の方針 |
| モジュールシステム | JPMS(`module-info.java`)を形骸上残す(実行時には効果なし、cliでの検証結果を参照) | プロジェクト全体の方針。cliでの実証結果がそのまま適用される |
| ロギング | SLF4J + Logback(Spring Boot標準) | NFR Requirements Q9 |
| 単体テスト | JUnit 5(Spring Boot BOMが管理するバージョンに従う。cliで発見したバージョン競合の教訓を踏襲) | coreと統一方針 |
| プロパティベーステスト | jqwik(限定適用) | NFR Requirements Q8 |
| 依存関係管理 | `io.spring.dependency-management`プラグイン、ルートの`dependencyManagement`ブロックで一元管理 | プロジェクト全体の方針 |
| クラス/メソッドのfinal | 付けない(Spring AOP対応) | プロジェクト全体の方針 |

## 依存関係サマリー(webモジュール)
- 実装依存: core(プロジェクト間依存)、Spring Boot Web、Thymeleaf、Validation、Security(ヘッダ用途のみ)、Actuator(参考実装用)、SLF4J/Logback、JSpecify
- テスト依存: JUnit 5、jqwik、spring-boot-starter-test

## cliからの申し送り事項(適用済み)
- JUnitのバージョンをルート共有の`dependencyManagement`で固定しない(Spring Boot BOMに委ねる)
- Gradleの自動モジュールパス推論の制約に注意(webでも`module-info.java`を導入する場合、cliと同様の`compileJava`タスクのオーバーライドが必要になる見込み)
