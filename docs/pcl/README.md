# PCL(プログラムチェックリスト)

各モジュールのJUnitテストを、条件(IN)と確認事項(OU)を縦軸に、チェック項目(`C01`, `C02`, ...)を横軸に並べた「マトリクス型PCL」に変換したものです。`◯`の並びと空欄から、テストの網羅状況と抜け漏れを視覚的に確認できます。

- 作成方法: JUnitテストコードからの変換(`JUNIT_TO_MATRIX`、全列)
- 初版: `7ae4c95`時点のテストから作成。以降、テストの追加・変更を差分反映(`DIFF_SYNC`)している
- 単位: テスト対象クラスごとに1ファイル。同じクラスを対象とする複数のテストクラス(例: `XxxTest`と`XxxPropertyTest`)は1つのPCLにまとめています。`Architecture`はArchUnitによる構造規約のテストです。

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
| core | [Architecture](core/Architecture.md) | ArchitectureTest | 9 | 12 | 18 | 2 |
| core | [AsciiTransliterator](core/AsciiTransliterator.md) | AsciiTransliteratorTest | 39 | 27 | 20 | 0 |
| core | [CaseFormatter](core/CaseFormatter.md) | CaseFormatterTest、CaseFormatterPropertyTest | 31 | 11 | 25 | 0 |
| core | [CaseStyle](core/CaseStyle.md) | CaseStyleTest、CaseStylePropertyTest | 19 | 22 | 7 | 1 |
| core | [Characters](core/Characters.md) | CharactersTest | 51 | 47 | 12 | 1 |
| core | [Dictionary](core/Dictionary.md) | DictionaryTest、DictionaryPropertyTest | 13 | 22 | 7 | 1 |
| core | [DictionaryFormat](core/DictionaryFormat.md) | DictionaryFormatTest | 30 | 32 | 15 | 1 |
| core | [DictionaryHolder](core/DictionaryHolder.md) | DictionaryHolderTest | 5 | 9 | 8 | 0 |
| core | [FileDictionarySource](core/FileDictionarySource.md) | FileDictionarySourceTest | 17 | 19 | 17 | 1 |
| core | [PhysicalNameConverter](core/PhysicalNameConverter.md) | PhysicalNameConverterTest、PhysicalNameConverterPropertyTest | 40 | 42 | 30 | 1 |
| core | [RomajiConverter](core/RomajiConverter.md) | RomajiConverterTest、RomajiConverterPropertyTest | 62 | 38 | 28 | 0 |
| core | [TranslationResolver](core/TranslationResolver.md) | TranslationResolverTest、TranslationResolverPropertyTest | 8 | 12 | 10 | 0 |
| core | [WordSegmenter](core/WordSegmenter.md) | WordSegmenterTest、WordSegmenterPropertyTest | 27 | 39 | 16 | 0 |
| cli | [Architecture](cli/Architecture.md) | ArchitectureTest | 2 | 12 | 3 | 1 |
| cli | [ConvertCommand](cli/ConvertCommand.md) | ConvertCommandTest、CliProcessTest | 36 | 51 | 39 | 3 |
| cli | [LineConverter](cli/LineConverter.md) | LineConverterTest、LineConverterPropertyTest | 7 | 19 | 12 | 3 |
| web | [Architecture](web/Architecture.md) | ArchitectureTest | 1 | 8 | 1 | 1 |
| web | [CaseStyleTokenValidator](web/CaseStyleTokenValidator.md) | CaseStyleTokenValidatorTest | 14 | 20 | 6 | 2 |
| web | [ConvertApiController](web/ConvertApiController.md) | ConvertApiControllerTest | 12 | 20 | 13 | 3 |
| web | [ConvertFormController](web/ConvertFormController.md) | ConvertFormControllerTest、ConvertFormControllerLogicTest、ConvertFormControllerPropertyTest | 20 | 26 | 24 | 2 |
| web | [GlobalApiExceptionHandler](web/GlobalApiExceptionHandler.md) | GlobalApiExceptionHandlerTest | 9 | 12 | 18 | 0 |
| web | [ReloadActuatorEndpoint](web/ReloadActuatorEndpoint.md) | ReloadActuatorEndpointTest、ReloadActuatorEndpointDictionaryTest | 6 | 11 | 11 | 4 |
| web | [RequestBodySizeLimitFilter](web/RequestBodySizeLimitFilter.md) | RequestBodySizeLimitTest、ConvertFormControllerTest | 9 | 9 | 7 | 2 |
| web | [SecurityConfig](web/SecurityConfig.md) | SecurityConfigTest(ほかに間接的な検証を含む) | 16 | 13 | 17 | 2 |
| **合計** | **24ファイル** | **テストメソッド273件(すべて対応表に記載)** | **483** | **533** | **364** | **31** |

