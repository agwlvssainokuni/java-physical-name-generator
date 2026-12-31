# PCL: Architecture

- 対象クラス: `core/src/main/java/module-info.java ほか core の全パッケージ`
- テストクラス: `core/src/test/java/cherry/pnamegen/core/ArchitectureTest.java`
- モード: JUNIT_TO_MATRIX(C01〜C09)、DIFF_SYNC(C10を追加)
- 概要: coreモジュールのパッケージ構成(公開API: `cherry.pnamegen.core`・`dictionary`、内部実装: `lookup`・`segment`・`translate`・`format`・`text`)と依存関係の規約を、ArchUnitのルールで検証する。各列は1ルールで、IN=ルールの適用対象、OU=許可される依存先/制約。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[検査対象クラスの取得]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `cherry.pnamegen.core`配下のプロダクションコード(テストクラスを除外)をインポート | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-1.2 | └ ビルド出力の `module-info.class`(coreモジュールのモジュール記述子)を読み込む |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[ルールの適用対象]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ **[パッケージ単位]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.1 |  └ ルートパッケージ`cherry.pnamegen.core`(サブパッケージを含まない) | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.2 |  └ `dictionary..` |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.1.3 |  └ `lookup..` |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.1.4 |  └ `segment..` |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.1.5 |  └ `translate..` |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.1.6 |  └ `format..` |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.1.7 |  └ `text..` |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.2 | └ **[パッケージ横断]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.1 |  └ サブパッケージのスライス(`cherry.pnamegen.core.(*)..`) |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.2.2 |  └ ルート・`dictionary`のpublicクラスのpublicなメソッド・コンストラクタ |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.3 | └ **[モジュール記述子]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3.1 |  └ `exports` / `opens` 宣言 |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[許可される依存先(onlyDependOnClassesThat)]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ **[共通]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1.1 |  └ `java..` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.1.2 |  └ `org.jspecify..` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.2 | └ **[core内のパッケージ]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2.1 |  └ core配下すべて(`cherry.pnamegen.core..`) | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2.2 |  └ ルート`cherry.pnamegen.core` |  | ◯ |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-1.2.3 |  └ `dictionary..` |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.2.4 |  └ `lookup..` |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.2.5 |  └ `segment..` |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.2.6 |  └ `translate..` |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.2.7 |  └ `format..` |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.2.8 |  └ `text..` |  |  | ◯ | ◯ | ◯ |  | ◯ |  |  |  |
| OU | OU-1.3 | └ **[外部ライブラリ]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3.1 |  └ `org.slf4j..` |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3.2 |  └ `com.atilika.kuromoji..`(Kuromoji) |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.3.3 |  └ `com.ibm.icu..`(ICU4J) |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2 | **[その他の制約]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ サブパッケージ間に循環依存がない |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.2 | └ 戻り値・引数の型(型引数を含む)に内部パッケージ(`lookup`/`segment`/`translate`/`format`/`text`)の型が現れない |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[モジュール宣言]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ モジュール名が `cherry.pnamegen.core` |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.2 | └ `exports` は `cherry.pnamegen.core` と `cherry.pnamegen.core.dictionary` のちょうど2パッケージ(内部パッケージはexportsされない) |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.3 | └ いずれの `exports` も公開範囲を限定しない(qualified exportsではない) |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.4 | └ `opens` が1件もない |  |  |  |  |  |  |  |  |  | ◯ |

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
- C10: `ArchitectureTest#moduleDescriptorExportsOnlyThePublicApiPackages` — ビルド出力の`module-info.class`を読み込み、exportsは`core`・`core.dictionary`のみ(限定なし)で、opensがない

## 3. 変換メモ・抜け漏れ/要確認事項
- 1ルール(1`@Test`)=1列とした。各ルールの対象パッケージをIN、`resideInAnyPackage`に列挙された許可依存先・制約をOUとした(自パッケージへの依存許可もOUに含めている)。
- `subpackagesAreFreeOfCycles`(C08)のスライスはサブパッケージのみが対象で、ルートパッケージは含まれない。実際に ルート→`translate`/`format`(`PhysicalNameConverter`) と `translate`→ルート(`ConversionResult`)、`translate`/`dictionary`→ルート(`PhysicalNameConversionException`)、`format`→ルート(`CaseStyle`) の相互依存が存在し、ルールでも許可されている(C02, C05, C06)。→ 解消(設計として許容): `ArchitectureTest#subpackagesAreFreeOfCycles`のJavadocに、ルートは公開APIとして変換処理の入口(`PhysicalNameConverter`)と内部実装が共通に用いる型(`CaseStyle`・`ConversionResult`・`PhysicalNameConversionException`)を併せ持つため、入口→内部実装と内部実装→共通の型の相互依存を設計上許容し、各パッケージの依存先は個別のルール(C01〜C07)で制限する旨が明記された。
- `module-info.java`の`exports`を直接検証するテストがなく、C09は「内部パッケージは非公開」という前提に依拠していた点 → 解消(今回追加したテストで検証): C10でビルド出力の`module-info.class`(テストはクラスパス上で実行されるため、テスト用ヘルパ`ModuleDescriptors`で直接読む)を検証し、exportsがちょうど`cherry.pnamegen.core`・`cherry.pnamegen.core.dictionary`の2件で限定なし、opensなしであることを確認した(IN-2.3.1 → OU-3.1〜OU-3.4)。`requires`(slf4j, kuromoji.ipadic, com.ibm.icu, static org.jspecify)の内容は引き続きテスト対象外。
- テスト名と内容のズレ候補: `translatePackageDependsOnlyOnSegmentTextAndKuromoji`は名前にない`dictionary`・ルート・ICU4Jも許可、`lookupPackageDependsOnlyOnDictionaryAndText`はSLF4Jも許可、`publicApiPackageDependsOnlyOnCoreAndStandardLibrary`はJSpecifyも許可している。挙動の問題ではないが、名前から許可範囲を読み取れない。
- 未網羅: C09はpublicなメソッド・コンストラクタのみ対象で、publicフィールド、protectedメンバー、公開クラスの継承元/実装インタフェース、例外の型は検査しない。また公開APIの依存先として外部ライブラリ(Kuromoji/ICU4J/SLF4J)の型が現れないことはC01で間接的にルートのみ担保され、`dictionary`はC02で担保される。
- DIFF_SYNC(差分反映): 既存列C01〜C09は番号を維持し、`ArchitectureTest#moduleDescriptorExportsOnlyThePublicApiPackages`をC10として追加した。行はIN-1.2、IN-2.3・IN-2.3.1、OU-3・OU-3.1〜OU-3.4を追加した(既存行の削除・文言変更なし)。要確認事項2件(ルートとサブパッケージの相互依存、module-infoのexports)を解消として記載した。
