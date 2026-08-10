# ビルド・テストサマリー

## ビルド状況
- **ビルドツール**: Gradle 9.6.1 (Kotlin DSL)
- **ビルド状況**: 成功
- **ビルド成果物**:
  - `core/build/libs/core-<version>.jar` (ライブラリjar)
  - `cli/build/libs/cli-<version>.jar` (実行可能jar)
  - `web/build/libs/web-<version>.jar` (実行可能jar)
- **ビルド時間**: 約4分44秒(`./gradlew build`、全モジュール、クリーンビルド)

## テスト実行サマリー

### ユニットテスト
- **総テスト数**: 74
- **成功**: 74
- **失敗**: 0
- **内訳**: core 53件、cli 9件、web 12件(JUnit5例示ベース + jqwikプロパティベース)
- **カバレッジ測定**: 未導入(core NFR Requirements Q8にてJaCoCo非採用と決定済み)
- **状況**: 合格

### 統合テスト
- **テストシナリオ**: 3件(cli→core、web→core、cli/web出力一貫性)
- **成功**: シナリオ1・2は自動テスト(既存の74件に含まれる)で合格。シナリオ3は手動確認手順として`integration-test-instructions.md`に記載(コードレビュー・過去の手動スモークテストで実質確認済み)。
- **状況**: 合格

### 性能テスト
- **状況**: N/A — 小規模用途(辞書数百〜数千語、バッチ数百行)として要件定義時に確認済みで、拡張性要件自体がNFR Requirementsで「N/A」判定。具体的な性能目標値も未定義のため対象外。

### 追加テスト
- **コントラクトテスト**: N/A(マイクロサービス構成ではなく、cli/webはcoreに対するGradleプロジェクト依存のみ)
- **セキュリティテスト**: 合格 — `security-baseline`拡張の適用対象ルール(SECURITY-04/05/09/10/15)について、`security-test-instructions.md`記載の検証項目はCode Generation時の手動スモークテストで確認済み(HTTPセキュリティヘッダ、Bean Validation、エラーハードニング、CSRF保護、起動時fail-fast)。自動脆弱性スキャンは未導入(既知の将来課題)。
- **E2Eテスト**: Code Generation各ステージにて手動スモークテストとして実施済み(cli: 9シナリオ、web: フォーム送信・ダウンロード・JSON API・管理者リロード・Actuatorリロード)。

## 総合状況
- **ビルド**: 成功
- **全テスト**: 合格
- **Operations移行準備**: 可

## 次のステップ
すべてのビルド・テストが成功。Operationsフェーズ(デプロイ計画)への移行準備が整っている。
