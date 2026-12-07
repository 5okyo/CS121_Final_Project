import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Scanner;

public class Game {
    private static final int START_HP = 10;

    private final Dungeon dungeon;
    private final Player player;
    private final KanaBank kanaBank;
    private final Scanner input;
    private boolean running;
    private boolean won;

    public Game() {
        this(new Scanner(System.in), new KanaBank());
    }

    public Game(Scanner input, KanaBank kanaBank) {
        this.input = input;
        this.kanaBank = kanaBank;
        this.kanaBank.loadKana();
        this.dungeon = new Dungeon();
        this.dungeon.buildFloor(1);
        this.player = new Player(START_HP, dungeon.getStartRoom());
        this.running = true;
        this.won = false;
    }

    public static void main(String[] args) {
        try {
            System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, "UTF-8"));
        } catch (UnsupportedEncodingException e) {
        }
        new Game().run();
    }

    Player getPlayer() {
        return player;
    }

    Dungeon getDungeon() {
        return dungeon;
    }

    boolean isWon() {
        return won;
    }

    public void run() {
        showIntro();
        System.out.println(player.getCurrentRoom().describe());

        while (running && player.isAlive()) {
            System.out.print("> ");
            if (!input.hasNextLine()) {
                break;
            }
            handleCommand(input.nextLine().trim().toLowerCase());
        }

        if (!player.isAlive()) {
            System.out.println();
            System.out.println("You collapse on the cold stone floor. Game over.");
        }
        System.out.println(statsLine());
        System.out.println("Thanks for playing!");
    }

    private void showIntro() {
        System.out.println("=====================================");
        System.out.println("          K A N A   D U N G E O N");
        System.out.println("=====================================");
        System.out.println("Explore three floors of the dungeon. Monsters, locked doors and traps");
        System.out.println("show you a kana character; type its romaji (for example, あ -> a) to win.");
        System.out.println("Type 'help' to see the commands.");
        System.out.println();
        System.out.println("=== FLOOR " + dungeon.getFloor() + ": " + dungeon.getFloorName() + " ===");
    }

    private void showHelp() {
        System.out.println("Commands:");
        System.out.println("  go <direction>   move north, south, east or west (or just: n, s, e, w)");
        System.out.println("  look             describe the current room");
        System.out.println("  take <item>      pick up an item from the floor");
        System.out.println("  use <item>       use an item you are carrying");
        System.out.println("  inventory        list what you are carrying");
        System.out.println("  status           show HP, floor and kana accuracy");
        System.out.println("  help             show this list");
        System.out.println("  quit             leave the dungeon");
        System.out.println("During a challenge, type the romaji for the kana shown.");
        System.out.println("Type 'flee' or 'leave' to back out of a challenge.");
    }

    private void handleCommand(String line) {
        if (line.isEmpty()) {
            return;
        }
        String[] parts = line.split("\\s+", 2);
        String verb = parts[0];
        String noun = parts.length > 1 ? parts[1].trim() : "";

        switch (verb) {
            case "go":
            case "move":
            case "walk":
                goTo(noun);
                break;
            case "n": case "north":
            case "s": case "south":
            case "e": case "east":
            case "w": case "west":
                goTo(verb);
                break;
            case "look":
                System.out.println(player.getCurrentRoom().describe());
                break;
            case "take":
            case "get":
                take(noun);
                break;
            case "use":
                if (noun.isEmpty()) {
                    System.out.println("Use what?");
                } else if (!player.useItem(noun)) {
                    System.out.println("You don't have that.");
                }
                break;
            case "inventory":
            case "inv":
            case "i":
                showInventory();
                break;
            case "status":
            case "stats":
                System.out.println("HP: " + player.getHp() + "/" + player.getMaxHp()
                        + " | Floor " + dungeon.getFloor() + ": " + dungeon.getFloorName());
                System.out.println(statsLine());
                break;
            case "help":
                showHelp();
                break;
            case "quit":
            case "exit":
                System.out.println("You leave the dungeon.");
                running = false;
                break;
            default:
                System.out.println("I don't understand that. Type 'help' for commands.");
        }
    }

    private static String normalizeDirection(String direction) {
        switch (direction) {
            case "n": return "north";
            case "s": return "south";
            case "e": return "east";
            case "w": return "west";
            default:  return direction;
        }
    }

    private void goTo(String direction) {
        if (direction.isEmpty()) {
            System.out.println("Go where? (north, south, east or west)");
            return;
        }
        String dir = normalizeDirection(direction);
        Room next = player.getCurrentRoom().getExit(dir);
        if (next == null) {
            System.out.println("You can't go that way.");
            return;
        }

        if (next.isBlocked()) {
            boolean passed = next.getChallenge().resolve(player, kanaBank, input);
            if (!passed) {
                if (player.isAlive()) {
                    System.out.println("You stay where you are.");
                }
                return;
            }
        }

        player.move(dir);
        System.out.println(player.getCurrentRoom().describe());
        checkProgress();
    }

    private void checkProgress() {
        if (player.getCurrentRoom() != dungeon.getExitRoom()) {
            return;
        }
        if (dungeon.isLastFloor()) {
            won = true;
            running = false;
            System.out.println();
            System.out.println("Congratulations! You cleared all three floors of the Kana Dungeon!");
            return;
        }
        dungeon.buildFloor(dungeon.getFloor() + 1);
        player.setCurrentRoom(dungeon.getStartRoom());
        System.out.println();
        System.out.println("=== FLOOR " + dungeon.getFloor() + ": " + dungeon.getFloorName() + " ===");
        System.out.println(player.getCurrentRoom().describe());
    }

    private void take(String itemName) {
        if (itemName.isEmpty()) {
            System.out.println("Take what?");
            return;
        }
        Room room = player.getCurrentRoom();
        Item item = room.findItem(itemName);
        if (item == null) {
            System.out.println("There's no " + itemName + " here.");
            return;
        }
        room.removeItem(item);
        player.addItem(item);
        System.out.println("You pick up the " + item.getName() + ".");
    }

    private void showInventory() {
        List<Item> items = player.getInventory();
        if (items.isEmpty()) {
            System.out.println("You aren't carrying anything.");
            return;
        }
        System.out.println("You are carrying:");
        for (Item item : items) {
            System.out.println("  " + item);
        }
    }

    private String statsLine() {
        int seen = kanaBank.getTotalSeen();
        if (seen == 0) {
            return "You haven't practiced any kana yet.";
        }
        long percent = Math.round(100.0 * kanaBank.getTotalCorrect() / seen);
        return "Kana practiced: " + seen + ", accuracy: " + percent + "%";
    }
}

