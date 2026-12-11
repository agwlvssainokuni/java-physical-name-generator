# PCL: DictionaryConfiguration

- 対象クラス: `web/src/main/java/cherry/pnamegen/web/CommandLineAliases.java`、`web/src/main/java/cherry/pnamegen/web/PnamegenProperties.java`、`web/src/main/java/cherry/pnamegen/web/PnamegenWebApplication.java`、`web/src/main/java/cherry/pnamegen/web/WebDictionaryConfig.java`(関連: `web/src/main/resources/application.yml`の`pnamegen.dictionary`)
- テストクラス: `web/src/test/java/cherry/pnamegen/web/CommandLineAliasesTest.java`、`web/src/test/java/cherry/pnamegen/web/PnamegenPropertiesTest.java`、`web/src/test/java/cherry/pnamegen/web/PnamegenWebApplicationTest.java`
- モード: DIFF_SYNC(差分反映。新規のテストクラス3件からC01〜C10を作成)
- 概要: 起動時に読み込む辞書ファイルの指定(cliと共通の名前)。設定プロパティ`pnamegen.dictionary`(`PnamegenProperties`。各パスの前後の空白を除き、空の要素を無視し、未設定は空リスト)を`WebDictionaryConfig`が読み込み、先に指定したものほど優先する`PhysicalNameConverter`を構築する。コマンドライン引数の`--dictionary=X`・`--dictionary X`は、`PnamegenWebApplication#main`で`CommandLineAliases`により`--pnamegen.dictionary=X`へ読み替える(値のない末尾の`--dictionary`は`IllegalArgumentException`)。環境変数では`PNAMEGEN_DICTIONARY`(カンマ区切り)で指定する。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び出し方法]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `CommandLineAliases.apply(引数)` を直接呼び出し | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-1.2 | └ `PnamegenProperties` のコンストラクタを直接呼び出し(Springのバインドを経由しない) |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-1.3 | └ エントリポイントと同じ手順(`SpringApplication.run(PnamegenWebApplication.class, CommandLineAliases.apply(引数))`)で起動し、`PhysicalNameConverter` のBeanで `顧客名` をcamelCaseで変換 |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-1.4 | └ `PnamegenWebApplication#main` を直接呼び出し |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[コマンドライン引数]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ `--dictionary=<値>`(`=`で値を連結) | ◯ |  | ◯ |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2.2 | └ `--dictionary <値>`(値を次の引数で指定) |  | ◯ | ◯ |  |  |  |  |  | ◯ |  |
| IN | IN-2.3 | └ `--dictionary` を複数回指定(`=`形式と分離形式の混在) |  |  | ◯ |  |  |  |  |  | ◯ |  |
| IN | IN-2.4 | └ カンマ区切りの値(`b.csv,c.tsv` / `<second>,<first>`) |  |  | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-2.5 | └ 読み替え対象外の引数を含む(`--server.port=...`・`--management.server.port=0`、名前が前方一致する `--dictionary-files=x`、`--pnamegen.dictionary=b.csv`、オプションでない `plain`) |  |  |  | ◯ |  | ◯ |  |  | ◯ | ◯ |
| IN | IN-2.6 | └ 引数なし(空配列) |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.7 | └ `--dictionary` が値を伴わずに末尾にある |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3 | **[設定プロパティ `pnamegen.dictionary` の値]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 未設定(`null`) |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.2 | └ 前後に空白のあるパス・空文字・空白のみの要素を含むリスト(`" b.csv "`, `""`, `"  "`, `"a.properties"`) |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.3 | └ 環境変数 `PNAMEGEN_DICTIONARY` で指定 |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ コマンドライン引数と環境変数の両方で指定(コマンドライン引数優先) |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[辞書ファイル]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 一時ファイル2件: first(`.properties`、`顧客=client`)、second(`.csv`、`顧客,customer`・`名,name`) |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-4.2 | └ first → second の順に指定 |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4.3 | └ second → first の順に指定 |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4.4 | └ 存在しない、または形式が不正な辞書ファイル |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[読み替え後の引数(`apply`の戻り値)]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ `--pnamegen.dictionary=a.properties` の1件のみ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 各 `--dictionary` をそれぞれ `--pnamegen.dictionary=<値>` に読み替え、指定順を保つ(カンマ区切りの値は分割せずそのまま) |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 読み替え対象外の引数は変更せず、読み替えた引数との相対的な順序を保つ |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.4 | └ 空配列 |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2 | **[例外]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ `IllegalArgumentException`、メッセージ `--dictionaryに辞書ファイルを指定してください` |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3 | **[`PnamegenProperties#dictionary()`]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 空リスト |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.2 | └ `["b.csv", "a.properties"]`(前後の空白を除き、空の要素を除き、順序を保つ) |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-4 | **[起動したアプリケーション]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 起動し、`PhysicalNameConverter` のBeanを取得できる |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-4.2 | └ `顧客名` → `clientName`(先に指定したfirstの `顧客=client` が優先され、secondの `名=name` も適用される) |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4.3 | └ `顧客名` → `customerName`(先に指定したsecondの `顧客,customer`・`名,name` が優先される) |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4.4 | └ 辞書ファイルの読込みに失敗した場合、Bean生成に失敗し起動しない |  |  |  |  |  |  |  |  |  |  |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `CommandLineAliasesTest#rewritesDictionaryOptionWithEqualsSign` — `--dictionary=a.properties`を`--pnamegen.dictionary=a.properties`に読み替える
- C02: `CommandLineAliasesTest#rewritesDictionaryOptionFollowedBySeparateValue` — `--dictionary a.properties`(2引数)を`--pnamegen.dictionary=a.properties`(1引数)に読み替える
- C03: `CommandLineAliasesTest#rewritesEveryOccurrenceKeepingOrderAndCommaSeparatedValues` — 複数の`--dictionary`(`=`形式と分離形式、カンマ区切りの値)をすべて指定順に読み替える
- C04: `CommandLineAliasesTest#leavesOtherArgumentsUntouchedInTheirOrder` — 読み替え対象外の引数(`--dictionary-files=x`・`--pnamegen.dictionary=b.csv`等)は変更せず、順序を保つ
- C05: `CommandLineAliasesTest#returnsEmptyArrayForNoArguments` — 引数なしの場合は空配列を返す
- C06: `CommandLineAliasesTest#rejectsDictionaryOptionWithoutValue` — 末尾の`--dictionary`に値がない場合は`IllegalArgumentException`(`--dictionaryに辞書ファイルを指定してください`)
- C07: `PnamegenPropertiesTest#treatsUnsetDictionaryAsEmptyList` — `dictionary`が未設定(`null`)の場合は空リスト
- C08: `PnamegenPropertiesTest#stripsPathsAndIgnoresEmptyElementsKeepingOrder` — 各パスの前後の空白を除き、空文字・空白のみの要素を無視し、順序を保つ
- C09: `PnamegenWebApplicationTest#loadsDictionariesGivenByRepeatedDictionaryOptionsInPriorityOrder` — `--dictionary=<first>`と`--dictionary <second>`の複数回指定で起動すると、先に指定した辞書が優先される(`clientName`)
- C10: `PnamegenWebApplicationTest#loadsDictionariesGivenAsCommaSeparatedDictionaryOption` — `--dictionary=<second>,<first>`のカンマ区切りで起動すると、先に指定した辞書が優先される(`customerName`)

