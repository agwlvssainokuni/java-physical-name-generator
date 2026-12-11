# core ユニット NFR要件計画(NFR Requirements Plan)

## スコープ
Unit: core の非機能要件を確認し、技術スタックを選定する。

## 該当なし(N/A)と判断したカテゴリ
- **スケーラビリティ要件**: coreはライブラリであり、それ自体がスケールする対象ではない。要件定義書(NFR2)で「小規模」と確定済みのため、追加の質問は行わない。
- **可用性要件**: coreはデプロイされるサービスではなくライブラリであるため、稼働率・DR等は対象外(resiliency-baseline拡張も適用外と決定済み)。
- **ユーザビリティ要件**: coreはUIを持たないため対象外(UIはwebユニットで扱う)。

## タスク

- [x] `nfr-requirements.md` を生成する(非機能要件の確認結果)
- [x] `tech-stack-decisions.md` を生成する(技術スタックの決定事項)

## 確認質問

以下の質問にご回答ください。各質問に A, B, C... の記号で回答し、[Answer]: タグの後に記入してください。該当する選択肢がない場合は最後の「Other」を選び、内容を記述してください。

### パフォーマンス要件

## Question 1: Kuromojiトークナイザの初期化コストへの対応
Kuromojiのトークナイザ初期化(辞書読み込み)には数百ミリ秒〜1秒程度かかることがあります。この初期化コストへの対応方針は?

A) `PhysicalNameConverter`(および内部のKuromojiトークナイザ)はシングルトンとして1度だけ初期化し、以降の呼び出しで再利用することを前提とする(coreはスレッドセーフ性に配慮した設計とする)

B) 呼び出しごとに初期化してもよい(パフォーマンスは重視しない)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### 技術スタック選定

## Question 2: JSpecifyによるnull安全性
null安全性の扱いについて、JSpecify(`@NullMarked`でパッケージ全体を非nullデフォルトとし、`@Nullable`で明示)を採用しますか?

A) はい、JSpecifyを採用する

B) 採用しない(Javadocでのnull契約の記述のみで済ませる)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 3: Javaモジュールシステム(JPMS)の採用
Javaモジュールシステム(JPMS, `module-info.java`)による強いカプセル化を導入しますか?

A) はい、各モジュール(core/cli/web)に`module-info.java`を導入する

B) 導入しない(Gradleのマルチモジュール構成のみで、JPMSは使用しない)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 4: プロパティベーステストフレームワーク
要件定義書(NFR5.2)で候補としていたjqwik(JUnit 5統合)を、正式にPBTフレームワークとして採用しますか?

A) はい、jqwikを採用する

B) 他のフレームワークを希望する

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### セキュリティ要件(security-baseline: SECURITY-10 ソフトウェアサプライチェーン)

## Question 5: 依存ライブラリのバージョン管理・脆弱性スキャン
Kuromoji等の依存ライブラリのバージョン固定・脆弱性スキャンについて、どの程度の対応を行いますか?

A) `build.gradle.kts`でバージョンを固定し、Gradleの依存関係ロック機能(dependency locking)を利用する。脆弱性スキャンツールの導入は今後の課題とする

B) 依存関係ロックに加え、脆弱性スキャンツール(例: OWASP Dependency-Check相当のGradleプラグイン)をビルドに組み込む

C) 特に対応しない

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### 信頼性要件(security-baseline: SECURITY-15 例外処理とフェイルセーフ)

## Question 6: 想定外エラー発生時の扱い
Kuromojiの初期化失敗や、想定外の例外が発生した場合の扱いは?

A) 非チェック例外(RuntimeException)をスローし、呼び出し側(cli/web)が捕捉してハンドリングする

B) coreの中でエラーを吸収し、可能な限り処理を継続する(例: 変換不能な部分は元の文字列のまま返す)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 7: coreモジュールのログ出力
coreモジュール自体がSLF4J等でログ出力を行いますか、それとも一切ログを出さずcli/web側にすべて委ねますか?

A) SLF4Jによる最小限の診断ログ(警告・エラーレベル程度)を出す。実際の出力先(ファイル/コンソール等)はcli/web側の設定に委ねる

B) coreは一切ログを出さない(例外をスローするのみ)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

### 保守性要件

## Question 8: テストカバレッジ計測
JUnit 5 + jqwikに加えて、テストカバレッジ計測ツール(例: JaCoCo)を導入しますか?

A) はい、JaCoCoを導入しカバレッジレポートを生成する

B) 導入しない

X) Other (please describe after [Answer]: tag below)

[Answer]: B
