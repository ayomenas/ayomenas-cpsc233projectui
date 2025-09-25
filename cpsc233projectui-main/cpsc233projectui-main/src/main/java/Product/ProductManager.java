package Product;
import Product.PhysicalProduct;
import Product.DigitalProduct;
import java.util.*;
import Product.Product;
import Product.PhysicalProduct;
import Product.DigitalProduct;
import Product.ProductManager;
import Product.PhysicalProduct;


public class ProductManager {

    public enum Ranking {
        TOP_5, //RANKING ENUM
        BOTTOM_5,
        NONE,
        OVERALL
    }

    /**
     * A HashMap that stores the products with product codes as keys.
     * The value is the actual Product object.
     */
    public static Map<Integer, Product> productCodeHashMap = new HashMap<>();

    /**
     * A list that stores all products for quick access and manipulation.
     * This list contains both physical and digital products.
     */
    private static ArrayList<Product> productArrayList = new ArrayList<>();

    /**
     * A list that stores physical products for quick access and manipulation.
     * This list contains only physical products.
     */
    private static ArrayList<Product> PhysicalProductArrayList = new ArrayList<>();

    /**
     * A list that stores digital products for quick access and manipulation.
     * This list contains only digital products.
     */
    private static ArrayList<Product> DigitalProductArrayList = new ArrayList<>();


    /**
     * Clears all lists in preparation to load a file (overwrite)
     */
    public static void clearLists() {
        productCodeHashMap.clear();
        productArrayList.clear();
        PhysicalProductArrayList.clear();
        DigitalProductArrayList.clear();
    }


    /**
     * Adds a new product to the manager. This method adds the product to both
     * the HashMap (using the product code as key) and the ArrayList
     * (to track product codes).
     *
     * @param name   The name of the product.
     * @param inventoryQuantity The quantity of product in stock.
     * @param wholesalePrice  The price at which the product was purchased.
     * @param retailPrice    The price at which the product is sold.
     * @param quantitySold   The number of units of the product sold.
     * @param productCode    The unique identifier for the product.
     * @param category   The category of the product (e.g., ELECTRONICS, GROCERY).
     */
    public static void addPhysicalProduct(String name, int inventoryQuantity, double wholesalePrice,
                                  double retailPrice, int quantitySold, int productCode, PhysicalProduct.ProductCategory category) {
        //checks if key is already contained (not allowed) if so then overwrites
        if (productCodeHashMap.containsKey(productCode)) {
            Product productToOverwrite = productCodeHashMap.get(productCode);
            deleteProduct(productToOverwrite);
        }
        // Creating a new product with provided parameters
        PhysicalProduct product = new PhysicalProduct(name, inventoryQuantity, wholesalePrice, retailPrice, quantitySold, productCode, category);

        // Adding the product to the HashMap using the product code as the key
        productCodeHashMap.put(productCode, product);

        // Adding the product code to the ArrayList for tracking
        productArrayList.add(product);
        PhysicalProductArrayList.add(product);
    }

    /**
     * Adds a new product to the manager. This method adds the product to both
     * the HashMap (using the product code as key) and the ArrayList
     * (to track product codes).
     *
     * @param name   The name of the product.
     * @param wholesalePrice The price at which the product was purchased.
     * @param retailPrice  The price at which the product is sold.
     * @param quantitySold  The number of units of the product sold.
     * @param productCode  The unique identifier for the product.
     */
    public static void addDigitalProduct(String name, double wholesalePrice, double retailPrice, int quantitySold, int productCode) {
        //checks if key is already contained (not allowed) if so then overwrites
        if (productCodeHashMap.containsKey(productCode)) {
            Product productToOverwrite = productCodeHashMap.get(productCode);
            deleteProduct(productToOverwrite);
        }

        // Creating a new product with provided parameters
        DigitalProduct product = new DigitalProduct(name, wholesalePrice, retailPrice, quantitySold, productCode);

        // Adding the product to the HashMap using the product code as the key
        productCodeHashMap.put(productCode, product);
        // Adding the product code to the ArrayList for tracking
        productArrayList.add(product);
        DigitalProductArrayList.add(product);
    }



