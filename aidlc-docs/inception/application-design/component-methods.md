# コンポーネントメソッド定義(component-methods.md)

**注記**: ここでのシグネチャは高レベルのインターフェース契約であり、詳細な業務ルール(単語分割アルゴリズムの内部処理など)は後続のFunctional Design(ユニットごと、CONSTRUCTIONフェーズ)で定義する。

## coreモジュール(`cherry.pnamegen.core`)

### DictionaryEntry
| メソッド | 入出力 | 目的 |
|---|---|---|
| `sourceTerm()` | `-> String` | 見出し語(日本語または英数字)を返す |
| `targetTerm()` | `-> String` | 対応する英語表記(物理名用語)を返す |
| `priority()` | `-> int` | 複数候補時の優先順位(小さいほど優先)を返す |

### DictionarySource(インターフェース)
| メソッド | 入出力 | 目的 |
|---|---|---|
| `load()` | `-> List<DictionaryEntry>` | 辞書エントリ群を読み込んで返す |

### PropertiesDictionarySource / CsvDictionarySource(`DictionarySource`実装)
| メソッド | 入出力 | 目的 |
|---|---|---|
| コンストラクタ | `(Resource source) -> PropertiesDictionarySource` / `CsvDictionarySource` | 読み込み対象のリソース(ファイル等)を指定する |
| `load()` | `-> List<DictionaryEntry>` | それぞれの形式(プロパティ/CSV)に応じてUTF-8で読み込み、`DictionaryEntry`群を返す |

### Dictionary
| メソッド | 入出力 | 目的 |
|---|---|---|
| コンストラクタ | `(List<DictionarySource> sources) -> Dictionary` | 1つ以上のソースからエントリを読み込み保持する |
| `longestMatch(String text, int fromIndex)` | `-> Optional<DictionaryEntry>` | `fromIndex`から始まる最長一致エントリを1件返す(複数候補は優先順位で解決済み) |

### WordSegmenter
| メソッド | 入出力 | 目的 |
|---|---|---|
| コンストラクタ | `(Dictionary dictionary) -> WordSegmenter` | 検索対象の辞書を指定する |
| `segment(String input)` | `-> List<Segment>` | 入力文字列を最長一致法でSegment列に分割する |

`Segment`(coreモジュール内のデータ型):
| メソッド | 入出力 | 目的 |
|---|---|---|
| `text()` | `-> String` | 分割された部分文字列を返す |
| `matchedEntry()` | `-> Optional<DictionaryEntry>` | 辞書ヒットした場合はそのエントリを返す |
| `isJapanese()` | `-> boolean` | 部分文字列が日本語(漢字・ひらがな・カタカナ)かどうかを返す |

### RomajiConverter
| メソッド | 入出力 | 目的 |
|---|---|---|
| `toRomaji(String japaneseText)` | `-> String` | 日本語文字列をローマ字表記に変換する |

### TranslationResolver
| メソッド | 入出力 | 目的 |
|---|---|---|
| コンストラクタ | `(RomajiConverter romajiConverter) -> TranslationResolver` | ローマ字変換に使用するコンポーネントを指定する |
| `resolve(List<Segment> segments)` | `-> List<String>` | Segment列を英単語列に変換する(辞書ヒット→英訳、未知の日本語→ローマ字、未知の英数字→そのまま) |

### CaseFormatter
| メソッド | 入出力 | 目的 |
|---|---|---|
| `format(List<String> words, CaseStyle style)` | `-> String` | 英単語列を指定ケーススタイルの物理名文字列に整形する |

### PhysicalNameConverter(公開ファサード)
| メソッド | 入出力 | 目的 |
|---|---|---|
| コンストラクタ | `(WordSegmenter, TranslationResolver, CaseFormatter) -> PhysicalNameConverter` | 内部コンポーネントを注入する |
| `convert(String input, CaseStyle style)` | `-> String` | 日本語論理名1件を、指定ケーススタイルの物理名1件に変換する(coreの唯一の公開メソッド) |

## cliモジュール(`cherry.pnamegen.cli`)

### CliArguments
| メソッド | 入出力 | 目的 |
|---|---|---|
| `inputFiles()` | `-> List<Path>` | 位置引数で指定された入力ファイル群を返す(0件の場合あり) |
| `outputFile()` | `-> Optional<Path>` | `--output`で指定された出力先ファイルを返す(未指定ならstdout) |
| `caseStyle()` | `-> CaseStyle` | 出力する物理名のケーススタイルを返す |
| `delimiter()` | `-> String` | 入出力の区切り文字を返す |

### CliArgumentParser
| メソッド | 入出力 | 目的 |
|---|---|---|
| `parse(String[] args)` | `-> CliArguments` | 生のコマンドライン引数を解析する |

### LineConverter
| メソッド | 入出力 | 目的 |
|---|---|---|
| コンストラクタ | `(PhysicalNameConverter converter) -> LineConverter` | 変換処理に使用するcoreのファサードを指定する |
| `convert(CliArguments arguments)` | `-> void` | 入力ソースから1行ずつ読み込み、`PhysicalNameConverter`で変換し、出力先へ書き出す |

### CliRunner
| メソッド | 入出力 | 目的 |
|---|---|---|
| `run(ApplicationArguments args)` | `-> void` | Spring Boot `CommandLineRunner`のエントリポイント。`CliArgumentParser`と`LineConverter`を呼び出す |

## webモジュール(`cherry.pnamegen.web`)

### ConvertFormController
| メソッド | 入出力 | 目的 |
|---|---|---|
| `showForm(Model model)` | `-> String`(ビュー名) | フォーム画面(GET)を表示する |
| `handleSubmit(ConvertFormModel form, Model model)` | `-> String`(ビュー名) | 入力された複数行の論理名を変換し(POST)、結果を画面に表示する |

### ConvertFormModel
| メソッド | 入出力 | 目的 |
|---|---|---|
| `inputText()` | `-> String` | 入力された複数行の論理名テキストを保持する |
| `caseStyle()` | `-> CaseStyle` | 選択されたケーススタイルを保持する |
| `delimiter()` | `-> String` | 選択された区切り文字を保持する |
| `resultText()` | `-> String` | 変換結果のテキスト(各行に物理名を追記したもの)を保持する |

### ConvertApiController
| メソッド | 入出力 | 目的 |
|---|---|---|
| `convert(ConvertRequest request)` | `-> ConvertResponse` | `POST /api/convert` を処理し、指定ケースの物理名のみを返す |

### ConvertRequest / ConvertResponse
| メソッド | 入出力 | 目的 |
|---|---|---|
| `ConvertRequest.input()` | `-> String` | 変換対象の論理名 |
| `ConvertRequest.caseStyle()` | `-> String` | 指定されたケーススタイル(リクエストJSON上は`case`) |
| `ConvertResponse.input()` | `-> String` | 変換対象の論理名(エコーバック) |
| `ConvertResponse.output()` | `-> String` | 指定ケースでの物理名 |
