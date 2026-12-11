# PCL: Architecture

- 対象クラス: `cli/src/main/java/module-info.java ほか cli の全パッケージ`
- テストクラス: `cli/src/test/java/cherry/pnamegen/cli/ArchitectureTest.java`
- モード: JUNIT_TO_MATRIX(全列)
- 概要: cliモジュールの依存関係の規約(coreの公開APIのみを利用し、Springに依存せずpicocliのみで動作する)をArchUnitで検証する。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[検査対象(スコープ)]** |  |  |
| IN | IN-1.1 | └ `cherry.pnamegen.cli` パッケージ配下のプロダクションクラス(テストクラスは除外) | ◯ | ◯ |
| IN | IN-2 | **[依存先パッケージ(許可リスト)]** |  |  |
| IN | IN-2.1 | └ `cherry.pnamegen.cli..` | ◯ |  |
| IN | IN-2.2 | └ `cherry.pnamegen.core`(直下のみ) | ◯ |  |
| IN | IN-2.3 | └ `cherry.pnamegen.core.dictionary` | ◯ |  |
| IN | IN-2.4 | └ `java..` | ◯ |  |
| IN | IN-2.5 | └ `org.jspecify..` | ◯ |  |
| IN | IN-2.6 | └ `org.slf4j..` | ◯ |  |
| IN | IN-2.7 | └ `picocli..` | ◯ |  |
| IN | IN-3 | **[依存先パッケージ(禁止)]** |  |  |
| IN | IN-3.1 | └ coreの内部パッケージ(`core.translate` / `segment` / `lookup` / `format` / `text`)等、許可リスト外 | ◯ |  |
| IN | IN-3.2 | └ `org.springframework..` |  | ◯ |
| IN | IN-4 | **[モジュール宣言(`module-info.java`)]** |  |  |
| IN | IN-4.1 | └ `requires` 宣言(core / picocli / slf4j / static jspecify) |  |  |
| IN | IN-4.2 | └ `opens cherry.pnamegen.cli to info.picocli` |  |  |
| OU | OU-1 | **[依存規約]** |  |  |
| OU | OU-1.1 | └ すべてのクラスが許可リストのパッケージのクラスにのみ依存する(違反0件) | ◯ |  |
| OU | OU-1.2 | └ いずれのクラスも `org.springframework..` のクラスに依存しない(違反0件) |  | ◯ |
| OU | OU-2 | **[モジュール宣言]** |  |  |
| OU | OU-2.1 | └ `module-info.java` の requires / opens が想定どおりで余分な宣言がない |  |  |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `ArchitectureTest#usesOnlyThePublicApiOfCore` — cliのクラスは許可リスト(cli自身、coreの公開API、java、jspecify、slf4j、picocli)にのみ依存する
- C02: `ArchitectureTest#doesNotDependOnSpring` — cliのクラスはSpringに依存しない

## 3. 変換メモ・抜け漏れ/要確認事項
- 列分割: ArchUnitの1ルール=1列とし、ルールの対象(`classes()` / `noClasses()`とインポート範囲)をIN-1、依存先の条件をIN-2/IN-3、制約(違反0件)をOUとした。C01は許可リスト方式のため、IN-3.1(許可リスト外への依存の禁止)も同一ルールで判定される。
- C02はC01の許可リストに`org.springframework..`が含まれないため論理的にはC01に包含される(冗長)。README「Springには依存せず、picocliのみで動作します」の意図を明示するルールとして独立している。
- 未網羅: `module-info.java`の宣言内容(IN-4.1、IN-4.2 → OU-2.1)を直接検証するテストはない。JPMSのコンパイル時チェック(coreの`exports`が`core`と`core.dictionary`のみ)により内部パッケージへの依存は別途防がれるが、`opens`の範囲やrequiresの過不足はテスト対象外。
- 未網羅: cli内部のレイヤ規約(例: `LineConverter`が`ConvertCommand`やpicocliに依存しない等)や循環依存の禁止ルールはない。
- [要確認: 依存規約はプロダクションのバイトコード上の依存のみを対象とし、ランタイム依存(`runtimeOnly`の`slf4j-simple`)やビルドプラグイン(Spring Bootプラグインによる`bootJar`のローダクラス)は検査範囲外。実行可能jarに含まれるSpring Bootローダが「Springに依存しない」方針の例外として許容されるかはREADMEの記述(ビルドプラグインのみ使用)に基づく判断であり、テストでは確認していない]
