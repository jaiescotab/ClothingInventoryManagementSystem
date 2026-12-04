import java.util.ArrayList;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.LinkedHashMap;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class InventoryManager {

    private ArrayList<Product> products;
    private ArrayList<StockTransaction> transactions;
    private ArrayList<Supplier> suppliers;
    private static final DateTimeFormatter TRANSACTION_FORMAT = DateTimeFormatter.ofPattern("MMMM d, yyyy hh:mm:ss a",
            Locale.ENGLISH);

    public InventoryManager() {
        products = new ArrayList<>();
        transactions = new ArrayList<>();
        suppliers = new ArrayList<>();

        if (!loadData()) {
            loadSampleData();
        }
    }

    private boolean loadData() {
        File file = new File("inventory.txt");

        if (!file.exists()) {
            return false;
        }

        try (java.util.Scanner fileInput = new java.util.Scanner(file)) {
            if (!fileInput.hasNextLine()
                    || !fileInput.nextLine().equals("INVENTORY_DATA")) {
                return false;
            }

            while (fileInput.hasNextLine()) {
                String[] data = fileInput.nextLine().split("\\|", -1);

                try {
                    if (data[0].equals("P") && data.length == 10) {
                        String id = data[2];
                        String name = data[3];
                        double price = Double.parseDouble(data[4]);
                        int quantity = Integer.parseInt(data[5]);
                        int reorderLevel = Integer.parseInt(data[6]);

                        if (data[1].equals("Tops")) {
                            products.add(new Tops(id, name, price, quantity,
                                    reorderLevel, data[7], data[8], data[9]));
                        } else if (data[1].equals("Bottoms")) {
                            products.add(new Bottoms(id, name, price, quantity,
                                    reorderLevel, data[7], data[8], data[9]));
                        } else if (data[1].equals("Outerwear")) {
                            products.add(new Outerwear(id, name, price, quantity,
                                    reorderLevel, data[7], data[8], data[9]));
                        }

                    } else if (data[0].equals("S") && data.length == 4) {
                        suppliers.add(new Supplier(data[1], data[2], data[3]));

                    } else if (data[0].equals("SP") && data.length == 3) {
                        Supplier supplier = findSupplierById(data[1]);
                        Product product = findProductById(data[2]);

                        if (supplier != null && product != null) {
                            supplier.addProduct(product);
                        }

                    } else if (data[0].equals("T") && data.length == 5) {
                        LocalDateTime timestamp;

                        try {
                            timestamp = LocalDateTime.parse(data[4], TRANSACTION_FORMAT);
                        } catch (java.time.format.DateTimeParseException e) {
                            timestamp = LocalDateTime.parse(data[4]);
                        }

                        transactions.add(new StockTransaction(
                                data[1], data[2], Integer.parseInt(data[3]), timestamp));
                    }

                } catch (Exception e) {
                    System.out.println("A saved record could not be loaded.");
                }
            }

            return true;

        } catch (FileNotFoundException e) {
            System.out.println("Unable to read saved inventory.");
            return false;
        }
    }

    private void loadSampleData() {

        // TOPS
        products.add(new Tops("T001", "Basic T-Shirt", 299.00, 20, 5, "M", "White", "Short Sleeve"));
        products.add(new Tops("T002", "Polo Shirt", 450.00, 15, 5, "L", "Black", "Short Sleeve"));
        products.add(new Tops("T003", "Crop Top", 350.00, 12, 4, "XS", "Pink", "Sleeveless"));
        products.add(new Tops("T004", "Long Sleeve Blouse", 550.00, 8, 3, "S", "Blue", "Long Sleeve"));

        // BOTTOMS
        products.add(new Bottoms("B001", "Straight Jeans", 899.00, 10, 3, "27", "Blue", "Full Length"));
        products.add(new Bottoms("B002", "Cargo Pants", 750.00, 14, 4, "28", "Black", "Full Length"));
        products.add(new Bottoms("B003", "Denim Shorts", 499.00, 18, 5, "26", "Light Blue", "Short"));
        products.add(new Bottoms("B004", "Wide Leg Trousers", 799.00, 7, 3, "30", "Beige", "Full Length"));

        // OUTERWEAR
        products.add(new Outerwear("O001", "Denim Jacket", 1200.00, 6, 2, "M", "Blue", "Jacket"));
        products.add(new Outerwear("O002", "Hoodie", 950.00, 10, 3, "L", "Gray", "Hoodie"));
        products.add(new Outerwear("O003", "Cardigan", 850.00, 9, 3, "S", "Cream", "Cardigan"));
        products.add(new Outerwear("O004", "Sweater", 1100.00, 5, 2, "L", "Black", "Sweater"));
    }

    public ArrayList<Product> getProducts() {
        return new ArrayList<>(products);
    }

    public ArrayList<StockTransaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    public ArrayList<Product> searchProductsByName(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }

        ArrayList<Product> searchResults = new ArrayList<>();

        for (Product product : products) {
            if (product.getName().toLowerCase().contains(name.toLowerCase())) {
                searchResults.add(product);
            }
        }
        return searchResults;
    }

    public void addProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        } else if (findProductById(product.getId()) != null) {
            throw new IllegalArgumentException("Product ID already exists.");
        } else {
            products.add(product);

            addTransaction(
                    new StockTransaction(
                            "Add Product",
                            product.getId(),
                            product.getQuantity(),
                            java.time.LocalDateTime.now()));
        }
    }

    public Product findProductById(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Product ID cannot be null or blank.");
        }
        for (Product product : products) {
            if (product.getId().equalsIgnoreCase(id)) {
                return product;
            }
        }
        return null;
    }

    public boolean updateProduct(String id, String name, double unitPrice,
            int reorderLevel, String[] details) {

        Product existingProduct = findProductById(id);

        if (existingProduct == null) {
            return false;
        }
        existingProduct.updateProductDetails(details);
        existingProduct.setName(name);
        existingProduct.setUnitPrice(unitPrice);
        existingProduct.setReorderLevel(reorderLevel);

        addTransaction(
                new StockTransaction(
                        "Update Product",
                        id,
                        existingProduct.getQuantity(),
                        LocalDateTime.now()));
        return true;
    }

    public boolean deleteProduct(String id) {

        Product product = findProductById(id);

        if (product != null) {
            products.remove(product);

            for (Supplier supplier : suppliers) {
                supplier.removeProductById(id);
            }
            addTransaction(
                    new StockTransaction(
                            "Delete Product",
                            product.getId(),
                            product.getQuantity(),
                            java.time.LocalDateTime.now()));
            return true;
        }
        return false;
    }

    private void addTransaction(StockTransaction transaction) {

        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null.");
        }
        transactions.add(transaction);
    }

    public boolean stockIn(String id, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        Product product = findProductById(id);
        if (product != null) {

            product.setQuantity(
                    product.getQuantity() + quantity);
            addTransaction(
                    new StockTransaction(
                            "Stock In",
                            id,
                            quantity,
                            java.time.LocalDateTime.now()));
            return true;
        }
        return false;
    }

    public boolean stockOut(String id, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        Product product = findProductById(id);

        if (product != null && product.getQuantity() >= quantity) {

            product.setQuantity(
                    product.getQuantity() - quantity);
            addTransaction(
                    new StockTransaction(
                            "Stock Out",
                            id,
                            quantity,
                            java.time.LocalDateTime.now()));
            return true;
        }
        return false;
    }

    public boolean undoLastTransaction() {

        if (transactions.isEmpty()) {
            return false;
        }
        StockTransaction lastTransaction = null;
        // Find the most recent stock movement
        for (int i = transactions.size() - 1; i >= 0; i--) {

            StockTransaction transaction = transactions.get(i);
            String type = transaction.getTransactionType();
            if (type.startsWith("Undo")) {
                return false;
            }

            if (type.equalsIgnoreCase("Stock In")
                    || type.equalsIgnoreCase("Stock Out")) {

                lastTransaction = transaction;
                break;
            }
        }
        if (lastTransaction == null) {
            return false;
        }
        Product product = findProductById(lastTransaction.getProductId());

        if (product == null) {
            return false;
        }

        int quantity = lastTransaction.getQuantity();
        String type = lastTransaction.getTransactionType();

        if (type.equalsIgnoreCase("Stock In")) {

            if (product.getQuantity() < quantity) {
                return false;
            }

            product.setQuantity(product.getQuantity() - quantity);

        } else {
            product.setQuantity(product.getQuantity() + quantity);
        }

        // Record the reversal.
        String reversalType = type.equalsIgnoreCase("Stock In")
                ? "Undo Stock In"
                : "Undo Stock Out";

        addTransaction(new StockTransaction(
                reversalType,
                product.getId(),
                quantity,
                LocalDateTime.now()));
        return true;
    }

    public ArrayList<Product> getLowStockProducts() {
        ArrayList<Product> lowStockProducts = new ArrayList<>();

        for (Product product : products) {
            if (product.getQuantity() <= product.getReorderLevel()) {
                lowStockProducts.add(product);
            }
        }
        return lowStockProducts;
    }

    private int calculateTotalUnits(int index) {
        // Base case
        if (index >= products.size()) {
            return 0;
        }
        // Recursive case
        return products.get(index).getQuantity()
                + calculateTotalUnits(index + 1);
    }

    public void sortByName(boolean ascending) {
        for (int i = 0; i < products.size() - 1; i++) {
            for (int j = i + 1; j < products.size(); j++) {
                int comparison = products.get(i).getName()
                        .compareToIgnoreCase(products.get(j).getName());

                if ((ascending && comparison > 0) || (!ascending && comparison < 0)) {
                    Product temp = products.get(i);
                    products.set(i, products.get(j));
                    products.set(j, temp);
                }
            }
        }
    }

    public void sortByPrice(boolean ascending) {
        for (int i = 0; i < products.size() - 1; i++) {
            for (int j = i + 1; j < products.size(); j++) {
                double firstPrice = products.get(i).getUnitPrice();
                double secondPrice = products.get(j).getUnitPrice();

                if ((ascending && firstPrice > secondPrice) || (!ascending && firstPrice < secondPrice)) {
                    Product temp = products.get(i);
                    products.set(i, products.get(j));
                    products.set(j, temp);
                }
            }
        }
    }

    public void sortByQuantity(boolean ascending) {
        for (int i = 0; i < products.size() - 1; i++) {
            for (int j = i + 1; j < products.size(); j++) {

                int firstQuantity = products.get(i).getQuantity();
                int secondQuantity = products.get(j).getQuantity();
                if ((ascending && firstQuantity > secondQuantity) || (!ascending && firstQuantity < secondQuantity)) {
                    Product temp = products.get(i);
                    products.set(i, products.get(j));
                    products.set(j, temp);
                }
            }
        }
    }

    public String generateSummaryReport() {
        int totalProducts = products.size();
        int totalUnits = calculateTotalUnits(0);
        double totalInventoryValue = 0;

        Map<String, Integer> counts = new LinkedHashMap<>();
        Map<String, Double> values = new LinkedHashMap<>();

        for (Product product : products) {
            double value = product.getInventoryValue();
            String category = product.getCategory();

            totalInventoryValue += value;

            counts.put(category, counts.getOrDefault(category, 0) + 1);
            values.put(category, values.getOrDefault(category, 0.0) + value);
        }
        String report = "";

        report += "\n===== INVENTORY SUMMARY REPORT =====\n";
        report += "Total Products: " + totalProducts + "\n";
        report += "Total Units: " + totalUnits + "\n";
        report += "Total Inventory Value: " + String.format("%.2f", totalInventoryValue) + "\n";

        report += "\n===== CATEGORY SUMMARY =====\n";

        for (String category : counts.keySet()) {
            report += category + " - Products: " + counts.get(category) + ", Inventory Value: "
                    + String.format("%.2f", values.get(category)) + "\n";
        }
        report += "\n===== LOW-STOCK PRODUCTS =====\n";

        ArrayList<Product> lowStockProducts = getLowStockProducts();

        if (lowStockProducts.isEmpty()) {
            report += "No low-stock products.\n";
        } else {
            for (Product product : lowStockProducts) {
                report += "ID: " + product.getId() + ", Name: " + product.getName() + ", Quantity: "
                        + product.getQuantity() + ", Reorder Level: " + product.getReorderLevel() + "\n";
            }
        }
        return report;
    }

    public void saveData() {
        try (PrintWriter writer = new PrintWriter("inventory.txt")) {
            writer.println("INVENTORY_DATA");

            // Save products
            for (Product product : products) {
                writer.println("P|" + product.getCategory()
                        + "|" + product.getId()
                        + "|" + product.getName()
                        + "|" + product.getUnitPrice()
                        + "|" + product.getQuantity()
                        + "|" + product.getReorderLevel()
                        + "|" + product.getStorageData());
            }
            // Save suppliers
            for (Supplier supplier : suppliers) {
                writer.println("S|" + supplier.getSupplierId()
                        + "|" + supplier.getSupplierName()
                        + "|" + supplier.getContactNumber());

                // Save each supplier's assigned products
                for (Product product : supplier.getProducts()) {
                    writer.println("SP|" + supplier.getSupplierId()
                            + "|" + product.getId());
                }
            }
            // Save transactions
            for (StockTransaction transaction : transactions) {
                writer.println("T|" + transaction.getTransactionType()
                        + "|" + transaction.getProductId()
                        + "|" + transaction.getQuantity()
                        + "|" + transaction.getTimestamp().format(TRANSACTION_FORMAT));
            }

            System.out.println("Inventory, suppliers, and transaction history saved successfully!");

        } catch (FileNotFoundException e) {
            System.out.println("Unable to save inventory data.");
        }
    }

    public void addSupplier(Supplier supplier) {
        if (supplier == null) {
            throw new IllegalArgumentException("Supplier cannot be null.");
        }
        for (Supplier existingSupplier : suppliers) {
            if (existingSupplier.getSupplierId().equals(supplier.getSupplierId())) {
                throw new IllegalArgumentException("Supplier ID already exists.");
            }
        }
        suppliers.add(supplier);
    }

    public Supplier findSupplierById(String supplierId) {
        for (Supplier supplier : suppliers) {
            if (supplier.getSupplierId().equalsIgnoreCase(supplierId)) {
                return supplier;
            }
        }
        return null;
    }

    public void assignProductToSupplier(String supplierId, String productId) {
        Supplier supplier = findSupplierById(supplierId);
        Product product = findProductById(productId);

        if (supplier == null) {
            throw new IllegalArgumentException("Supplier not found.");
        }
        if (product == null) {
            throw new IllegalArgumentException("Product not found.");
        }
        supplier.addProduct(product);
    }

    public ArrayList<Product> getProductsBySupplier(String supplierId) {
        Supplier supplier = findSupplierById(supplierId);

        if (supplier == null) {
            throw new IllegalArgumentException("Supplier not found.");
        }
        return supplier.getProducts();
    }

    public ArrayList<Product> getRestockListBySupplier(String supplierId) {
        Supplier supplier = findSupplierById(supplierId);

        if (supplier == null) {
            throw new IllegalArgumentException("Supplier not found.");
        }
        return supplier.getRestockList();
    }

    public ArrayList<Product> filterProducts(String category, double minPrice, double maxPrice, String stockStatus) {

        ArrayList<Product> filteredProducts = new ArrayList<>();

        for (Product product : products) {

            boolean matchesCategory = category.equalsIgnoreCase("All")
                    || product.getCategory().equalsIgnoreCase(category);

            boolean matchesPrice = product.getUnitPrice() >= minPrice
                    && product.getUnitPrice() <= maxPrice;

            boolean matchesStock = stockStatus.equalsIgnoreCase("All")
                    || (stockStatus.equalsIgnoreCase("In Stock")
                            && product.getQuantity() > product.getReorderLevel())
                    || (stockStatus.equalsIgnoreCase("Low Stock")
                            && product.getQuantity() > 0
                            && product.getQuantity() <= product.getReorderLevel())
                    || (stockStatus.equalsIgnoreCase("Out of Stock")
                            && product.getQuantity() == 0);

            if (matchesCategory && matchesPrice && matchesStock) {
                filteredProducts.add(product);
            }
        }
        return filteredProducts;
    }

    public double calculateCartSubtotal(ArrayList<CartItem> cart) {
        double subtotal = 0;

        for (CartItem item : cart) {
            subtotal += item.getSubtotal();
        }
        return subtotal;
    }

    public double calculateDiscount(double subtotal, int discountChoice) {
        if (discountChoice == 1) {
            return 0;
        } else if (discountChoice == 2) {
            return subtotal * 0.10;
        } else if (discountChoice == 3) {
            return subtotal * 0.05;
        }
        throw new IllegalArgumentException("Invalid discount choice.");
    }

    public double calculateTotal(double subtotal, double discount) {
        return subtotal - discount;
    }

    public boolean isValidPayment(double payment, double total) {
        return Double.isFinite(payment) && payment >= total;
    }

    public double calculateChange(double payment, double total) {
        return payment - total;
    }

    public boolean hasSufficientStock(
            ArrayList<CartItem> cart, Product product, int quantity) {

        if (product == null || quantity <= 0) {
            return false;
        }
        int totalQuantity = quantity;

        for (CartItem item : cart) {
            if (item.getProduct().getId().equalsIgnoreCase(product.getId())) {
                totalQuantity += item.getQuantity();
            }
        }
        return totalQuantity <= product.getQuantity();
    }

    public boolean processSale(ArrayList<CartItem> cart) {
        if (cart == null || cart.isEmpty()) {
            return false;
        }
        for (CartItem item : cart) {
            stockOut(item.getProduct().getId(), item.getQuantity());
        }
        return true;
    }
}