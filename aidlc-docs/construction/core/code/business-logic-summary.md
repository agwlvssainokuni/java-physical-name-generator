# 業務ロジックサマリー(business-logic-summary.md) — Unit: core

## 生成したアプリケーションコード

### プロジェクト構造(リポジトリ全体)
- `settings.gradle.kts`, `build.gradle.kts`(ルート、`io.spring.dependency-management`によるバージョン一元管理)
- `core/build.gradle.kts`(JPMS対応。自動モジュール名を持たないKuromoji jarをコンパイル時のmodule-pathへ明示的に含めるカスタマイズを含む)
- Gradle Wrapper(9.6.1)

### cherry.pnamegen.core(公開パッケージ、JPMSでexports)
- `CaseStyle`(enum、6種のケーススタイル)
- `PhysicalNameConversionException`(専用の非チェック例外)
- `PhysicalNameConverter`(公開ファサード。`convert(String, CaseStyle)`, `reload()`)

### cherry.pnamegen.core.dictionary(公開パッケージ、JPMSでexports)
`PhysicalNameConverter`の公開コンストラクタが`List<DictionarySource>`を引数に取るため、利用者が
`DictionarySource`実装を参照できるよう、このパッケージ全体をexportsしている(レビュー指摘により
当初計画から改訂)。`DictionaryIndex`のみpackage-privateのため、export後も外部から不可視のまま。
- `DictionaryEntry`(record)
- `DictionarySource`(インターフェース)
- `PropertiesDictionarySource` / `CsvDictionarySource` / `TsvDictionarySource`(行順を優先順位として保持する独自パーサ、UTF-8。`TsvDictionarySource`はcliユニットFunctional Designでの追加要望によりcore Code Generation完了後に追加)
- `DictionaryIndex`(package-private。Trie木による最長一致検索、大文字小文字・全角半角を無視した正規化比較)
- `Dictionary`(イミュータブル、SLF4Jで構築時にエントリ数をログ出力)
- `DictionaryHolder`(`AtomicReference`によるアトミックなリロード)

### cherry.pnamegen.core.segment(非公開)
- `Segment`(record)
- `WordSegmenter`(最長一致法。未一致部分は文字種(日本語/それ以外)ごとにグルーピング)

### cherry.pnamegen.core.translate(非公開)
- `RomajiConverter`(Kuromojiによる形態素解析+ヘボン式ローマ字変換表`KanaRomajiTable`)
- `TranslationResolver`(辞書ヒット→英訳の分割/未知の日本語→ローマ字/未知の英数字→半角正規化)

### cherry.pnamegen.core.format(非公開)
- `CaseFormatter`(6種のケーススタイルへの整形)

### module-info.java
`cherry.pnamegen.core`のみを`exports`し、内部実装パッケージ(dictionary/segment/translate/format)はモジュール外からアクセス不可。

## テスト

### 例示ベーステスト(JUnit 5) — 33件
`PropertiesDictionarySourceTest`, `CsvDictionarySourceTest`, `DictionaryTest`, `DictionaryHolderTest`,
`WordSegmenterTest`, `RomajiConverterTest`, `TranslationResolverTest`, `CaseFormatterTest`,
`PhysicalNameConverterTest`

### プロパティベーステスト(jqwik) — 11件
- `CaseFormatterPropertyTest`: 各ケーススタイルの先頭大文字小文字、SCREAMING系とlower系の関係、文字集合
- `WordSegmenterPropertyTest`: 分割結果の連結が元の入力と一致すること、空セグメントが存在しないこと
- `DictionaryPropertyTest`: Trieベースの最長一致検索と、素朴な線形走査オラクルとの一致(PBT-05)
- `RomajiConverterPropertyTest`: 出力が半角英小文字のみで構成されること
- `TranslationResolverPropertyTest`: 非空のSegment列から非空の単語列が得られること

`PhysicalNameConverter`のnull/空文字列の不変条件は、ランダム化可能な次元を持たない固定ケースのため、
例示ベーステスト(`nullInputReturnsNull`, `emptyInputReturnsEmptyString`)でカバーし、
重複するプロパティテストは追加していない(PBT-10: 例示ベーステストとの補完関係)。

`PhysicalNameConverter#convert`の往復変換(round-trip)プロパティは、変換が本質的に非可逆であるため
対象外(N/A)である(business-logic-model.mdに記載済み)。

## テスト結果
`./gradlew :core:test` を実行し、44件全てのテスト(例示ベース33件+プロパティベース11件)が成功することを確認した。プロパティベーステストは既定で各1000回の試行を行い、乱数シードがテスト実行ログに記録される(PBT-08: 再現性)。

## 実装上の判断・申し送り事項
- **Gradle × JPMS × 自動モジュール**: KuromojiのjarはJPMSモジュール記述子もAutomatic-Module-Name属性も持たないため、Gradleの自動module-path推論では`-classpath`側に配置されてしまう。`core/build.gradle.kts`の`compileJava`タスクで、コンパイル時のmodule-pathをcompileClasspath全体に明示的に置き換えることで解決した(javac自身がjarファイル名から自動モジュール名を導出する標準動作を利用)。
- **ローマ字変換の方式**: ヘボン式をベースに、長音は直前母音の繰り返し、促音は次子音の重複という簡易的なルールで実装した(マクロン(長音記号)は使用しない、いわゆるワープロ式に近い表記)。学術的に厳密なヘボン式とは一部異なる場合がある。
- **辞書パーサ**: `java.util.Properties`は行順(優先順位)を保持しないため使用せず、独自の行単位パーサを実装した。
