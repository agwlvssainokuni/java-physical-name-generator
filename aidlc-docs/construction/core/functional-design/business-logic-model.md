# 業務ロジックモデル(business-logic-model.md) — Unit: core

## 全体アルゴリズム: PhysicalNameConverter#convert

```
convert(input, style):
    if input is null:
        return null
    if input is empty string:
        return ""
    segments = WordSegmenter.segment(input)
    words    = TranslationResolver.resolve(segments)
    return CaseFormatter.format(words, style)
```

(空文字列・null入力の扱いはbusiness-rules.md BR8を参照)

## WordSegmenter#segment: 最長一致法による分割アルゴリズム

```
segment(input):
    result = []
    index = 0
    while index < length(input):
        match = dictionary.longestMatch(input, index)   // 正規化比較(BR2)
        if match is present:
            length_matched = length(match.sourceTerm)
            text = input.substring(index, index + length_matched)
            result.add(Segment(text, matchedEntry=match, isJapanese=classify(text)))
            index += length_matched
        else:
            charClass = classify(input.charAt(index))    // JAPANESE or NOT_JAPANESE
            start = index
            index += 1
            while index < length(input)
                  and classify(input.charAt(index)) == charClass
                  and dictionary.longestMatch(input, index) is not present:
                index += 1
            text = input.substring(start, index)
            result.add(Segment(text, matchedEntry=empty, isJapanese=(charClass == JAPANESE)))
    return result
```

`classify(character)`は、その文字が日本語(漢字・ひらがな・カタカナのUnicodeブロック)であれば`JAPANESE`、それ以外であれば`NOT_JAPANESE`を返す(business-rules.md BR3)。

## Dictionary#longestMatch: 最長一致検索

```
longestMatch(text, fromIndex):
    candidates = すべてのDictionaryEntryのうち、
                 normalize(text, fromIndex, fromIndex + len(entry.sourceTerm)) == normalize(entry.sourceTerm)
                 となるもの(BR2の正規化比較)
    if candidates is empty:
        return empty
    最長の sourceTerm を持つ候補を選ぶ(複数あれば priority が最小のものを選ぶ、BR1)
    return その DictionaryEntry
```

## TranslationResolver#resolve: Segment列から英単語列への変換

```
resolve(segments):
    words = []
    for segment in segments:
        if segment.matchedEntry is present:
            words.addAll(split(segment.matchedEntry.targetTerm, " "))   // BR4
        else if segment.isJapanese:
            words.add(romajiConverter.toRomaji(segment.text))            // BR5
        else:
            words.add(normalizeFullWidthToHalfWidth(segment.text))       // BR6(大文字小文字はCaseFormatterに委ねる)
    return words
```

## RomajiConverter#toRomaji: ローマ字変換

```
toRomaji(japaneseText):
    tokens = kuromojiTokenizer.tokenize(japaneseText)   // 形態素解析(BR5)
    reading = tokens から読み(カタカナ)を連結
    return カタカナ読みをヘボン式ローマ字表記表に基づき変換した文字列
```

- ひらがな・カタカナのみからなる`japaneseText`の場合も、Kuromojiのトークナイズ結果の読みを用いることで一貫した処理経路とする(単純な仮名→ローマ字表による直接変換と実質的に同じ結果になる)。

## CaseFormatter#format: ケーススタイル整形

```
format(words, style):
    if words is empty:
        return ""
    normalizedWords = words を小文字化したリスト
    switch style:
        LOWER_CAMEL_CASE:
            return normalizedWords[0] + join(capitalize(w) for w in normalizedWords[1:])
        UPPER_CAMEL_CASE:
            return join(capitalize(w) for w in normalizedWords)
        SNAKE_CASE:
            return join(normalizedWords, "_")
        SCREAMING_SNAKE_CASE:
            return join(normalizedWords, "_").toUpperCase()
        KEBAB_CASE:
            return join(normalizedWords, "-")
        SCREAMING_KEBAB_CASE:
            return join(normalizedWords, "-").toUpperCase()
```

(詳細な規則はbusiness-rules.md BR9を参照)

---

## Testable Properties(PBT-01: プロパティベーステスト対象の識別)

property-based-testing拡張(全面適用)に基づき、各コンポーネントについて識別したプロパティを以下に示す。後続のCode Generationステージで、これらをプロパティベーステストとして実装する。

### WordSegmenter#segment
- **カテゴリ**: Invariant(不変条件)
- **プロパティ**: 返される`Segment`列の`text`を順に連結すると、元の入力文字列と完全に一致する(セグメントが入力を過不足なく分割する)。
- **カテゴリ**: Invariant
- **プロパティ**: 各`Segment`の`text`は空文字列にならない。

### Dictionary#longestMatch
- **カテゴリ**: Invariant
- **プロパティ**: マッチが返された場合、その`sourceTerm`の長さ以上の長さを持つ、その位置から一致する辞書エントリは存在しない(最長一致であることの検証)。
- **カテゴリ**: Oracle(参照実装との比較)
- **プロパティ**: 全エントリを線形走査して最長一致を求める素朴な実装(オラクル)と、`Dictionary#longestMatch`の結果が一致する。

### RomajiConverter#toRomaji
- **カテゴリ**: Invariant
- **プロパティ**: 出力文字列は半角英小文字(a-z)のみから構成される(日本語文字・記号・大文字を含まない)。

### CaseFormatter#format
- **カテゴリ**: Invariant
- **プロパティ**: `LOWER_CAMEL_CASE`の出力は、非空であれば先頭文字が小文字である。
- **カテゴリ**: Invariant
- **プロパティ**: `UPPER_CAMEL_CASE`の出力は、非空であれば先頭文字が大文字である。
- **カテゴリ**: Oracle(スタイル間の関係性)
- **プロパティ**: `format(words, SCREAMING_SNAKE_CASE) == format(words, SNAKE_CASE).toUpperCase()`
- **カテゴリ**: Oracle
- **プロパティ**: `format(words, SCREAMING_KEBAB_CASE) == format(words, KEBAB_CASE).toUpperCase()`
- **カテゴリ**: Invariant
- **プロパティ**: `SNAKE_CASE`/`SCREAMING_SNAKE_CASE`の出力は`_`と英数字のみから構成され、`KEBAB_CASE`/`SCREAMING_KEBAB_CASE`の出力は`-`と英数字のみから構成される。

### TranslationResolver#resolve
- **カテゴリ**: Invariant
- **プロパティ**: 入力`Segment`列が非空であれば、返される単語列も非空である(各Segmentは最低1単語を生成する)。

### PhysicalNameConverter#convert
- **カテゴリ**: N/A(往復変換なし)
- **理由**: 日本語論理名から物理名への変換は本質的に非可逆(複数の日本語入力が同じ物理名に写像されうる)であり、逆変換は定義されないため、Round-tripプロパティは適用対象外とする。
- **カテゴリ**: Invariant
- **プロパティ**: `input`が`null`ならば結果は`null`、`input`が空文字列ならば結果は空文字列(BR8)。
