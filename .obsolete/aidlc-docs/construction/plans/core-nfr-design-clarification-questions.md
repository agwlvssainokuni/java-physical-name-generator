# core ユニット NFR設計 確認質問(追加)

Question 5(辞書のライフサイクル)で「B) 実行中の辞書リロード機能が必要」と回答いただきましたが、リロードをどのように起動するかが未確定です。以下の質問にご回答ください。

## Clarification Question 1: 辞書リロードのトリガー方式
辞書の再読み込みは、どのように起動しますか?

A) 呼び出し側(cli/web)が明示的にAPI(例: `Dictionary#reload()` または `PhysicalNameConverter#reload()`)を呼び出すことでリロードする。coreはファイル変更の自動検知は行わない

B) coreが辞書ファイルのタイムスタンプ等を監視し、変更を検知して自動的にリロードする(例: 各`convert`呼び出し時にファイルの更新日時をチェックする)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Clarification Question 2: リロード中の並行呼び出しへの整合性
NFR要件(NFR-core-1)で`PhysicalNameConverter`はシングルトンとして複数スレッドから並行に呼び出される前提です。リロード実行中に他スレッドから`convert`が呼び出された場合の扱いは?

A) リロードはアトミックに行う(新しい`Dictionary`インスタンスを構築してから参照を一括で差し替える。差し替え前の呼び出しは旧辞書で、差し替え後の呼び出しは新辞書で、一貫して処理される)

B) リロード中の動作の一貫性は特に保証しない(実装上都合の良い方法でよい)

X) Other (please describe after [Answer]: tag below)

[Answer]: A
