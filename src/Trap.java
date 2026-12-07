import java.util.Scanner;

public class Trap extends Challenge {
    private static final int ROUNDS = 3;

    private final int timeLimitSeconds;
    private final int damage;

    public Trap(String description, int timeLimitSeconds, int damage, Script script, int difficulty) {
        super(description, difficulty, script);
        if (timeLimitSeconds <= 0 || damage <= 0) {
            throw new IllegalArgumentException("timeLimitSeconds and damage must be positive");
        }
        this.timeLimitSeconds = timeLimitSeconds;
        this.damage = damage;
    }

    public int getTimeLimitSeconds() {
        return timeLimitSeconds;
    }

    public int getDamage() {
        return damage;
    }

    public boolean isTooSlow(long elapsedMillis) {
        return elapsedMillis > timeLimitSeconds * 1000L;
    }

    @Override
    public boolean resolve(Player player, KanaBank bank, Scanner in) {
        System.out.println(getDescription());
        System.out.println("Answer each question within " + timeLimitSeconds + " seconds or lose "
                + damage + " HP. (Type 'leave' to step back.)");

        for (int i = 0; i < ROUNDS; i++) {
            Answer answer = ask("Dodge! What sound is this?", player, bank, in);
            if (answer == Answer.GAVE_UP) {
                System.out.println("You step back from the trap.");
                return false;
            }
            boolean tooSlow = isTooSlow(lastElapsedMillis);
            if (answer == Answer.CORRECT && !tooSlow) {
                System.out.println("You dodge!");
            } else {
                if (answer == Answer.CORRECT) {
                    System.out.println("...but you were too slow!");
                }
                player.takeDamage(damage);
                System.out.println("Ouch! You lose " + damage + " HP. (Your HP: "
                        + player.getHp() + "/" + player.getMaxHp() + ")");
                if (!player.isAlive()) {
                    return false;
                }
            }
        }
        setCleared(true);
        System.out.println("You make it through the trap.");
        return true;
    }
}

