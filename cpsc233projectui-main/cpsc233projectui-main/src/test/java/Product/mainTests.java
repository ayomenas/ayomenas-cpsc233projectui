package Product;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the ProductManager class and related functionality.
 * Includes tests for adding, modifying, and deleting products,
 * as well as various comparators and calculations.
 */
public class mainTests {

    /**
     * Resets the product manager state before each test to ensure test isolation.
     */
    @BeforeEach
    public void setup() {
        ProductManager.getProductArrayList().clear();
        ProductManager.getPhysicalProductArrayList().clear();
        ProductManager.getDigitalProductArrayList().clear();
        ProductManager.productCodeHashMap.clear();
    }

    /**
     * Tests adding a physical product to the manager.
     */
    @Test
    public void testAddPhysicalProduct() {
        ProductManager.addPhysicalProduct("Phone", 10, 300.0f, 500.0f, 5, 101, PhysicalProduct.ProductCategory.ELECTRONICS);

        ArrayList<Product> allProducts = ProductManager.getProductArrayList();
        ArrayList<Product> physicalProducts = ProductManager.getPhysicalProductArrayList();
        Map<Integer, Product> productMap = ProductManager.productCodeHashMap;

        assertEquals(1, allProducts.size());
        assertEquals(1, physicalProducts.size());
        assertEquals(1, productMap.size());
        assertTrue(productMap.containsKey(101));
        assertEquals("Phone", productMap.get(101).getName());
    }

    /**
     * Tests adding a digital product to the manager.
     */
    @Test
    public void testAddDigitalProduct() {
        ProductManager.addDigitalProduct("Ebook", 10.0f, 25.0f, 100, 202);

        ArrayList<Product> digitalProducts = ProductManager.getDigitalProductArrayList();
        assertEquals(1, digitalProducts.size());
        assertEquals("Ebook", digitalProducts.get(0).getName());
    }

    /**
     * Tests modifying a product code.
     */
    @Test
    public void testModifyProductCode() {
        ProductManager.addPhysicalProduct("Camera", 5, 200.0f, 300.0f, 2, 301, PhysicalProduct.ProductCategory.ELECTRONICS);
        assertTrue(ProductManager.productCodeHashMap.containsKey(301));

        ProductManager.modifyProductCode(301, 999);

        assertFalse(ProductManager.productCodeHashMap.containsKey(301));
        assertTrue(ProductManager.productCodeHashMap.containsKey(999));
    }

    /**
     * Tests modifying a product code with conflict (overwriting another product).
     */
    @Test
    public void testModifyProductCode_OverwritingConflict() {
        ProductManager.addDigitalProduct("Video Course", 50.0f, 150.0f, 50, 111);
        ProductManager.addDigitalProduct("Music Album", 20.0f, 60.0f, 30, 222);

        ProductManager.modifyProductCode(111, 222);

        assertFalse(ProductManager.productCodeHashMap.containsKey(111));
        assertTrue(ProductManager.productCodeHashMap.containsKey(222));
        assertEquals("Video Course", ProductManager.productCodeHashMap.get(222).getName());
        assertEquals(1, ProductManager.getProductArrayList().size());
    }

    /**
     * Tests deleting a product.
     */
    @Test
    public void testDeleteProduct() {
        ProductManager.addDigitalProduct("App License", 15.0f, 45.0f, 75, 555);
        Product product = ProductManager.productCodeHashMap.get(555);

        ProductManager.deleteProduct(product);

        assertFalse(ProductManager.productCodeHashMap.containsKey(555));
        assertTrue(ProductManager.getProductArrayList().isEmpty());
        assertTrue(ProductManager.getDigitalProductArrayList().isEmpty());
    }

    /**
     * Tests revenue calculation for digital product.
     */
    @Test
    void testRevenueCalculation() {
        Product product = new DigitalProduct("E-Book", 5.0f, 10.0f, 100, 1);
        assertEquals(1000.0, product.getRevenue(), 0.01);
    }

