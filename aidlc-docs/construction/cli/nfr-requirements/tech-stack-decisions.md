# 技術スタック決定事項(tech-stack-decisions.md) — Unit: cli

| 項目 | 決定内容 | 決定理由/根拠 |
|---|---|---|
| 言語/バージョン | Java 25 (LTS) | 要件定義書 NFR1.1、coreと統一 |
| ビルドツール | Gradle(Kotlin DSL) | Units Generation Q5 |
| フレームワーク | Spring Boot(実行可能fat jar) | 要件定義書、Units Generation Q4 |
| 引数解析 | picocli(`picocli-spring-boot-starter`) | NFR Requirements Q1 |
| 出力汚染防止 | `spring.main.banner-mode=off` + Logback `ConsoleAppender`の`System.err`出力 | NFR Requirements Q2 |
| null安全性 | JSpecify | coreと統一方針(プロジェクト全体) |
| モジュールシステム | JPMS(`module-info.java`) | coreと統一方針(プロジェクト全体) |
| ロギング | SLF4J + Logback(Spring Boot標準) | NFR Requirements Q5 |
| 単体テスト | JUnit 5 | coreと統一 |
| プロパティベーステスト | jqwik(限定適用) | NFR Requirements Q4 |
| 依存関係管理 | `io.spring.dependency-management`プラグイン、ルートの`dependencyManagement`ブロックで一元管理 | プロジェクト全体の方針(coreのNFR要件改訂を参照) |
| クラス/メソッドのfinal | 付けない(Spring AOP対応) | プロジェクト全体の方針(coreのコードレビュー指摘を参照) |

## 依存関係サマリー(cliモジュール)
- 実装依存: core(プロジェクト間依存)、Spring Boot(spring-boot-starter)、picocli-spring-boot-starter、SLF4J/Logback(Spring Boot同梱)、JSpecify
- テスト依存: JUnit 5、jqwik、spring-boot-starter-test
