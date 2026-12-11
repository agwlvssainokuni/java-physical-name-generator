# 実行計画(Execution Plan)

## 詳細分析サマリー

### 変更のスコープ
- **種別**: Greenfield — 新規プロジェクトであり、既存コードの改変ではない。
- **主な変更内容**: coreライブラリ、CLI、WEB UI、JSON APIから構成される新規Javaシステムを構築する。単一のGradleマルチモジュールリポジトリ(core / cli / web)として提供する。

### 変更影響評価
- **ユーザー向けの変更**: あり — 開発者・運用者向けの新規CLIコマンド、新規WEB UIフォーム、新規JSON APIエンドポイント。
- **構造的な変更**: あり — core/cli/webのマルチモジュール構成をゼロから構築する。
- **データモデルの変更**: 小規模 — 辞書エントリのモデル(日本語、英語、優先順位)。外部プロパティ/CSVファイルで保持し、永続DBは使用しない。
- **APIの変更**: あり — 新規 `POST /api/convert` エンドポイント。
- **非機能要件への影響**: あり — security-baseline拡張がWEB UI/API面に適用され、property-based-testing拡張がcoreの変換ロジックに適用される。

### リスク評価
- **リスクレベル**: Low — 既存利用者のいないGreenfieldプロジェクトであり、本番運用実績もなく、要件は既に十分に明確化されている。
- **ロールバックの複雑さ**: 容易 — 本番稼働中のものがなく、マージ・リリースをしないだけでロールバック可能。
- **テストの複雑さ**: 中程度 — コアアルゴリズム(最長一致法による単語分割、複数候補解決、ローマ字フォールバック、ケース変換)はプロパティベーステストを要する程度の論理的複雑さを持つが、外部連携やステートフルなコンポーネントは存在しない。

## ワークフロー可視化

```mermaid
flowchart TD
    Start(["ユーザー依頼"])

    subgraph INCEPTION["INCEPTIONフェーズ"]
        WD["ワークスペース検出<br/><b>完了</b>"]
        RE["リバースエンジニアリング<br/><b>スキップ</b>"]
        RA["要件分析<br/><b>完了</b>"]
        US["ユーザーストーリー<br/><b>スキップ</b>"]
        WP["ワークフロープランニング<br/><b>進行中</b>"]
        AD["アプリケーション設計<br/><b>実行</b>"]
        UG["ユニット生成<br/><b>実行</b>"]
    end

    subgraph CONSTRUCTION["CONSTRUCTIONフェーズ"]
        FD["機能設計<br/><b>実行</b>"]
        NFRA["非機能要件<br/><b>実行</b>"]
        NFRD["非機能設計<br/><b>実行</b>"]
        ID["インフラ設計<br/><b>スキップ</b>"]
        CG["コード生成<br/><b>実行</b>"]
        BT["ビルド・テスト<br/><b>実行</b>"]
    end

    subgraph OPERATIONS["OPERATIONSフェーズ"]
        OPS["運用<br/><b>プレースホルダー</b>"]
    end

    Start --> WD
    WD --> RA
    RA --> WP
    WP --> AD
    AD --> UG
    UG --> FD
    FD --> NFRA
    NFRA --> NFRD
    NFRD --> ID
    ID --> CG
    CG --> BT
    BT -.-> OPS
    BT --> End(["完了"])

    style WD fill:#4CAF50,stroke:#1B5E20,stroke-width:3px,color:#fff
    style RA fill:#4CAF50,stroke:#1B5E20,stroke-width:3px,color:#fff
    style WP fill:#4CAF50,stroke:#1B5E20,stroke-width:3px,color:#fff
    style CG fill:#4CAF50,stroke:#1B5E20,stroke-width:3px,color:#fff
    style BT fill:#4CAF50,stroke:#1B5E20,stroke-width:3px,color:#fff
    style RE fill:#BDBDBD,stroke:#424242,stroke-width:2px,stroke-dasharray: 5 5,color:#000
    style US fill:#BDBDBD,stroke:#424242,stroke-width:2px,stroke-dasharray: 5 5,color:#000
    style ID fill:#BDBDBD,stroke:#424242,stroke-width:2px,stroke-dasharray: 5 5,color:#000
    style OPS fill:#BDBDBD,stroke:#424242,stroke-width:2px,stroke-dasharray: 5 5,color:#000
    style AD fill:#FFA726,stroke:#E65100,stroke-width:3px,stroke-dasharray: 5 5,color:#000
    style UG fill:#FFA726,stroke:#E65100,stroke-width:3px,stroke-dasharray: 5 5,color:#000
    style FD fill:#FFA726,stroke:#E65100,stroke-width:3px,stroke-dasharray: 5 5,color:#000
    style NFRA fill:#FFA726,stroke:#E65100,stroke-width:3px,stroke-dasharray: 5 5,color:#000
    style NFRD fill:#FFA726,stroke:#E65100,stroke-width:3px,stroke-dasharray: 5 5,color:#000
    style INCEPTION fill:#BBDEFB,stroke:#1565C0,stroke-width:3px,color:#000
    style CONSTRUCTION fill:#C8E6C9,stroke:#2E7D32,stroke-width:3px,color:#000
    style OPERATIONS fill:#FFF59D,stroke:#F57F17,stroke-width:3px,color:#000
    style Start fill:#CE93D8,stroke:#6A1B9A,stroke-width:3px,color:#000
    style End fill:#CE93D8,stroke:#6A1B9A,stroke-width:3px,color:#000

    linkStyle default stroke:#333,stroke-width:2px
```

### テキスト代替表現

