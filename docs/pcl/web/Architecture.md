# PCL: Architecture

- 対象クラス: webモジュール全体の依存関係ルール(`web/src/main/java/cherry/pnamegen/web/`配下の本番クラス)
- テストクラス: `web/src/test/java/cherry/pnamegen/web/ArchitectureTest.java`
- モード: JUNIT_TO_MATRIX(全列)
- 概要: webモジュールはcoreの公開API(`cherry.pnamegen.core`、`cherry.pnamegen.core.dictionary`)のみを利用し、coreの内部実装パッケージに依存しないことをArchUnitで検査する。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 |
| :--- | :--- | :--- | :---: |
| IN | IN-1 | **[検査対象]** |  |
| IN | IN-1.1 | └ `cherry.pnamegen.web`パッケージの本番クラス(テストクラス除外) | ◯ |
| IN | IN-2 | **[依存先として禁止するcoreの内部パッケージ]** |  |
| IN | IN-2.1 | └ `cherry.pnamegen.core.lookup..` | ◯ |
| IN | IN-2.2 | └ `cherry.pnamegen.core.segment..` | ◯ |
| IN | IN-2.3 | └ `cherry.pnamegen.core.translate..` | ◯ |
| IN | IN-2.4 | └ `cherry.pnamegen.core.format..` | ◯ |
| IN | IN-2.5 | └ `cherry.pnamegen.core.text..` | ◯ |
| IN | IN-3 | **[依存を許可するcoreの公開API]** |  |
| IN | IN-3.1 | └ `cherry.pnamegen.core`(`PhysicalNameConverter`、`CaseStyle`等) |  |
| IN | IN-3.2 | └ `cherry.pnamegen.core.dictionary` |  |
| OU | OU-1 | **[ArchUnitルールの判定]** |  |
| OU | OU-1.1 | └ 禁止パッケージのクラスに依存するwebのクラスが存在しない(違反0件) | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `ArchitectureTest#usesOnlyThePublicApiOfCore` — webはcoreの内部パッケージ(lookup/segment/translate/format/text)に依存しない

## 3. 変換メモ・抜け漏れ/要確認事項
- ArchUnitの1ルール(`noClasses().should().dependOnClassesThat().resideInAnyPackage(...)`)は5パッケージをまとめて1回で判定するため、1列とした(パッケージごとの分割はしない)。
- 許可する公開API(IN-3)は、ルール上は「禁止パッケージ以外」として暗黙に許可されるのみで、積極的な検証対象ではないため◯なし(仕様対象外)。
- 禁止パッケージを列挙する方式(拒否リスト)のため、coreに新しい内部パッケージが追加された場合は検出できない。[要確認: 「core配下は`core`・`core.dictionary`のみ許可」という許可リスト方式にすべきか]
- coreの`module-info.java`は`cherry.pnamegen.core`・`cherry.pnamegen.core.dictionary`のみを`exports`しているため、モジュールパスでのコンパイル時にも同等の制約がかかる。ArchUnitルールはクラスパス実行時の二重の防御と位置付けられる。
- `because(...)`の理由文は違反時のメッセージであり、確認事項(OU)には含めない。webモジュール内部のレイヤ間ルール(コントローラ→設定クラス等)は定義されていない(仕様対象外)。
