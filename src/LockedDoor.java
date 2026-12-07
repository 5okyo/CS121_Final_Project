import java.util.Scanner;

public class LockedDoor extends Challenge {
    private final String keyName;
    private final int kanaRequired;

    public LockedDoor(String description, String keyName, int kanaRequired, Script script, int difficulty) {
        super(description, difficulty, script);
        if (keyName == null || keyName.trim().isEmpty()) {
            throw new IllegalArgumentException("keyName cannot be empty");
        }
        if (kanaRequired <= 0) {
            throw new IllegalArgumentException("kanaRequired must be positive");
        }
        this.keyName = keyName.trim();
        this.kanaRequired = kanaRequired;
    }

    public String getKeyName() {
        return keyName;
    }

    public int getKanaRequired() {
        return kanaRequired;
    }

    @Override
    public boolean unlock(String keyNameToTry) {
        if (keyNameToTry != null && keyName.equalsIgnoreCase(keyNameToTry.trim())) {
            setCleared(true);
            return true;
        }
        return false;
    }

    @Override
    public boolean resolve(Player player, KanaBank bank, Scanner in) {
        System.out.println(getDescription());

        if (player.hasItem(keyName)) {
            setCleared(true);
            System.out.println("You unlock the door with the " + keyName + ".");
            return true;
        }

        System.out.println("Answer " + kanaRequired + " kana in a row to pick the lock. "
                + "(Type 'leave' to give up.)");
        int streak = 0;
        while (streak < kanaRequired) {
            Answer answer = ask("The lock clicks. What sound is this?", player, bank, in);
            if (answer == Answer.GAVE_UP) {
                System.out.println("You give up on the lock.");
                return false;
            }
            if (answer == Answer.CORRECT) {
                streak++;
                System.out.println("Lock progress: " + streak + "/" + kanaRequired);
            } else {
                streak = 0;
                System.out.println("The lock resets. Progress: 0/" + kanaRequired);
            }
        }
        setCleared(true);
        System.out.println("Click! The door swings open.");
        return true;
    }
}

