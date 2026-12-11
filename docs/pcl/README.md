# PCL(プログラムチェックリスト)

各モジュールのJUnitテストを、条件(IN)と確認事項(OU)を縦軸に、チェック項目(`C01`, `C02`, ...)を横軸に並べた「マトリクス型PCL」に変換したものです。`◯`の並びと空欄から、テストの網羅状況と抜け漏れを視覚的に確認できます。

- 作成方法: JUnitテストコードからの変換(`JUNIT_TO_MATRIX`、全列)
- 基準コミット: `7ae4c95`(webの入力に上限を設定)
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
| core | [AsciiTransliterator](core/AsciiTransliterator.md) | AsciiTransliteratorTest | 24 | 17 | 12 | 1 |
| core | [CaseFormatter](core/CaseFormatter.md) | CaseFormatterTest、CaseFormatterPropertyTest | 13 | 9 | 13 | 1 |
| core | [CaseStyle](core/CaseStyle.md) | CaseStyleTest、CaseStylePropertyTest | 16 | 19 | 7 | 1 |
| core | [Characters](core/Characters.md) | CharactersTest | 37 | 36 | 9 | 1 |
| core | [Dictionary](core/Dictionary.md) | DictionaryTest、DictionaryPropertyTest | 8 | 15 | 6 | 1 |
| core | [DictionaryFormat](core/DictionaryFormat.md) | DictionaryFormatTest | 15 | 26 | 11 | 1 |
| core | [DictionaryHolder](core/DictionaryHolder.md) | DictionaryHolderTest | 2 | 3 | 3 | 1 |
| core | [FileDictionarySource](core/FileDictionarySource.md) | FileDictionarySourceTest | 11 | 14 | 12 | 1 |
| core | [PhysicalNameConverter](core/PhysicalNameConverter.md) | PhysicalNameConverterTest、PhysicalNameConverterPropertyTest | 30 | 36 | 23 | 2 |
| core | [RomajiConverter](core/RomajiConverter.md) | RomajiConverterTest、RomajiConverterPropertyTest | 37 | 20 | 16 | 1 |
| core | [TranslationResolver](core/TranslationResolver.md) | TranslationResolverTest、TranslationResolverPropertyTest | 5 | 9 | 7 | 0 |
| core | [WordSegmenter](core/WordSegmenter.md) | WordSegmenterTest、WordSegmenterPropertyTest | 18 | 27 | 12 | 0 |
| cli | [Architecture](cli/Architecture.md) | ArchitectureTest | 2 | 12 | 3 | 1 |
| cli | [ConvertCommand](cli/ConvertCommand.md) | ConvertCommandTest | 12 | 36 | 20 | 2 |
| cli | [LineConverter](cli/LineConverter.md) | LineConverterTest、LineConverterPropertyTest | 4 | 19 | 9 | 3 |
| web | [Architecture](web/Architecture.md) | ArchitectureTest | 1 | 8 | 1 | 1 |
| web | [CaseStyleTokenValidator](web/CaseStyleTokenValidator.md) | CaseStyleTokenValidatorTest | 8 | 14 | 5 | 1 |
| web | [ConvertApiController](web/ConvertApiController.md) | ConvertApiControllerTest | 8 | 17 | 12 | 3 |
| web | [ConvertFormController](web/ConvertFormController.md) | ConvertFormControllerTest、ConvertFormControllerLogicTest、ConvertFormControllerPropertyTest | 13 | 23 | 17 | 2 |
| web | [GlobalApiExceptionHandler](web/GlobalApiExceptionHandler.md) | GlobalApiExceptionHandlerTest | 6 | 12 | 17 | 1 |
| web | [ReloadActuatorEndpoint](web/ReloadActuatorEndpoint.md) | ReloadActuatorEndpointTest | 4 | 9 | 6 | 2 |
| web | [RequestBodySizeLimitFilter](web/RequestBodySizeLimitFilter.md) | RequestBodySizeLimitTest | 3 | 8 | 6 | 2 |
| web | [SecurityConfig](web/SecurityConfig.md) | 専用テストなし(ConvertFormControllerTest・ConvertApiControllerTest・ReloadActuatorEndpointTestで間接的に検証) | 6 | 9 | 12 | 3 |
| **合計** | **24ファイル** | **テストメソッド157件(すべて対応表に記載)** | **292** | **410** | **257** | **34** |