```
INCEPTIONフェーズ
- ワークスペース検出: 完了
- リバースエンジニアリング: スキップ(Greenfieldのため)
- 要件分析: 完了
- ユーザーストーリー: スキップ(単一の技術的ペルソナ、要件は既に明確)
- ワークフロープランニング: 進行中(本ステージ)
- アプリケーション設計: 実行
- ユニット生成: 実行

CONSTRUCTIONフェーズ(ユニットごと)
- 機能設計: 実行
- 非機能要件: 実行
- 非機能設計: 実行
- インフラ設計: スキップ
- コード生成: 実行(常時)

ビルド・テスト: 実行(常時、全ユニット完了後)

OPERATIONSフェーズ
- 運用: プレースホルダー
```

## 実行するフェーズ

### INCEPTIONフェーズ
- [x] ワークスペース検出(完了)
- [x] リバースエンジニアリング(スキップ — Greenfieldプロジェクトのため)
- [x] 要件分析(完了)
- [x] ユーザーストーリー(スキップ)
  - **理由**: 単一の技術的ユーザーペルソナ(開発者・運用者)であり、競合するユーザーワークフローもなく、要件分析のQ&Aで既に要件が詳細に明確化されているため。ストーリーで解消すべき受け入れ基準の曖昧さは残っていない。
- [x] ワークフロープランニング(進行中 — 本ドキュメント)
- [ ] アプリケーション設計 — **実行**
  - **理由**: 新規システムであり、新規コンポーネント/サービス(変換エンジン、辞書アクセス、単語分割、ケース整形、ローマ字フォールバック、CLIコマンド、Webコントローラ、APIコントローラ)の定義と、core/cli/webモジュール間の依存関係の整理が必要。
- [ ] ユニット生成 — **実行**
  - **理由**: システムがcore/cli/webの複数Gradleモジュールにまたがり、新規APIエンドポイントと複雑な変換アルゴリズムのロジックを含むため、明確な依存順序(coreを先行)を持つユニット分割が必要。

### CONSTRUCTIONフェーズ
- [ ] 機能設計 — **実行**
  - **理由**: コアの変換ロジック(日本語/英数字混在辞書に対する最長一致法での単語分割、複数候補の解決、ローマ字フォールバック、ケーススタイルの整形)は業務ロジックであり明示的な設計が必要。PBT-01に基づくプロパティの特定も含む。
- [ ] 非機能要件 — **実行**
  - **理由**: security-baseline拡張が有効であり(WEB/API面の入力検証、HTTPセキュリティヘッダ、エラーハンドリング)、property-based-testing拡張はこのステージでのフレームワークの正式選定(PBT-09)を要求するため。
- [ ] 非機能設計 — **実行**
  - **理由**: 非機能要件ステージに続き、選定したセキュリティ・PBTパターンを設計に組み込む(例: セキュリティヘッダフィルタ、入力検証方式、PBTテスト構造)。
- [ ] インフラ設計 — **スキップ**
  - **理由**: クラウドリソース、デプロイトポロジー、Infrastructure as Codeは対象範囲外。ローカルでビルド・実行可能なJavaアプリケーションであり、特定のインフラターゲットは指定されていない。
- [ ] コード生成 — 実行(常時)
  - **理由**: core/cli/webの3ユニットすべてに対する実装計画とコード生成が必要。
- [ ] ビルド・テスト — 実行(常時)
  - **理由**: 全モジュールに対するビルド・ユニットテスト/プロパティベーステスト・検証が必要。

### OPERATIONSフェーズ
- [ ] 運用 — プレースホルダー
  - **理由**: 将来のデプロイ・監視ワークフロー用。AI-DLCではまだ定義されていない。

## ユニット分割プレビュー(ユニット生成ステージで正式化)
- **Unit 1 — core**: 辞書の読み込み、最長一致法による単語分割、複数候補の解決、ローマ字フォールバック、ケーススタイルの整形。他ユニットへの依存なし。
- **Unit 2 — cli**: `core` をラップするSpring Boot製CLI。Unit 1に依存。
- **Unit 3 — web**: `core` をラップするSpring Boot製WEB UI(Thymeleaf)+ JSON API。Unit 1に依存。

Unit 2とUnit 3は互いに依存しないため、Unit 1完了後は並行して開発可能。

## 見積り
- **残りフェーズ数**: INCEPTIONフェーズ残り2ステージ(アプリケーション設計、ユニット生成)+ CONSTRUCTIONフェーズのユニットごとループ(機能設計、非機能要件、非機能設計、コード生成をそれぞれ3ユニット分)+ ビルド・テスト。
- **所要期間の見積り**: 具体的なカレンダー見積りは設けない。AI-DLCの各ステージは承認が得られ次第、順次進行する。

## 成功基準
- **主目的**: `aidlc-docs/inception/requirements/requirements.md` に基づき、Java 25 / Gradleマルチモジュール構成で、ライブラリ・CLI・WEB UI・JSON APIを通じて日本語論理名を物理名に変換できる、動作するシステムを構築する。
- **主要成果物**: `core` ライブラリjar、`cli` 実行可能アプリケーション、`web` Spring Bootアプリケーション(UI + API)、外部辞書ファイル、ユニットテスト+プロパティベーステスト、ビルド・テスト手順書。
- **品質ゲート**: 機能要件(FR1〜FR5)がすべて実装されていること、適用対象のsecurity-baselineルールが準拠済みまたはN/Aとして文書化されていること、コアロジックで特定したプロパティに対するプロパティベーステストが揃っていること、ビルド・テスト手順が問題なく実行できること。
