package ocr;

import util.AppPaths;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class FuriganaService {
    private static final String USER_DICTIONARY_FILE_NAME = "furigana-dictionary.tsv";
    private final Map<String, String> readings = new HashMap<String, String>();
    private int maxEntryLength = 1;

    public FuriganaService() {
        loadBuiltInReadings();
        loadUserDictionary();
    }

    public String readingForDisplay(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "";
        }

        text = removeJapaneseInnerSpaces(text);
        StringBuilder builder = new StringBuilder();
        int index = 0;
        while (index < text.length()) {
            Match match = findLongestMatch(text, index);
            if (match != null) {
                appendReading(builder, match.word, match.reading);
                index += match.word.length();
                continue;
            }

            char character = text.charAt(index);
            builder.append(character);
            index++;
        }
        return builder.toString();
    }

    private Match findLongestMatch(String text, int startIndex) {
        int maxLength = Math.min(maxEntryLength, text.length() - startIndex);
        for (int length = maxLength; length > 0; length--) {
            String word = text.substring(startIndex, startIndex + length);
            String reading = readings.get(word);
            if (reading != null) {
                return new Match(word, reading);
            }
        }
        return null;
    }

    private void appendReading(StringBuilder builder, String word, String reading) {
        if (builder.length() > 0 && shouldSeparate(builder.charAt(builder.length() - 1), word.charAt(0))) {
            builder.append(' ');
        }
        String alignedReading = alignOkurigana(word, reading);
        if (alignedReading != null) {
            builder.append(alignedReading);
            return;
        }

        builder.append(word).append('[').append(toHiragana(reading)).append(']');
    }

    private boolean shouldSeparate(char previous, char next) {
        return isKanji(previous) && isKanji(next);
    }

    private String alignOkurigana(String word, String reading) {
        if (!containsKanji(word) || !containsKana(word)) {
            return null;
        }

        String hiraganaReading = toHiragana(reading);
        StringBuilder builder = new StringBuilder();
        int wordIndex = 0;
        int readingIndex = 0;
        while (wordIndex < word.length()) {
            char character = word.charAt(wordIndex);
            if (isKanji(character)) {
                int kanjiStart = wordIndex;
                while (wordIndex < word.length() && isKanji(word.charAt(wordIndex))) {
                    wordIndex++;
                }

                String nextKana = nextKanaRun(word, wordIndex);
                int readingEnd = hiraganaReading.length();
                if (!nextKana.isEmpty()) {
                    readingEnd = findKanaAnchor(hiraganaReading, toHiragana(nextKana), readingIndex);
                    if (readingEnd < 0) {
                        return null;
                    }
                }

                String kanjiReading = hiraganaReading.substring(readingIndex, readingEnd);
                if (kanjiReading.isEmpty()) {
                    return null;
                }

                builder.append(word.substring(kanjiStart, wordIndex))
                        .append('[')
                        .append(kanjiReading)
                        .append(']');
                readingIndex = readingEnd;
                continue;
            }

            builder.append(character);
            if (isKana(character)) {
                if (readingIndex >= hiraganaReading.length()
                        || toHiragana(String.valueOf(character)).charAt(0) != hiraganaReading.charAt(readingIndex)) {
                    return null;
                }
                readingIndex++;
            }
            wordIndex++;
        }

        return readingIndex == hiraganaReading.length() ? builder.toString() : null;
    }

    private int findKanaAnchor(String reading, String kana, int readingIndex) {
        int searchIndex = readingIndex + 1;
        while (searchIndex <= reading.length()) {
            int matchIndex = reading.indexOf(kana, searchIndex);
            if (matchIndex < 0) {
                return -1;
            }
            if (matchIndex > readingIndex) {
                return matchIndex;
            }
            searchIndex = matchIndex + 1;
        }
        return -1;
    }

    private String nextKanaRun(String text, int startIndex) {
        StringBuilder builder = new StringBuilder();
        int index = startIndex;
        while (index < text.length() && isKana(text.charAt(index))) {
            builder.append(text.charAt(index));
            index++;
        }
        return builder.toString();
    }

    private String removeJapaneseInnerSpaces(String text) {
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < text.length(); index++) {
            char character = text.charAt(index);
            if (isOcrSpace(character) && hasJapaneseBefore(text, index) && hasJapaneseAfter(text, index)) {
                continue;
            }
            builder.append(character);
        }
        return builder.toString();
    }

    private boolean hasJapaneseBefore(String text, int spaceIndex) {
        for (int index = spaceIndex - 1; index >= 0; index--) {
            char character = text.charAt(index);
            if (!isOcrSpace(character)) {
                return isJapanese(character);
            }
        }
        return false;
    }

    private boolean hasJapaneseAfter(String text, int spaceIndex) {
        for (int index = spaceIndex + 1; index < text.length(); index++) {
            char character = text.charAt(index);
            if (!isOcrSpace(character)) {
                return isJapanese(character);
            }
        }
        return false;
    }

    private boolean isOcrSpace(char character) {
        return character == ' ' || character == '\t' || character == '\u3000';
    }

    private boolean containsKanji(String text) {
        for (int index = 0; index < text.length(); index++) {
            if (isKanji(text.charAt(index))) {
                return true;
            }
        }
        return false;
    }

    private boolean containsKana(String text) {
        for (int index = 0; index < text.length(); index++) {
            if (isKana(text.charAt(index))) {
                return true;
            }
        }
        return false;
    }

    private void add(String word, String reading) {
        if (word == null || word.trim().isEmpty() || reading == null || reading.trim().isEmpty()) {
            return;
        }
        readings.put(word.trim(), reading.trim());
        maxEntryLength = Math.max(maxEntryLength, word.trim().length());
    }

    private void loadUserDictionary() {
        File dictionaryFile = AppPaths.userOrApplicationFile(FuriganaService.class, USER_DICTIONARY_FILE_NAME);
        if (!dictionaryFile.isFile()) {
            return;
        }

        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(dictionaryFile), StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || line.trim().startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("\\t", 2);
                if (parts.length == 2) {
                    add(parts[0], parts[1]);
                }
            }
        } catch (IOException ignored) {
            // The built-in dictionary is still usable if the optional file cannot be read.
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException ignored) {
                    // Nothing useful to do while closing the optional dictionary.
                }
            }
        }
    }

    private void loadBuiltInReadings() {
        add("日本語", "にほんご");
        add("日本", "にほん");
        add("今日", "きょう");
        add("明日", "あした");
        add("昨日", "きのう");
        add("東京", "とうきょう");
        add("大阪", "おおさか");
        add("京都", "きょうと");
        add("学校", "がっこう");
        add("学生", "がくせい");
        add("先生", "せんせい");
        add("大学", "だいがく");
        add("会社", "かいしゃ");
        add("社員", "しゃいん");
        add("仕事", "しごと");
        add("勉強", "べんきょう");
        add("時間", "じかん");
        add("場所", "ばしょ");
        add("名前", "なまえ");
        add("電話", "でんわ");
        add("番号", "ばんごう");
        add("住所", "じゅうしょ");
        add("家族", "かぞく");
        add("自分", "じぶん");
        add("友達", "ともだち");
        add("天気", "てんき");
        add("電車", "でんしゃ");
        add("駅", "えき");
        add("食事", "しょくじ");
        add("朝", "あさ");
        add("昼", "ひる");
        add("夜", "よる");
        add("今年", "ことし");
        add("来年", "らいねん");
        add("去年", "きょねん");
        add("毎日", "まいにち");
        add("毎週", "まいしゅう");
        add("毎月", "まいつき");
        add("毎年", "まいとし");
        add("午前", "ごぜん");
        add("午後", "ごご");
        add("現在", "げんざい");
        add("無料", "むりょう");
        add("有料", "ゆうりょう");
        add("必要", "ひつよう");
        add("重要", "じゅうよう");
        add("意味", "いみ");
        add("問題", "もんだい");
        add("確認", "かくにん");
        add("設定", "せってい");
        add("保存", "ほぞん");
        add("削除", "さくじょ");
        add("表示", "ひょうじ");
        add("編集", "へんしゅう");
        add("言語", "げんご");
        add("言葉", "ことば");
        add("横書き", "よこがき");
        add("縦書き", "たてがき");
        add("選ぶ", "えらぶ");
        add("選び", "えらび");
        add("選ん", "えらん");
        add("選択", "せんたく");
        add("楽しい", "たのしい");
        add("楽しく", "たのしく");
        add("楽しみ", "たのしみ");
        add("楽しむ", "たのしむ");
        add("音楽", "おんがく");
        add("楽", "らく");
        add("嬉しい", "うれしい");
        add("悲しい", "かなしい");
        add("難しい", "むずかしい");
        add("優しい", "やさしい");
        add("新しい", "あたらしい");
        add("古い", "ふるい");
        add("高い", "たかい");
        add("安い", "やすい");
        add("長い", "ながい");
        add("短い", "みじかい");
        add("大きい", "おおきい");
        add("小さい", "ちいさい");
        add("良い", "よい");
        add("悪い", "わるい");
        add("早い", "はやい");
        add("速い", "はやい");
        add("遅い", "おそい");
        add("多い", "おおい");
        add("少ない", "すくない");
        add("欲しい", "ほしい");
        add("美味しい", "おいしい");
        add("面白い", "おもしろい");
        add("可愛い", "かわいい");
        add("強い", "つよい");
        add("弱い", "よわい");
        add("近い", "ちかい");
        add("遠い", "とおい");
        add("暗い", "くらい");
        add("明るい", "あかるい");
        add("重い", "おもい");
        add("軽い", "かるい");
        add("広い", "ひろい");
        add("狭い", "せまい");
        add("暑い", "あつい");
        add("熱い", "あつい");
        add("寒い", "さむい");
        add("冷たい", "つめたい");
        add("忙しい", "いそがしい");
        add("危ない", "あぶない");
        add("正しい", "ただしい");
        add("詳しい", "くわしい");
        add("欲しく", "ほしく");
        add("欲し", "ほし");

        add("見る", "みる");
        add("見た", "みた");
        add("見て", "みて");
        add("分かる", "わかる");
        add("分からない", "わからない");
        add("分かり", "わかり");
        add("分かりません", "わかりません");
        add("分かっ", "わかっ");
        add("分かれ", "わかれ");
        add("聞く", "きく");
        add("聞い", "きい");
        add("読む", "よむ");
        add("読ん", "よん");
        add("書く", "かく");
        add("書い", "かい");
        add("調べる", "しらべる");
        add("調べて", "しらべて");
        add("調べ", "しらべ");
        add("行く", "いく");
        add("行き", "いき");
        add("行っ", "いっ");
        add("来る", "くる");
        add("来た", "きた");
        add("帰る", "かえる");
        add("帰り", "かえり");
        add("入る", "はいる");
        add("入り", "はいり");
        add("出る", "でる");
        add("出た", "でた");
        add("買う", "かう");
        add("買い", "かい");
        add("売る", "うる");
        add("使う", "つかう");
        add("使い", "つかい");
        add("作る", "つくる");
        add("作り", "つくり");
        add("会う", "あう");
        add("会い", "あい");
        add("話す", "はなす");
        add("話し", "はなし");
        add("言う", "いう");
        add("言い", "いい");
        add("思う", "おもう");
        add("思い", "おもい");
        add("知る", "しる");
        add("知っ", "しっ");
        add("持つ", "もつ");
        add("持ち", "もち");
        add("待つ", "まつ");
        add("待ち", "まち");
        add("立つ", "たつ");
        add("立ち", "たち");
        add("休む", "やすむ");
        add("休み", "やすみ");

        add("私", "わたし");
        add("僕", "ぼく");
        add("俺", "おれ");
        add("彼", "かれ");
        add("彼女", "かのじょ");
        add("人", "ひと");
        add("男", "おとこ");
        add("女", "おんな");
        add("子", "こ");
        add("父", "ちち");
        add("母", "はは");
        add("兄", "あに");
        add("姉", "あね");
        add("弟", "おとうと");
        add("妹", "いもうと");
        add("犬", "いぬ");
        add("猫", "ねこ");
        add("山", "やま");
        add("川", "かわ");
        add("海", "うみ");
        add("空", "そら");
        add("雨", "あめ");
        add("雪", "ゆき");
        add("火", "ひ");
        add("水", "みず");
        add("木", "き");
        add("金", "きん");
        add("土", "つち");
        add("日", "ひ");
        add("月", "つき");
        add("年", "とし");
        add("時", "とき");
        add("分", "ふん");
        add("半", "はん");
        add("上", "うえ");
        add("下", "した");
        add("左", "ひだり");
        add("右", "みぎ");
        add("中", "なか");
        add("外", "そと");
        add("前", "まえ");
        add("後", "あと");
        add("東", "ひがし");
        add("西", "にし");
        add("南", "みなみ");
        add("北", "きた");
        add("大", "おお");
        add("小", "しょう");
        add("新", "あたら");
        add("古", "ふる");
        add("高", "たか");
        add("安", "やす");
        add("長", "なが");
        add("多", "おお");
        add("少", "すく");
        add("好", "す");
        add("悪", "わる");
        add("白", "しろ");
        add("黒", "くろ");
        add("赤", "あか");
        add("青", "あお");
        add("円", "えん");
        add("本", "ほん");
        add("語", "ご");
        add("車", "くるま");
        add("駅", "えき");
        add("道", "みち");
        add("国", "くに");
        add("町", "まち");
        add("店", "みせ");
        add("部", "ぶ");
        add("室", "しつ");
        add("食", "た");
        add("飲", "の");
        add("見", "み");
        add("聞", "き");
        add("読", "よ");
        add("書", "か");
        add("行", "い");
        add("来", "く");
        add("帰", "かえ");
        add("入", "はい");
        add("出", "で");
        add("買", "か");
        add("売", "う");
        add("使", "つか");
        add("作", "つく");
        add("会", "あ");
        add("話", "はな");
        add("言", "い");
        add("思", "おも");
        add("知", "し");
        add("持", "も");
        add("待", "ま");
        add("立", "た");
        add("休", "やす");
        add("生", "せい");
        add("学", "がく");
        add("校", "こう");
        add("先", "せん");
        add("何", "なに");
    }

    private boolean isKanji(char character) {
        return (character >= '\u4E00' && character <= '\u9FFF')
                || (character >= '\u3400' && character <= '\u4DBF');
    }

    private boolean isKana(char character) {
        return (character >= '\u3041' && character <= '\u3096')
                || (character >= '\u30A1' && character <= '\u30F6')
                || character == '\u30FC';
    }

    private boolean isJapanese(char character) {
        return isKanji(character) || isKana(character);
    }

    private String toHiragana(String text) {
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < text.length(); index++) {
            char character = text.charAt(index);
            if (character >= '\u30A1' && character <= '\u30F6') {
                builder.append((char) (character - 0x60));
            } else {
                builder.append(character);
            }
        }
        return builder.toString();
    }

    private static class Match {
        private final String word;
        private final String reading;

        private Match(String word, String reading) {
            this.word = word;
            this.reading = reading;
        }
    }
}
