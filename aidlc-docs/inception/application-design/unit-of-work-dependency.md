# ユニット依存関係マトリクス(unit-of-work-dependency.md)

| ユニット | 依存先ユニット | 連携方式 | 備考 |
|---|---|---|---|
| core | なし | - | 最も基盤となるユニット。他ユニットに依存しない |
| cli | core | Gradleプロジェクト間依存(`implementation(project(":core"))`) | `PhysicalNameConverter`をインプロセスで直接呼び出す |
| web | core | Gradleプロジェクト間依存(`implementation(project(":core"))`) | `PhysicalNameConverter`をインプロセスで直接呼び出す |

cli と web は互いに依存しない。

## 依存グラフ

```mermaid
flowchart TD
    CORE["core"]
    CLI["cli"]
    WEB["web"]

    CLI --> CORE
    WEB --> CORE
```

### テキスト代替表現
```
cli --> core
web --> core
(cli と web の間に依存関係はない)
```

## 開発順序への示唆

coreに依存しない開発順序は成立しないため、Unit 1(core)を先に完成させる必要がある。Unit 2(cli)とUnit 3(web)は互いに独立しているため、coreが完成すればどちらを先に進めても、あるいは並行に進めても問題ない。本プロジェクトは単一開発セッションのため、core → cli → web の順で進める(unit-of-work.md参照)。
