# 業務ロジックモデル(business-logic-model.md) — Unit: cli

## 全体アルゴリズム: CliRunner

```
run(args):
    cliArguments = argumentParser.parse(args)          // BR-cli-1〜BR-cli-6, BR-cli-9, BR-cli-10 を反映して解決済み
    dictionarySources = []
    for path in cliArguments.dictionaryFiles:
        format = detectFormat(path)                     // BR-cli-2
        if format is unknown:
            printError("サポートされない辞書ファイル形式です: " + path)
            exit(1)
        dictionarySources.add(createSource(format, path))

    converter = new PhysicalNameConverter(dictionarySources)   // 1度だけ生成し、再利用する(core側NFR-core-1と整合)
    lineConverter.convert(cliArguments, converter)              // BR-cli-8のエラーハンドリングを含む
```

## CliArgumentParser#parse

```
parse(args):
    inputFiles = []          // 位置引数として集める
    dictionaryFiles = []     // --dictionary の値を集める
    outputFile = empty
    caseStyleToken = empty   // --case の値(未指定なら空のまま)
    delimiter = "\t"         // BR-cli-6のデフォルト

    args を順に走査し、
        "--dictionary" の直後の値を dictionaryFiles に追加
        "--output" の直後の値を outputFile に設定
        "--case" の直後の値を caseStyleToken に設定(BR-cli-4の6値以外はエラー)
        "--delimiter" の直後の値を delimiter に設定
        いずれのオプションでもない引数を inputFiles に追加

    resolvedCaseStyle = caseStyleToken が空でなければ対応するCaseStyleに変換、
                        空なら注入された既定ケーススタイル(application.ymlから解決、BR-cli-5)を使用

    return CliArguments(inputFiles, dictionaryFiles, outputFile, resolvedCaseStyle, delimiter)
```

`CliArgumentParser`は、`application.yml`で構成された既定ケーススタイルの値を、コンストラクタ引数として受け取る(Spring設定への依存はCliRunner側で解決し、CliArgumentParser自体は特定のケーススタイル値を受け取るだけの技術非依存なコンポーネントとする)。

## detectFormat(path)(拡張子判定、BR-cli-2)

```
detectFormat(path):
    if path が ".properties" で終わる: return PROPERTIES
    if path が ".csv" で終わる: return CSV
    if path が ".tsv" で終わる: return TSV
    return UNKNOWN
```

## LineConverter#convert

```
convert(cliArguments, converter):
    try:
        reader = cliArguments.inputFiles が空なら標準入力、そうでなければ指定ファイル群を連結したReader
                 (BR-cli-7: ファイル間の区切りマーカーなし)
        writer = cliArguments.outputFile が指定されていればそのファイル、なければ標準出力

        for line in reader の各行:                       // BR-cli-9: 標準入力はブロックして待機
            physicalName = converter.convert(line, cliArguments.caseStyle)   // BR-cli-10: 空行はcoreがそのまま処理
            writer.writeLine(line + cliArguments.delimiter + physicalName)   // BR-cli-3
    catch (IOException | PhysicalNameConversionException e):
        printError(e.getMessage())                        // BR-cli-8
        exit(1)
```

## エラーメッセージと終了コード(BR-cli-8, BR-cli-11)
すべてのエラー(ファイル不在、不正な拡張子、不正な`--case`値、core由来の変換エラー)は、標準エラー出力へのメッセージ表示と、0以外の終了コードでのプロセス終了という統一的な扱いとする。部分的な出力を行った状態でのエラー終了はしない(入力ファイル・辞書ファイルの検証はストリーム処理開始前に完了させる)。
