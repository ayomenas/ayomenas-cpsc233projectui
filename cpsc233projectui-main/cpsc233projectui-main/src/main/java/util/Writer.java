package util;

import Product.ProductManager;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import Product.Product;
import Product.ProductManager;
import Product.PhysicalProduct;
import Product.DigitalProduct;
public class Writer {

    /**
     *  Writes the products into the specified file as a csv
     * @param file the file to write to
     * @throws Exception passes on any errors to the controller to display an error message
     */
    public static void saveProduct(File file) throws Exception {
        if (file != null) { //if the file isnt null
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) { // try block to create file writer and buffered writer to write
                StringBuilder sb = new StringBuilder(); //initializes a stringbuilder to create the strings to write
                // Write product data
                // This loops through every product stored in the ProductManager
                for (Product product : ProductManager.getProductArrayList()) {

                    if (product instanceof PhysicalProduct physicalProduct) {
                        // This writes the product data to the file in CSV format.
                        writer.printf("%d,%s,%.2f,%.2f,%d,%d,%s%n",
                                physicalProduct.getProductCode(),
                                physicalProduct.getName(),
                                physicalProduct.getWholesalePrice(),
                                physicalProduct.getRetailPrice(),
                                physicalProduct.getQuantitySold(),
                                physicalProduct.getInventoryQuantity(),
                                        physicalProduct.getCategory());

                    //does the same for product data, but they dont have inventory or category
                    } else if (product instanceof DigitalProduct digitalProduct) {
                        writer.printf("%d,%s,%.2f,%.2f,%d%n",
                                digitalProduct.getProductCode(),
                                digitalProduct.getName(),
                                digitalProduct.getWholesalePrice(),
                                digitalProduct.getRetailPrice(),
                                digitalProduct.getQuantitySold());

                    }
                }
            }
        }
    }
}

