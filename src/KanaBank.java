import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class KanaBank {
    public static final int KANA_PER_LEVEL = 16;

    private static final String[] HIRAGANA = (
            "あ い う え お か き く け こ さ し す せ そ た ち つ て と "
            + "な に ぬ ね の は ひ ふ へ ほ ま み む め も や ゆ よ "
            + "ら り る れ ろ わ を ん").split(" ");
    private static final String[] KATAKANA = (
            "ア イ ウ エ オ カ キ ク ケ コ サ シ ス セ ソ タ チ ツ テ ト "
            + "ナ ニ ヌ ネ ノ ハ ヒ フ ヘ ホ マ ミ ム メ モ ヤ ユ ヨ "
            + "ラ リ ル レ ロ ワ ヲ ン").split(" ");
    private static final String[] ROMAJI = (
            "a i u e o ka ki ku ke ko sa shi su se so ta chi tsu te to "
            + "na ni nu ne no ha hi fu he ho ma mi mu me mo ya yu yo "
            + "ra ri ru re ro wa wo n").split(" ");

    private final ArrayList<Kana> kanaList = new ArrayList<>();
    private final Random random;

    public KanaBank() {
        this(new Random());
    }

    public KanaBank(Random random) {
        this.random = random;
    }

    public void loadKana() {
        kanaList.clear();
        for (int i = 0; i < ROMAJI.length; i++) {
            String alt = alternateSpelling(ROMAJI[i]);
            kanaList.add(new Kana(HIRAGANA[i], ROMAJI[i], alt, Script.HIRAGANA));
            kanaList.add(new Kana(KATAKANA[i], ROMAJI[i], alt, Script.KATAKANA));
        }
    }

    private static String alternateSpelling(String romaji) {
        switch (romaji) {
            case "shi": return "si";
            case "chi": return "ti";
            case "tsu": return "tu";
            case "fu":  return "hu";
            default:    return null;
        }
    }

    public List<Kana> getAll() {
        return Collections.unmodifiableList(kanaList);
    }

    public Kana pickKana(Script script, int level) {
        if (kanaList.isEmpty()) {
            throw new IllegalStateException("No kana loaded; call loadKana() first");
        }
        int limit = Math.max(1, level) * KANA_PER_LEVEL;

        ArrayList<Kana> pool = new ArrayList<>();
        for (Script s : Script.values()) {
            if (script != null && s != script) {
                continue;
            }
            int taken = 0;
            for (Kana k : kanaList) {
                if (k.getScript() == s && taken < limit) {
                    pool.add(k);
                    taken++;
                }
            }
        }

        double total = 0.0;
        for (Kana k : pool) {
            total += weightOf(k);
        }
        double r = random.nextDouble() * total;
        double running = 0.0;
        for (Kana k : pool) {
            running += weightOf(k);
            if (r < running) {
                return k;
            }
        }
        return pool.get(pool.size() - 1);
    }

    public double weightOf(Kana kana) {
        if (kana.getTimesSeen() == 0) {
            return 3.0;
        }
        return 1.0 + (1.0 - kana.getAccuracy()) * 4.0;
    }

    public void recordResult(Kana kana, boolean correct) {
        kana.recordResult(correct);
    }

    public int getTotalSeen() {
        int total = 0;
        for (Kana k : kanaList) {
            total += k.getTimesSeen();
        }
        return total;
    }

    public int getTotalCorrect() {
        int total = 0;
        for (Kana k : kanaList) {
            total += k.getTimesCorrect();
        }
        return total;
    }
}

