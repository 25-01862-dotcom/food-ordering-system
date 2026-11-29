import java.util.ArrayList;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static Scanner input = new Scanner(System.in);
    private static ArrayList<MenuItem> menu = new ArrayList<>();
    private static Order currentOrder = new Order();
    private static int nextMenuId = 1;

    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "admin123";

    public static void main(String[] args) {
        initializeMenu();
        System.out.println("==========================================");
        System.out.println("          FOOD ORDERING SYSTEM");
        System.out.println("==========================================\n");

        while (true) {
            System.out.println("----------- LOGIN MENU -----------");
            System.out.println("[1] Login as Customer");
            System.out.println("[2] Login as Admin");
            System.out.println("[3] Exit");

            int loginChoice = readIntInRange("Enter your choice (1-3): ", 1, 3);

            switch (loginChoice) {
                case 1:
                    System.out.println("\nWelcome, Customer!");
                    customerMenu();
                    break;
                case 2:
                    if (adminLogin()) {
                        System.out.println("\nWelcome, Admin!");
                        adminMenu();
                    }
                    break;
                case 3:
                    System.out.println("\n==========================================");
                    System.out.println("FINAL DAILY SALES SUMMARY");
                    System.out.println("==========================================");
                    displaySalesSummary();
                    System.out.println("Thank you for using our system! Goodbye.");
                    System.exit(0);
                    break;
            }
        }
    }

    // ==================== INITIALIZATION & HELPERS ====================

    private static void initializeMenu() {
        menu.add(new Food(nextMenuId++, "Chicken Sandwich", 45.00, "1 pc", 50, true));
        menu.add(new Food(nextMenuId++, "Pork Siomai (6pcs)", 35.00, "6 pcs", 40, true));
        menu.add(new Food(nextMenuId++, "Fried Rice", 20.00, "1 bowl", 100, true));
        menu.add(new Food(nextMenuId++, "Spaghetti", 50.00, "1 serving", 5, true));
        menu.add(new Drink(nextMenuId++, "Iced Tea", 25.00, "12oz", 80, true));
        menu.add(new Drink(nextMenuId++, "Hot Coffee", 30.00, "8oz", 3, false));
        menu.add(new Drink(nextMenuId++, "Mineral Water", 15.00, "500ml", 120, false));
    }

    private static MenuItem findMenuItemById(int id) {
        for (MenuItem item : menu) {
            if (item.getItemId() == id) {
                return item;
            }
        }
        return null;
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (input.hasNextInt()) {
                int val = input.nextInt();
                input.nextLine();
                return val;
            }
            System.out.println("Invalid input! Please enter a valid whole number.\n");
            input.nextLine();
        }
    }

    private static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int val = readInt(prompt);
            if (val >= min && val <= max) {
                return val;
            }
            System.out.println("Choice must be between " + min + " and " + max + ". Try again.\n");
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (input.hasNextDouble()) {
                double val = input.nextDouble();
                input.nextLine();
                return val;
            }
            System.out.println("Invalid input! Please enter a valid amount.\n");
            input.nextLine();
        }
    }

    // ==================== MENU DISPLAYS ====================

    private static void viewMenu() {
        System.out.println("\n========================= MENU =========================");
        System.out.printf("%-4s %-28s %-11s %-10s%n", "ID", "ITEM", "PRICE", "PORTION");
        System.out.println("--------------------------------------------------------");
        System.out.println("--- FOOD ---");
        for (MenuItem item : menu) {
            if (item instanceof Food && item.isAvailable()) {
                System.out.println(item.getDetails());
            }
        }
        System.out.println("\n--- DRINKS ---");
        for (MenuItem item : menu) {
            if (item instanceof Drink && item.isAvailable()) {
                System.out.println(item.getDetails());
            }
        }
        System.out.println("========================================================\n");
    }

    private static void viewMenuAdmin() {
        System.out.println("\n==================== MENU (ADMIN) ====================");
        System.out.printf("%-4s %-28s %-11s %-15s%n", "ID", "ITEM", "PRICE", "STOCK");
        System.out.println("------------------------------------------------------");
        for (MenuItem item : menu) {
            System.out.println(item.getAdminDetails());
        }
        System.out.println("======================================================\n");
    }

    // ==================== CUSTOMER FLOW ====================

    private static void customerMenu() {
        while (true) {
            System.out.println("----------- CUSTOMER MENU -----------");
            System.out.println("[1] View Menu");
            System.out.println("[2] Add Item to Order");
            System.out.println("[3] Update Item Quantity in Order");
            System.out.println("[4] Remove Item / Clear Order");
            System.out.println("[5] View Order & Total");
            System.out.println("[6] Toggle Senior/PWD Discount (20%)");
            System.out.println("[7] Confirm & Pay Order");
            System.out.println("[8] Logout");

            int choice = readIntInRange("Enter your choice (1-8): ", 1, 8);

            switch (choice) {
                case 1:
                    viewMenu();
                    break;
                case 2:
                    addItemToOrder();
                    break;
                case 3:
                    updateOrderQuantity();
                    break;
                case 4:
                    removeItemFromOrder();
                    break;
                case 5:
                    currentOrder.displayOrder();
                    break;
                case 6:
                    toggleDiscount();
                    break;
                case 7:
                    confirmOrder();
                    break;
                case 8:
                    System.out.println("Logged out successfully.\n");
                    return;
            }
        }
    }

    private static void addItemToOrder() {
        viewMenu();
        while (true) {
            int id = readInt("Enter Item ID to order (0 to cancel): ");
            if (id == 0) {
                System.out.println("Cancelled.\n");
                return;
            }

            MenuItem selected = findMenuItemById(id);
            if (selected == null || !selected.isAvailable()) {
                System.out.println("Item not found or out of stock. Try again.\n");
                continue;
            }

            int alreadyInCart = currentOrder.getQuantityInCart(selected);
            int remainingAvailable = selected.getStockQuantity() - alreadyInCart;

            if (remainingAvailable <= 0) {
                System.out.println("You already have all available stock (" + selected.getStockQuantity() + ") in your cart.\n");
                continue;
            }

            System.out.println("Selected: " + selected.getName() + " | Available to add: " + remainingAvailable);
            int qty = readInt("Enter quantity (0 to cancel): ");
            if (qty == 0) {
                System.out.println("Cancelled.\n");
                return;
            }

            if (currentOrder.addItem(selected, qty)) {
                System.out.println("Added " + qty + "x " + selected.getName() + " to your order!\n");
                return;
            } else {
                System.out.println("Invalid quantity. Must be between 1 and " + remainingAvailable + ".\n");
            }
        }
    }

    private static void updateOrderQuantity() {
        currentOrder.displayOrder();
        if (currentOrder.isOrderEmpty()) return;

        int num = readInt("Enter item # to update (0 to cancel): ");
        if (num == 0) {
            System.out.println("Cancelled.\n");
            return;
        }

        int newQty = readInt("Enter new quantity (0 to remove item): ");
        if (currentOrder.updateItemQuantity(num - 1, newQty)) {
            System.out.println("Order updated!\n");
        } else {
            System.out.println("Invalid item number or quantity exceeds available stock.\n");
        }
    }

    private static void removeItemFromOrder() {
        currentOrder.displayOrder();
        if (currentOrder.isOrderEmpty()) return;

        System.out.println("[1] Remove a single item");
        System.out.println("[2] Clear entire order");
        System.out.println("[0] Cancel");
        int option = readIntInRange("Choose an option: ", 0, 2);

        if (option == 0) {
            System.out.println("Cancelled.\n");
        } else if (option == 2) {
            currentOrder.clearOrder();
            System.out.println("All items cleared from your order!\n");
        } else {
            int num = readInt("Enter the item # to remove (0 to cancel): ");
            if (num == 0) {
                System.out.println("Cancelled.\n");
                return;
            }
            if (currentOrder.removeItem(num - 1)) {
                System.out.println("Item removed!\n");
            } else {
                System.out.println("Invalid item number.\n");
            }
        }
    }

    private static void toggleDiscount() {
        boolean newState = !currentOrder.isSeniorOrPwd();
        currentOrder.setSeniorOrPwd(newState);
        if (newState) {
            System.out.println("Senior Citizen / PWD Discount (20% + VAT Exempt) APPLIED.\n");
        } else {
            System.out.println("Senior Citizen / PWD Discount REMOVED.\n");
        }
    }

    private static void confirmOrder() {
        currentOrder.displayOrder();
        if (currentOrder.isOrderEmpty()) {
            return;
        }

        int ans = readIntInRange("Proceed to payment? (1 = Yes, 2 = No): ", 1, 2);
        if (ans == 2) {
            System.out.println("Checkout cancelled.\n");
            return;
        }

        double totalDue = currentOrder.getGrandTotal();
        while (true) {
            double cash = readDouble(String.format("Total Due: PHP %.2f | Enter cash payment (0 to cancel): ", totalDue));
            if (cash == 0) {
                System.out.println("Payment cancelled.\n");
                return;
            }
            if (cash < totalDue) {
                System.out.printf("Insufficient payment! You still need PHP %.2f more.%n%n", (totalDue - cash));
            } else {
                currentOrder.finalizeOrder(cash);
                System.out.println("Order confirmed and stock updated!\n");
                return;
            }
        }
    }

    // ==================== ADMIN FLOW ====================

    private static boolean adminLogin() {
        System.out.println("\n--- ADMIN LOGIN ---");
        System.out.print("Username: ");
        String user = input.nextLine();
        System.out.print("Password: ");
        String pass = input.nextLine();

        if (user.equals(ADMIN_USER) && pass.equals(ADMIN_PASS)) {
            System.out.println("Login successful!\n");
            return true;
        } else {
            System.out.println("Incorrect username or password. Try again.\n");
            return false;
        }
    }

    private static void adminMenu() {
        while (true) {
            System.out.println("----------- ADMIN MENU -----------");
            System.out.println("[1] View Menu & Stock");
            System.out.println("[2] Add Stock to Item");
            System.out.println("[3] Set Exact Stock Quantity");
            System.out.println("[4] Add New Menu Item");
            System.out.println("[5] Update Item Price");
            System.out.println("[6] Remove Menu Item");
            System.out.println("[7] View Daily Sales Summary");
            System.out.println("[8] Reset Daily Sales");
            System.out.println("[9] Logout");

            int choice = readIntInRange("Enter your choice (1-9): ", 1, 9);

            switch (choice) {
                case 1:
                    viewMenuAdmin();
                    break;
                case 2:
                    addStockMenu();
                    break;
                case 3:
                    updateStockMenu();
                    break;
                case 4:
                    addNewMenuItem();
                    break;
                case 5:
                    updateItemPrice();
                    break;
                case 6:
                    removeMenuItem();
                    break;
                case 7:
                    displaySalesSummary();
                    break;
                case 8:
                    Order.resetDailySales();
                    System.out.println("Daily sales data has been reset.\n");
                    break;
                case 9:
                    System.out.println("Logged out successfully.\n");
                    return;
            }
        }
    }

    private static void addStockMenu() {
        viewMenuAdmin();
        while (true) {
            int itemId = readInt("Enter Item ID to add stock (0 to cancel): ");
            if (itemId == 0) {
                System.out.println("Cancelled.\n");
                return;
            }

            MenuItem selectedItem = findMenuItemById(itemId);
            if (selectedItem == null) {
                System.out.println("Item ID not found. Try again.\n");
                continue;
            }

            int qty = readInt("Enter quantity to add: ");
            if (qty <= 0) {
                System.out.println("Quantity must be at least 1.\n");
                continue;
            }

            selectedItem.addStock(qty);
            System.out.println("Added " + qty + " stock to " + selectedItem.getName() + "!\n");
            return;
        }
    }

    private static void updateStockMenu() {
        viewMenuAdmin();
        while (true) {
            int itemId = readInt("Enter Item ID to set stock (0 to cancel): ");
            if (itemId == 0) {
                System.out.println("Cancelled.\n");
                return;
            }

            MenuItem selectedItem = findMenuItemById(itemId);
            if (selectedItem == null) {
                System.out.println("Item ID not found. Try again.\n");
                continue;
            }

            int newQty = readInt("Enter NEW stock quantity (0 or higher): ");
            if (newQty < 0) {
                System.out.println("Stock quantity cannot be negative.\n");
                continue;
            }

            selectedItem.setStockQuantity(newQty);
            System.out.println("Stock for " + selectedItem.getName() + " updated to " + newQty + "!\n");
            return;
        }
    }

    private static void addNewMenuItem() {
        System.out.println("\n--- ADD NEW MENU ITEM ---");
        int type = readIntInRange("Select Type (1 = Food, 2 = Drink, 0 = Cancel): ", 0, 2);
        if (type == 0) {
            System.out.println("Cancelled.\n");
            return;
        }

        System.out.print("Enter Item Name: ");
        String name = input.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Item name cannot be empty.\n");
            return;
        }

        double price = readDouble("Enter Price (PHP): ");
        if (price <= 0) {
            System.out.println("Price must be greater than 0.\n");
            return;
        }

        System.out.print("Enter Portion/Size (e.g., 1 pc, 12oz): ");
        String portion = input.nextLine().trim();

        int stock = readInt("Enter Initial Stock Quantity: ");
        if (stock < 0) stock = 0;

        if (type == 1) {
            int hotChoice = readIntInRange("Is it served Hot? (1 = Yes, 2 = No): ", 1, 2);
            menu.add(new Food(nextMenuId++, name, price, portion, stock, hotChoice == 1));
        } else {
            int iceChoice = readIntInRange("Does it have Ice? (1 = Yes, 2 = No): ", 1, 2);
            menu.add(new Drink(nextMenuId++, name, price, portion, stock, iceChoice == 1));
        }

        System.out.println("New item '" + name + "' added to the menu!\n");
    }

    private static void updateItemPrice() {
        viewMenuAdmin();
        int itemId = readInt("Enter Item ID to update price (0 to cancel): ");
        if (itemId == 0) {
            System.out.println("Cancelled.\n");
            return;
        }

        MenuItem selected = findMenuItemById(itemId);
        if (selected == null) {
            System.out.println("Item ID not found.\n");
            return;
        }

        double newPrice = readDouble("Enter new price for " + selected.getName() + ": ");
        if (newPrice <= 0) {
            System.out.println("Price must be greater than 0.\n");
            return;
        }

        selected.setPrice(newPrice);
        System.out.printf("Price updated to PHP %.2f!%n%n", newPrice);
    }

    private static void removeMenuItem() {
        viewMenuAdmin();
        int itemId = readInt("Enter Item ID to remove (0 to cancel): ");
        if (itemId == 0) {
            System.out.println("Cancelled.\n");
            return;
        }

        MenuItem selected = findMenuItemById(itemId);
        if (selected == null) {
            System.out.println("Item ID not found.\n");
            return;
        }

        menu.remove(selected);
        System.out.println("Removed '" + selected.getName() + "' from the menu.\n");
    }

    private static void displaySalesSummary() {
        System.out.println("\n============= DAILY SALES SUMMARY =============");
        System.out.println("Completed Orders : " + Order.getCompletedOrdersCount());
        System.out.printf("Total VAT        : PHP %.2f%n", Order.getTotalVAT());
        System.out.printf("Total Gross Sales: PHP %.2f%n", Order.getTotalSales());
        System.out.println("-----------------------------------------------");
        System.out.println("Items Sold Breakdown:");
        Map<String, Integer> salesMap = Order.getItemSalesCount();
        if (salesMap.isEmpty()) {
            System.out.println("  No items sold yet.");
        } else {
            for (Map.Entry<String, Integer> entry : salesMap.entrySet()) {
                System.out.printf("  %-25s : %d sold%n", entry.getKey(), entry.getValue());
            }
        }
        System.out.println("===============================================\n");
    }
}