    /**
     * Returns the list of all products.
     *
     * @return An ArrayList of all products.
     */
    public static ArrayList<Product> getProductArrayList() {
        return productArrayList;
    }

    /**
     * Returns the list of physical products.
     *
     * @return An ArrayList of physical products.
     */
    public static ArrayList<Product> getPhysicalProductArrayList() {
        return PhysicalProductArrayList;
    }

    /**
     * Returns the list of digital products.
     *
     * @return An ArrayList of digital products.
     */
    public static ArrayList<Product> getDigitalProductArrayList() {
        return DigitalProductArrayList;
    }



    /**
     * Modifies the product code for an existing product.
     * This method updates both the HashMap and ArrayList.
     *
     * @param oldProductCode The current product code that needs to be changed.
     * @param newProductCode The new product code to assign to the product.
     */
    public static void modifyProductCode(int oldProductCode, int newProductCode) {
        Product productToChange = productCodeHashMap.get(oldProductCode);
        if (productToChange == null) {
            return;
        }

        // Check if a product with the new code already exists
        Product productWithNewCode = productCodeHashMap.get(newProductCode);
        if (productWithNewCode != null) {
            // Remove the old product with the conflicting code
            productArrayList.remove(productWithNewCode);
            if (productWithNewCode instanceof PhysicalProduct) {
                PhysicalProductArrayList.remove(productWithNewCode);
            } else if (productWithNewCode instanceof DigitalProduct) {
                DigitalProductArrayList.remove(productWithNewCode);
            }
            productCodeHashMap.remove(newProductCode);
        }

        // Remove the old code and update the product
        productCodeHashMap.remove(oldProductCode);
        productToChange.setProductCode(newProductCode);
        productCodeHashMap.put(newProductCode, productToChange);
    }



    /**
     * Deletes a product from the manager by its product code
     * This method removes the product from both the HashMap and ArrayList.
     *
     * @param product The product code of the product to delete.
     */
    public static void deleteProduct(Product product) {
        if (product != null) {
            // Removing the product code from the ArrayList
            productArrayList.removeIf(products -> products.equals(product));
            if (product instanceof PhysicalProduct) {
                PhysicalProductArrayList.removeIf(products -> products.equals(product));
            } else if (product instanceof DigitalProduct) {
                DigitalProductArrayList.removeIf(products -> products.equals(product));
            }
            // Removing the product from the HashMap using the product code as key
            productCodeHashMap.remove(product.getProductCode());
        }
    }

