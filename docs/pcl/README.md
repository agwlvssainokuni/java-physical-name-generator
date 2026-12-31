# PCL(プログラムチェックリスト)

各モジュールのJUnitテストを、条件(IN)と確認事項(OU)を縦軸に、チェック項目(`C01`, `C02`, ...)を横軸に並べた「マトリクス型PCL」に変換したものです。`◯`の並びと空欄から、テストの網羅状況と抜け漏れを視覚的に確認できます。

- 作成方法: JUnitテストコードからの変換(`JUNIT_TO_MATRIX`、全列)
- 初版: `7ae4c95`時点のテストから作成。以降、テストの追加・変更を差分反映(`DIFF_SYNC`)している
- 単位: テスト対象クラスごとに1ファイル。同じクラスを対象とする複数のテストクラス(例: `XxxTest`と`XxxPropertyTest`)は1つのPCLにまとめています。`DictionaryConfiguration`は、辞書ファイルの指定という1つの機能を分担する複数のクラス(`CommandLineAliases`・`PnamegenProperties`・`PnamegenWebApplication`・`WebDictionaryConfig`)をまとめたPCLです。`Architecture`はArchUnitによる構造規約のテストです。

## 読み方

| 要素 | 意味 |
|---|---|
| `IN` 行 | 前提条件・入力パターン・状態条件。`IN-1`(大項目) → `IN-1.1`(詳細) → `IN-1.1.1` の階層 |
| `OU` 行 | 期待結果(戻り値・状態変化・例外・出力・HTTPステータス等) |
| `Cxx` 列 | チェック項目1件(条件と確認事項の組み合わせ1セット)。各PCLの「2. 対応表」に、対応するテストメソッドを記載 |
| `◯` | その列で該当する条件・確認事項。空欄は非該当 |
| `◯`のない行 | 仕様にはあるがテストのない振る舞い(各PCLの「3. 変換メモ」に、テスト未作成・他クラス分担・仕様対象外の別を記載) |
| `[要確認: ...]` | テストや仕様から期待結果を断定できない箇所 |

- `@ParameterizedTest`の各ケースや、1つのテスト内の独立した入力パターンは、列を分けています。
- jqwikのプロパティテスト(`@Property`)は1列とし、生成する入力の範囲をIN、成り立つべき性質をOUとしています(ランダムな入力で既定1,000回試行)。

## 一覧

