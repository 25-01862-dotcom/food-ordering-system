public class Food extends MenuItem {
    private boolean isHot;

    public Food(int itemId, String name, double price, String portion, int stockQuantity, boolean isHot) {
        super(itemId, name, price, portion, stockQuantity);
        this.isHot = isHot;
    }

    public boolean isHot() { return isHot; }

    @Override
    public String getTag() {
        return isHot ? "(Hot)" : "(Cold)";
    }
}