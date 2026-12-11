# PCL: DictionaryHolder

- 対象クラス: `core/src/main/java/cherry/pnamegen/core/lookup/DictionaryHolder.java`
- テストクラス: `core/src/test/java/cherry/pnamegen/core/lookup/DictionaryHolderTest.java`
- モード: JUNIT_TO_MATRIX(全列)
- 概要: 現在有効な`Dictionary`のスナップショットを保持し、明示的な`reload()`呼び出しで辞書を再構築して参照をアトミックに差し替える。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[構築]** |  |  |
| IN | IN-1.1 | └ 単一ソース(`顧客→customer`)で生成 | ◯ | ◯ |
| IN | IN-2 | **[操作]** |  |  |
| IN | IN-2.1 | └ `reload()`せずに`current()`を2回呼び出す | ◯ |  |
| IN | IN-2.2 | └ `current()`取得後に`reload()`し、再度`current()`を呼び出す |  | ◯ |
| OU | OU-1 | **[スナップショット]** |  |  |
| OU | OU-1.1 | └ 2回の`current()`が同一インスタンスを返す(`assertSame`) | ◯ |  |
| OU | OU-1.2 | └ `reload()`前後で異なるインスタンスとなる(`assertNotSame`) |  | ◯ |
| OU | OU-1.3 | └ `reload()`後の辞書で`顧客`を検索すると`customer`が返る |  | ◯ |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `DictionaryHolderTest#currentReturnsSameSnapshotUntilReloaded` — リロードするまで同一スナップショットを返す
- C02: `DictionaryHolderTest#reloadReplacesTheSnapshotWithANewInstance` — `reload()`で新インスタンスに差し替わり、検索可能(連続シナリオ)

## 3. 変換メモ・抜け漏れ/要確認事項
- `reloadReplacesTheSnapshotWithANewInstance`は「取得→reload→再取得→検索」の後段が前段に依存する連続シナリオのため1列(C02)とした。
- 未網羅: ソースの内容が変化した場合に`reload()`後の辞書へ反映されること(テストのソースは固定内容のため、差し替え後の内容変化は検証されていない)。
- 未網羅: `reload()`中にソースの読み込みが失敗した場合の挙動(実装上は例外が伝播し旧スナップショットが維持される)。[要確認: リロード失敗時に旧辞書を維持することを仕様として保証するか]。
- 未網羅: コンストラクタでの`List.copyOf`による防御的コピー(生成後に元リストを変更しても影響しない)、並行アクセス時のアトミック性、構築時に`DictionarySource`が例外を投げた場合の挙動。