    /**
     * Generates a formatted string listing the top or bottom 5 products based on a specified ranking and comparator.
     *
     * @param ranking   The type of ranking to apply (TOP_5, BOTTOM_5, or NONE).
     * @param products  The list of products to rank.
     * @param comparator The comparator used to sort the products.
     * @param message   The message that determines which metric to display (e.g., "Profit Margin", "Revenue").
     * @return A formatted string of the top/bottom 5 products based on the metric, or null if no ranking is applied.
     */
    public static String topOrBottom5(Ranking ranking, List<Product> products, Comparator<Product> comparator, String message) {
        // Ensure that the ranking is not NONE, and that products is not null or empty
        if (ranking != Ranking.NONE && products != null && !products.isEmpty()) {

            // Sort the products according to the provided comparator (ascending order)
            products.sort(comparator);

            // If the ranking is TOP_5, reverse the sorted list to get the highest values at the top
            if (ranking == Ranking.TOP_5) {
                Collections.reverse(products);
            }

            // Limit the result to 5 products or fewer, depending on the size of the list
            int limit = Math.min(5, products.size());
            List<Product> result = products.subList(0, limit);

            // StringBuilder used to build the output string that lists the products
            StringBuilder sb = new StringBuilder();
            sb.append(message).append("\n\n");  // Start the list with the message (e.g., "Profit Margin", "Revenue")

            // Variable to keep track of the ranking position in the list (starts at 1)
            int listNumber = 1;

            // Check the message to determine which type of information to display
            if (message.equals("Profit Margin")) {
                // Loop through the result and append product names and their profit margins to the string
                for (Product product : result) {
                    sb.append(listNumber++)  // Add the current position to the list
                            .append(". ")  // Add a dot separator after the position
                            .append(product.getName())  // Append the product name
                            .append(" - ")  // Separator between name and profit margin
                            .append(String.format("%.2f", product.getProfitMargin()))  // Format and append the profit margin
                            .append("\n");  // New line after each product entry
                }
                return sb.toString();  // Return the formatted string
            } else if (message.equals("Revenue")) {
                // Loop through the result and append product names and their revenue to the string
                for (Product product : result) {
                    sb.append(listNumber++)  // Add the current position to the list
                            .append(". ")  // Add a dot separator after the position
                            .append(product.getName())  // Append the product name
                            .append(" - $")  // Prefix the revenue with a dollar sign
                            .append(String.format("%.2f", product.getRevenue()))  // Format and append the revenue
                            .append(" generated \n");  // New line after each product entry
                }
                return sb.toString();  // Return the formatted string
            } else if (message.equals("Sales")) {
                // Loop through the result and append product names and their sales numbers to the string
                for (Product product : result) {
                    sb.append(listNumber++)  // Add the current position to the list
                            .append(". ")  // Add a dot separator after the position
                            .append(product.getName())  // Append the product name
                            .append(" - ")  // Separator between name and number of sales
                            .append(String.format("%.2f", product.getRevenue()))  // Format and append the number of sales
                            .append(" in total revenue \n");  // New line after each product entry
                }
                return sb.toString();  // Return the formatted string
            } else if (message.equals("Recommend Items")) {
                // Loop through the result and only consider PhysicalProduct for inventory listing
                for (Product product : result) {
                    // Check if the product is an instance of PhysicalProduct
                    if (product instanceof PhysicalProduct) {
                        PhysicalProduct physical = (PhysicalProduct) product;  // Cast the product to PhysicalProduct
                        sb.append(listNumber++)  // Add the current position to the list
                                .append(". ")  // Add a dot separator after the position
                                .append(physical.getName())  // Append the product name
                                .append(" - ")  // Separator between name and inventory count
                                .append(physical.getInventoryQuantity())  // Append the inventory quantity of the physical product
                                .append(" units in inventory \n");  // New line after each product entry
                    }
                }
                return sb.toString();  // Return the formatted string
            }
        }
        // If no valid ranking is set or the list is invalid, return null
        return null;
    }



    /**
     * Calculates overall profit margins from all products
     * @return overall profit margin
     */
    public static String overallProfitMargins() {
        if (productCodeHashMap.isEmpty()) {
            return null; //if empty list returns null
        }
        float sum = 0;
        // Iterate through all products and accumulate the profit margin
        for (Product product : productCodeHashMap.values()) {
            sum += product.getProfitMargin();
        }

        StringBuilder sb = new StringBuilder();
        // Calculate and display the average profit margin
        float averageProfitMargins = sum / productCodeHashMap.size();
        sb.append("The Overall Profit Margins is: ").append(String.format("%.2f",averageProfitMargins));
        return sb.toString();
    }

    /**
     * Calculates overall revenue from all products
     * @return overall revenue
     */
    public static String overallRevenue() {
        if (productCodeHashMap.isEmpty()) {
            return null; //if empty return null
        }
        float sum = 0;
        // Iterate through all products and accumulate the revenue
        for (Product product : productCodeHashMap.values()) {
            sum += (float) product.getRevenue();
        }

        StringBuilder sb = new StringBuilder();
        // Calculate and display the average revenue
        sb.append("The Overall Revenue is: ").append(String.format("$%.2f", sum)).append(" generated.");
        return sb.toString();
    }


    /**
     * Calculates overall revenue from all products
     * @return overall revenue
     */
    public static String overallProfitsOrLosses() {
        if (productCodeHashMap.isEmpty()) {
            return null; //if empty return null
        }
        float sum = 0;
        // Iterate through all products and accumulate the revenue
        for (Product product : productCodeHashMap.values()) {
            sum += (float) product.getRevenue() * (float) product.getProfitMargin();
        }

        StringBuilder sb = new StringBuilder();
        // Calculate and display the overall profit

        if (sum > 0) {
            sb.append("The Overall Profit is: ").append(String.format("$%.2f", sum)).append(" generated.");
        } else {
            sb.append("The Overall Loss is: ").append(String.format("$%.2f", sum)).append(" generated.");
        }

        return sb.toString();
    }

}
