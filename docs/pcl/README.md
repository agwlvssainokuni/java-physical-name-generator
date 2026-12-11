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
| core | [AsciiTransliterator](core/AsciiTransliterator.md) | AsciiTransliteratorTest | 28 | 21 | 16 | 1 |
| core | [CaseFormatter](core/CaseFormatter.md) | CaseFormatterTest、CaseFormatterPropertyTest | 31 | 11 | 25 | 0 |
| core | [CaseStyle](core/CaseStyle.md) | CaseStyleTest、CaseStylePropertyTest | 19 | 22 | 7 | 1 |
| core | [Characters](core/Characters.md) | CharactersTest | 51 | 47 | 12 | 1 |
| core | [Dictionary](core/Dictionary.md) | DictionaryTest、DictionaryPropertyTest | 13 | 22 | 7 | 1 |
| core | [DictionaryFormat](core/DictionaryFormat.md) | DictionaryFormatTest | 30 | 32 | 15 | 1 |
| core | [DictionaryHolder](core/DictionaryHolder.md) | DictionaryHolderTest | 5 | 9 | 8 | 0 |
| core | [FileDictionarySource](core/FileDictionarySource.md) | FileDictionarySourceTest | 17 | 19 | 17 | 1 |
| core | [PhysicalNameConverter](core/PhysicalNameConverter.md) | PhysicalNameConverterTest、PhysicalNameConverterPropertyTest | 37 | 39 | 28 | 2 |
| core | [RomajiConverter](core/RomajiConverter.md) | RomajiConverterTest、RomajiConverterPropertyTest | 51 | 33 | 24 | 1 |
| core | [TranslationResolver](core/TranslationResolver.md) | TranslationResolverTest、TranslationResolverPropertyTest | 8 | 12 | 10 | 0 |
| core | [WordSegmenter](core/WordSegmenter.md) | WordSegmenterTest、WordSegmenterPropertyTest | 27 | 39 | 16 | 0 |
| cli | [Architecture](cli/Architecture.md) | ArchitectureTest | 2 | 12 | 3 | 1 |
| cli | [ConvertCommand](cli/ConvertCommand.md) | ConvertCommandTest、CliProcessTest | 33 | 49 | 37 | 3 |
| cli | [LineConverter](cli/LineConverter.md) | LineConverterTest、LineConverterPropertyTest | 7 | 19 | 12 | 3 |
| web | [Architecture](web/Architecture.md) | ArchitectureTest | 1 | 8 | 1 | 1 |
| web | [CaseStyleTokenValidator](web/CaseStyleTokenValidator.md) | CaseStyleTokenValidatorTest | 12 | 17 | 5 | 2 |
| web | [ConvertApiController](web/ConvertApiController.md) | ConvertApiControllerTest | 10 | 18 | 13 | 3 |
| web | [ConvertFormController](web/ConvertFormController.md) | ConvertFormControllerTest、ConvertFormControllerLogicTest、ConvertFormControllerPropertyTest | 18 | 25 | 23 | 2 |
| web | [GlobalApiExceptionHandler](web/GlobalApiExceptionHandler.md) | GlobalApiExceptionHandlerTest | 9 | 12 | 18 | 0 |
| web | [ReloadActuatorEndpoint](web/ReloadActuatorEndpoint.md) | ReloadActuatorEndpointTest、ReloadActuatorEndpointDictionaryTest | 6 | 11 | 9 | 3 |
| web | [RequestBodySizeLimitFilter](web/RequestBodySizeLimitFilter.md) | RequestBodySizeLimitTest、ConvertFormControllerTest | 9 | 9 | 7 | 2 |
| web | [SecurityConfig](web/SecurityConfig.md) | SecurityConfigTest(ほかに間接的な検証を含む) | 16 | 13 | 17 | 2 |
| **合計** | **24ファイル** | **テストメソッド261件(すべて対応表に記載)** | **449** | **511** | **348** | **33** |

## 横断的な所見

各PCLの「3. 変換メモ」のうち、複数のPCLにまたがるもの・影響の大きいものを抜粋します。

