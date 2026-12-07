import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class Room {
    private final String name;
    private final String description;
    private final HashMap<String, Room> exits = new HashMap<>();
    private final ArrayList<Item> items = new ArrayList<>();
    private Challenge challenge;

    public Room(String name, String description) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Room name cannot be empty");
        }
        this.name = name.trim();
        this.description = (description == null) ? "" : description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public void connect(String direction, Room other) {
        if (other == null) {
            throw new IllegalArgumentException("Cannot connect to a null room");
        }
        String dir = direction.trim().toLowerCase();
        exits.put(dir, other);
        other.exits.put(opposite(dir), this);
    }

    private static String opposite(String dir) {
        switch (dir) {
            case "north": return "south";
            case "south": return "north";
            case "east":  return "west";
            case "west":  return "east";
            default: throw new IllegalArgumentException("Unknown direction: " + dir);
        }
    }

    public Room getExit(String direction) {
        if (direction == null) {
            return null;
        }
        return exits.get(direction.trim().toLowerCase());
    }

    public List<Room> getExitRooms() {
        return new ArrayList<>(exits.values());
    }

    public void addItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Cannot add a null item");
        }
        items.add(item);
    }

    public void removeItem(Item item) {
        items.remove(item);
    }

    public Item findItem(String itemName) {
        for (Item item : items) {
            if (item.matches(itemName)) {
                return item;
            }
        }
        return null;
    }

    public List<Item> getItems() {
        return Collections.unmodifiableList(items);
    }

    public Challenge getChallenge() {
        return challenge;
    }

    public void setChallenge(Challenge challenge) {
        this.challenge = challenge;
    }

    public boolean hasChallenge() {
        return challenge != null;
    }

    public boolean isBlocked() {
        return challenge != null && !challenge.isCleared();
    }

    public String describe() {
        ArrayList<String> lines = new ArrayList<>();
        lines.add("== " + name + " ==");
        lines.add(description);

        if (exits.isEmpty()) {
            lines.add("There are no exits.");
        } else {
            ArrayList<String> directions = new ArrayList<>(exits.keySet());
            Collections.sort(directions);
            ArrayList<String> labels = new ArrayList<>();
            for (String dir : directions) {
                labels.add(exits.get(dir).isBlocked() ? dir + " (blocked)" : dir);
            }
            lines.add("Exits: " + String.join(", ", labels));
        }

        if (!items.isEmpty()) {
            ArrayList<String> names = new ArrayList<>();
            for (Item item : items) {
                names.add(item.getName());
            }
            lines.add("Items here: " + String.join(", ", names));
        }
        return String.join("\n", lines);
    }
}

