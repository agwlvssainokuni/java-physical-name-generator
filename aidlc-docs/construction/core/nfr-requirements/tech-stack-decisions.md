# 技術スタック決定事項(tech-stack-decisions.md) — Unit: core

| 項目 | 決定内容 | 決定理由/根拠 |
|---|---|---|
| 言語/バージョン | Java 25 (LTS) | 要件定義書 NFR1.1(Requirements Analysis) |
| ビルドツール | Gradle(Kotlin DSL, `build.gradle.kts`) | Units Generation Q5 |
| フレームワーク | Spring非依存の素のJavaライブラリ | coreはcli/webから利用されるライブラリであり、Spring Bootへの依存を持たない(Application Design) |
| 形態素解析 | Kuromoji(`com.atilika.kuromoji:kuromoji-ipadic`) | Functional Design Q3(漢字の読み推定によるローマ字フォールバック) |
| ローマ字化方式 | ヘボン式(Hepburn式) | Functional Design BR5(業界標準のため採用) |
| null安全性 | JSpecify(`@NullMarked` + `@Nullable`) | NFR Requirements Q2 |
| モジュールシステム | JPMS(`module-info.java`) | NFR Requirements Q3 |
| ロギング | SLF4J(API のみ。実装はcli/webに委ねる) | NFR Requirements Q7 |
| 単体テスト | JUnit 5 | 標準的なJavaテストフレームワーク |
| プロパティベーステスト | jqwik(JUnit 5統合) | 要件定義書 NFR5.2 候補を正式採用(NFR Requirements Q4、PBT-09) |
| テストカバレッジ計測 | 導入しない | NFR Requirements Q8 |
| 依存関係管理 | `io.spring.dependency-management`プラグインを使用し、バージョン番号はルートプロジェクトの`dependencyManagement`ブロックで一元管理する(プロジェクト全体の方針、cli/webにも適用)。脆弱性スキャンツールは今後の課題 | NFR Requirements Q5(SECURITY-10)を、ユーザーの追加指示により改訂 |
| 辞書ファイル形式 | プロパティファイル / CSV(UTF-8) | 要件定義書 FR2、Application Design |

## 依存関係サマリー(coreモジュール)
- 実装依存: Kuromoji(kuromoji-ipadic)、SLF4J API、JSpecify
- テスト依存: JUnit 5、jqwik
- Spring Boot等のフレームワーク依存は持たない