| モジュール | 対象 | テストクラス | 列数 | IN詳細行 | OU詳細行 | 要確認 |
|---|---|---|---:|---:|---:|---:|
| core | [Architecture](core/Architecture.md) | ArchitectureTest | 10 | 15 | 22 | 0 |
| core | [AsciiTransliterator](core/AsciiTransliterator.md) | AsciiTransliteratorTest | 39 | 27 | 20 | 0 |
| core | [CaseFormatter](core/CaseFormatter.md) | CaseFormatterTest、CaseFormatterPropertyTest | 31 | 11 | 25 | 0 |
| core | [CaseStyle](core/CaseStyle.md) | CaseStyleTest、CaseStylePropertyTest | 19 | 22 | 7 | 0 |
| core | [Characters](core/Characters.md) | CharactersTest | 53 | 49 | 13 | 0 |
| core | [Dictionary](core/Dictionary.md) | DictionaryTest、DictionaryPropertyTest | 16 | 26 | 8 | 0 |
| core | [DictionaryFormat](core/DictionaryFormat.md) | DictionaryFormatTest | 30 | 32 | 15 | 0 |
| core | [DictionaryHolder](core/DictionaryHolder.md) | DictionaryHolderTest | 5 | 9 | 8 | 0 |
| core | [FileDictionarySource](core/FileDictionarySource.md) | FileDictionarySourceTest | 17 | 19 | 18 | 0 |
| core | [PhysicalNameConverter](core/PhysicalNameConverter.md) | PhysicalNameConverterTest、PhysicalNameConverterPropertyTest | 47 | 47 | 39 | 0 |
| core | [RomajiConverter](core/RomajiConverter.md) | RomajiConverterTest、RomajiConverterPropertyTest | 71 | 39 | 33 | 0 |
| core | [TranslationResolver](core/TranslationResolver.md) | TranslationResolverTest、TranslationResolverPropertyTest | 10 | 18 | 16 | 0 |
| core | [WordSegmenter](core/WordSegmenter.md) | WordSegmenterTest、WordSegmenterPropertyTest | 28 | 39 | 19 | 0 |
| cli | [Architecture](cli/Architecture.md) | ArchitectureTest | 3 | 14 | 6 | 0 |
| cli | [ConvertCommand](cli/ConvertCommand.md) | ConvertCommandTest、CliProcessTest | 48 | 67 | 49 | 0 |
| cli | [LineConverter](cli/LineConverter.md) | LineConverterTest、LineConverterPropertyTest | 12 | 25 | 24 | 0 |
| web | [Architecture](web/Architecture.md) | ArchitectureTest | 2 | 10 | 4 | 0 |
| web | [CaseStyleTokenValidator](web/CaseStyleTokenValidator.md) | CaseStyleTokenValidatorTest | 14 | 20 | 6 | 0 |
| web | [ConvertApiController](web/ConvertApiController.md) | ConvertApiControllerTest | 12 | 20 | 13 | 0 |
| web | [ConvertFormController](web/ConvertFormController.md) | ConvertFormControllerTest、ConvertFormControllerLogicTest、ConvertFormControllerPropertyTest | 21 | 27 | 28 | 0 |
| web | [DictionaryConfiguration](web/DictionaryConfiguration.md) | CommandLineAliasesTest、PnamegenPropertiesTest、PnamegenWebApplicationTest | 10 | 19 | 11 | 0 |
| web | [GlobalApiExceptionHandler](web/GlobalApiExceptionHandler.md) | GlobalApiExceptionHandlerTest | 10 | 13 | 18 | 0 |
| web | [ReloadActuatorEndpoint](web/ReloadActuatorEndpoint.md) | ReloadActuatorEndpointTest、ReloadActuatorEndpointDictionaryTest | 7 | 11 | 14 | 0 |
| web | [RequestBodySizeLimitFilter](web/RequestBodySizeLimitFilter.md) | RequestBodySizeLimitTest、ConvertFormControllerTest、GlobalApiExceptionHandlerTest | 10 | 10 | 7 | 0 |
| web | [SecurityConfig](web/SecurityConfig.md) | SecurityConfigTest(ほかに間接的な検証を含む) | 17 | 14 | 18 | 0 |
| mcp | [Architecture](mcp/Architecture.md) | ArchitectureTest | 3 | 11 | 6 | 0 |
| mcp | [ConvertNamesTool](mcp/ConvertNamesTool.md) | ConvertNamesToolTest | 14 | 16 | 18 | 0 |
| mcp | [LookupTermsTool](mcp/LookupTermsTool.md) | LookupTermsToolTest | 16 | 21 | 12 | 0 |
| mcp | [McpServerCommand](mcp/McpServerCommand.md) | McpServerCommandTest、McpProcessTest | 11 | 17 | 18 | 0 |
| mcp | [PnamegenMcpServer](mcp/PnamegenMcpServer.md) | PnamegenMcpServerTest | 28 | 31 | 15 | 0 |
| mcp | [ReloadDictionaryTool](mcp/ReloadDictionaryTool.md) | ReloadDictionaryToolTest | 5 | 7 | 9 | 0 |
| **合計** | **31ファイル** | **テストメソッド373件(すべて対応表に記載)** | **619** | **706** | **519** | **0** |

## 横断的な所見

各PCLの「3. 変換メモ」のうち、複数のPCLにまたがるもの・影響の大きいものを抜粋します。

