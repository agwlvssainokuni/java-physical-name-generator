# pnamegen-core

日本語の論理名を、DB物理名やプログラムの識別子として使える物理名に変換するJavaライブラリです。

## 使い方

```java
import cherry.pnamegen.core.CaseStyle;
import cherry.pnamegen.core.PhysicalNameConverter;
import cherry.pnamegen.core.dictionary.DictionarySource;
import cherry.pnamegen.core.dictionary.FileDictionarySource;

import java.nio.file.Path;
import java.util.List;

List<DictionarySource> sources = List.of(
        FileDictionarySource.of(Path.of("dictionary/basic.properties")));

// PhysicalNameConverterは生成時に辞書を読み込むため、シングルトンとして生成し使い回してください(スレッドセーフです)。
PhysicalNameConverter converter = new PhysicalNameConverter(sources);

String physicalName = converter.convert("顧客名", CaseStyle.LOWER_CAMEL_CASE);
// => "customerName"
```

### 変換結果の内訳

`convertWithDetails`は、`convert`と同じ物理名とあわせて、論理名のどの部分が何に由来するかを返します。辞書に登録されていない語を調べる用途に使えます。

```java
ConversionResult result = converter.convertWithDetails("顧客の検索ID", CaseStyle.SNAKE_CASE);
result.output();            // => "customer_kensaku_id"
result.parts();             // => 顧客[customer] DICTIONARY、検索[kensaku] ROMAJI、ID[ID] ALPHANUMERIC
result.unregisteredTerms(); // => ["検索"]
```

- `unregisteredTerms()`は、辞書にない日本語の語(ローマ字に変換した語)を、出現順に重複なく返します。助詞・助動詞と、訳語を必要としない英数字は含みません。読みを推定できず物理名に現れない語(例: `𠮷`)は含みます。
- 語の分け方は形態素解析による推定のため、辞書に登録する単位として適切とは限りません(例: 辞書に`時間`のみがある場合、`時間帯`では`帯`が未登録語になります)。論理名全体を見て登録する見出し語を決めてください。
- 語の表記はNFKC正規化後のものです(例: 半角カタカナは全角カタカナになります)。

## 変換の規則

1. 論理名を、辞書に対する最長一致で単語に分けます。辞書との照合は大文字小文字・全角半角を区別しません。
2. 辞書にない部分は、文字種ごとに次のように扱います。
   - 日本語(ひらがな・カタカナ・漢字。半角カナ・踊り字「々」・拡張漢字を含む): 形態素解析(Kuromoji)で読みを推定し、ヘボン式ローマ字に変換します。単語は形態素を単位とし、接頭辞・接尾辞は隣の語につなげ、助詞・助動詞は除きます(例: `検索機能`→`kensaku`,`kinou`、`取引先担当者`→`torihikisaki`,`tantousha`、`商品の価格`→`shouhin`,`kakaku`)。撥音「ン」は常に`n`とし、母音・ヤ行の前でもアポストロフィで区別しません(例: `金融`→`kinyuu`。識別子に使えない記号のため)。長音は母音を重ねて表します(例: `コード`→`koodo`)。ただし、ひらがなのみの部分は、語の一部が助詞と誤判定されるのを避けるため形態素で分けず、表記どおりに1語とします(例: `てがみ`→`tegami`)。全体が助詞のみの場合(例: 辞書の語に挟まれた`の`)は除きます。
   - 英数字: 半角に揃え、ASCII英数字の単語とします。ASCII以外の文字は次のように扱います。
     - ギリシャ文字: 1文字を1単語として英字の名前に置き換えます(例: `α係数`→`alpha`,`keisuu`、`ΔT`→`delta`,`t`、古代の文字`ϝ`→`digamma`)。
     - それ以外(アクセント付きのラテン文字、キリル文字、ハングル等): [ICU4J](https://icu.unicode.org/)で翻字します(例: `café`→`cafe`、`Straße`→`strasse`、`Москва`→`moskva`、`한국`→`hangug`)。
   - 空白・記号・中黒「・」: 単語の区切りとして扱い、出力からは除きます(例: `単価(円)`→`tanka`,`en`)。記号を含む見出し語を辞書に登録した場合は、辞書との照合が優先されます。
3. 得られた単語列を、指定したケーススタイルで連結します。

生成した物理名が数字で始まる場合(例: `3月`→`3Tsuki`)や、プログラミング言語・SQLの予約語と一致する場合(例: `class`)も、そのまま出力します。識別子としての妥当性の調整は利用側で行ってください。論理名が記号のみの場合等、単語が得られないときは空文字列になります。`convertLine`/`convertLines`では、空の論理名(空行)は区切り文字のみの行になります(入力と出力の行を1対1に対応させるため)。

## 辞書ファイルの形式

プロパティファイル形式(`.properties`、`sourceTerm=targetTerm`)、CSV形式(`.csv`、`sourceTerm,targetTerm`)、またはTSV形式(`.tsv`、`sourceTerm<TAB>targetTerm`)で、UTF-8エンコーディングのファイルを用意してください(先頭のBOMは読み飛ばします。UTF-8として解釈できないバイト列を含む場合は、行番号を示してエラーになります)。形式はファイルの拡張子で判定します。行の記載順が、複数候補時の優先順位になります(先に書かれたエントリほど優先されます)。

各行は最初に現れた区切り文字で見出し語と英語表記に分けるため、見出し語にその形式の区切り文字(プロパティ形式の`=`・`:`、CSV形式の`,`、TSV形式のタブ)を含めることはできません。含める必要がある場合は、その文字を区切り文字としない形式を選んでください(例: `,`を含む見出し語はTSV形式で記述する)。

```properties
顧客=customer
名=name
日時=date time
```

## 辞書のリロード

`PhysicalNameConverter#reload()` を呼び出すと、辞書ファイルを再読み込みします。ファイル変更の自動検知は行わないため、呼び出し元が明示的に呼び出す必要があります。
