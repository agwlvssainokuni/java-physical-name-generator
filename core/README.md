# pnamegen-core

日本語の論理名を、DB物理名やプログラムの識別子として使える物理名に変換するJavaライブラリです。

## 使い方

```java
import cherry.pnamegen.core.CaseStyle;
import cherry.pnamegen.core.PhysicalNameConverter;
import cherry.pnamegen.core.dictionary.DictionarySource;
import cherry.pnamegen.core.dictionary.PropertiesDictionarySource;

import java.nio.file.Path;
import java.util.List;

List<DictionarySource> sources = List.of(
        new PropertiesDictionarySource(Path.of("dictionary/basic.properties")));

// PhysicalNameConverterの初期化コストは大きいため、シングルトンとして生成し使い回してください。
PhysicalNameConverter converter = new PhysicalNameConverter(sources);

String physicalName = converter.convert("顧客名", CaseStyle.LOWER_CAMEL_CASE);
// => "customerName"
```

## 辞書ファイルの形式

プロパティファイル形式(`sourceTerm=targetTerm`)、またはCSV形式(`sourceTerm,targetTerm`)で、UTF-8エンコーディングのファイルを用意してください。行の記載順が、複数候補時の優先順位になります(先に書かれたエントリほど優先されます)。

```properties
顧客=customer
名=name
日時=date time
```

## 辞書のリロード

`PhysicalNameConverter#reload()` を呼び出すと、辞書ファイルを再読み込みします。ファイル変更の自動検知は行わないため、呼び出し元が明示的に呼び出す必要があります。