## 3. 変換メモ・抜け漏れ/要確認事項
- 単位: `CommandLineAliases`・`PnamegenProperties`・`PnamegenWebApplication`・`WebDictionaryConfig`は、いずれも「辞書ファイルの指定」という1つの機能を分担するため、テストクラス3件を1つのPCLにまとめた(README.mdの「テスト対象クラスごとに1ファイル」の例外)。
- 列分割: 各`@Test`は単一の入力パターン・単一の検証組合せのため、1メソッド=1列とした。
- C06の入力は`--server.port=9090`の後に値のない`--dictionary`を置くため、IN-2.5にも◯を付けた(読み替え対象外の引数があっても例外となる)。C09・C10は、ポートの衝突を避けるため`--server.port=0`・`--management.server.port=0`を付けて起動するため、IN-2.5に◯を付けた。
- C04の`--dictionary-files=x`は、名前が`--dictionary`で始まるが`--dictionary=`ではない引数を読み替えないこと(前方一致の誤判定がないこと)、`--pnamegen.dictionary=b.csv`は設定プロパティ名を直接指定した引数をそのまま残すことの確認を兼ねる。
- C09・C10は、読み替え(`CommandLineAliases`)、Spring Bootによる複数の`--pnamegen.dictionary`のカンマ区切りへの結合とリストへのバインド(`PnamegenProperties`)、辞書の読込みと優先順位(`WebDictionaryConfig`)を結合して確認する。`main`自体はサーバを起動したまま戻らないため呼び出さず、`main`と同じ手順をテスト内で再現している(IN-1.4は◯なし)。`main`が`CommandLineAliases.apply`を呼ぶことはコード上の確認のみ。
- `PnamegenProperties`のコンストラクタの正規化(C07・C08)は、Springのバインドを経由しない直接呼び出しで確認している。設定ファイル・`@TestPropertySource`経由のバインドは、既存のwebのテスト(`ConvertApiControllerTest`・`ConvertFormControllerTest`・`SecurityConfigTest`・`RequestBodySizeLimitTest`・`ReloadActuatorEndpointTest`の`@TestPropertySource`、`ReloadActuatorEndpointDictionaryTest`の`@DynamicPropertySource`による`pnamegen.dictionary`の指定)で間接的に確認されている。
- 未網羅(テストなし): 環境変数`PNAMEGEN_DICTIONARY`による指定(IN-3.3)と、コマンドライン引数との優先順位(IN-3.4)。Spring Bootの外部設定(緩和バインディング・プロパティソースの優先順位)の振る舞いであり、環境変数はJVM内で変更できないため。cliの同名の環境変数は`docs/pcl/cli/ConvertCommand.md`のC44〜C47で子プロセスを使って確認している。
- 未網羅(他クラス分担): 存在しない・形式が不正な辞書ファイルで起動に失敗すること(IN-4.4 → OU-4.4、BR-web-2)は本PCLのテストにない。辞書ファイルの読込み失敗は`docs/pcl/core/FileDictionarySource.md`・`docs/pcl/core/DictionaryFormat.md`、再読み込み失敗時の振る舞いは`docs/pcl/web/ReloadActuatorEndpoint.md`のC05で確認している。
- 設定プロパティ名の変更: `pnamegen.web.dictionary-files`(`WebProperties`)を、cliと共通の`pnamegen.dictionary`(`PnamegenProperties`)に変更した。旧名は互換のために残していない(旧名で指定しても辞書は読み込まれない。テストなし)。
- DIFF_SYNC(差分反映): 新規のテストクラス`CommandLineAliasesTest`(6メソッド)をC01〜C06、`PnamegenPropertiesTest`(2メソッド)をC07・C08、`PnamegenWebApplicationTest`(2メソッド)をC09・C10として本PCLを新設した。
