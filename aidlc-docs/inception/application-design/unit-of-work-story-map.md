# 機能要件とユニットの対応表(unit-of-work-story-map.md)

**注記**: 本プロジェクトはUser Storiesステージをスキップしているため、通常のストーリー対応表の代わりに、`aidlc-docs/inception/requirements/requirements.md` の機能要件(FR1〜FR5)を各ユニットに対応付ける。

| 機能要件 | 内容 | 対応ユニット |
|---|---|---|
| FR1: 論理名変換コアロジック | 最長一致法での単語分割、複数候補解決、ローマ字フォールバック、ケース整形 | core |
| FR2: 辞書 | プロパティ/CSV外部ファイルによる日本語↔英語辞書 | core |
| FR3: CLI | 入力ファイル/stdinからの読み込み、`--output`/stdoutへの出力、区切り文字・ケーススタイル指定 | cli |
| FR4: WEB UI | Thymeleafフォーム画面での複数行入力・変換・結果表示 | web |
| FR5: JSON API | `POST /api/convert` エンドポイント | web |

## 未割り当ての機能要件

なし。FR1〜FR5すべていずれかのユニットに割り当て済み。

## 非機能要件の対応(参考)

| 非機能要件 | 内容 | 主な対応ユニット |
|---|---|---|
| NFR3(security-baseline) | WEB UI/APIへの入力検証・セキュリティヘッダ等 | web(一部core: 入力サイズ制約など) |
| NFR5(property-based-testing) | 単語分割・ケース変換・ローマ字フォールバックのプロパティテスト | core(主対象)。cli/webは該当ロジックが薄いため対象外の可能性が高く、各ユニットのFunctional Designで確定する |

非機能要件のユニットごとの適用可否は、後続のNFR Requirements/NFR Design(ユニットごと)で正式に決定する。
