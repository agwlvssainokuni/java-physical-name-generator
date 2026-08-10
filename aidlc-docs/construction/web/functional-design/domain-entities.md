# ドメインエンティティ(domain-entities.md) — Unit: web

## ConvertFormModel(WEB UIフォームの入出力)
| 属性 | 型 | 説明 |
|---|---|---|
| inputText | String | 複数行の論理名(1行1件) |
| caseToken | String | 選択されたケーススタイルのトークン(cliと同じ6種の表記) |
| delimiter | String | 区切り文字(空欄の場合はタブ文字に解決) |
| resultText | String(nullable) | 変換結果(未送信時はnull) |
| errorMessage | String(nullable) | 不正な`caseToken`等のエラーメッセージ(未発生時はnull) |

## ConvertRequest(JSON APIリクエスト)
| 属性 | 型 | 説明 |
|---|---|---|
| input | String | 変換対象の論理名 |
| case | String | ケーススタイルのトークン(cliと同じ表記) |

## ConvertResponse(JSON APIレスポンス、成功時)
| 属性 | 型 | 説明 |
|---|---|---|
| input | String | 変換対象の論理名(エコーバック) |
| output | String | 指定ケースでの物理名 |

## ErrorResponse(JSON APIレスポンス、失敗時)
| 属性 | 型 | 説明 |
|---|---|---|
| error | String | エラーメッセージ |

## エンティティ間の関係

```mermaid
flowchart TD
    FORM["ConvertFormModel(WEB UI)"] -->|caseToken解決| PNC["core: PhysicalNameConverter(Singleton Bean)"]
    REQ["ConvertRequest(JSON API)"] -->|case解決| PNC
    PNC --> RES1["ConvertFormModel.resultText"]
    PNC --> RES2["ConvertResponse"]
    PNC -.->|エラー時| ERR["ErrorResponse"]
```

### テキスト代替表現
```
ConvertFormModel --caseToken解決--> core: PhysicalNameConverter(Singleton Bean) --> resultText
ConvertRequest --case解決--> core: PhysicalNameConverter(Singleton Bean) --> ConvertResponse
不正なcase等の場合 --> ErrorResponse(JSON API) / errorMessage(WEB UI)
```
