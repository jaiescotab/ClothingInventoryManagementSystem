import java.util.Scanner;
import java.util.ArrayList;

public class InventoryApp {

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        InventoryManager inventory = new InventoryManager();
        int choice;

        do {
            System.out.println("\n===== INVENTORY MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Product");
            System.out.println("2. View All Products");
            System.out.println("3. Search Product");
            System.out.println("4. Update Product");
            System.out.println("5. Delete Product");
            System.out.println("6. Stock In");
            System.out.println("7. Stock Out");
            System.out.println("8. View Low-Stock Products");
            System.out.println("9. Sort Products");
            System.out.println("10. Generate Summary Report");
            System.out.println("11. View Transaction History");
            System.out.println("12. Advanced Search and Filters");
            System.out.println("13. Point-of-Sale");
            System.out.println("14. Supplier Management");
            System.out.println("15. Undo Last Transaction");
            System.out.println("0. Exit");

            choice = getValidChoice(input, 0, 15);

            switch (choice) {

                case 1:
                    addProduct(input, inventory);
                    break;
                case 2:
                    viewAllProducts(inventory);
                    break;
                case 3:
                    searchProduct(input, inventory);
                    break;
                case 4:
                    updateProduct(input, inventory);
                    break;
                case 5:
                    deleteProduct(input, inventory);
                    break;
                case 6:
                    stockIn(input, inventory);
                    break;
                case 7:
                    stockOut(input, inventory);
                    break;
                case 8:
                    viewLowStockProducts(inventory);
                    break;
                case 9:
                    sortProducts(input, inventory);
                    break;
                case 10:
                    generateSummaryReport(inventory);
                    break;
                case 11:
                    viewTransactionHistory(inventory);
                    break;
                case 12:
                    advancedSearchAndFilters(input, inventory);
                    break;
                case 13:
                    pointOfSale(input, inventory);
                    break;
                case 14:
                    supplierManagement(input, inventory);
                    break;
                case 15:
                    undoLastTransaction(inventory);
                    break;
                case 0:
                    inventory.saveData();
                    System.out.println("Exiting Inventory Management System...");
                    break;
                default:
                    System.out.println("This feature is not implemented yet.");
            }
        } while (choice != 0);
        input.close();
    }

    private static void addProduct(Scanner input, InventoryManager inventory) {
        System.out.println("\n===== ADD PRODUCT =====");
        System.out.println("1. Tops");
        System.out.println("2. Bottoms");
        System.out.println("3. Outerwear");

        int categoryChoice = getValidChoice(input, 1, 3);

        String id;

        while (true) {
            id = getNonEmptyInput(input, "Enter Product ID: ");

            if (inventory.findProductById(id) == null) {
                break;
            }
            System.out.println("Product ID already exists. Please enter another ID.");
        }
        String name = getNonEmptyInput(input, "Enter Product Name: ");
        double unitPrice = getValidPrice(input, "Enter Unit Price: ");
        int quantity = getValidNumber(input, "Enter Quantity: ");
        int reorderLevel = getValidNumber(input, "Enter Reorder Level: ");

        Product product;

        switch (categoryChoice) {
            case 1: {
                System.out.println("\n===== TOPS DETAILS =====");

                String size = getNonEmptyInput(input, "Enter Size: ");
                String color = getNonEmptyInput(input, "Enter Color: ");
                String sleeveType = getNonEmptyInput(input, "Enter Sleeve Type: ");

                product = new Tops(id, name, unitPrice, quantity,
                        reorderLevel, size, color, sleeveType);
                break;
            }
            case 2: {
                System.out.println("\n===== BOTTOMS DETAILS =====");

                String waistSize = getNonEmptyInput(input, "Enter Waist Size: ");
                String color = getNonEmptyInput(input, "Enter Color: ");
                String length = getNonEmptyInput(input, "Enter Length: ");

                product = new Bottoms(id, name, unitPrice, quantity,
                        reorderLevel, waistSize, color, length);
                break;
            }
            default: {
                System.out.println("\n===== OUTERWEAR DETAILS =====");

                String size = getNonEmptyInput(input, "Enter Size: ");
                String color = getNonEmptyInput(input, "Enter Color: ");
                String garmentType = getNonEmptyInput(input, "Enter Garment Type: ");

                product = new Outerwear(id, name, unitPrice, quantity,
                        reorderLevel, size, color, garmentType);
                break;
            }
        }
        try {
            inventory.addProduct(product);
            System.out.println("\nProduct added successfully!");
            System.out.println("Total Products: " + inventory.getProducts().size());
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void viewAllProducts(InventoryManager inventory) {
        System.out.println("\n===== ALL PRODUCTS =====");
        printProductTable(inventory.getProducts(), "No products found.");
    }

    private static void searchProduct(Scanner input, InventoryManager inventory) {
        System.out.println("\n===== SEARCH PRODUCT =====");
        System.out.println("1. Search by Product ID");
        System.out.println("2. Search by Product Name");

        int searchChoice = getValidChoice(input, 1, 2);

        if (searchChoice == 1) {
            String id = getNonEmptyInput(input, "Enter Product ID: ");
            Product product = inventory.findProductById(id);

            if (product != null) {
                System.out.println("\n===== PRODUCT FOUND =====");
                displayProduct(product);
            } else {
                System.out.println("No product found with that ID.");
            }
        } else {
            String name = getNonEmptyInput(input, "Enter Product Name: ");
            ArrayList<Product> foundProducts = inventory.searchProductsByName(name);

            System.out.println("\n===== SEARCH RESULTS =====");
            printProductTable(foundProducts, "No products found with that name.");
        }
    }

    private static void updateProduct(Scanner input, InventoryManager inventory) {
        System.out.println("\n===== UPDATE PRODUCT =====");

        String id = getNonEmptyInput(input, "Enter Product ID to update: ");
        Product existingProduct = inventory.findProductById(id);

        if (existingProduct == null) {
            System.out.println("Product not found.");
        } else {
            System.out.println("\n===== CURRENT PRODUCT DETAILS =====");
            displayProduct(existingProduct);

            System.out.println("\n===== ENTER UPDATED DETAILS =====");

            String name = getNonEmptyInput(input, "Enter New Product Name: ");
            double unitPrice = getValidPrice(input, "Enter Unit Price: ");
            int reorderLevel = getValidNumber(input, "Enter New Reorder Level: ");
            System.out.println("\nEnter the Product Details:");

            String[] labels = existingProduct.getDetailLabels();
            String[] details = new String[labels.length];

            for (int i = 0; i < labels.length; i++) {
                details[i] = getNonEmptyInput(
                        input, "Enter New " + labels[i] + ": ");
            }
            if (inventory.updateProduct(
                    id, name, unitPrice, reorderLevel, details)) {

                System.out.println("\nProduct updated successfully!");

                System.out.println("\n===== UPDATED PRODUCT DETAILS =====");
                displayProduct(existingProduct);
            } else {
                System.out.println("Product update failed.");

            }
        }
    }

    private static void deleteProduct(Scanner input, InventoryManager inventory) {
        System.out.println("\n===== DELETE PRODUCT =====");

        String id = getNonEmptyInput(input, "Enter Product ID to delete: ");
        Product product = inventory.findProductById(id);

        if (product == null) {
            System.out.println("Product not found.");
        } else {
            System.out.println("\n===== PRODUCT DETAILS =====");
            displayProduct(product);

            String confirmation;

            while (true) {
                confirmation = getNonEmptyInput(input,
                        "Are you sure you want to delete this product? (Y/N): ");

                if (confirmation.equalsIgnoreCase("Y")
                        || confirmation.equalsIgnoreCase("N")) {
                    break;
                }
                System.out.println("Invalid input. Please enter Y or N.");
            }
            if (confirmation.equalsIgnoreCase("Y")) {
                if (inventory.deleteProduct(id)) {
                    System.out.println("Product deleted successfully!");
                    System.out.println("Total Products: " + inventory.getProducts().size());
                } else {
                    System.out.println("Product deletion failed.");
                }
            } else {
                System.out.println("Product deletion cancelled.");
            }
        }
    }

    private static void stockIn(Scanner input, InventoryManager inventory) {
        System.out.println("\n===== STOCK IN =====");

        String id = getNonEmptyInput(input, "Enter Product ID: ");
        Product product = inventory.findProductById(id);

        if (product == null) {
            System.out.println("Product not found.");
        } else {
            int quantity = getValidNumber(input, "Enter quantity to add: ");

            while (quantity <= 0) {
                System.out.println("Quantity must be greater than zero.");
                quantity = getValidNumber(input, "Enter quantity to add: ");
            }
            if (inventory.stockIn(id, quantity)) {
                System.out.println("Stock added successfully!");
                System.out.println("Updated Quantity: " + product.getQuantity());
            } else {
                System.out.println("Stock in failed.");
            }
        }
    }

    private static void stockOut(Scanner input, InventoryManager inventory) {
        System.out.println("\n===== STOCK OUT =====");

        String id = getNonEmptyInput(input, "Enter Product ID: ");
        Product product = inventory.findProductById(id);

        if (product == null) {
            System.out.println("Product not found.");
        } else {
            int quantity = getValidNumber(input, "Enter quantity to remove: ");

            while (quantity <= 0) {
                System.out.println("Quantity must be greater than zero.");
                quantity = getValidNumber(input, "Enter quantity to remove: ");
            }
            if (inventory.stockOut(id, quantity)) {
                System.out.println("Stock removed successfully!");
                System.out.println("Updated Quantity: " + product.getQuantity());

                if (inventory.getLowStockProducts().contains(product)) {
                    System.out.println("WARNING: Product has reached its reorder level!");
                }
            } else {
                System.out.println("Stock out failed. Available quantity: "
                        + product.getQuantity());
            }
        }
    }

    private static void viewLowStockProducts(InventoryManager inventory) {
        System.out.println("\n===== LOW-STOCK PRODUCTS =====");

        ArrayList<Product> lowStockProducts = inventory.getLowStockProducts();
        printProductTable(lowStockProducts, "No low-stock products found.");
    }

    private static void sortProducts(Scanner input, InventoryManager inventory) {
        System.out.println("\n===== SORT PRODUCTS =====");
        System.out.println("1. Sort by Name");
        System.out.println("2. Sort by Price");
        System.out.println("3. Sort by Quantity");

        int sortChoice = getValidChoice(input, 1, 3);

        System.out.println("\n1. Ascending");
        System.out.println("2. Descending");

        int orderChoice = getValidChoice(input, 1, 2);
        boolean ascending = orderChoice == 1;

        if (sortChoice == 1) {
            inventory.sortByName(ascending);
        } else if (sortChoice == 2) {
            inventory.sortByPrice(ascending);
        } else {
            inventory.sortByQuantity(ascending);
        }
        System.out.println("\nProducts sorted successfully!");
        printProductTable(inventory.getProducts(), "No products found.");
    }

    private static void generateSummaryReport(InventoryManager inventory) {
        System.out.println(inventory.generateSummaryReport());
    }

    private static void viewTransactionHistory(InventoryManager inventory) {
        System.out.println("\n===== TRANSACTION HISTORY =====");

        ArrayList<StockTransaction> transactions = inventory.getTransactions();

        if (transactions.isEmpty()) {
            System.out.println("No transaction history found.");
        } else {
            for (StockTransaction transaction : transactions) {
                System.out.println("\n-------------------------");
                System.out.println("Transaction Type: " + transaction.getTransactionType());
                System.out.println("Product ID: " + transaction.getProductId());
                System.out.println("Quantity: " + transaction.getQuantity());
                System.out.println("Timestamp: " + transaction.getTimestamp().format(
                        java.time.format.DateTimeFormatter.ofPattern("MMMM d, yyyy hh:mm a")));
            }
        }
    }

    private static void advancedSearchAndFilters(Scanner input, InventoryManager inventory) {
        System.out.println("\n===== ADVANCED SEARCH AND FILTERS =====");
        System.out.println("1. All Categories");
        System.out.println("2. Tops");
        System.out.println("3. Bottoms");
        System.out.println("4. Outerwear");

        int categoryChoice = getValidChoice(input, 1, 4);
        String category = "";

        switch (categoryChoice) {
            case 1:
                category = "All";
                break;
            case 2:
                category = "Tops";
                break;
            case 3:
                category = "Bottoms";
                break;
            case 4:
                category = "Outerwear";
                break;
        }
        double minPrice = getValidPrice(input, "Minimum Price: ");
        double maxPrice = getValidPrice(input, "Maximum Price: ");

        if (maxPrice < minPrice) {
            System.out.println("Maximum price cannot be lower than minimum price.");
            return;
        }
        System.out.println("\nStock Status:");
        System.out.println("1. All");
        System.out.println("2. In Stock");
        System.out.println("3. Low Stock");
        System.out.println("4. Out of Stock");

        int stockChoice = getValidChoice(input, 1, 4);
        String stockStatus = "";

        switch (stockChoice) {
            case 1:
                stockStatus = "All";
                break;
            case 2:
                stockStatus = "In Stock";
                break;
            case 3:
                stockStatus = "Low Stock";
                break;
            case 4:
                stockStatus = "Out of Stock";
                break;
        }
        ArrayList<Product> filteredProducts = inventory.filterProducts(category, minPrice, maxPrice, stockStatus);

        System.out.println("\n===== FILTERED PRODUCTS =====");
        printProductTable(filteredProducts, "No matching products found.");
    }

    private static void undoLastTransaction(InventoryManager inventory) {
        if (inventory.undoLastTransaction()) {
            System.out.println("Last stock transaction undone successfully!");
        } else {
            System.out.println("No stock transaction available to undo.");
        }
    }

    private static String getNonEmptyInput(Scanner input, String message) {
        String value;

        while (true) {
            System.out.print(message);
            value = input.nextLine();

            if (value.isBlank()) {
                System.out.println("Input cannot be empty. Please try again.");
                continue;
            }
            if (value.contains("|")) {
                System.out.println("Input cannot contain |.");
                continue;
            }
            return value;
        }
    }

    private static int getValidNumber(Scanner input, String message) {
        while (true) {
            try {
                System.out.print(message);
                int number = Integer.parseInt(input.nextLine());

                if (number >= 0) {
                    return number;
                }
                System.out.println("Number cannot be negative.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    private static double getValidPrice(Scanner input, String message) {
        while (true) {
            try {
                System.out.print(message);
                double price = Double.parseDouble(input.nextLine());

                if (Double.isFinite(price) && price >= 0) {
                    return price;
                }
                System.out.println("Price must be a valid non-negative number.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }

    private static int getValidChoice(Scanner input, int minimum, int maximum) {
        while (true) {
            System.out.print("Enter your choice: ");

            try {
                int choice = Integer.parseInt(input.nextLine());

                if (choice >= minimum && choice <= maximum) {
                    return choice;
                }
                System.out.println("Invalid choice. Please enter a number from "
                        + minimum + " to " + maximum + ".");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }

    private static void pointOfSale(Scanner input, InventoryManager inventory) {

        ArrayList<CartItem> cart = new ArrayList<>();
        String addMore;

        do {
            System.out.println("\n===== POINT OF SALE =====");
            String id = getNonEmptyInput(input, "Enter Product ID: ");

            Product product = inventory.findProductById(id);

            if (product == null) {
                System.out.println("Product not found.");
            } else {
                System.out.println("Product: " + product.getName());
                System.out.println("Available Stock: " + product.getQuantity());
                System.out.printf("Unit Price: %.2f%n", product.getUnitPrice());

                int quantity = getValidNumber(input, "Enter Quantity: ");

                if (!inventory.hasSufficientStock(cart, product, quantity)) {
                    System.out.println("Invalid quantity or insufficient stock.");
                } else {
                    cart.add(new CartItem(product, quantity));
                    System.out.println("Product added to cart.");
                }
            }
            System.out.print("Add another product? (Y/N): ");
            addMore = input.nextLine();

        } while (addMore.equalsIgnoreCase("Y"));

        if (cart.isEmpty()) {
            System.out.println("Cart is empty.");
            return;
        }
        double subtotal = inventory.calculateCartSubtotal(cart);

        System.out.println("\n===== SHOPPING CART =====");

        for (CartItem item : cart) {
            System.out.printf("%s x %d = %.2f%n",
                    item.getProduct().getName(),
                    item.getQuantity(),
                    item.getSubtotal());
        }
        System.out.printf("Subtotal: %.2f%n", subtotal);

        System.out.println("\nDiscount:");
        System.out.println("1. No Discount");
        System.out.println("2. Bulk Discount");
        System.out.println("3. Loyalty Discount");

        int discountChoice = getValidChoice(input, 1, 3);

        double discount = inventory.calculateDiscount(subtotal, discountChoice);
        double total = inventory.calculateTotal(subtotal, discount);

        System.out.printf("Discount: %.2f%n", discount);
        System.out.printf("Total: %.2f%n", total);

        double payment = 0;
        boolean validPayment = false;

        while (!validPayment) {
            System.out.print("Enter Payment: ");

            try {
                payment = Double.parseDouble(input.nextLine());

                validPayment = inventory.isValidPayment(payment, total);

                if (!validPayment) {
                    System.out.println("Invalid or insufficient payment.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount.");
            }
        }
        if (!inventory.processSale(cart)) {
            System.out.println("Sale could not be completed. Insufficient stock.");
            return;
        }
        double change = inventory.calculateChange(payment, total);

        System.out.println("\n========== RECEIPT ==========");

        for (CartItem item : cart) {
            System.out.printf("%s x %d = %.2f%n", item.getProduct().getName(), item.getQuantity(), item.getSubtotal());
        }
        System.out.println("-----------------------------");
        System.out.printf("Subtotal: %.2f%n", subtotal);
        System.out.printf("Discount: %.2f%n", discount);
        System.out.printf("Total: %.2f%n", total);
        System.out.printf("Payment: %.2f%n", payment);
        System.out.printf("Change: %.2f%n", change);
        System.out.println("=============================");
        System.out.println("Thank you for shopping!");
    }

    private static void supplierManagement(
            Scanner input, InventoryManager inventory) {

        int choice;

        do {
            System.out.println("\n===== SUPPLIER MANAGEMENT =====");
            System.out.println("1. Add Supplier");
            System.out.println("2. Assign Product to Supplier");
            System.out.println("3. View Products by Supplier");
            System.out.println("4. View Restock List by Supplier");
            System.out.println("0. Back to Main Menu");

            choice = getValidChoice(input, 0, 4);

            switch (choice) {

                case 1: {
                    System.out.println("\n===== ADD SUPPLIER =====");

                    String id = getNonEmptyInput(input, "Enter Supplier ID: ");
                    String name = getNonEmptyInput(input, "Enter Supplier Name: ");
                    String contact = getNonEmptyInput(input, "Enter Contact Number: ");

                    try {
                        Supplier supplier = new Supplier(id, name, contact);
                        inventory.addSupplier(supplier);
                        System.out.println("Supplier added successfully!");
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                }
                case 2: {
                    System.out.println("\n===== ASSIGN PRODUCT TO SUPPLIER =====");

                    String supplierId = getNonEmptyInput(input, "Enter Supplier ID: ");
                    String productId = getNonEmptyInput(input, "Enter Product ID: ");

                    try {
                        inventory.assignProductToSupplier(supplierId, productId);
                        System.out.println("Product assigned successfully!");
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                }
                case 3: {
                    System.out.println("\n===== VIEW PRODUCTS BY SUPPLIER =====");

                    String supplierId = getNonEmptyInput(input, "Enter Supplier ID: ");

                    try {
                        ArrayList<Product> products = inventory.getProductsBySupplier(supplierId);

                        printProductTable(products, "No products assigned to this supplier.");
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                }
                case 4: {
                    System.out.println("\n===== SUPPLIER RESTOCK LIST =====");

                    String supplierId = getNonEmptyInput(input, "Enter Supplier ID: ");
                    try {
                        ArrayList<Product> restockList = inventory.getRestockListBySupplier(supplierId);

                        printProductTable(restockList, "No products need restocking.");
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                }
            }
        } while (choice != 0);
    }

    private static void displayProduct(Product product) {
        System.out.println("Product ID: " + product.getId());
        System.out.println("Product Name: " + product.getName());
        System.out.println("Category: " + product.getCategory());
        System.out.printf("Unit Price: %.2f%n", product.getUnitPrice());
        System.out.println("Quantity: " + product.getQuantity());
        System.out.println("Reorder Level: " + product.getReorderLevel());
        System.out.println("Additional Details: " + product.getProductInfo());
    }

    private static void printProductTable(ArrayList<Product> products, String emptyMessage) {
        if (products.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        System.out.printf("%-10s %-22s %-12s %-12s %-10s %-12s %s%n",
                "ID", "NAME", "CATEGORY", "PRICE", "QUANTITY", "REORDER", "ADDITIONAL DETAILS");
        System.out.println("-".repeat(110));

        for (Product p : products) {
            System.out.printf("%-10s %-22s %-12s %-12.2f %-10d %-12d %s%n",
                    p.getId(), p.getName(), p.getCategory(), p.getUnitPrice(),
                    p.getQuantity(), p.getReorderLevel(), p.getProductInfo());
        }
    }
}