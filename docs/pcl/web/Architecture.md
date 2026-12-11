# PCL: Architecture

- 対象クラス: webモジュール全体の依存関係ルール(`web/src/main/java/cherry/pnamegen/web/`配下の本番クラス)、モジュール記述子(`web/src/main/java/module-info.java`)
- テストクラス: `web/src/test/java/cherry/pnamegen/web/ArchitectureTest.java`(補助: `web/src/test/java/cherry/pnamegen/web/ModuleDescriptors.java`)
- モード: DIFF_SYNC(差分反映)
- 概要: webモジュールはcoreの公開API(`cherry.pnamegen.core`、`cherry.pnamegen.core.dictionary`)のみを利用し、coreの内部実装パッケージに依存しないことをArchUnitで検査する(許可リスト方式)。あわせて、webのモジュール記述子が何も`exports`せず、coreを`requires`することを検査する。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[検査対象]** |  |  |
| IN | IN-1.1 | └ `cherry.pnamegen.web`パッケージの本番クラス(テストクラス除外) | ◯ |  |
| IN | IN-2 | **[依存先として禁止するcoreの内部パッケージ]** |  |  |
| IN | IN-2.1 | └ `cherry.pnamegen.core.lookup..` | ◯ |  |
| IN | IN-2.2 | └ `cherry.pnamegen.core.segment..` | ◯ |  |
| IN | IN-2.3 | └ `cherry.pnamegen.core.translate..` | ◯ |  |
| IN | IN-2.4 | └ `cherry.pnamegen.core.format..` | ◯ |  |
| IN | IN-2.5 | └ `cherry.pnamegen.core.text..` | ◯ |  |
| IN | IN-2.6 | └ 上記以外を含む、`cherry.pnamegen.core..`配下のうち許可リスト(IN-3)以外の全パッケージ(今後追加される内部パッケージを含む) | ◯ |  |
| IN | IN-3 | **[依存を許可するcoreの公開API(許可リスト)]** |  |  |
| IN | IN-3.1 | └ `cherry.pnamegen.core`(`PhysicalNameConverter`、`CaseStyle`等) | ◯ |  |
| IN | IN-3.2 | └ `cherry.pnamegen.core.dictionary` | ◯ |  |
| IN | IN-4 | **[モジュール記述子]** |  |  |
| IN | IN-4.1 | └ `PnamegenWebApplication`が属するビルド出力の`module-info.class`(`ModuleDescriptors.of`で読み込み) |  | ◯ |
| OU | OU-1 | **[ArchUnitルールの判定]** |  |  |
| OU | OU-1.1 | └ 禁止パッケージのクラスに依存するwebのクラスが存在しない(違反0件) | ◯ |  |
| OU | OU-2 | **[モジュール記述子の内容]** |  |  |
| OU | OU-2.1 | └ モジュール名が`cherry.pnamegen.web` |  | ◯ |
| OU | OU-2.2 | └ `exports`が空(何も公開しない) |  | ◯ |
| OU | OU-2.3 | └ `requires`に`cherry.pnamegen.core`を含む |  | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `ArchitectureTest#usesOnlyThePublicApiOfCore` — webはcoreの公開API(`core`、`core.dictionary`)以外のcoreのパッケージに依存しない(許可リスト方式)
- C02: `ArchitectureTest#moduleDescriptorExportsNothingAndRequiresOnlyThePublicApiOfCore` — webのモジュール記述子は名前が`cherry.pnamegen.web`、`exports`なし、`cherry.pnamegen.core`を`requires`する

## 3. 変換メモ・抜け漏れ/要確認事項
- ArchUnitの1ルール(`noClasses().should().dependOnClassesThat(...)`)は禁止対象をまとめて1回で判定するため、1列とした(パッケージごとの分割はしない)。
- 許可する公開API(IN-3)は、従来は「禁止パッケージ以外」として暗黙に許可されるのみだったが、許可リスト方式への変更によりルールの条件(`not(resideInAnyPackage("cherry.pnamegen.core", "cherry.pnamegen.core.dictionary"))`)として明示されたため、C01に◯を付けた。
- 禁止パッケージを列挙する方式(拒否リスト)のため、coreに新しい内部パッケージが追加された場合は検出できない。
  - → 解消: `usesOnlyThePublicApiOfCore`を許可リスト方式に変更し、`cherry.pnamegen.core..`配下のうち`cherry.pnamegen.core`・`cherry.pnamegen.core.dictionary`以外への依存をすべて禁止した。coreに新しい内部パッケージが追加されても検出できる(IN-2.6)。
- coreの`module-info.java`は`cherry.pnamegen.core`・`cherry.pnamegen.core.dictionary`のみを`exports`しているため、モジュールパスでのコンパイル時にも同等の制約がかかる。ArchUnitルールはクラスパス実行時の二重の防御と位置付けられる。
- C02はテストがクラスパス上で実行される(実行時は無名モジュール)ため、ビルド出力の`module-info.class`を直接読んで検証する。メソッド名は「公開APIのみをrequires」だが、検証内容は`cherry.pnamegen.core`を`requires`に含むことのみで、他の`requires`(Spring等)の有無は確認しない(coreの公開範囲はcoreの`exports`で制限される)。
- `because(...)`の理由文は違反時のメッセージであり、確認事項(OU)には含めない。webモジュール内部のレイヤ間ルール(コントローラ→設定クラス等)は定義されていない(仕様対象外)。
- DIFF_SYNC(差分反映): C01のルールが拒否リストから許可リストへ変更されたため、行IN-2.6(許可リスト外の全パッケージ)を追加し、IN-3.1/IN-3.2に◯を付けた。新規テスト`moduleDescriptorExportsNothingAndRequiresOnlyThePublicApiOfCore`を列C02として追加し、行IN-4・IN-4.1・OU-2〜OU-2.3を追加した(行の削除・既存列の振り直しなし)。