### 既知の制約(仕様として許容)
- **撥音「ン」は常に`n`**とし、母音・ヤ行の前でもアポストロフィで区別しない(識別子に使えない記号のため)。そのため読みが曖昧になる場合がある(`金融`→`kinyuu`、`千円`→`senen`)。→ [RomajiConverter](core/RomajiConverter.md)
- **数字で始まる物理名**(`3月`→`3Tsuki`)と**予約語**(`class`等)は、そのまま出力する。識別子としての妥当性の調整は利用側で行う。→ [PhysicalNameConverter](core/PhysicalNameConverter.md)
- **見出し語に区切り文字を含められない**(プロパティ形式の`=`・`:`、CSV形式の`,`)。含める場合は、その文字を区切り文字としない形式を選ぶ。→ [DictionaryFormat](core/DictionaryFormat.md)
- **入力の上限の文字数はUTF-16の単位**で数える(絵文字・一部の拡張漢字は1文字で2)。→ [ConvertApiController](web/ConvertApiController.md)
- **ひらがなのみの部分は形態素で分けない**ため、ひらがなだけで書いた句は1語になる(`しょうひんのかかく`→`shouhinnokakaku`)。また、辞書の語に続くひらがなの部分は、先頭の助詞を除かずに1語とする(辞書に`顧客`のみがある場合、`顧客のてがみ`→`customer_notegami`)。ひらがなの語が助詞の誤判定で壊れる不具合を避けるための割り切り。→ [RomajiConverter](core/RomajiConverter.md)

### テストで再現しにくいため、テストしていない振る舞い
- スレッドセーフ性(辞書のリロードのアトミック性、トークナイザ・翻字器の共有)、Kuromoji・ICU4Jの初期化失敗、管理用ポートに外部のアドレスから接続できないこと、ログレベルの使い分け。各PCLの「3. 変換メモ」に理由を記載。