    /**
     * Tests profit margin calculation for digital product.
     */
    @Test
    void testProfitMarginCalculation() {
        Product product = new DigitalProduct("E-Book", 5.0f, 10.0f, 100, 1);
        assertEquals(0.5, product.getProfitMargin(), 0.01);
    }

    /**
     * Tests sorting by profit margin.
     */
    @Test
    void testProfitMarginComparator() {
        Product lowMargin = new DigitalProduct("Low Margin", 9.0f, 10.0f, 100, 2);
        Product highMargin = new DigitalProduct("High Margin", 2.0f, 10.0f, 100, 3);

        List<Product> products = new ArrayList<>();
        products.add(highMargin);
        products.add(lowMargin);
        products.sort(Product.byProfitMargin);

        assertEquals(lowMargin, products.get(0));
        assertEquals(highMargin, products.get(1));
    }

    /**
     * Tests sorting by revenue.
     */
    @Test
    void testRevenueComparator() {
        Product lowRevenue = new DigitalProduct("Low Revenue", 5.0f, 10.0f, 10, 4);
        Product highRevenue = new DigitalProduct("High Revenue", 5.0f, 10.0f, 100, 5);

        List<Product> sorted = new ArrayList<>(List.of(lowRevenue, highRevenue));
        sorted.sort(Product.byRevenue);

        assertEquals(lowRevenue, sorted.get(0));
        assertEquals(highRevenue, sorted.get(1));
    }

    /**
     * Tests sorting by number of sales.
     */
    @Test
    void testSalesNumbersComparator() {
        Product fewerSales = new DigitalProduct("Low Sales", 5.0f, 10.0f, 5, 6);
        Product moreSales = new DigitalProduct("High Sales", 5.0f, 10.0f, 50, 7);

        List<Product> products = new ArrayList<>();
        products.add(moreSales);
        products.add(fewerSales);
        products.sort(Product.bySalesNumbers);

        assertEquals(fewerSales, products.get(0));
    }

    /**
     * Tests sorting by sales percentage.
     */
    @Test
    void testSalesPercentComparator() {
        Product physical1 = new PhysicalProduct("Chair", 100, 10.0f, 15.0f, 50, 8, PhysicalProduct.ProductCategory.HOME);
        Product physical2 = new PhysicalProduct("Table", 100, 10.0f, 15.0f, 80, 9, PhysicalProduct.ProductCategory.HOME);
        Product digital = new DigitalProduct("App", 5.0f, 10.0f, 500, 10);

        List<Product> products = new ArrayList<>();
        products.add(digital);
        products.add(physical1);
        products.add(physical2);
        products.sort(Product.bySalesPercent);

        assertEquals(digital, products.get(0)); // digital treated as -1
        assertEquals(physical1, products.get(1));
        assertEquals(physical2, products.get(2));
    }

    /**
     * Tests sorting by inventory levels.
     */
    @Test
    void testInventoryComparator() {
        Product physical1 = new PhysicalProduct("Item A", 50, 10.0f, 15.0f, 10, 11, PhysicalProduct.ProductCategory.GROCERY);
        Product physical2 = new PhysicalProduct("Item B", 100, 10.0f, 15.0f, 10, 12, PhysicalProduct.ProductCategory.GROCERY);


        List<Product> products = new ArrayList<>();
        products.add(physical2);
        products.add(physical1);
        products.sort(Product.byInventory);


        assertEquals(physical1, products.get(1));
        assertEquals(physical2, products.get(0));
    }


    /**
     * Tests adding a product with duplicate product code.
     */
    @Test
    void testAddDuplicateProductCode() {
        ProductManager.addDigitalProduct("Ebook", 5.0f, 10.0f, 10, 100);
        ProductManager.addDigitalProduct("Duplicate", 1.0f, 2.0f, 1, 100);

        // Expect last one to overwrite previous
        assertEquals("Duplicate", ProductManager.productCodeHashMap.get(100).getName());
        assertEquals(1, ProductManager.getProductArrayList().size());
    }