## 横断的な所見

各PCLの「3. 変換メモ」のうち、複数のPCLにまたがるもの・影響の大きいものを抜粋します。

### 既知の不具合(テストなし・仕様の決定待ち)
- **数字で始まる物理名**(`3月`→`3Tsuki`)と**予約語**(`class`等)がそのまま出力される。プロパティテストの正規表現も先頭の数字を許容している。→ [PhysicalNameConverter](core/PhysicalNameConverter.md)

### 既知の制約(仕様として許容)
- **ひらがなのみの部分は形態素で分けない**ため、ひらがなだけで書いた句は1語になる(`しょうひんのかかく`→`shouhinnokakaku`)。また、辞書の語に続くひらがなの部分は、先頭の助詞を除かずに1語とする(辞書に`顧客`のみがある場合、`顧客のてがみ`→`customer_notegami`)。ひらがなの語が助詞の誤判定で壊れる不具合を避けるための割り切り。→ [RomajiConverter](core/RomajiConverter.md)

### テストで再現しにくいため、テストしていない振る舞い
- スレッドセーフ性(辞書のリロードのアトミック性、トークナイザ・翻字器の共有)、Kuromoji・ICU4Jの初期化失敗、管理用ポートに外部のアドレスから接続できないこと、ログレベルの使い分け。各PCLの「3. 変換メモ」に理由を記載。

### 検証の弱いテスト
- プロパティテストの一部は、入力の生成範囲に依存して成り立つ(`WordSegmenter`の「分割結果の連結=入力」は区切り文字を含まない入力のみ、`TranslationResolver`の「単語数≥セグメント数」は助詞・読めない文字を含まない入力のみ)。→ [WordSegmenter](core/WordSegmenter.md)、[TranslationResolver](core/TranslationResolver.md)

### 初版以降に解消したもの
- **仕様の決定と実装**: `case`が空・空白のみの場合は`必須項目です`に統一(以前は検証の評価順しだいでどちらのメッセージが返るか不定)。辞書のリロードに失敗した場合は`500`と`{"error": "辞書の再読み込みに失敗しました。以前の辞書を引き続き使用します"}`で応答。cliの`-V`でバージョン(`gradle.properties`の`version`)を表示。→ [ConvertApiController](web/ConvertApiController.md)、[ReloadActuatorEndpoint](web/ReloadActuatorEndpoint.md)、[ConvertCommand](cli/ConvertCommand.md)
- **ひらがなのみの語が助詞の除去で壊れる不具合**(`てがみ`→`mi`等): ひらがなのみの部分は形態素で分けず、表記どおりに1語とするよう修正(全体が助詞のみの場合は除く)。→ [RomajiConverter](core/RomajiConverter.md)
- **古いギリシャ文字が消える不具合**(`ϝ係数`→`keisuu`): 古代の文字を名前の対応表に追加し、表にない文字はUnicodeの文字名から名前を作るよう修正。Unicodeのギリシャ文字すべてについて名前が得られることを網羅的にテスト。→ [AsciiTransliterator](core/AsciiTransliterator.md)
- **WEB UIのエラーメッセージの赤字が表示されない不具合**: インラインスタイルをCSPが無効化していたため、外部CSS(`static/css/convert.css`)に移動して修正。
- **テストの追加(1回目)**: セキュリティヘッダ・HSTS・CSRF(`SecurityConfigTest`を新設)、上限の境界値、cliの標準入出力・環境変数による既定値(別プロセスで起動する`CliProcessTest`を新設)、辞書の各形式・複数指定、`DictionaryHolder`のリロード。
- **テストの追加(2回目)**: PCLの「テストなし」の項目のうち、仕様が明確で決定的に検証できるものを網羅(テストメソッド185件→261件、チェック項目325件→449件)。主なもの: 辞書のリロードが実際に反映されることとリロード失敗時に旧辞書が保持されること(`ReloadActuatorEndpointDictionaryTest`を新設、実サーバで検証)、cliの`--help`・変換エラー・debugログのスタックトレース・引数エラーの優先順位、チャンク転送のボディ上限の境界値、各クラスの境界値・分岐(BOMのみのファイル、辞書側の全角の見出し語、最長一致、拗音・促音、`convertLines`の遅延評価等)。

## 更新方法

テストを追加・変更した場合は、既存のPCLとテストコードを突き合わせて差分を反映します(`DIFF_SYNC`)。行・列は論理順に再構成・再採番して構いませんが、各PCLの「2. 対応表」で列とテストメソッドの対応を保ってください。
