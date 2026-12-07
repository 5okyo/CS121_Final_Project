public abstract class Item {
    private final String name;
    private final String description;
    private final boolean consumable;

    protected Item(String name, String description, boolean consumable) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Item name cannot be empty");
        }
        this.name = name.trim();
        this.description = (description == null) ? "" : description;
        this.consumable = consumable;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isConsumable() {
        return consumable;
    }

    public abstract void use(Player player);

    public boolean matches(String input) {
        return input != null && name.equalsIgnoreCase(input.trim());
    }

    @Override
    public String toString() {
        return name + " - " + description;
    }
}

