import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Dungeon {
    public static final int MAX_FLOOR = 3;

    private final ArrayList<Room> rooms = new ArrayList<>();
    private Room startRoom;
    private Room exitRoom;
    private int floor;
    private String floorName = "";

    public Dungeon() {
    }

    public Room getStartRoom() {
        return startRoom;
    }

    public Room getExitRoom() {
        return exitRoom;
    }

    public int getFloor() {
        return floor;
    }

    public String getFloorName() {
        return floorName;
    }

    public boolean isLastFloor() {
        return floor == MAX_FLOOR;
    }

    public List<Room> getRooms() {
        return Collections.unmodifiableList(rooms);
    }

    public Room getRoomByName(String name) {
        for (Room room : rooms) {
            if (room.getName().equalsIgnoreCase(name)) {
                return room;
            }
        }
        return null;
    }

    public void buildFloor(int floorNumber) {
        if (floorNumber < 1 || floorNumber > MAX_FLOOR) {
            throw new IllegalArgumentException("No such floor: " + floorNumber);
        }
        rooms.clear();
        floor = floorNumber;
        switch (floorNumber) {
            case 1: buildFloorOne(); break;
            case 2: buildFloorTwo(); break;
            default: buildFloorThree(); break;
        }
    }

    private Room add(String name, String description) {
        Room room = new Room(name, description);
        rooms.add(room);
        return room;
    }

    private void buildFloorOne() {
        floorName = "The Mossy Cellar";
        Room hall = add("Entrance Hall", "A torch flickers on the wall. Damp stone stretches in every direction.");
        Room cave = add("Slime Cave", "The air is thick and something wet glistens in the dark.");
        Room stairs = add("Stairway", "Worn stone steps spiral down to the next floor.");
        Room armory = add("Armory", "Rusted weapon racks line the walls.");
        Room store = add("Storeroom", "Dusty crates are stacked to the ceiling.");

        hall.connect("north", cave);
        cave.connect("east", stairs);
        hall.connect("east", armory);
        hall.connect("south", store);

        hall.addItem(new Potion("potion", "Restores 5 HP", 5));
        armory.addItem(new HintScroll("scroll", "Shows the answer to your next question"));
        cave.addItem(new Key("brass key", "A small brass key", "Storeroom"));
        store.addItem(new Potion("potion", "Restores 5 HP", 5));
        store.addItem(new Potion("potion", "Restores 5 HP", 5));

        cave.setChallenge(new Monster("Slime", 3, 2, 1, Script.HIRAGANA, 1));
        store.setChallenge(new LockedDoor("The Storeroom door is locked.", "brass key", 3, Script.HIRAGANA, 1));

        startRoom = hall;
        exitRoom = stairs;
    }

    private void buildFloorTwo() {
        floorName = "The Flooded Crypt";
        Room entrance = add("Crypt Entrance", "Cold water laps at your ankles.");
        Room bones = add("Bone Hall", "Skulls grin from every alcove.");
        Room den = add("Ghoul Den", "A rotten smell hangs over a pile of gnawed bones.");
        Room stairs = add("Lower Stairway", "Slippery steps lead down into the dark.");
        Room shrine = add("Shrine", "A cracked statue watches over a small stone altar.");

        entrance.connect("north", bones);
        bones.connect("east", den);
        den.connect("north", stairs);
        entrance.connect("east", shrine);

        shrine.addItem(new Potion("potion", "Restores 5 HP", 5));
        shrine.addItem(new HintScroll("scroll", "Shows the answer to your next question"));

        bones.setChallenge(new Trap("Click! You step on a pressure plate and darts fly from the walls.",
                8, 1, Script.HIRAGANA, 2));
        den.setChallenge(new Monster("Ghoul", 4, 2, 2, Script.HIRAGANA, 2));

        startRoom = entrance;
        exitRoom = stairs;
    }

    private void buildFloorThree() {
        floorName = "The Katakana Keep";
        Room gate = add("Keep Gate", "A great iron gate hangs open. Katakana is carved over the arch.");
        Room golem = add("Golem Hall", "A stone golem stands among cracked pillars.");
        Room throne = add("Throne Room", "A cold throne sits at the far end of a long hall.");
        Room treasury = add("Treasury", "Gold glitters in every corner. You made it!");
        Room library = add("Library", "Towering shelves of crumbling books.");
        Room vault = add("Vault", "A small chamber lined with iron boxes.");

        gate.connect("north", golem);
        golem.connect("east", throne);
        throne.connect("north", treasury);
        gate.connect("east", library);
        library.connect("south", vault);

        golem.addItem(new Key("iron key", "A heavy iron key", "Vault"));
        library.addItem(new Potion("potion", "Restores 5 HP", 5));
        library.addItem(new HintScroll("scroll", "Shows the answer to your next question"));
        vault.addItem(new Potion("potion", "Restores 5 HP", 5));
        vault.addItem(new Potion("potion", "Restores 5 HP", 5));

        golem.setChallenge(new Monster("Golem", 4, 2, 1, Script.KATAKANA, 2));
        throne.setChallenge(new Monster("Kana Lord", 6, 3, 2, null, 3));
        vault.setChallenge(new LockedDoor("The Vault door is locked.", "iron key", 4, Script.KATAKANA, 2));

        startRoom = gate;
        exitRoom = treasury;
    }
}

