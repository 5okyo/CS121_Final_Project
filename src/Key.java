public class Key extends Item {
    private final String doorName;

    public Key(String name, String description, String doorName) {
        super(name, description, false);
        if (doorName == null || doorName.trim().isEmpty()) {
            throw new IllegalArgumentException("doorName cannot be empty");
        }
        this.doorName = doorName.trim();
    }

    public String getDoorName() {
        return doorName;
    }

    @Override
    public void use(Player player) {
        for (Room next : player.getCurrentRoom().getExitRooms()) {
            Challenge challenge = next.getChallenge();
            if (next.getName().equalsIgnoreCase(doorName)
                    && challenge != null
                    && !challenge.isCleared()
                    && challenge.unlock(getName())) {
                System.out.println("You unlock the door to the " + next.getName() + " with the " + getName() + ".");
                return;
            }
        }
        System.out.println("There's nothing here to unlock.");
    }

    @Override
    public String toString() {
        return getName() + " (opens the " + doorName + ")";
    }
}

