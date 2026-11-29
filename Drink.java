public class Drink extends MenuItem {
    private boolean hasIce;

    public Drink(int itemId, String name, double price, String portion, int stockQuantity, boolean hasIce) {
        super(itemId, name, price, portion, stockQuantity);
        this.hasIce = hasIce;
    }

    public boolean hasIce() { return hasIce; }

    @Override
    public String getTag() {
        return hasIce ? "(Iced)" : "(No Ice)";
    }
}