# PCL: Architecture

- 対象クラス: `core/src/main/java/module-info.java ほか core の全パッケージ`
- テストクラス: `core/src/test/java/cherry/pnamegen/core/ArchitectureTest.java`
- モード: JUNIT_TO_MATRIX(全列)
- 概要: coreモジュールのパッケージ構成(公開API: `cherry.pnamegen.core`・`dictionary`、内部実装: `lookup`・`segment`・`translate`・`format`・`text`)と依存関係の規約を、ArchUnitのルールで検証する。各列は1ルールで、IN=ルールの適用対象、OU=許可される依存先/制約。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[検査対象クラスの取得]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `cherry.pnamegen.core`配下のプロダクションコード(テストクラスを除外)をインポート | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[ルールの適用対象]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ **[パッケージ単位]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.1 |  └ ルートパッケージ`cherry.pnamegen.core`(サブパッケージを含まない) | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.1.2 |  └ `dictionary..` |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.1.3 |  └ `lookup..` |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.1.4 |  └ `segment..` |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.1.5 |  └ `translate..` |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.1.6 |  └ `format..` |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.1.7 |  └ `text..` |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.2 | └ **[パッケージ横断]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.1 |  └ サブパッケージのスライス(`cherry.pnamegen.core.(*)..`) |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.2.2 |  └ ルート・`dictionary`のpublicクラスのpublicなメソッド・コンストラクタ |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[許可される依存先(onlyDependOnClassesThat)]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ **[共通]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1.1 |  └ `java..` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| OU | OU-1.1.2 |  └ `org.jspecify..` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| OU | OU-1.2 | └ **[core内のパッケージ]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2.1 |  └ core配下すべて(`cherry.pnamegen.core..`) | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2.2 |  └ ルート`cherry.pnamegen.core` |  | ◯ |  |  | ◯ | ◯ |  |  |  |
| OU | OU-1.2.3 |  └ `dictionary..` |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-1.2.4 |  └ `lookup..` |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.2.5 |  └ `segment..` |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-1.2.6 |  └ `translate..` |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.2.7 |  └ `format..` |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.2.8 |  └ `text..` |  |  | ◯ | ◯ | ◯ |  | ◯ |  |  |
| OU | OU-1.3 | └ **[外部ライブラリ]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3.1 |  └ `org.slf4j..` |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3.2 |  └ `com.atilika.kuromoji..`(Kuromoji) |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.3.3 |  └ `com.ibm.icu..`(ICU4J) |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2 | **[その他の制約]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ サブパッケージ間に循環依存がない |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.2 | └ 戻り値・引数の型(型引数を含む)に内部パッケージ(`lookup`/`segment`/`translate`/`format`/`text`)の型が現れない |  |  |  |  |  |  |  |  | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `ArchitectureTest#publicApiPackageDependsOnlyOnCoreAndStandardLibrary` — ルートはcore配下・標準ライブラリ・JSpecifyのみに依存
- C02: `ArchitectureTest#dictionaryPackageDoesNotDependOnInternalPackages` — 公開APIの`dictionary`は内部実装に依存しない
- C03: `ArchitectureTest#lookupPackageDependsOnlyOnDictionaryAndText` — `lookup`は`dictionary`・`text`・SLF4Jのみに依存
- C04: `ArchitectureTest#segmentPackageDependsOnlyOnLookupDictionaryAndText` — `segment`は`lookup`・`dictionary`・`text`のみに依存
- C05: `ArchitectureTest#translatePackageDependsOnlyOnSegmentTextAndKuromoji` — 形態素解析・翻字ライブラリへの依存を`translate`に閉じ込める
- C06: `ArchitectureTest#formatPackageDependsOnlyOnRoot` — `format`はルートのみに依存
- C07: `ArchitectureTest#textPackageIsALeaf` — `text`は他のcoreパッケージに依存しない最下層
- C08: `ArchitectureTest#subpackagesAreFreeOfCycles` — サブパッケージ間の循環依存なし
- C09: `ArchitectureTest#publicApiDoesNotExposeInternalTypes` — 公開APIのシグネチャに内部型が現れない

## 3. 変換メモ・抜け漏れ/要確認事項
- 1ルール(1`@Test`)=1列とした。各ルールの対象パッケージをIN、`resideInAnyPackage`に列挙された許可依存先・制約をOUとした(自パッケージへの依存許可もOUに含めている)。
- [要確認] `subpackagesAreFreeOfCycles`(C08)のスライスはサブパッケージのみが対象で、ルートパッケージは含まれない。実際に ルート→`translate`/`format`(`PhysicalNameConverter`) と `translate`/`dictionary`→ルート(`PhysicalNameConversionException`)、`format`→ルート(`CaseStyle`) の相互依存が存在し、ルールでも許可されている(C02, C05, C06)。ルートとサブパッケージ間の循環を許容する設計意図かを確認したい。
- [要確認] `module-info.java`の`exports`(`cherry.pnamegen.core`・`cherry.pnamegen.core.dictionary`のみ)と`requires`(slf4j, kuromoji.ipadic, com.ibm.icu, static org.jspecify)を直接検証するテストはない。C09は「内部パッケージは非公開」という前提に依拠しているが、exportsの内容自体は検証対象外。
- テスト名と内容のズレ候補: `translatePackageDependsOnlyOnSegmentTextAndKuromoji`は名前にない`dictionary`・ルート・ICU4Jも許可、`lookupPackageDependsOnlyOnDictionaryAndText`はSLF4Jも許可、`publicApiPackageDependsOnlyOnCoreAndStandardLibrary`はJSpecifyも許可している。挙動の問題ではないが、名前から許可範囲を読み取れない。
- 未網羅: C09はpublicなメソッド・コンストラクタのみ対象で、publicフィールド、protectedメンバー、公開クラスの継承元/実装インタフェース、例外の型は検査しない。また公開APIの依存先として外部ライブラリ(Kuromoji/ICU4J/SLF4J)の型が現れないことはC01で間接的にルートのみ担保され、`dictionary`はC02で担保される。
