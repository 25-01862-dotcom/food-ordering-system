import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class Order {
    private static int nextOrderNumber = 1001;
    private static double totalSales = 0;
    private static double totalVATCollected = 0;
    private static int completedOrdersCount = 0;
    private static Map<String, Integer> itemSalesCount = new LinkedHashMap<>();

    private int orderId;
    private ArrayList<OrderItem> items = new ArrayList<>();
    private boolean isSeniorOrPwd = false;

    public Order() {
        this.orderId = nextOrderNumber++;
    }

    private static class OrderItem {
        MenuItem item;
        int quantity;

        OrderItem(MenuItem item, int quantity) {
            this.item = item;
            this.quantity = quantity;
        }

        double subtotal() {
            return item.getPrice() * quantity;
        }
    }

    public int getOrderId() {
        return orderId;
    }

    public int getQuantityInCart(MenuItem menuItem) {
        for (OrderItem oi : items) {
            if (oi.item.getItemId() == menuItem.getItemId()) {
                return oi.quantity;
            }
        }
        return 0;
    }

    public boolean addItem(MenuItem item, int quantity) {
        int currentInCart = getQuantityInCart(item);
        if (quantity < 1 || (currentInCart + quantity) > item.getStockQuantity()) {
            return false;
        }

        for (OrderItem oi : items) {
            if (oi.item.getItemId() == item.getItemId()) {
                oi.quantity += quantity;
                return true;
            }
        }

        items.add(new OrderItem(item, quantity));
        return true;
    }

    public boolean updateItemQuantity(int index, int newQuantity) {
        if (index < 0 || index >= items.size()) {
            return false;
        }
        OrderItem oi = items.get(index);
        if (newQuantity == 0) {
            items.remove(index);
            return true;
        }
        if (newQuantity < 0 || newQuantity > oi.item.getStockQuantity()) {
            return false;
        }
        oi.quantity = newQuantity;
        return true;
    }

    public boolean removeItem(int index) {
        if (index >= 0 && index < items.size()) {
            items.remove(index);
            return true;
        }
        return false;
    }

    public void clearOrder() {
        items.clear();
        isSeniorOrPwd = false;
    }

    public boolean isOrderEmpty() {
        return items.isEmpty();
    }

    public void setSeniorOrPwd(boolean seniorOrPwd) {
        this.isSeniorOrPwd = seniorOrPwd;
    }

    public boolean isSeniorOrPwd() {
        return isSeniorOrPwd;
    }

    public double getSubtotal() {
        double total = 0;
        for (OrderItem oi : items) {
            total += oi.subtotal();
        }
        return total;
    }

    public double getDiscount() {
        return isSeniorOrPwd ? getSubtotal() * 0.20 : 0.0;
    }

    public double getVAT() {
        return isSeniorOrPwd ? 0.0 : getSubtotal() * 0.12;
    }

    public double getGrandTotal() {
        return (getSubtotal() - getDiscount()) + getVAT();
    }

    public void finalizeOrder(double cashTendered) {
        double grandTotal = getGrandTotal();
        double vat = getVAT();
        double change = cashTendered - grandTotal;

        for (OrderItem oi : items) {
            oi.item.reduceStock(oi.quantity);
            itemSalesCount.put(
                oi.item.getName(),
                itemSalesCount.getOrDefault(oi.item.getName(), 0) + oi.quantity
            );
        }

        totalSales += grandTotal;
        totalVATCollected += vat;
        completedOrdersCount++;

        printReceipt(cashTendered, change);
        clearOrder();
        this.orderId = nextOrderNumber++;
    }

    private void printReceipt(double cashTendered, double change) {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        System.out.println("\n================ OFFICIAL RECEIPT ================");
        System.out.println("Order ID : ORD-" + orderId);
        System.out.println("Date/Time: " + LocalDateTime.now().format(dtf));
        System.out.println("--------------------------------------------------");
        System.out.printf("%-25s %-6s %-12s%n", "ITEM", "QTY", "SUBTOTAL");
        System.out.println("--------------------------------------------------");
        for (OrderItem oi : items) {
            System.out.printf("%-25s %-6d PHP %8.2f%n",
                    oi.item.getName(), oi.quantity, oi.subtotal());
        }
        System.out.println("--------------------------------------------------");
        System.out.printf("%-32s PHP %8.2f%n", "SUBTOTAL:", getSubtotal());
        if (isSeniorOrPwd) {
            System.out.printf("%-32s-PHP %8.2f%n", "SENIOR/PWD DISCOUNT (20%):", getDiscount());
            System.out.printf("%-32s PHP %8.2f%n", "VAT (EXEMPT):", 0.00);
        } else {
            System.out.printf("%-32s PHP %8.2f%n", "VAT (12%):", getVAT());
        }
        System.out.printf("%-32s PHP %8.2f%n", "GRAND TOTAL:", getGrandTotal());
        System.out.printf("%-32s PHP %8.2f%n", "CASH TENDERED:", cashTendered);
        System.out.printf("%-32s PHP %8.2f%n", "CHANGE:", change);
        System.out.println("==================================================");
        System.out.println("         Thank you! Please come again.\n");
    }

    public static double getTotalSales() {
        return totalSales;
    }

    public static double getTotalVAT() {
        return totalVATCollected;
    }

    public static int getCompletedOrdersCount() {
        return completedOrdersCount;
    }

    public static Map<String, Integer> getItemSalesCount() {
        return itemSalesCount;
    }

    public static void resetDailySales() {
        totalSales = 0;
        totalVATCollected = 0;
        completedOrdersCount = 0;
        itemSalesCount.clear();
    }

    public void displayOrder() {
        if (items.isEmpty()) {
            System.out.println("\nYour order is empty.\n");
            return;
        }
        System.out.println("\n================= YOUR ORDER (ORD-" + orderId + ") =================");
        System.out.printf("%-4s %-25s %-8s %-12s%n", "#", "ITEM", "QTY", "SUBTOTAL");
        System.out.println("------------------------------------------------------");
        for (int i = 0; i < items.size(); i++) {
            OrderItem oi = items.get(i);
            System.out.printf("%-4d %-25s %-8d PHP %8.2f%n",
                    (i + 1), oi.item.getName(), oi.quantity, oi.subtotal());
        }
        System.out.println("------------------------------------------------------");
        System.out.printf("%-39s PHP %8.2f%n", "SUBTOTAL:", getSubtotal());
        if (isSeniorOrPwd) {
            System.out.printf("%-39s-PHP %8.2f%n", "SENIOR/PWD DISCOUNT (20%):", getDiscount());
            System.out.printf("%-39s PHP %8.2f%n", "VAT (EXEMPT):", 0.00);
        } else {
            System.out.printf("%-39s PHP %8.2f%n", "VAT (12%):", getVAT());
        }
        System.out.printf("%-39s PHP %8.2f%n", "GRAND TOTAL:", getGrandTotal());
        System.out.println("======================================================\n");
    }
}