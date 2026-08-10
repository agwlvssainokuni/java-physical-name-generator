# ビルド手順

## 前提条件
- **ビルドツール**: Gradle 9.6.1 (Gradle Wrapper同梱、`./gradlew`を使用)
- **JDK**: Java 25 (LTS)。`java -version` で確認。
- **依存関係**: すべてGradleが自動解決(Maven Central経由)。手動インストール不要。
- **環境変数**: 不要。
- **システム要件**: 特別なメモリ・ディスク要件なし(小規模プロジェクト)。

## ビルド手順

### 1. 依存関係の解決
Gradle Wrapperがビルド実行時に自動的に依存関係を解決するため、個別のインストール手順は不要。

```bash
./gradlew dependencies
```

### 2. 環境構成
特別な環境構成は不要。プロジェクトルートで直接ビルド可能。

### 3. 全ユニットのビルド
```bash
./gradlew build
```

このコマンドは以下を実行する:
- `core` (ライブラリ): コンパイル、テスト実行、jar生成
- `cli` (Spring Bootアプリ): コンパイル、テスト実行、実行可能jar(`bootJar`)生成
- `web` (Spring Bootアプリ): コンパイル、テスト実行、実行可能jar(`bootJar`)生成

### 4. ビルド成功の確認
- **期待される出力**: `BUILD SUCCESSFUL in Xs` (末尾)
- **ビルド成果物**:
  - `core/build/libs/core-<version>.jar` (ライブラリjar)
  - `cli/build/libs/cli-<version>.jar` (実行可能jar、Spring Boot fat jar)
  - `web/build/libs/web-<version>.jar` (実行可能jar、Spring Boot fat jar)
- **許容される警告**:
  - `OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended` — JPMSモジュールパス指定に起因する既知の無害な警告。動作に影響しない。
  - `Consider enabling configuration cache to speed up this build` — Gradleの最適化提案。無視して良い。

### 5. モジュール単体のビルド(必要に応じて)
```bash
./gradlew :core:build
./gradlew :cli:build
./gradlew :web:build
```

## トラブルシューティング

### ビルドが依存関係エラーで失敗する
- **原因**: ネットワーク接続不良、またはMaven Centralへのアクセス不可。
- **対処**: ネットワーク接続を確認し、再実行する。プロキシ環境下では`gradle.properties`にプロキシ設定を追加する。

### ビルドがコンパイルエラーで失敗する
- **原因**: JDKバージョン不一致(Java 25未満を使用している可能性)。
- **対処**: `java -version`でJava 25であることを確認する。`JAVA_HOME`が正しいJDKを指しているか確認する。

### JPMSモジュールパス関連の警告・エラー
- **原因**: kuromoji等、モジュール記述子を持たない自動モジュールがGradleのモジュールパス自動推論から除外される。
- **対処**: 各モジュールの`build.gradle.kts`で`compileJava`タスクに`--module-path`を明示指定する回避策を導入済み。追加対応は不要。
