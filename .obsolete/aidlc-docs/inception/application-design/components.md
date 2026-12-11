# コンポーネント定義(components.md)

ベースパッケージ: `cherry.pnamegen`

設計方針: coreモジュール内の変換ロジックは責務ごとに個別のコンポーネントへ分割する(Application Design Q1=A)。辞書ローダーは共通インターフェースで抽象化する(Q6=A)。ケース変換は単一のフォーマッタークラス+Enumで実装する(Q7=A)。

## coreモジュール(`cherry.pnamegen.core`)

### DictionaryEntry
- **目的**: 辞書の1エントリを表す値オブジェクト
- **責務**: 見出し語(日本語または英数字)、対応する物理名用の英語表記、辞書内での優先順位を保持する

### DictionarySource(インターフェース)
- **目的**: 辞書エントリ群を読み込むための抽象
- **責務**: 具体的な永続化形式(プロパティファイル/CSV等)を隠蔽し、`DictionaryEntry`のリストを返す

### PropertiesDictionarySource
- **目的**: `DictionarySource`のプロパティファイル実装
- **責務**: UTF-8のプロパティファイルから`DictionaryEntry`群を読み込む

### CsvDictionarySource
- **目的**: `DictionarySource`のCSV実装
- **責務**: UTF-8のCSVファイルから`DictionaryEntry`群を読み込む

### TsvDictionarySource
- **目的**: `DictionarySource`のTSV実装
- **責務**: UTF-8のTSVファイルから`DictionaryEntry`群を読み込む(cliユニットFunctional Designでの追加要望により、Code Generation完了後に追加)

### Dictionary
- **目的**: 読み込み済み辞書エントリの検索を提供するコンポーネント
- **責務**: 1つ以上の`DictionarySource`から読み込んだ`DictionaryEntry`群を保持し、指定位置から始まる最長一致検索、および複数候補時の優先順位に基づく解決を提供する

### WordSegmenter
- **目的**: 入力文字列の単語分割
- **責務**: `Dictionary`に対する最長一致法で入力文字列をSegment列に分割する。各Segmentは辞書ヒットの有無と、対象文字種(日本語/英数字)の情報を持つ

### RomajiConverter
- **目的**: 未知の日本語断片のローマ字変換
- **責務**: 辞書に存在しない日本語(漢字・ひらがな・カタカナ)の断片をローマ字表記に変換する

### TranslationResolver
- **目的**: Segment列を英単語列へ変換する
- **責務**: 辞書ヒットしたSegmentはその英訳を、辞書にない日本語のSegmentは`RomajiConverter`によるローマ字を、辞書にない英数字のSegmentはそのままの文字列を採用し、英単語列を組み立てる

### CaseStyle(列挙型)
- **目的**: 出力する物理名のケーススタイルを表現する
- **責務**: camelCase, CamelCase, snake_case, SNAKE_CASE, kebab-case, KEBAB-CASEの6種を列挙する

### CaseFormatter
- **目的**: 英単語列を指定ケーススタイルの物理名文字列に整形する
- **責務**: 英単語列と`CaseStyle`を受け取り、対応する区切り文字・大文字小文字規則で物理名文字列を組み立てる

### PhysicalNameConverter(公開ファサード)
- **目的**: coreモジュールの唯一の公開API
- **責務**: `WordSegmenter` → `TranslationResolver` → `CaseFormatter`の一連の処理をオーケストレーションし、日本語論理名から物理名への変換を提供する。cli・webはこのコンポーネントのみを利用する(Application Design Q3=A, Q4=A)

## cliモジュール(`cherry.pnamegen.cli`)

### CliArguments
- **目的**: コマンドライン引数の解析結果を保持する値オブジェクト
- **責務**: 入力ファイル群(位置引数、複数可)、出力先(`--output`、省略可)、ケーススタイル、区切り文字を保持する

### CliArgumentParser
- **目的**: 生のコマンドライン引数の解析
- **責務**: `String[]`の引数から`CliArguments`を構築する

### LineConverter
- **目的**: 行単位の変換処理
- **責務**: 入力ソース(指定ファイル群、またはstdin)から1行ずつ論理名を読み込み、`PhysicalNameConverter`を呼び出して物理名を追記し、区切り文字で結合した結果を出力先(指定ファイルまたはstdout)に書き出す

### CliRunner
- **目的**: CLIのエントリポイント
- **責務**: Spring Bootの`CommandLineRunner`として起動し、`CliArgumentParser`と`LineConverter`を用いてCLI全体の処理を実行する

## webモジュール(`cherry.pnamegen.web`)

### ConvertFormController
- **目的**: WEB UIのフォーム画面
- **責務**: フォーム画面の表示(GET)と、複数行の論理名入力の変換処理・結果表示(POST)を担当する

### ConvertFormModel
- **目的**: WEB UIフォームの入出力を保持するビューモデル
- **責務**: 入力テキスト、選択されたケーススタイル・区切り文字、変換結果テキストを保持する

### ConvertApiController
- **目的**: JSON API(`POST /api/convert`)の提供
- **責務**: リクエストを受け取り、`PhysicalNameConverter`を呼び出して指定ケースの物理名のみを返す

### ConvertRequest / ConvertResponse
- **目的**: JSON APIのリクエスト/レスポンスDTO
- **責務**: `ConvertRequest`は`input`と`case`を保持し、`ConvertResponse`は`input`と`output`を保持する

**注記**: セキュリティヘッダ設定等、security-baseline拡張に関連するNFR対応コンポーネント(例: セキュリティヘッダを付与するフィルタ/インターセプタ)は、後続の非機能設計(NFR Design)ステージで詳細化する。
