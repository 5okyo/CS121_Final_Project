import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Player {
    private int hp;
    private final int maxHp;
    private Room currentRoom;
    private final ArrayList<Item> inventory = new ArrayList<>();
    private boolean hintActive;

    public Player(int maxHp, Room startRoom) {
        if (maxHp <= 0) {
            throw new IllegalArgumentException("maxHp must be greater than 0");
        }
        if (startRoom == null) {
            throw new IllegalArgumentException("startRoom cannot be null");
        }
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.currentRoom = startRoom;
        this.hintActive = false;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public Room getCurrentRoom() {
        return currentRoom;
    }

    public void setCurrentRoom(Room room) {
        if (room == null) {
            throw new IllegalArgumentException("room cannot be null");
        }
        this.currentRoom = room;
    }

    public boolean isHintActive() {
        return hintActive;
    }

    public void setHintActive(boolean hintActive) {
        this.hintActive = hintActive;
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public List<Item> getInventory() {
        return Collections.unmodifiableList(inventory);
    }

    public boolean move(String direction) {
        Room next = currentRoom.getExit(direction);
        if (next == null) {
            return false;
        }
        currentRoom = next;
        return true;
    }

    public void takeDamage(int amount) {
        if (amount <= 0) {
            return;
        }
        hp = Math.max(0, hp - amount);
    }

    public void heal(int amount) {
        if (amount <= 0) {
            return;
        }
        hp = Math.min(maxHp, hp + amount);
    }

    public void addItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Cannot add a null item");
        }
        inventory.add(item);
    }

    public boolean hasItem(String name) {
        for (Item item : inventory) {
            if (item.matches(name)) {
                return true;
            }
        }
        return false;
    }

    public boolean useItem(String name) {
        for (Item item : inventory) {
            if (item.matches(name)) {
                item.use(this);
                if (item.isConsumable()) {
                    inventory.remove(item);
                }
                return true;
            }
        }
        return false;
    }
}

