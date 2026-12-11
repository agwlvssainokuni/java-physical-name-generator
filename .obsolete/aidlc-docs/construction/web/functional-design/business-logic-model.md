# 業務ロジックモデル(business-logic-model.md) — Unit: web

## アプリケーション起動時: 辞書読み込み

```
onApplicationStartup:
    paths = application.yml の pnamegen.web.dictionary-files
    sources = []
    for path in paths:
        format = detectFormat(path)                 // BR-web-1、cliのdetectFormatと同じ規則
        if format is unknown:
            起動失敗(fail-fast、BR-web-2)
        sources.add(createSource(format, path))
    converter = new PhysicalNameConverter(sources)   // Springシングルトンとして保持(BR-web-3)
```

## WEB UI: ConvertFormController

```
GET /convert:
    空のConvertFormModelでフォーム画面を表示する

POST /convert:
    form = リクエストパラメータからConvertFormModelを構築(inputText, caseToken, delimiter)
    resolvedDelimiter = delimiter が空なら"\t"、そうでなければそのまま(BR-web-5)
    caseStyle = resolveCaseStyle(form.caseToken)
    if caseStyle が解決できない:
        form.errorMessage を設定し、フォーム画面を再表示する(BR-web-12)
        return
    lines = form.inputText を改行で分割
    resultLines = []
    for line in lines:
        physicalName = converter.convert(line, caseStyle)      // 空行はcoreがそのまま処理(BR-web-11)
        resultLines.add(line + resolvedDelimiter + physicalName)
    form.resultText = resultLines を改行で結合
    フォーム画面を、resultTextを含めて再表示する

POST /convert/download:
    (POST /convert と同じ入力パラメータ・同じ変換ロジック)
    resultText を Content-Disposition: attachment としてダウンロードレスポンスで返す
    (サーバー側に状態を持たず、同じ入力から都度再計算する。BR-web-7)
```

## JSON API: ConvertApiController

```
POST /api/convert:
    request = リクエストボディをConvertRequestとしてデシリアライズ
    if request.input が欠如、または request.case が欠如/不正な値:
        return 400 Bad Request, ErrorResponse(BR-web-9)
    caseStyle = resolveCaseStyle(request.case)
    output = converter.convert(request.input, caseStyle)
    return 200 OK, ConvertResponse(request.input, output)
```

## resolveCaseStyle(token)

cliの`ConvertCommand.resolveCaseStyle`と同じマッピング規則(BR-web-8):
```
"camelCase"   -> CaseStyle.LOWER_CAMEL_CASE
"CamelCase"   -> CaseStyle.UPPER_CAMEL_CASE
"snake_case"  -> CaseStyle.SNAKE_CASE
"SNAKE_CASE"  -> CaseStyle.SCREAMING_SNAKE_CASE
"kebab-case"  -> CaseStyle.KEBAB_CASE
"KEBAB-CASE"  -> CaseStyle.SCREAMING_KEBAB_CASE
それ以外       -> 解決不可
```

**改訂候補**: `resolveCaseStyle`のロジックがcli/webで重複するため、Code Generation時にcoreへ共通ユーティリティとして追加することを検討する(BR-web-1の辞書形式判定と同様の重複排除の余地)。

## 辞書リロード(BR-web-4)
呼び出し方式(エンドポイントの形式、認可の要否等)は本ステージでは未確定。NFR Requirements/NFR Designで検討する。
