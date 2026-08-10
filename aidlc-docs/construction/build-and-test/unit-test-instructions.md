# ユニットテスト実行手順

## テストの構成
各ユニットのテストは、JUnit 5(例示ベーステスト)とjqwik(プロパティベーステスト、`property-based-testing`拡張の全面適用による)の組み合わせで構成される。

| ユニット | テスト数 | 内訳 |
|---|---|---|
| core | 53 | JUnit5例示ベース + jqwikプロパティベース(辞書読込、単語分割、ローマ字変換、ケース整形、変換ファサード、DictionarySources/CaseStyleTokensユーティリティ) |
| cli | 9 | JUnit5例示ベース(picocli CommandLine経由の統合的なコマンド実行テストを含む) + jqwikプロパティベース(出力行フォーマット不変条件) |
| web | 12 | JUnit5例示ベース(`@SpringBootTest`+`MockMvc`によるフォーム/JSON API/管理者リロードエンドポイントのテスト) + jqwikプロパティベース(出力行フォーマット不変条件) |
| **合計** | **74** | |

## ユニットテストの実行

### 1. 全ユニットテストの実行
```bash
./gradlew test
```

### 2. モジュール単位での実行
```bash
./gradlew :core:test
./gradlew :cli:test
./gradlew :web:test
```

### 3. テスト結果の確認
- **期待結果**: 74件すべて成功、失敗0件。
- **テストレポートの場所**:
  - `core/build/reports/tests/test/index.html`
  - `cli/build/reports/tests/test/index.html`
  - `web/build/reports/tests/test/index.html`
- **テスト結果XML**: `<module>/build/test-results/test/*.xml`(CI連携用)

### 4. テスト失敗時の対応
テストが失敗した場合:
1. 上記HTMLレポート、またはコンソール出力でスタックトレースを確認する。
2. 失敗したテストクラス・メソッドを特定する。
3. コードの問題を修正する(業務ロジックの不具合か、テスト自体の期待値誤りかを切り分ける)。
4. 該当モジュールの `./gradlew :<module>:test` を再実行し、成功するまで繰り返す。

## 補足: jqwikプロパティベーステストについて
- jqwikはJUnit Jupiterとは別のJUnit Platform TestEngineとして動作するため、`@TempDir`等のJUnit Jupiter拡張の解決機構は`@Property`メソッド内で使用できない(本プロジェクトでは手動での一時ディレクトリ管理で対応済み)。
- プロパティベーステストは`core-functional-design/business-logic-model.md`に列挙された「Testable Properties」(単語分割の網羅性、辞書の最長一致最大性、ローマ字変換のASCII限定性、ケース整形のペアオラクル特性など)を検証する。
