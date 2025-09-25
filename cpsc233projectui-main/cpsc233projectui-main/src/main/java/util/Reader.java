package util;

import java.io.*;
import Product.Product;
import Product.ProductManager;

import Product.PhysicalProduct;
import Product.DigitalProduct;

import static Product.ProductManager.clearLists;

public class Reader {
    /**
     * Loads product data from the specified file.
     *
     * @param file The name of the file to load products from.
     */
    public static void loadProducts(File file) throws Exception {
        if (file.exists() && file.isFile() && file.canRead()) {
            // Try-with-resources to handle closing the file properly (in case of a crash or something)
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;

                clearLists(); //clears all the lists in preparation to overwrite
                // Read each line of the file
                // != null: we keep reading lines until there are no more lines to read
                // (i.e., until we reach the end of the file).
                while ((line = br.readLine()) != null) {

                    // Split the line by commas
                    String[] parts = line.split(",");
                    // Makes sure that each line has 6 commas, if it doesn't then it skips the line
                    // (missing a value if there isn't 6 commas)
                    if (parts.length == 7) {
                        // Parse the product data
                        // Converting string values into their correct values, ex: productcode becomes an int
                        int productCode = Integer.parseInt(parts[0].trim());
                        String name = parts[1].trim();
                        float wholesalePrice = Float.parseFloat(parts[2].trim());
                        float retailPrice = Float.parseFloat(parts[3].trim());
                        int quantitySold = Integer.parseInt(parts[4].trim());
                        int inventoryQuantity = Integer.parseInt(parts[5].trim());
                        PhysicalProduct.ProductCategory category = PhysicalProduct.ProductCategory.valueOf(parts[6].trim());

                        // This is where we call ProductManager.addProductToClass(),
                        // which will take the parsed data and store it in the ProductManager.
                        ProductManager.addPhysicalProduct(name, inventoryQuantity, wholesalePrice, retailPrice, quantitySold, productCode, category);
                    } else if (parts.length == 5) {
                        int productCode = Integer.parseInt(parts[0].trim());
                        String name = parts[1].trim();
                        float wholesalePrice = Float.parseFloat(parts[2].trim());
                        float retailPrice = Float.parseFloat(parts[3].trim());
                        int quantitySold = Integer.parseInt(parts[4].trim());

                        ProductManager.addDigitalProduct(name, wholesalePrice, retailPrice, quantitySold, productCode);

                    }
                }
            }
        }
    }
}















