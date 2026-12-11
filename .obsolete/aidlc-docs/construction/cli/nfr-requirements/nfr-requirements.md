# NFR要件(nfr-requirements.md) — Unit: cli

## 対象外(N/A)と判断したカテゴリ
| カテゴリ | 判断 | 理由 |
|---|---|---|
| スケーラビリティ | N/A | 実行の都度起動・終了するバッチ的なコマンド。要件定義書NFR2で「小規模」と確定済み |
| 可用性 | N/A | 常駐サービスではない。resiliency-baseline拡張も適用外 |

## 標準出力の汚染防止(重要な実装上の制約)

### NFR-cli-1: Spring Boot起動時の出力抑制
Spring Bootの既定のバナー表示・INFOログはすべて標準出力(stdout)に出力されるため、対策しない場合CLIの変換結果(1行1件、パイプ処理やリダイレクトを前提とする)に混入してしまう。以下の対策を行う:
- `spring.main.banner-mode=off` によりバナー表示を無効化する
- Logbackの`ConsoleAppender`設定で出力先を`System.err`に変更し(`<target>System.err</target>`)、フレームワークのログはすべて標準エラー出力に出す
- これにより、標準出力にはCLIが意図的に書き出す変換結果の行のみが出力される

## 技術スタック選定

### NFR-cli-2: コマンドライン引数解析ライブラリ
picocli(`picocli-spring-boot-starter`)を採用する。オプション定義・型変換・検証・`--help`/`-h`の自動生成が可能で、Spring Bootとの統合実績も豊富なため。

### NFR-cli-3: `--help`・`--version`オプション
提供する。picocli採用により`--help`/`-h`は自動生成される。

## 信頼性要件

### NFR-cli-4: プロパティベーステスト(PBT)の適用範囲
限定的に適用する。対象は以下のような、ランダム化して検証する価値のある不変条件に限る:
- `--case`の6種のトークンすべてが、対応する`CaseStyle`に正しく解決されること
- 任意の入力行に対して、出力行が`元の行 + 区切り文字 + 物理名`の形式になっていること

引数解析全体や実際のファイルI/Oのような手続き的な処理は、JUnit5の例示ベーステストで扱う(PBT-10: 例示ベーステストとの補完関係)。

### NFR-cli-5: 変換エラー発生時のログ記録
`PhysicalNameConversionException`等のエラー発生時、標準エラー出力へのユーザー向けメッセージ表示に加え、SLF4Jでスタックトレースを含む詳細ログ(ERRORレベル)も出力する。

## security-baselineルールの適用状況サマリー
| ルール | 適用状況 | 備考 |
|---|---|---|
| SECURITY-01〜02, 04, 06〜08, 12, 14 | N/A | ネットワーク公開・データストア・認証機構を持たないコマンドラインツールのため |
| SECURITY-03(アプリケーションログ) | 適用 | NFR-cli-5参照 |
| SECURITY-05(入力検証) | 適用 | cli functional-design BR-cli-2/BR-cli-4(拡張子・`--case`値の検証)で対応済み |
| SECURITY-09(ハードニング) | 適用 | エラーメッセージにスタックトレースを含めない(ユーザー向け出力とログ出力を分離、NFR-cli-5) |
| SECURITY-10(ソフトウェアサプライチェーン) | 適用 | coreと同様、`io.spring.dependency-management`によるバージョン一元管理(プロジェクト全体の方針) |
| SECURITY-11(セキュアデザイン) | N/A | 認証等のセキュリティクリティカルなロジックを含まない |
| SECURITY-13(データ完全性) | N/A | 外部からのデシリアライズを行わない |
| SECURITY-15(例外処理とフェイルセーフ) | 適用 | cli functional-design BR-cli-8(fail-fast、部分出力なし)で対応済み |
