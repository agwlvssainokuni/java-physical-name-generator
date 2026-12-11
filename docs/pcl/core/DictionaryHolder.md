# PCL: DictionaryHolder

- 対象クラス: `core/src/main/java/cherry/pnamegen/core/lookup/DictionaryHolder.java`
- テストクラス: `core/src/test/java/cherry/pnamegen/core/lookup/DictionaryHolderTest.java`
- モード: JUNIT_TO_MATRIX(C01〜C02)、DIFF_SYNC(C03〜C04を追加)、DIFF_SYNC(C05を追加)
- 概要: 現在有効な`Dictionary`のスナップショットを保持し、明示的な`reload()`呼び出しで辞書を再構築して参照をアトミックに差し替える。

## 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[構築]** |  |  |  |  |  |
| IN | IN-1.1 | └ 単一ソース(`顧客→customer`)で生成 | ◯ | ◯ |  |  |  |
| IN | IN-1.2 | └ 返す内容を後から差し替えられる単一ソース(初期内容`顧客→customer`)で生成 |  |  | ◯ |  |  |
| IN | IN-1.3 | └ フラグで読み込み失敗(`PhysicalNameConversionException`)に切り替えられる単一ソース(正常時`顧客→customer`)で生成 |  |  |  | ◯ |  |
| IN | IN-1.4 | └ 可変リスト(`顧客→customer`のソース1つ)を渡して生成 |  |  |  |  | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |  |
| IN | IN-2.1 | └ `reload()`せずに`current()`を2回呼び出す | ◯ |  |  |  |  |
| IN | IN-2.2 | └ `current()`取得後に`reload()`し、再度`current()`を呼び出す |  | ◯ |  |  |  |
| IN | IN-2.3 | └ ソースの内容を`顧客→client`に変更してから`reload()`し、`current()`を呼び出す |  |  | ◯ |  |  |
| IN | IN-2.4 | └ `current()`取得後、ソースを失敗する状態にして`reload()`し、再度`current()`を呼び出す |  |  |  | ◯ |  |
| IN | IN-2.5 | └ 生成後に、渡したリストの中身を`注文→order`のソースに入れ替えてから`reload()`し、`current()`を呼び出す |  |  |  |  | ◯ |
| OU | OU-1 | **[スナップショット]** |  |  |  |  |  |
| OU | OU-1.1 | └ 2回の`current()`が同一インスタンスを返す(`assertSame`) | ◯ |  |  |  |  |
| OU | OU-1.2 | └ `reload()`前後で異なるインスタンスとなる(`assertNotSame`) |  | ◯ |  |  |  |
| OU | OU-1.3 | └ `reload()`後の辞書で`顧客`を検索すると`customer`が返る |  | ◯ |  |  |  |
| OU | OU-1.4 | └ `reload()`後の辞書で`顧客`を検索すると変更後の`client`が返る |  |  | ◯ |  |  |
| OU | OU-1.5 | └ `顧客`は`customer`が返り、`注文`は空(生成時のソース一覧が維持される) |  |  |  |  | ◯ |
| OU | OU-2 | **[リロード失敗時]** |  |  |  |  |  |
| OU | OU-2.1 | └ `reload()`が`PhysicalNameConversionException`を送出する |  |  |  | ◯ |  |
| OU | OU-2.2 | └ 失敗後の`current()`が失敗前と同一インスタンス(`assertSame`) |  |  |  | ◯ |  |
| OU | OU-2.3 | └ 失敗後の辞書で`顧客`を検索すると`customer`が返る(旧辞書が維持される) |  |  |  | ◯ |  |

## 2. 列（チェック項目）とJUnitテストの対応表
- C01: `DictionaryHolderTest#currentReturnsSameSnapshotUntilReloaded` — リロードするまで同一スナップショットを返す
- C02: `DictionaryHolderTest#reloadReplacesTheSnapshotWithANewInstance` — `reload()`で新インスタンスに差し替わり、検索可能(連続シナリオ)
- C03: `DictionaryHolderTest#reloadReflectsChangedSourceContent` — ソースの内容変更が`reload()`後の辞書に反映される(連続シナリオ)
- C04: `DictionaryHolderTest#failedReloadKeepsThePreviousDictionary` — `reload()`が失敗すると例外を送出し、旧辞書が維持される(連続シナリオ)
- C05: `DictionaryHolderTest#changesToTheGivenSourceListDoNotAffectReload` — 生成後に渡したリストを変更しても`reload()`に影響しない(防御的コピー、連続シナリオ)

## 3. 変換メモ・抜け漏れ/要確認事項
- `reloadReplacesTheSnapshotWithANewInstance`は「取得→reload→再取得→検索」の後段が前段に依存する連続シナリオのため1列(C02)とした。追加したC03(内容変更→reload→検索)・C04(取得→失敗状態に切替→reload失敗→再取得→検索)も同様に連続シナリオとして各1列とした。
- 今回追加したテストで解消: ソースの内容変更の反映(C03)。リロード失敗時に例外が伝播し旧スナップショットが維持されること(C04)がテストで固定されたため、従来の要確認事項(リロード失敗時に旧辞書を維持することを仕様として保証するか)も解消した。
- 今回追加したテストで解消: コンストラクタでの`List.copyOf`による防御的コピー(C05)。
- 未網羅: 構築時に`DictionarySource`が例外を投げた場合の挙動。
- 意図的にテストしない: 並行アクセス時のアトミック性・スレッドセーフ性(`AtomicReference`による参照差し替えで担保しており、単体テストでの再現が不安定になるため)。
- DIFF_SYNC(差分反映): 既存列C01〜C02は番号を維持し、追加2メソッドをC03・C04として追加した。行はIN-1.2・IN-1.3・IN-2.3・IN-2.4・OU-1.4・OU-2(OU-2.1〜OU-2.3)を追加した。
- DIFF_SYNC(差分反映)(2回目): 既存列C01〜C04は番号を維持し、追加1メソッドをC05として追加した(リスト変更→`reload()`→検索の連続シナリオのため1列)。行はIN-1.4・IN-2.5・OU-1.5を追加した。