### 既知の不具合(テストなし・仕様の決定待ち)
- **ひらがなのみの語が助詞の除去で壊れる**(`てがみ`→`mi`、`にもつ`→`motsu`、`ほんや`→`hon`)。プロパティテストは出力の形式のみを検証しているため検出できない。→ [RomajiConverter](core/RomajiConverter.md)、[PhysicalNameConverter](core/PhysicalNameConverter.md)
- **数字で始まる物理名**(`3月`→`3Tsuki`)と**予約語**(`class`等)がそのまま出力される。プロパティテストの正規表現も先頭の数字を許容している。→ [PhysicalNameConverter](core/PhysicalNameConverter.md)
- **名前の対応表にない古いギリシャ文字が消える**(`ϝ`・`ϙ`・`ϡ`。例: `ϝ係数`→`keisuu`)。ICU4Jの翻字でも変換されず、英数字以外の文字として除去される。Javadocの「ギリシャ文字は名前に置き換える」と食い違う。なお、対応表の変種`ϵ`・`ϕ`はNFKC正規化で基本形に変わるため、表の該当項目は使われない。→ [AsciiTransliterator](core/AsciiTransliterator.md)

### 仕様が未定義のため、テストしていない振る舞い
- **cli**: `-V`(コマンドのバージョンが定義されていない)。→ [ConvertCommand](cli/ConvertCommand.md)
- **web**: `case`が空のとき、必須チェックとトークン検証のどちらのメッセージを返すか。リロード失敗時の応答(現状は500、READMEに記載なし)。→ [ConvertApiController](web/ConvertApiController.md)、[ReloadActuatorEndpoint](web/ReloadActuatorEndpoint.md)

### テストで再現しにくいため、テストしていない振る舞い
- スレッドセーフ性(辞書のリロードのアトミック性、トークナイザ・翻字器の共有)、Kuromoji・ICU4Jの初期化失敗、管理用ポートに外部のアドレスから接続できないこと、ログレベルの使い分け。各PCLの「3. 変換メモ」に理由を記載。

### 検証の弱いテスト
- プロパティテストの一部は、入力の生成範囲に依存して成り立つ(`WordSegmenter`の「分割結果の連結=入力」は区切り文字を含まない入力のみ、`TranslationResolver`の「単語数≥セグメント数」は助詞・読めない文字を含まない入力のみ)。→ [WordSegmenter](core/WordSegmenter.md)、[TranslationResolver](core/TranslationResolver.md)

### 初版以降に解消したもの
- **WEB UIのエラーメッセージの赤字が表示されない不具合**: インラインスタイルをCSPが無効化していたため、外部CSS(`static/css/convert.css`)に移動して修正。
- **テストの追加(1回目)**: セキュリティヘッダ・HSTS・CSRF(`SecurityConfigTest`を新設)、上限の境界値、cliの標準入出力・環境変数による既定値(別プロセスで起動する`CliProcessTest`を新設)、辞書の各形式・複数指定、`DictionaryHolder`のリロード。
- **テストの追加(2回目)**: PCLの「テストなし」の項目のうち、仕様が明確で決定的に検証できるものを網羅(テストメソッド185件→261件、チェック項目325件→449件)。主なもの: 辞書のリロードが実際に反映されることとリロード失敗時に旧辞書が保持されること(`ReloadActuatorEndpointDictionaryTest`を新設、実サーバで検証)、cliの`--help`・変換エラー・debugログのスタックトレース・引数エラーの優先順位、チャンク転送のボディ上限の境界値、各クラスの境界値・分岐(BOMのみのファイル、辞書側の全角の見出し語、最長一致、拗音・促音、`convertLines`の遅延評価等)。

## 更新方法

テストを追加・変更した場合は、既存のPCLとテストコードを突き合わせて差分を反映します(`DIFF_SYNC`)。行・列は論理順に再構成・再採番して構いませんが、各PCLの「2. 対応表」で列とテストメソッドの対応を保ってください。