## 横断的な所見

各PCLの「3. 変換メモ」のうち、複数のPCLにまたがるもの・影響の大きいものを抜粋します。

### 既知の不具合(テストなし)
- **ひらがなのみの語が助詞の除去で壊れる**(`てがみ`→`mi`、`にもつ`→`motsu`、`ほんや`→`hon`)。プロパティテストは出力の形式のみを検証しているため検出できない。→ [RomajiConverter](core/RomajiConverter.md)、[PhysicalNameConverter](core/PhysicalNameConverter.md)
- **数字で始まる物理名**(`3月`→`3Tsuki`)と**予約語**(`class`等)がそのまま出力される。プロパティテストの正規表現も先頭の数字を許容している。→ [PhysicalNameConverter](core/PhysicalNameConverter.md)
- **WEB UIのエラーメッセージの赤字が表示されない**。`convert.html`のインラインスタイル(`style="color:red;"`)が、CSP(`default-src 'self'`)によりブラウザで無効化される。→ [SecurityConfig](web/SecurityConfig.md)

### テストが未作成の主な振る舞い
- **cli**: 標準入力・標準出力を経由した変換、環境変数による既定のケーススタイル、`.csv`/`.tsv`辞書・辞書の複数指定・複数の入力ファイル。→ [ConvertCommand](cli/ConvertCommand.md)、[LineConverter](cli/LineConverter.md)
- **web**: セキュリティヘッダ(CSP・X-Frame-Options・Referrer-Policy・HSTS)、CSRFトークンなしのフォーム送信の拒否、上限の境界値(64KB・100,000文字ちょうど)、`/api/**`以外にボディサイズ制限が掛からないこと。→ [SecurityConfig](web/SecurityConfig.md)、[RequestBodySizeLimitFilter](web/RequestBodySizeLimitFilter.md)、[ConvertFormController](web/ConvertFormController.md)
- **辞書**: 不正な行の読み飛ばしはCSV形式でのみ検証(プロパティ・TSV形式は未検証)。`DictionaryHolder`単体でのリロード後の内容の反映、リロード失敗時に旧辞書が保持されるか。→ [DictionaryFormat](core/DictionaryFormat.md)、[DictionaryHolder](core/DictionaryHolder.md)

### 検証の弱いテスト
- プロパティテストの一部は、入力の生成範囲に依存して成り立つ(`WordSegmenter`の「分割結果の連結=入力」は区切り文字を含まない入力のみ、`TranslationResolver`の「単語数≥セグメント数」は助詞・読めない文字を含まない入力のみ)。→ [WordSegmenter](core/WordSegmenter.md)、[TranslationResolver](core/TranslationResolver.md)
- `AsciiTransliteratorTest`の「出力がASCII英数字のみ」は、結果が空でも成立する。→ [AsciiTransliterator](core/AsciiTransliterator.md)
- `ReloadActuatorEndpointTest`の旧エンドポイント`/admin/reload`の検証(403)は、CSRF保護による拒否であり、エンドポイントの不在を示していない。→ [ReloadActuatorEndpoint](web/ReloadActuatorEndpoint.md)

## 更新方法

テストを追加・変更した場合は、既存のPCLとテストコードを突き合わせて差分を反映します(`DIFF_SYNC`)。行・列は論理順に再構成・再採番して構いませんが、各PCLの「2. 対応表」で列とテストメソッドの対応を保ってください。
