public abstract class MenuItem {
    protected int itemId;
    protected String name;
    protected double price;
    protected String portion;
    protected int stockQuantity;

    public MenuItem(int itemId, String name, double price, String portion, int stockQuantity) {
        this.itemId = itemId;
        this.name = name;
        this.price = price;
        this.portion = portion;
        this.stockQuantity = stockQuantity;
    }

    public int getItemId() { return itemId; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public String getPortion() { return portion; }
    public int getStockQuantity() { return stockQuantity; }

    public void setPrice(double price) { this.price = price; }
    public void setStockQuantity(int qty) { this.stockQuantity = qty; }
    public void addStock(int qty) { this.stockQuantity += qty; }
    public void reduceStock(int quantity) { this.stockQuantity -= quantity; }

    public boolean isAvailable() { return stockQuantity > 0; }
    public boolean isLowStock() { return stockQuantity <= 5 && stockQuantity > 0; }

    public abstract String getTag();

    public String getDetails() {
        String displayName = name + " " + getTag();
        String stockNote = isLowStock() ? " (Low Stock: " + stockQuantity + ")" : "";
        return String.format("%-4d %-28s PHP %6.2f  %-10s%s",
                itemId, displayName, price, portion, stockNote);
    }

    public String getAdminDetails() {
        String displayName = name + " " + getTag();
        String status = !isAvailable()
                ? "  * OUT OF STOCK *"
                : (isLowStock() ? "  * LOW STOCK! Only " + stockQuantity + " left *" : "");
        return String.format("%-4d %-28s PHP %6.2f  Stock: %-4d%s",
                itemId, displayName, price, stockQuantity, status);
    }
}