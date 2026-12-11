# web ユニット 機能設計計画(Functional Design Plan)

## スコープ
Unit: web(`aidlc-docs/inception/application-design/unit-of-work.md` 参照)。WEB UI(Thymeleafフォーム)とJSON API(`POST /api/convert`)の詳細な業務ロジックを設計する。技術非依存(Thymeleaf/Spring MVCの具体的な実装詳細はNFR段階以降で扱う)。

対応する機能要件: FR4(WEB UI)、FR5(JSON API)

## 設計時の気づき
cliユニットのFunctional Design時と同様の懸念が、webユニットにもあります。**webは常駐サーバープロセスであり、cliのように毎回`--dictionary`で辞書を指定する形は取れません。** 起動時にどこから辞書ファイルを読み込むかを、本計画で確定する必要があります。

## タスク

- [x] `business-logic-model.md` を生成する(変換フロー、フォーム処理、API処理のロジック)
- [x] `business-rules.md` を生成する(入出力仕様、エラー処理ルール)
- [x] `domain-entities.md` を生成する(フォームモデル、APIリクエスト/レスポンスのドメインモデル)
- [x] `frontend-components.md` を生成する(WEB UIフォーム画面の構造)

## 確認質問

以下の質問にご回答ください。各質問に A, B, C... の記号で回答し、[Answer]: タグの後に記入してください。該当する選択肢がない場合は最後の「Other」を選び、内容を記述してください。

### 業務ロジックのモデリング

## Question 1: 辞書ファイルの入手方法(常駐サーバーとしての設計)
webサーバーは、起動時に辞書ファイルをどこから読み込みますか?

A) `application.yml`のプロパティ(例: `pnamegen.web.dictionary-files`)に外部ファイルパスのリストを指定し、起動時に読み込む(cliの`--dictionary`と同様の発想)

B) webモジュールの`src/main/resources`に同梱したデフォルト辞書ファイルを使う。加えて`application.yml`で外部ファイルを追加指定できるようにする

C) A・Bどちらも提供せず、環境変数や別の方式で指定する

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 2: `PhysicalNameConverter`のライフサイクル
`PhysicalNameConverter`はSpringのシングルトンBeanとして、アプリケーション起動時に1度だけ生成し、以降すべてのリクエストで再利用する、という理解でよいですか?(core側NFR-core-1のシングルトン再利用方針と整合)

A) はい、その理解でよい

B) リクエストごとに生成し直す

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 11: 辞書リロード機能の提供
coreの`PhysicalNameConverter#reload()`を、web経由で呼び出せるようにしますか?(辞書ファイル更新後、サーバー再起動なしで反映するための機能)

A) 提供する(具体的な呼び出し方式はNFR段階で検討。例: Spring Boot Actuatorのカスタムエンドポイント等)

B) 提供しない(反映には再起動が必要)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### フロントエンドコンポーネント

## Question 3: WEB UIフォームの入力項目
フォーム画面の入力項目は、以下の理解でよいですか?
- 論理名(複数行、テキストエリア)
- ケーススタイル(6種から1つ選択、ドロップダウンまたはラジオボタン)
- 区切り文字(テキスト入力、または選択式)

A) はい、その理解でよい

B) 異なる入力項目にしたい

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 4: 結果表示・ダウンロードの方式
変換結果はどのように提示しますか?

A) フォーム送信後、同じ画面に結果を表示する(テキストエリア等)。加えて、その結果をダウンロードするためのボタン/リンクを別途用意する

B) フォーム送信後、画面表示は行わずファイルダウンロード(`Content-Disposition`ヘッダ)として直接返す

C) 画面表示のみ提供し、ダウンロード機能は今回のスコープ外とする

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 6: 区切り文字の既定値(WEB UI)
WEB UIフォームで区切り文字を空欄のまま送信した場合の既定値は?(cliではタブ文字が既定)

A) cliと同じくタブ文字

B) カンマ

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### 業務ルール

## Question 5: 出力行のフォーマット(WEB UI)
WEB UIでの1行の出力も、cliと同様「元の論理名 + 区切り文字 + 物理名」の形式でよいですか?

A) はい、その理解でよい

B) 異なるフォーマットを希望する

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 8: JSON APIの`case`パラメータの表記
JSON APIリクエストの`case`フィールドは、cliの`--case`と同じ表記(`camelCase`, `CamelCase`, `snake_case`, `SNAKE_CASE`, `kebab-case`, `KEBAB-CASE`)にしますか?(システム全体で表記を統一する)

A) はい、統一する

B) 異なる表記にしたい

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### データフロー

## Question 9: 入力の文字数・行数の上限
WEB UI・JSON APIともに、不特定多数からの入力を受け付ける可能性があるため、入力の最大文字数・行数に制限を設けますか?

A) 設ける(具体的な上限値はNFR段階で決定する)

B) 設けない(小規模利用を想定しているため)

X) Other (please describe after [Answer]: tag below)

[Answer]: B

### エラーハンドリング

## Question 7: JSON APIのエラーレスポンス
不正なリクエスト(`input`欠如、不正な`case`値等)に対して、どのようなレスポンスを返しますか?

A) HTTPステータス400(Bad Request)とし、`{"error": "メッセージ"}`形式のJSONボディを返す

B) 異なる形式にしたい

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### 業務シナリオ

## Question 10: 空行の扱い(WEB UI)
WEB UIフォームの入力に空行が含まれる場合、cliのBR-cli-10と同様、coreの`convert("")`の仕様通りそのまま「区切り文字のみ」の行として出力する、という理解でよいですか?

A) はい、その理解でよい

B) 空行はスキップしたい

X) Other (please describe after [Answer]: tag below)

[Answer]: A
