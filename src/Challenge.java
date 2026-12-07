import java.util.Scanner;

public abstract class Challenge {

    protected enum Answer { CORRECT, WRONG, GAVE_UP }

    private final String description;
    private final int difficulty;
    private final Script script;
    private boolean cleared;
    protected long lastElapsedMillis;

    protected Challenge(String description, int difficulty, Script script) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Challenge description cannot be empty");
        }
        if (difficulty < 1) {
            throw new IllegalArgumentException("difficulty must be at least 1");
        }
        this.description = description;
        this.difficulty = difficulty;
        this.script = script;
        this.cleared = false;
    }

    public abstract boolean resolve(Player player, KanaBank bank, Scanner in);

    public boolean unlock(String keyName) {
        return false;
    }

    public String getDescription() {
        return description;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public Script getScript() {
        return script;
    }

    public boolean isCleared() {
        return cleared;
    }

    protected void setCleared(boolean cleared) {
        this.cleared = cleared;
    }

    protected Answer ask(String prompt, Player player, KanaBank bank, Scanner in) {
        Kana kana = bank.pickKana(script, difficulty);
        System.out.println(prompt + "  " + kana.getCharacter());
        if (player.isHintActive()) {
            System.out.println("(Hint: " + kana.getRomaji() + ")");
            player.setHintActive(false);
        }
        System.out.print("> ");

        long start = System.nanoTime();
        if (!in.hasNextLine()) {
            return Answer.GAVE_UP;
        }
        String line = in.nextLine().trim().toLowerCase();
        lastElapsedMillis = (System.nanoTime() - start) / 1_000_000L;

        if (line.equals("flee") || line.equals("leave") || line.equals("run") || line.equals("quit")) {
            return Answer.GAVE_UP;
        }
        boolean correct = kana.matches(line);
        bank.recordResult(kana, correct);
        if (correct) {
            System.out.println("Correct!");
            return Answer.CORRECT;
        }
        System.out.println("Wrong! That one is \"" + kana.getRomaji() + "\".");
        return Answer.WRONG;
    }
}

