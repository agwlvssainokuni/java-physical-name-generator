# Requirements Verification Questions

これまでのディスカッションで大枠は固まりましたが、要件定義書を作成する前に、以下の点を確認させてください。各質問に A, B, C... の記号で回答し、[Answer]: タグの後に記入してください。該当する選択肢がない場合は最後の「Other」を選び、内容を記述してください。

## Question 1: セキュリティ拡張の適用
セキュリティ拡張ルール(SECURITY)をこのプロジェクトに適用しますか？

A) はい — すべてのSECURITYルールをブロッキング制約として適用する(本番運用を想定するアプリケーションに推奨)

B) いいえ — すべてのSECURITYルールをスキップする(PoC、プロトタイプ、実験的プロジェクトに適する)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 2: レジリエンシー拡張の適用
レジリエンシーベースライン(信頼性・可用性・回復性に関するAWS Well-Architected由来のベストプラクティス)をこのプロジェクトに適用しますか？

A) はい — 設計時のベストプラクティスとして適用する(ビジネスクリティカルなワークロードに推奨)

B) いいえ — スキップする(PoC、プロトタイプ、迅速な反復開発を優先するプロジェクトに適する)

X) Other (please describe after [Answer]: tag below)

[Answer]: B

## Question 3: プロパティベーステスト拡張の適用
プロパティベーステスト(PBT)ルールをこのプロジェクトに適用しますか？

A) はい — すべてのPBTルールをブロッキング制約として適用する(業務ロジック、データ変換、シリアライズ処理などがあるプロジェクトに推奨。本プロジェクトの名前変換ロジックはこれに該当し得ます)

B) 部分適用 — 純粋関数とシリアライズの往復変換のみに適用する

C) いいえ — スキップする(単純なCRUDアプリ、UIのみのプロジェクトなどに適する)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 4: 対象Javaバージョン
このプロジェクトで対象とするJavaのバージョンはどれですか？

A) Java 17 (LTS)

B) Java 21 (LTS)

C) Java 11 (LTS)

X) Other (please describe after [Answer]: tag below)

[Answer]: X (Java 25 LTS)

## Question 5: 1つの日本語単語に複数の英訳候補がある場合の解決方法
辞書内で1つの日本語単語(例:「名」)に複数の英訳候補(例: name, title)が登録されている場合、どのように解決しますか？

A) 辞書内での優先順位(登録順など)に従い、最初にヒットした候補を採用する

B) 複数候補がある場合はエラーとし、辞書側で一意になるよう利用者に修正を求める

C) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 6: 識別子として不正な生成結果への対応
変換結果が識別子として不正な形(数字始まり、Java予約語と一致、記号を含む等)になった場合、どう扱いますか？

A) そのまま出力する(妥当性チェックは行わない。利用者側の責任とする)

B) 不正な場合はエラーとして扱い、変換を失敗させる

C) 自動的に補正する(例: 数字始まりの場合は先頭にアンダースコア等を付与)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 7: DB物理名としての制約(最大長・予約語)の考慮要否
生成する物理名について、DB製品ごとの識別子長制限(例: Oracleは30/128バイト等)やSQL予約語との衝突を考慮しますか？

A) 考慮しない(単純な文字列変換のみ行う)

B) 考慮する(長さ制限や予約語チェックを機能として持たせる)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 8: 辞書ファイルの文字コード
辞書ファイル(プロパティ/CSV)の文字コードは何を前提としますか？

A) UTF-8

B) システムデフォルト(実行環境依存)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 9: 日本語以外の文字(英数字など)を含む入力の扱い
入力の論理名に、日本語(漢字・ひらがな・カタカナ)以外の文字(半角/全角英数字など)が含まれる場合、どう扱いますか？

A) 英数字部分はそのまま(大文字小文字などのみ正規化して)保持し、日本語部分のみ辞書変換する

B) 英数字を含む入力はサポート対象外とし、エラーにする

X) Other (please describe after [Answer]: tag below)

[Answer]: X (辞書の論理名に英数字を含むことを許容し、辞書との最長一致で照合する。辞書にない英数字はそのまま)

## Question 10: CLIの入出力方法
CLIツールは、入力(論理名の一覧)と出力(物理名を追記した結果)をどのように受け渡しますか？

A) 標準入力(stdin)から読み込み、標準出力(stdout)に書き出す

B) 入力ファイルと出力ファイルをコマンドライン引数で指定する

C) 両方サポートする(ファイル引数が省略された場合は標準入出力を使う)

X) Other (please describe after [Answer]: tag below)

[Answer]: X (入力ファイルはオプション(--input等)ではなく位置引数としてシンプルに並べる、複数可とする。入力ファイルが0件の場合stdinから入力。出力先については requirements-clarification-questions.md で別途確認中)

## Question 11: WEB UI・JSON APIへの認証・アクセス制御
WEB UIおよびJSON APIに、認証やアクセス制御は必要ですか？

A) 不要(社内利用ツール等を想定し、認証なしでよい)

B) 必要(具体的な方式は後続のNFR検討で決定する)

X) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 12: 想定規模(辞書サイズ・バッチ入力行数)
辞書の登録単語数や、CLI/WEBで一度に処理する入力行数について、想定規模はありますか？

A) 小規模(辞書は数百〜数千語程度、バッチは数百行程度を想定。特別なパフォーマンス要件はない)

B) 大規模(辞書は数万語以上、バッチは数万行以上を想定。パフォーマンスを意識した設計が必要)

X) Other (please describe after [Answer]: tag below)

[Answer]: A
