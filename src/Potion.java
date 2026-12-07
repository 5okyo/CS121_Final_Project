public class Potion extends Item {
    private final int healAmount;

    public Potion(String name, String description, int healAmount) {
        super(name, description, true);
        if (healAmount <= 0) {
            throw new IllegalArgumentException("healAmount must be positive");
        }
        this.healAmount = healAmount;
    }

    public int getHealAmount() {
        return healAmount;
    }

    @Override
    public void use(Player player) {
        player.heal(healAmount);
        System.out.println("You drink the " + getName() + " and restore up to " + healAmount
                + " HP. (Your HP: " + player.getHp() + "/" + player.getMaxHp() + ")");
    }

    @Override
    public String toString() {
        return getName() + " (heals " + healAmount + " HP)";
    }
}

