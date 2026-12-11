# 業務ルール(business-rules.md) — Unit: web

## BR-web-1: 辞書ファイルの入手方法(Functional Design Q1)
- `application.yml`のプロパティ(`pnamegen.web.dictionary-files`)に、外部辞書ファイルパスのリストを指定する。
- 拡張子で形式を判定する(`.properties`/`.csv`/`.tsv`)。cliの`DictionaryFileFormat`判定ロジックと同じ規則とする。
- **改訂候補**: cliと同一の拡張子判定ロジックを重複実装しないよう、Code Generation時にcoreへ共通のファクトリ(例: `DictionarySources.fromPath(Path): DictionarySource`)を追加し、cli/web双方から利用する形へのリファクタリングを検討する(DRY原則)。

## BR-web-2: 起動時の辞書読み込み失敗(Fail-Fast)
- 設定された辞書ファイルが存在しない、または拡張子がサポート対象外の場合、アプリケーションは起動に失敗する(cliのfail-fast方針と統一)。

## BR-web-3: `PhysicalNameConverter`のライフサイクル(Functional Design Q2)
- SpringのシングルトンBeanとして、アプリケーション起動時に1度だけ生成し、以降すべてのリクエストで再利用する(core側NFR-core-1と整合)。

## BR-web-4: 辞書リロード機能(Functional Design Q11)
- coreの`PhysicalNameConverter#reload()`を、web経由で呼び出せるようにする。具体的な呼び出し方式(エンドポイントの形式・保護方式等)は、後続のNFR Requirements/NFR Designで検討する。

## BR-web-5: WEB UIフォームの入力項目(Functional Design Q3)
- 論理名: 複数行のテキストエリア(1行1件、cliと同じ入力規約)
- ケーススタイル: 6種のトークン(`camelCase`, `CamelCase`, `snake_case`, `SNAKE_CASE`, `kebab-case`, `KEBAB-CASE`)から1つを選択(ドロップダウン等)
- 区切り文字: テキスト入力。空欄の場合はタブ文字に解決する(Functional Design Q6)

## BR-web-6: 出力行のフォーマット(Functional Design Q5)
- 出力の各行は `元の論理名 + 区切り文字 + 物理名` の形式とする(cliのBR-cli-3と統一)。

## BR-web-7: 結果表示・ダウンロード方式(Functional Design Q4)
- フォーム送信後、同じ画面に変換結果を表示する。
- ダウンロードは、画面表示用のPOSTとは別の専用エンドポイントへ、同じ入力(論理名・ケーススタイル・区切り文字)を再送信することで実現する(サーバー側にセッション状態を持たない、ステートレスな設計とする)。

## BR-web-8: JSON APIの`case`パラメータ表記(Functional Design Q8)
- `case`フィールドの値は、cliの`--case`と同じ6種のトークン表記を使用する(システム全体で統一)。

## BR-web-9: JSON APIのエラーレスポンス(Functional Design Q7)
- 不正なリクエスト(`input`欠如、不正な`case`値等)に対しては、HTTPステータス`400 Bad Request`とし、`{"error": "<メッセージ>"}`形式のJSONボディを返す。

## BR-web-10: 入力の文字数・行数制限(Functional Design Q9)
- WEB UI・JSON APIともに、入力の最大文字数・行数の制限は設けない(小規模利用を想定)。

## BR-web-11: 空行の扱い(Functional Design Q10)
- 入力に空行が含まれる場合、coreの`convert("", style)`の仕様(空文字列を返す、core側business-rules.md BR8)通り、そのまま「区切り文字のみ」の行として出力する(cliのBR-cli-10と統一)。

## BR-web-12: WEB UIフォームでの不正な`caseToken`の扱い
- WEB UIで不正な値が送信されることは通常ないが(ドロップダウン等での選択のため)、万一不正な値が送信された場合は、HTTPエラーを返すのではなく、フォーム画面を再表示しエラーメッセージ(`errorMessage`)を表示する(JSON APIとはエラー表現の方式が異なる点に注意)。
