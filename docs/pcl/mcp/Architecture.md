# PCL: Architecture

- 対象クラス: `mcp/src/main/java/module-info.java ほか mcp の全パッケージ`
- テストクラス: `mcp/src/test/java/cherry/pnamegen/mcp/ArchitectureTest.java`
- モード: JUNIT_TO_MATRIX(C01〜C03)
- 概要: mcpモジュールの依存関係の規約(coreの公開APIのみを利用し、Springに依存せずMCP SDKを直接利用する)をArchUnitで検証する。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[検査対象(スコープ)]** |  |  |  |
| IN | IN-1.1 | └ `cherry.pnamegen.mcp` パッケージ配下のプロダクションクラス(テストクラスは除外) | ◯ | ◯ |  |
| IN | IN-1.2 | └ ビルド出力の `module-info.class`(mcpモジュールのモジュール記述子) |  |  | ◯ |
| IN | IN-2 | **[依存先パッケージ(許可リスト)]** |  |  |  |
| IN | IN-2.1 | └ `cherry.pnamegen.core`(直下のみ) | ◯ |  |  |
| IN | IN-2.2 | └ `cherry.pnamegen.mcp..` | ◯ |  |  |
| IN | IN-2.3 | └ `cherry.pnamegen.core.dictionary` | ◯ |  |  |
| IN | IN-2.4 | └ `java..` | ◯ |  |  |
| IN | IN-2.5 | └ `org.jspecify..` | ◯ |  |  |
| IN | IN-2.6 | └ `picocli..` | ◯ |  |  |
| IN | IN-2.7 | └ `io.modelcontextprotocol..` | ◯ |  |  |
| IN | IN-3 | **[依存先パッケージ(禁止)]** |  |  |  |
| IN | IN-3.1 | └ coreの内部パッケージ(`core.translate` / `segment` / `lookup` / `format` / `text`)等、許可リスト外 | ◯ |  |  |
| IN | IN-3.2 | └ `org.springframework..` |  | ◯ |  |
| OU | OU-1 | **[依存規約]** |  |  |  |
| OU | OU-1.1 | └ すべてのクラスが許可リストのパッケージのクラスにのみ依存する(違反0件) | ◯ |  |  |
| OU | OU-1.2 | └ いずれのクラスも `org.springframework..` のクラスに依存しない(違反0件) |  | ◯ |  |
| OU | OU-2 | **[モジュール宣言]** |  |  |  |
| OU | OU-2.1 | └ モジュール名が `cherry.pnamegen.mcp` で、`exports` が1件もない |  |  | ◯ |
| OU | OU-2.2 | └ `opens` は `cherry.pnamegen.mcp` の1件のみで、開放先は `info.picocli` のみ |  |  | ◯ |
| OU | OU-2.3 | └ `requires` に名前が `spring` で始まるモジュールがない |  |  | ◯ |
| OU | OU-2.4 | └ `requires` が想定どおりで余分な宣言がない |  |  |  |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `ArchitectureTest#usesOnlyThePublicApiOfCore` — mcpのクラスは許可リスト(mcp自身、coreの公開API、java、jspecify、picocli、MCP SDK)にのみ依存する
- C02: `ArchitectureTest#doesNotDependOnSpring` — mcpのクラスはSpringに依存しない
- C03: `ArchitectureTest#moduleDescriptorOpensThePackageOnlyToPicocliAndDoesNotRequireSpring` — ビルド出力の`module-info.class`を読み込み、exportsがなく、opensは`cherry.pnamegen.mcp`を`info.picocli`にのみ開放し、`spring*`をrequiresしない

## 3. 変換メモ・抜け漏れ/要確認事項
- cliの[Architecture](../cli/Architecture.md)と同じ構成。C02はC01に論理的に包含されるが、READMEの「Springには依存しません」の意図を明示するルールとして独立させている。
- 許可リストに`io.modelcontextprotocol..`を含むため、MCP SDKの新しいAPI(`io.modelcontextprotocol.modern`)の利用も許す。Jackson・Reactorを直接利用することは許さない(ツールの入出力は`Map`で受け渡す)。
- 未網羅: `requires`の全件一致。ツール(`PnamegenTool`の実装)が通信の形式に依存しないことを強制するルールはない。
