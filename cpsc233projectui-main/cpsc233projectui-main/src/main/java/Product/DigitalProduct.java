package Product;

import java.util.Comparator;

public class DigitalProduct extends Product implements Comparable<Product> {


    /**
     * Constructs a new DigitalProduct with the specified properties.
     *
     * @param name The name of the digital product.
     * @param wholesalePrice The wholesale (cost) price of the product.
     * @param retailPrice The retail (selling) price of the product.
     * @param quantitySold The total number of units sold.
     * @param productCode The unique product code.
     */
    public DigitalProduct(String name, double wholesalePrice, double retailPrice, int quantitySold, int productCode) {
        // Call the parent constructor to initialize all common product fields
        super(name, wholesalePrice, retailPrice, quantitySold, productCode);
    }

    /**
     * Returns a string representation of the digital product.
     * Omits inventory-related details, as digital products do not have physical stock.
     *
     * @return A formatted string containing product details like name, sales, pricing, revenue, and profit margin.
     */
    @Override
    public String toString() {
        return String.format(
                "Product{name='%s',productCode=%d, quantitySold=%d, wholesalePrice=%.2f, retailPrice=%.2f, revenue=%.2f, profitMargin=%.2f%%}",
                getName(), // Use getter instead of field
                getProductCode(),  // Use getter
                getQuantitySold(), // Use getter
                getWholesalePrice(),// Use getter
                getRetailPrice(), // Use getter
                getRevenue(),
                getProfitMargin() * 100
        );
    }

}
