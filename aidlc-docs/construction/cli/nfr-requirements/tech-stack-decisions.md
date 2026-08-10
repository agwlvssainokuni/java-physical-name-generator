# 技術スタック決定事項(tech-stack-decisions.md) — Unit: cli

| 項目 | 決定内容 | 決定理由/根拠 |
|---|---|---|
| 言語/バージョン | Java 25 (LTS) | 要件定義書 NFR1.1、coreと統一 |
| ビルドツール | Gradle(Kotlin DSL) | Units Generation Q5 |
| フレームワーク | Spring Boot(実行可能fat jar) | 要件定義書、Units Generation Q4 |
| 引数解析 | picocli(`picocli-spring-boot-starter`) | NFR Requirements Q1 |
| 出力汚染防止 | `spring.main.banner-mode=off` + Logback `ConsoleAppender`の`System.err`出力 | NFR Requirements Q2 |
| null安全性 | JSpecify | coreと統一方針(プロジェクト全体) |
| モジュールシステム | JPMS(`module-info.java`)を形骸上残す(**実行時には効果なし**、下記「JPMSに関する検証結果」参照) | coreと統一方針だったが、Code Generation時の検証により実効性がないと判明。ユーザーの判断により形骸上維持 |
| ロギング | SLF4J + Logback(Spring Boot標準) | NFR Requirements Q5 |
| 単体テスト | JUnit 5 | coreと統一 |
| プロパティベーステスト | jqwik(限定適用) | NFR Requirements Q4 |
| 依存関係管理 | `io.spring.dependency-management`プラグイン、ルートの`dependencyManagement`ブロックで一元管理 | プロジェクト全体の方針(coreのNFR要件改訂を参照) |
| クラス/メソッドのfinal | 付けない(Spring AOP対応) | プロジェクト全体の方針(coreのコードレビュー指摘を参照) |

## 依存関係サマリー(cliモジュール)
- 実装依存: core(プロジェクト間依存)、Spring Boot(spring-boot-starter)、picocli-spring-boot-starter、SLF4J/Logback(Spring Boot同梱)、JSpecify
- テスト依存: JUnit 5、jqwik、spring-boot-starter-test

## JPMSに関する検証結果(Code Generation時、2026-08-10)

Code Generation中に、`module-info.java`を実際に導入してコンパイル・`bootJar`のビルド・実行を行い検証した。

**検証結果**:
- コンパイル・`bootJar`のビルド・`java -jar`での起動はいずれも成功した
- しかし、実行時に`PnamegenCliApplication.class.getModule().isNamed()`を確認したところ、**`false`(unnamed module)**であることが判明した
- Spring Bootの実行可能fat jar(`BOOT-INF/classes`配下をカスタムクラスローダー`LaunchedClassLoader`で読み込む方式)は、`module-info.class`が同梱されていても`--module-path`実行を行わないため、**JPMSのモジュール境界・カプセル化は実行時に一切機能しない**

**結論と対応**: `module-info.java`はコンパイル時の形式的な存在に留まり、実行時の実効性はない。この事実を認識した上で、ユーザーの判断により`module-info.java`はドキュメント目的で形骸上維持することとした(削除しない)。今後、cliコードの`requires`/`exports`宣言は実際のモジュール境界の強制力を持たない点に留意すること。同様の制約はwebユニット(同じくSpring Boot実行可能fat jar)にも当てはまる見込み。
