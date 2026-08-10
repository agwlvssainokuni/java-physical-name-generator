# 業務ルール(business-rules.md) — Unit: cli

## BR-cli-1: 辞書ファイルの指定(Functional Design Q1)
- `--dictionary <path>` オプションを繰り返し指定することで、複数の辞書ファイルを指定する。
- `--dictionary` は必須ではない。0件の場合、coreは空の辞書として動作する(すべての日本語はローマ字フォールバック、すべての英数字はパススルーとなる)。
- 複数指定した場合の優先順位は、指定順(先に指定した`--dictionary`ほど優先)とする。coreの`Dictionary`はソースの指定順を優先順位として扱う(core側 business-rules.md BR1と整合)。

## BR-cli-2: 辞書ファイルの形式判定(Functional Design Q2)
- 拡張子で形式を判定する: `.properties` → プロパティ形式、`.csv` → CSV形式、`.tsv` → TSV形式。
- **改訂**: 当初はプロパティ/CSVの2形式のみを想定していたが、cliユニットのFunctional Designで TSV形式への対応が追加要望された。coreに`TsvDictionarySource`を新設し、対応した(2026-08-10改訂)。
- 上記3種以外の拡張子が指定された場合、起動時にエラーとし、標準エラー出力にサポートされる拡張子の一覧を示した上で、0以外の終了コードでプロセスを終了する(変換処理は一切開始しない)。

## BR-cli-3: 出力行のフォーマット(Functional Design Q3)
- 出力の各行は `元の論理名 + 区切り文字 + 物理名` の形式とする(2カラムのみ。それ以上のカラムは持たない)。

## BR-cli-4: `--case`オプションの値(Functional Design Q4)
- `--case`オプションは、要件定義書の表記に合わせた文字列(`camelCase`, `CamelCase`, `snake_case`, `SNAKE_CASE`, `kebab-case`, `KEBAB-CASE`)のいずれかを受け付ける。
- 上記6種以外の値が指定された場合、起動時にエラーとし、有効な値の一覧を示した上で、0以外の終了コードでプロセスを終了する。

## BR-cli-5: `--case`オプションの既定値(Functional Design Q6)
- `--case`は必須ではない。省略された場合は、Spring Bootの設定プロパティ(`application.yml`の`pnamegen.cli.default-case-style`)で構成された既定のケーススタイルを使用する。
- `application.yml`には、`pnamegen.cli.default-case-style: camelCase` をアプリケーション組み込みの既定値として設定しておく(利用者が`application.yml`を上書きしない限り、常に有効な既定値が存在する)。

## BR-cli-6: `--delimiter`オプションの既定値(Functional Design Q5)
- `--delimiter`は必須ではない。省略された場合はタブ文字(`\t`)を使用する。

## BR-cli-7: 複数入力ファイルの扱い(Functional Design Q7)
- 複数の入力ファイルが指定された場合、指定順に連結した1つの行ストリームとして扱う。ファイル間の区切りマーカーは挿入しない。

## BR-cli-8: エラーハンドリング(Functional Design Q8)
- 指定した入力ファイル、辞書ファイルのいずれかが存在しない場合、標準エラー出力にエラーメッセージ(対象ファイルパスを含む)を表示し、0以外の終了コードでプロセスを終了する。変換処理は一切開始しない(部分的な出力は行わない)。
- coreから`PhysicalNameConversionException`がスローされた場合も同様に、標準エラー出力にメッセージを表示し、0以外の終了コードで終了する。

## BR-cli-9: 入力なし時の挙動(Functional Design Q9)
- 入力ファイルが1つも指定されない場合、標準的なUnixコマンドと同様にstdinから読み込む。stdinにデータが来るまでブロックして待機し、特別なTTY検出やタイムアウトは行わない。

## BR-cli-10: 空行の扱い(Functional Design Q10)
- 入力に空行(論理名が空文字列の行)が含まれる場合、coreの`convert("", style)`は空文字列を返す仕様(core側 business-rules.md BR8)のため、出力行はその行そのまま「区切り文字のみ」(前後とも空)となる。特別なスキップ処理は行わない。

## BR-cli-11: 終了コード
- 正常終了時は終了コード`0`。
- 入力ファイル・辞書ファイルの不在、不正な`--case`値、不正な辞書ファイル拡張子、coreからの変換エラーなど、いずれかのエラーが発生した場合は`0`以外の終了コードを返す。
