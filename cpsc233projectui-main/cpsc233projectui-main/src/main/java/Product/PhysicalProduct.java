package Product;

import java.util.Comparator;

public class PhysicalProduct extends Product implements Comparable<Product> {
    /**
     * Enum representing different product categories.
     */
    public enum ProductCategory {
        ELECTRONICS, GROCERY, CLOTHING, HOME, OTHERS
    }

    // Instance variables representing product attributes
    private int inventoryQuantity; // Available inventory
    private ProductCategory category; // Product category

    /**
     * Constructs a new PhysicalProduct with the specified properties.
     *
     * @param name  The name of the product.
     * @param inventoryQuantity The quantity of the product currently in inventory.
     * @param wholesalePrice The wholesale (cost) price of the product.
     * @param retailPrice The retail (selling) price of the product.
     * @param quantitySold The total number of units sold.
     * @param productCode The unique product code.
     * @param category The category to which this product belongs.
     */
    public PhysicalProduct(String name, int inventoryQuantity, double wholesalePrice, double retailPrice,
                           int quantitySold, int productCode, ProductCategory category) {
        // Call the superclass constructor to initialize common product attributes
        super(name, wholesalePrice, retailPrice, quantitySold, productCode);

        // Set the inventory quantity specific to physical products
        this.inventoryQuantity = inventoryQuantity;

        // Set the product category
        this.category = category;
    }



    /** @return The quantity of product available in inventory. */
    public int getInventoryQuantity() { return inventoryQuantity; }

    /** Sets the inventory quantity. */
    public void setInventoryQuantity(int inventoryQuantity) { this.inventoryQuantity = inventoryQuantity; }


    /** @return The product category. */
    public ProductCategory getCategory() { return category; }

    /** Sets the product category. */
    public void setCategory(ProductCategory category) { this.category = category; }


    /**
     * Calculates the sales percentage.
     *
     * @return The percentage of inventory that has been sold.
     */

    public double getSalesPercent() {
        if (this.getInventoryQuantity() == 0) {
            return 0.0; //if no inventory then its 0
        }   //otherwise its quantity sold / inventory
        return ((double) this.getQuantitySold() / this.getInventoryQuantity()) * 100;
    }

    /**
     * Returns a string representation of the product.
     * Includes product name, category, product code, inventory, sales data, prices, revenue, and profit margin.
     *
     * @return Formatted string containing product details.
     */
    @Override
    public String toString() {
        return String.format(
                "Product{name='%s', category=%s, productCode=%d, inventoryQuantity=%d, quantitySold=%d, wholesalePrice=%.2f, retailPrice=%.2f, revenue=%.2f, profitMargin=%.2f%%}",
                getName(), // Use getter instead of field
                getProductCode(),  // Use getter
                getQuantitySold(), // Use getter
                getWholesalePrice(),// Use getter
                getRetailPrice(), // Use getter
                getRevenue(), // Total revenue (retailPrice * quantitySold)
                getProfitMargin() * 100 // Profit margin converted to percentage
        );
    }

}