    /**
     * Tests modifying a product code to the same value (no-op).
     */
    @Test
    void testModifyProductCodeSameValue() {
        ProductManager.addDigitalProduct("Ebook", 5.0f, 10.0f, 10, 200);
        ProductManager.modifyProductCode(200, 200); // Should be a no-op

        assertTrue(ProductManager.productCodeHashMap.containsKey(200));
        assertEquals("Ebook", ProductManager.productCodeHashMap.get(200).getName());
    }

    /**
     * Tests deleting a null product (should not throw).
     */
    @Test
    void testDeleteNullProduct() {
        assertDoesNotThrow(() -> ProductManager.deleteProduct(null));
    }

    /**
     * Tests adding product with negative sales (invalid but allowed?).
     */
    @Test
    void testNegativeSalesProduct() {
        Product product = new DigitalProduct("Glitch Item", 5.0f, 10.0f, -5, 888);
        assertEquals(-50.0, product.getRevenue());
    }


    /**
     * Tests the equals() method of Product based on product code.
     */
    @Test
    void testProductEquality() {
        Product product1 = new DigitalProduct("Book", 5.0f, 10.0f, 10, 123);
        Product product2 = new DigitalProduct("Another Book", 4.0f, 8.0f, 20, 123); // same product code
        Product product3 = new DigitalProduct("Different", 4.0f, 8.0f, 20, 321); // different product code

        assertEquals(product1, product2); // should be equal
        assertNotEquals(product1, product3); // should not be equal
    }

    /**
     * Tests adding multiple products and deleting them all.
     */
    @Test
    void testBulkAddAndRemoveProducts() {
        for (int i = 0; i < 10; i++) {
            ProductManager.addDigitalProduct("Digital " + i, 1.0f, 2.0f, i * 10, i);
        }

        assertEquals(10, ProductManager.getProductArrayList().size());

        // Delete all products
        for (Product p : new ArrayList<>(ProductManager.getProductArrayList())) {
            ProductManager.deleteProduct(p);
        }

        assertTrue(ProductManager.getProductArrayList().isEmpty());
        assertTrue(ProductManager.getDigitalProductArrayList().isEmpty());
        assertTrue(ProductManager.productCodeHashMap.isEmpty());
    }

    /**
     * Tests the byInventory comparator with both digital and physical products.
     */
    @Test
    void testInventoryComparatorWithMixedTypes() {
        Product digital = new DigitalProduct("No Inventory", 1.0f, 2.0f, 10, 10);
        Product physical = new PhysicalProduct("Has Inventory", 50, 2.0f, 3.0f, 5, 20, PhysicalProduct.ProductCategory.ELECTRONICS);

        List<Product> products = new ArrayList<>();
        products.add(digital);
        products.add(physical);
        products.sort(Product.byInventory);

    }


    /**
     * Tests modifying a product code that doesn't exist.
     */
    @Test
    void testModifyNonexistentProductCode() {
        ProductManager.modifyProductCode(999, 888); // should be a no-op

        assertFalse(ProductManager.productCodeHashMap.containsKey(999));
        assertFalse(ProductManager.productCodeHashMap.containsKey(888));
    }

    /**
     * Tests creating a product with a null name.
     */
    @Test
    void testProductWithNullName() {
        Product product = new DigitalProduct(null, 1.0f, 2.0f, 10, 1000);
        assertNull(product.getName());
    }

    /**
     * Tests the calculation of sales percent in a physical product.
     */
    @Test
    void testSalesPercentCalculation() {
        PhysicalProduct product = new PhysicalProduct("Chair", 100, 10.0f, 15.0f, 75, 555, PhysicalProduct.ProductCategory.ELECTRONICS);
        assertEquals(75.0, product.getSalesPercent(), 0.01);
    }

}
