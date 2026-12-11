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
| core | [AsciiTransliterator](core/AsciiTransliterator.md) | AsciiTransliteratorTest | 24 | 17 | 13 | 0 |
| core | [CaseFormatter](core/CaseFormatter.md) | CaseFormatterTest、CaseFormatterPropertyTest | 13 | 9 | 13 | 1 |
| core | [CaseStyle](core/CaseStyle.md) | CaseStyleTest、CaseStylePropertyTest | 16 | 19 | 7 | 1 |
| core | [Characters](core/Characters.md) | CharactersTest | 37 | 36 | 9 | 1 |
| core | [Dictionary](core/Dictionary.md) | DictionaryTest、DictionaryPropertyTest | 8 | 15 | 6 | 1 |
| core | [DictionaryFormat](core/DictionaryFormat.md) | DictionaryFormatTest | 22 | 27 | 12 | 1 |
| core | [DictionaryHolder](core/DictionaryHolder.md) | DictionaryHolderTest | 4 | 7 | 7 | 0 |
| core | [FileDictionarySource](core/FileDictionarySource.md) | FileDictionarySourceTest | 11 | 14 | 12 | 1 |
| core | [PhysicalNameConverter](core/PhysicalNameConverter.md) | PhysicalNameConverterTest、PhysicalNameConverterPropertyTest | 30 | 36 | 23 | 2 |
| core | [RomajiConverter](core/RomajiConverter.md) | RomajiConverterTest、RomajiConverterPropertyTest | 37 | 20 | 16 | 1 |
| core | [TranslationResolver](core/TranslationResolver.md) | TranslationResolverTest、TranslationResolverPropertyTest | 5 | 9 | 7 | 0 |
| core | [WordSegmenter](core/WordSegmenter.md) | WordSegmenterTest、WordSegmenterPropertyTest | 18 | 27 | 12 | 0 |
| cli | [Architecture](cli/Architecture.md) | ArchitectureTest | 2 | 12 | 3 | 1 |
| cli | [ConvertCommand](cli/ConvertCommand.md) | ConvertCommandTest、CliProcessTest | 21 | 42 | 29 | 2 |
| cli | [LineConverter](cli/LineConverter.md) | LineConverterTest、LineConverterPropertyTest | 6 | 19 | 11 | 3 |
| web | [Architecture](web/Architecture.md) | ArchitectureTest | 1 | 8 | 1 | 1 |
| web | [CaseStyleTokenValidator](web/CaseStyleTokenValidator.md) | CaseStyleTokenValidatorTest | 8 | 14 | 5 | 1 |
| web | [ConvertApiController](web/ConvertApiController.md) | ConvertApiControllerTest | 8 | 17 | 12 | 3 |
| web | [ConvertFormController](web/ConvertFormController.md) | ConvertFormControllerTest、ConvertFormControllerLogicTest、ConvertFormControllerPropertyTest | 16 | 25 | 21 | 2 |
| web | [GlobalApiExceptionHandler](web/GlobalApiExceptionHandler.md) | GlobalApiExceptionHandlerTest | 6 | 12 | 17 | 1 |
| web | [ReloadActuatorEndpoint](web/ReloadActuatorEndpoint.md) | ReloadActuatorEndpointTest | 3 | 9 | 6 | 2 |
| web | [RequestBodySizeLimitFilter](web/RequestBodySizeLimitFilter.md) | RequestBodySizeLimitTest、ConvertFormControllerTest | 6 | 9 | 7 | 2 |
| web | [SecurityConfig](web/SecurityConfig.md) | SecurityConfigTest(ほかに間接的な検証を含む) | 14 | 13 | 17 | 2 |
| **合計** | **24ファイル** | **テストメソッド185件(すべて対応表に記載)** | **325** | **428** | **284** | **31** |

## 横断的な所見

各PCLの「3. 変換メモ」のうち、複数のPCLにまたがるもの・影響の大きいものを抜粋します。

### 既知の不具合(テストなし)
- **ひらがなのみの語が助詞の除去で壊れる**(`てがみ`→`mi`、`にもつ`→`motsu`、`ほんや`→`hon`)。プロパティテストは出力の形式のみを検証しているため検出できない。→ [RomajiConverter](core/RomajiConverter.md)、[PhysicalNameConverter](core/PhysicalNameConverter.md)
- **数字で始まる物理名**(`3月`→`3Tsuki`)と**予約語**(`class`等)がそのまま出力される。プロパティテストの正規表現も先頭の数字を許容している。→ [PhysicalNameConverter](core/PhysicalNameConverter.md)

### テストが未作成の主な振る舞い
- **cli**: `-h`/`-V`、変換エラー(`PhysicalNameConversionException`)の分岐、スタックトレースのdebugログ出力。→ [ConvertCommand](cli/ConvertCommand.md)
- **web**: CSRFトークンなしの`/convert/download`・`/admin/reload`の拒否、チャンク転送でのボディ上限の境界値、リロード失敗時の応答。→ [SecurityConfig](web/SecurityConfig.md)、[RequestBodySizeLimitFilter](web/RequestBodySizeLimitFilter.md)、[ReloadActuatorEndpoint](web/ReloadActuatorEndpoint.md)
- **辞書**: 前後の空白の除去はCSV形式でのみ検証(プロパティ・TSV形式は未検証)。→ [DictionaryFormat](core/DictionaryFormat.md)

### 検証の弱いテスト
- プロパティテストの一部は、入力の生成範囲に依存して成り立つ(`WordSegmenter`の「分割結果の連結=入力」は区切り文字を含まない入力のみ、`TranslationResolver`の「単語数≥セグメント数」は助詞・読めない文字を含まない入力のみ)。→ [WordSegmenter](core/WordSegmenter.md)、[TranslationResolver](core/TranslationResolver.md)

### 初版以降に解消したもの
- **WEB UIのエラーメッセージの赤字が表示されない不具合**: インラインスタイルをCSPが無効化していたため、外部CSS(`static/css/convert.css`)に移動して修正。`SecurityConfigTest`でインラインスタイルがないことを検証。→ [SecurityConfig](web/SecurityConfig.md)
- **テストの追加**: セキュリティヘッダ・HSTS・CSRF(`SecurityConfigTest`を新設)、上限の境界値(64KB・100,000文字ちょうど)、`/api/**`以外にボディ上限が掛からないこと、cliの標準入出力・環境変数による既定値・優先順位(別プロセスで起動する`CliProcessTest`を新設)、`.csv`/`.tsv`辞書・辞書の複数指定・複数の入力ファイル、プロパティ・TSV形式の不正行の読み飛ばし、`DictionaryHolder`のリロード後の反映とリロード失敗時の旧辞書の保持。
- **検証の強化**: `AsciiTransliteratorTest`で結果が空でないことを確認。旧エンドポイント`/admin/reload`の不在を、CSRF保護による403ではなく404で確認するよう変更。

## 更新方法

テストを追加・変更した場合は、既存のPCLとテストコードを突き合わせて差分を反映します(`DIFF_SYNC`)。行・列は論理順に再構成・再採番して構いませんが、各PCLの「2. 対応表」で列とテストメソッドの対応を保ってください。
