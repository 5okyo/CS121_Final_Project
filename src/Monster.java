import java.util.Scanner;

public class Monster extends Challenge {
    private final String name;
    private int monsterHp;
    private final int maxMonsterHp;
    private final int damageToPlayer;
    private final int kanaPerRound;

    public Monster(String name, int hp, int damageToPlayer, int kanaPerRound, Script script, int difficulty) {
        super("The " + name + " blocks the way!", difficulty, script);
        if (hp <= 0 || damageToPlayer <= 0 || kanaPerRound <= 0) {
            throw new IllegalArgumentException("hp, damageToPlayer and kanaPerRound must be positive");
        }
        this.name = name;
        this.monsterHp = hp;
        this.maxMonsterHp = hp;
        this.damageToPlayer = damageToPlayer;
        this.kanaPerRound = kanaPerRound;
    }

    public String getName() {
        return name;
    }

    public int getMonsterHp() {
        return monsterHp;
    }

    public int getMaxMonsterHp() {
        return maxMonsterHp;
    }

    public int getDamageToPlayer() {
        return damageToPlayer;
    }

    public int getKanaPerRound() {
        return kanaPerRound;
    }

    public void takeDamage(int amount) {
        if (amount <= 0) {
            return;
        }
        monsterHp = Math.max(0, monsterHp - amount);
    }

    public boolean isDefeated() {
        return monsterHp <= 0;
    }

    public void reset() {
        monsterHp = maxMonsterHp;
    }

    public String getHealthBar() {
        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < maxMonsterHp; i++) {
            bar.append(i < monsterHp ? '#' : '-');
        }
        bar.append("] ").append(monsterHp).append('/').append(maxMonsterHp);
        return bar.toString();
    }

    @Override
    public boolean resolve(Player player, KanaBank bank, Scanner in) {
        System.out.println(getDescription());
        System.out.println(name + " HP: " + getHealthBar());
        System.out.println("(Type the romaji for each kana. Type 'flee' to run away.)");

        while (!isDefeated() && player.isAlive()) {
            boolean roundWon = true;
            for (int i = 0; i < kanaPerRound; i++) {
                Answer answer = ask("The " + name + " attacks! What sound is this?", player, bank, in);
                if (answer == Answer.GAVE_UP) {
                    reset();
                    System.out.println("You back away from the " + name + ".");
                    return false;
                }
                if (answer == Answer.WRONG) {
                    roundWon = false;
                }
            }
            if (roundWon) {
                takeDamage(1);
                System.out.println("Hit! The " + name + " takes 1 damage. " + name + " HP: " + getHealthBar());
            } else {
                player.takeDamage(damageToPlayer);
                System.out.println("The " + name + " strikes! You lose " + damageToPlayer
                        + " HP. (Your HP: " + player.getHp() + "/" + player.getMaxHp() + ")");
            }
        }

        if (isDefeated()) {
            setCleared(true);
            System.out.println("The " + name + " is defeated!");
            return true;
        }
        return false;
    }
}

