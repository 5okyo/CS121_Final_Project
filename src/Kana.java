public class Kana {
    private final String character;
    private final String romaji;
    private final String altRomaji;
    private final Script script;
    private int timesSeen;
    private int timesCorrect;

    public Kana(String character, String romaji, Script script) {
        this(character, romaji, null, script);
    }

    public Kana(String character, String romaji, String altRomaji, Script script) {
        if (character == null || character.isEmpty()) {
            throw new IllegalArgumentException("Kana character cannot be empty");
        }
        if (romaji == null || romaji.isEmpty()) {
            throw new IllegalArgumentException("Kana romaji cannot be empty");
        }
        if (script == null) {
            throw new IllegalArgumentException("Kana script cannot be null");
        }
        this.character = character;
        this.romaji = romaji.toLowerCase();
        this.altRomaji = (altRomaji == null) ? null : altRomaji.toLowerCase();
        this.script = script;
        this.timesSeen = 0;
        this.timesCorrect = 0;
    }

    public String getCharacter() {
        return character;
    }

    public String getRomaji() {
        return romaji;
    }

    public Script getScript() {
        return script;
    }

    public int getTimesSeen() {
        return timesSeen;
    }

    public int getTimesCorrect() {
        return timesCorrect;
    }

    public void setStats(int seen, int correct) {
        if (seen < 0 || correct < 0 || correct > seen) {
            throw new IllegalArgumentException("Invalid stats: seen=" + seen + ", correct=" + correct);
        }
        this.timesSeen = seen;
        this.timesCorrect = correct;
    }

    public double getAccuracy() {
        if (timesSeen == 0) {
            return 0.0;
        }
        return (double) timesCorrect / timesSeen;
    }

    public void recordResult(boolean correct) {
        timesSeen++;
        if (correct) {
            timesCorrect++;
        }
    }

    public boolean matches(String answer) {
        if (answer == null) {
            return false;
        }
        String a = answer.trim().toLowerCase();
        return a.equals(romaji) || (altRomaji != null && a.equals(altRomaji));
    }

    @Override
    public String toString() {
        return character + " (" + romaji + ")";
    }
}

