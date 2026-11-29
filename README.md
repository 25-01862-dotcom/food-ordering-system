# Food Ordering System (Java OOP 101)

A console-based Point-of-Sale (POS) and inventory management system developed in Java to demonstrate core Object-Oriented Programming (OOP) principles.

## Features

### Customer Mode
- **Browse Menu:** View available food and drink items organized by category with real-time low-stock alerts.
- **Order Management:** Add items to cart, update item quantities, remove single items, or clear the entire order.
- **Discount & Tax Computation:** Automatically computes 12% VAT or applies a 20% Senior Citizen / PWD discount with VAT exemption.
- **Checkout & Official Receipt:** Validates cash payments, calculates change, deducts purchased quantities from stock, and prints a formatted official receipt with timestamp and Order ID.

### Admin Mode
- **Inventory Tracking:** View all menu items with current stock counts (`LOW STOCK` and `OUT OF STOCK` indicators).
- **Stock & Menu Management:** Add stock, set exact stock quantities, add new food or drink items, update prices, and remove items from the menu.
- **Sales Reporting:** View or reset the Daily Sales Summary (completed orders count, total VAT collected, total gross sales, and per-item sales breakdown).

## Project Structure & Contributors
- `Main.java` – Application entry point, role-based login/navigation menus, and input validation helpers. *(Assigned: Nico)*
- `MenuItem.java` – Abstract base class defining shared product attributes, stock operations, and display formatting. *(Assigned: Nico)*
- `Order.java` – Manages active customer carts (`OrderItem`), calculates totals/discounts/VAT, generates receipts, and records daily sales. *(Assigned: Nico)*
- `Food.java` – Subclass of `MenuItem` representing food products (`Hot` / `Cold`). *(Assigned: Reniel)*
- `Drink.java` – Subclass of `MenuItem` representing beverage products (`Iced` / `No Ice`). *(Assigned: Wency)*

## How to Run

### Option 1: Using Terminal / Command Prompt
* **Step 1: Download or clone the repository**
  ```bash
  git clone [https://github.com/25-01862-dotcom/food-ordering-system.git](https://github.com/25-01862-dotcom/food-ordering-system.git)
  cd food-ordering-system