### 初版以降に解消したもの
- **cliの入力の文字コードの扱いを統一**: 入力ファイル・標準入力をUTF-8として厳密に読み、不正なバイト列は入力元と行番号を示してエラーとするよう修正(以前は、入力ファイルは原因のわかりにくいエラー、標準入力は文字化けしたまま変換して終了コード0)。先頭のBOMは読み飛ばす。出力の改行はOSに関わらずLFに統一(WEB UIと同じ)。→ [LineConverter](cli/LineConverter.md)、[ConvertCommand](cli/ConvertCommand.md)
- **PCLの整合性の自動検査**: `scripts/check_pcl.py`をCIで実行。なお、このスクリプトの作成時に、それまでの手作業の照合が複数行の`@CsvSource`を持つパラメータ化テスト(11件)を照合対象から漏らしていたことが判明した(PCLの対応表には記載済みであり、漏れはなかった)。
- **検証の弱いプロパティテストの修正**: `WordSegmenter`は区切り文字・全角/アクセント付き/ギリシャ文字・拡張漢字を含む入力で「分割結果の連結=入力から区切り文字を除いたもの」と「各部分の文字種の一貫性」を検証、`TranslationResolver`は単語を生まない日本語(助詞のみ・読めない文字)や複数語を生む英数字を含む入力で「どの単語もASCII英数字」「辞書・英数字の部分は必ず1語以上」を検証するよう変更。不具合を意図的に入れてプロパティが失敗することも確認。→ [WordSegmenter](core/WordSegmenter.md)、[TranslationResolver](core/TranslationResolver.md)
- **「要確認」の解消**(残り0件): 仕様を決定して実装(WEB UIのダウンロードで入力エラーがある場合はフォーム画面にエラーを表示、変換結果の改行コードをLFに固定)、テスト・コードで解消(`module-info`の検証、管理用ポートへのセキュリティ設定の適用の検証、標準入出力を閉じない、辞書の検索位置の範囲外を例外とする、webのArchUnitルールを許可リスト方式に変更、OS依存のエラーメッセージの比較を緩和等)、仕様として許容しREADME・Javadocに明記(上記「既知の制約」、空行は区切り文字のみの行、HSTSはTLS終端の構成が前提、coreのルートとサブパッケージの相互依存)。
- **仕様の決定と実装**: `case`が空・空白のみの場合は`必須項目です`に統一(以前は検証の評価順しだいでどちらのメッセージが返るか不定)。辞書のリロードに失敗した場合は`500`と`{"error": "辞書の再読み込みに失敗しました。以前の辞書を引き続き使用します"}`で応答。cliの`-V`でバージョン(`gradle.properties`の`version`)を表示。→ [ConvertApiController](web/ConvertApiController.md)、[ReloadActuatorEndpoint](web/ReloadActuatorEndpoint.md)、[ConvertCommand](cli/ConvertCommand.md)
- **ひらがなのみの語が助詞の除去で壊れる不具合**(`てがみ`→`mi`等): ひらがなのみの部分は形態素で分けず、表記どおりに1語とするよう修正(全体が助詞のみの場合は除く)。→ [RomajiConverter](core/RomajiConverter.md)
- **古いギリシャ文字が消える不具合**(`ϝ係数`→`keisuu`): 古代の文字を名前の対応表に追加し、表にない文字はUnicodeの文字名から名前を作るよう修正。Unicodeのギリシャ文字すべてについて名前が得られることを網羅的にテスト。→ [AsciiTransliterator](core/AsciiTransliterator.md)
- **WEB UIのエラーメッセージの赤字が表示されない不具合**: インラインスタイルをCSPが無効化していたため、外部CSS(`static/css/convert.css`)に移動して修正。
- **テストの追加(1回目)**: セキュリティヘッダ・HSTS・CSRF(`SecurityConfigTest`を新設)、上限の境界値、cliの標準入出力・環境変数による既定値(別プロセスで起動する`CliProcessTest`を新設)、辞書の各形式・複数指定、`DictionaryHolder`のリロード。
- **テストの追加(2回目)**: PCLの「テストなし」の項目のうち、仕様が明確で決定的に検証できるものを網羅(テストメソッド185件→261件、チェック項目325件→449件)。主なもの: 辞書のリロードが実際に反映されることとリロード失敗時に旧辞書が保持されること(`ReloadActuatorEndpointDictionaryTest`を新設、実サーバで検証)、cliの`--help`・変換エラー・debugログのスタックトレース・引数エラーの優先順位、チャンク転送のボディ上限の境界値、各クラスの境界値・分岐(BOMのみのファイル、辞書側の全角の見出し語、最長一致、拗音・促音、`convertLines`の遅延評価等)。
- **辞書ファイルの指定をcli・webで共通化**: cliの`--dictionary`がカンマ区切りの指定と、省略時の既定値(システムプロパティ`pnamegen.dictionary`、環境変数`PNAMEGEN_DICTIONARY`の順)に対応。webの設定プロパティ名を`pnamegen.web.dictionary-files`から`pnamegen.dictionary`に変更し、コマンドライン引数`--dictionary`を読み替えて受け付けるようにした(テストメソッド300件→319件、チェック項目507件→526件)。→ [ConvertCommand](cli/ConvertCommand.md)、[DictionaryConfiguration](web/DictionaryConfiguration.md)
- **辞書に登録されていない語の検出を追加**: coreに変換結果の内訳を返す`PhysicalNameConverter#convertWithDetails`、cliに未登録語を3列目に出力する`--show-unregistered`を追加(テストメソッド319件→328件、チェック項目526件→542件)。従来は黙って出力から消えていた、読みを推定できない語(`𠮷`等)も検出できる。→ [PhysicalNameConverter](core/PhysicalNameConverter.md)、[LineConverter](cli/LineConverter.md)
- **MCPサーバ(mcpモジュール)を追加**: AIエージェントに変換・辞書の検索・辞書の再読み込みをツールとして提供する`mcp`モジュールを追加し、PCL 6ファイルを新規に作成(テストメソッド328件→373件、チェック項目542件→619件)。→ [PnamegenMcpServer](mcp/PnamegenMcpServer.md)

## 更新方法

PCLとテストの整合性は、次のスクリプトで検査できます(CIでも`./gradlew build`の後に実行します)。表の体裁、すべてのテストメソッドが対応表に記載されていること、対応表が存在しないテストを参照していないことを検査し、問題があれば終了コード1で終了します。

```sh
python3 scripts/check_pcl.py
```

テストを追加・変更した場合は、既存のPCLとテストコードを突き合わせて差分を反映します(`DIFF_SYNC`)。行・列は論理順に再構成・再採番して構いませんが、各PCLの「2. 対応表」で列とテストメソッドの対応を保ってください。
