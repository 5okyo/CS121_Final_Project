public class HintScroll extends Item {

    public HintScroll(String name, String description) {
        super(name, description, true);
    }

    @Override
    public void use(Player player) {
        player.setHintActive(true);
        System.out.println("The scroll glows. The next kana will reveal its sound.");
    }
}

