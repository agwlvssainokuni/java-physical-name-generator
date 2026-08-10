# 統合テスト手順

## 目的
`core`(変換ロジック)と、それを利用する`cli`/`web`の間の連携が正しく機能することを確認する。本プロジェクトは外部サービス(DB、メッセージキュー等)に依存しないため、統合テストの対象は「ユニット間(core↔cli、core↔web)の連携」に限定される。

## テストシナリオ

### シナリオ1: cli → core 統合
- **説明**: `ConvertCommand`(picocli)が実際の`PhysicalNameConverter`(core)を用いて、辞書ファイルの読込からケース変換までを正しく実行できることを確認する。
- **セットアップ**: 不要(モックを使わず実際のcoreクラスを使用)。
- **テスト内容**: `cli/src/test/java/cherry/pnamegen/cli/ConvertCommandTest.java`が、picocliの`CommandLine`経由で実際にコマンドを実行し、一時ファイルに書き出した辞書・入力ファイルを使って変換結果を検証する。
- **期待結果**: `./gradlew :cli:test`実行時にこのテストが成功する(既存の9件のcliテストに含まれる)。
- **クリーンアップ**: テストコード内で一時ファイルを自動削除。

### シナリオ2: web → core 統合
- **説明**: Spring Bootアプリケーションコンテキスト全体(`WebDictionaryConfig`が生成する`PhysicalNameConverter` Bean含む)を起動し、フォームコントローラ・JSON APIコントローラ・管理者リロードエンドポイントが実際のcoreロジックと正しく連携することを確認する。
- **セットアップ**: 不要(`@SpringBootTest`がテスト用の実アプリケーションコンテキストを自動起動)。
- **テスト内容**: `web/src/test/java/cherry/pnamegen/web/`配下の`ConvertFormControllerTest`、`ConvertApiControllerTest`、`AdminReloadControllerTest`が、`MockMvc`経由で実際のHTTPリクエスト/レスポンスサイクルを検証する。
- **期待結果**: `./gradlew :web:test`実行時にこれらのテストが成功する(既存の12件のwebテストに含まれる)。
- **クリーンアップ**: 不要(テストごとにアプリケーションコンテキストが独立)。

### シナリオ3: cli/web間の変換結果一貫性(手動確認)
- **説明**: 同一の辞書・同一の論理名・同一のケーススタイルを指定した場合、cli経由とweb API経由で同じ物理名が出力されることを確認する(両者とも内部的に同じ`PhysicalNameConverter`/`DictionarySources`/`CaseStyleTokens`を使用しているため一致するはず)。
- **セットアップ**:
  ```bash
  ./gradlew build
  # 共通の辞書ファイルを用意(例: sample-dict.properties に 顧客名=customer を1行追加)
  ```
- **テスト手順**:
  1. cli経由: `echo "顧客名" | java -jar cli/build/libs/cli-<version>.jar sample-dict.properties --case camelCase`
  2. web経由: `java -jar web/build/libs/web-<version>.jar` を起動し(`pnamegen.web.dictionary-files`にsample-dict.propertiesを設定)、`curl -X POST http://localhost:8080/api/convert -H "Content-Type: application/json" -d '{"input":"顧客名","case":"camelCase"}'`
  3. 両者の出力(`customerName`)が一致することを目視確認する。
- **期待結果**: cli出力とAPI応答の`output`フィールドが完全一致する。
- **クリーンアップ**: webプロセスを停止する(Ctrl+C)。

## 統合テスト環境のセットアップ
外部サービス(データベース、メッセージキュー、docker-compose等)は不要。上記シナリオ1・2はGradleテストタスクの一部として自動実行され、シナリオ3のみ手動確認となる。

## 統合テストの実行

### 1. 統合テストスイートの実行
シナリオ1・2は通常のテストタスクに含まれる:
```bash
./gradlew test
```

### 2. サービス間連携の確認
- **対象シナリオ**: 上記シナリオ1〜3
- **期待結果**: シナリオ1・2は自動テストとして成功、シナリオ3は手動確認で出力一致
- **ログの場所**: `<module>/build/reports/tests/test/index.html`(自動テスト分)

### 3. クリーンアップ
```bash
./gradlew clean
```
