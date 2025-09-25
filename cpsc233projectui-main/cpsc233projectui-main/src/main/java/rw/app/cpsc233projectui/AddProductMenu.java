package rw.app.cpsc233projectui;

import Product.PhysicalProduct;
import Product.Product;
import Product.ProductManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.event.ActionEvent;

import java.util.function.UnaryOperator;

/**
 * This class controls the Add/Edit Product window.
 * It shows fields for the user to enter product information.
 */
public class AddProductMenu {

    // Input fields for the product's details
    /**
     * Name of the product
     */
    @FXML private TextField productNameField;

    /**
     * Unique product code
     */
    @FXML private TextField productCodeField;

    /**
     * Price you buy it for
     */
    @FXML private TextField wholesalePriceField;

    /**
     * Price you sell it for
     */
    @FXML private TextField retailPriceField;

    /**
     * How many have been sold
     */
    @FXML private TextField quantitySoldField;

    /**
     *  How many are in stock (only for physical)
     */
    @FXML private TextField quantityInventoryField;

    /**
     * Product category dropdown
     */
    @FXML private ComboBox<PhysicalProduct.ProductCategory> categoryComboBox;

    private Product editing;  // If we're editing an existing product, it's stored here

    @FXML
    private TableView<Product> ProductTable;  // Not used directly in this class

    private String ButtonState;  // Keeps track if we're adding a physical or digital product

    /**
     * Sets whether we're in "Physical" or "Digital" mode and updates the UI accordingly
     * @param state button physical or digital state
     */
    public void setButtonState(String state) {
        this.ButtonState = state;
        configureUIBasedOnState(); //configures based on that
    }



    /**
     * Enables or disables inventory/category fields depending on product type
     */
    private void configureUIBasedOnState() {
        // Only allow digits in the inventory field
        UnaryOperator<TextFormatter.Change> intFilter = ch ->
                ch.getControlNewText().matches("\\d*") ? ch : null;

        if (ButtonState != null && ButtonState.equalsIgnoreCase("PhysicalProduct")) {
            // Enable inventory and category for physical products
            quantityInventoryField.setTextFormatter(new TextFormatter<>(intFilter));
            categoryComboBox.getItems().setAll(PhysicalProduct.ProductCategory.values());
        } else {
            // Disable those fields for digital products
            quantityInventoryField.setDisable(true);
            categoryComboBox.setDisable(true);
        }
    }


    /**
     * Runs when the Add/Edit window first loads to initialize the fields
     */
    @FXML
    public void initialize() {
        // Allow letters, punctuation, and spaces for product names
        UnaryOperator<TextFormatter.Change> nameFilter = ch ->
                ch.getControlNewText().matches("[\\w\\s\\-:\\.,'\"()]*") ? ch : null;
        productNameField.setTextFormatter(new TextFormatter<>(nameFilter));

        // Only digits allowed for product code and quantity sold
        UnaryOperator<TextFormatter.Change> intFilter = ch ->
                ch.getControlNewText().matches("\\d*") ? ch : null;
        productCodeField.setTextFormatter(new TextFormatter<>(intFilter));
        quantitySoldField.setTextFormatter(new TextFormatter<>(intFilter));

        // Allow decimal numbers for wholesale and retail price
        UnaryOperator<TextFormatter.Change> decFilter = ch ->
                ch.getControlNewText().matches("\\d*(\\.\\d*)?") ? ch : null;
        wholesalePriceField.setTextFormatter(new TextFormatter<>(decFilter));
        retailPriceField.setTextFormatter(new TextFormatter<>(decFilter));
    }



    /**
     * This is used when editing a product — fills the fields with existing data
     * @param p the product to edit
     */
    public void setProduct(Product p) {
        this.editing = p;  // Save the product we're editing
        if (p == null) {
            return;  // If null, it means we're adding a new one, so nothing to fill
        } else {
            // Fill all the fields with the product's current data
            productNameField.setText(p.getName());
            productCodeField.setText(String.valueOf(p.getProductCode()));
            // Round the prices to 2 decimals before setting them
            wholesalePriceField.setText(String.format("%.2f", p.getWholesalePrice()));
            retailPriceField.setText(String.format("%.2f", p.getRetailPrice()));
            quantitySoldField.setText(String.valueOf(p.getQuantitySold()));

            // Only physical products have inventory and category
            if (p instanceof PhysicalProduct pp) {
                quantityInventoryField.setText(String.valueOf(pp.getInventoryQuantity()));
                categoryComboBox.getSelectionModel().select(pp.getCategory());
            } else {
                quantityInventoryField.setDisable(true);
                categoryComboBox.setDisable(true);
            }
        }
    }


    /**
     * Runs when the Confirm button is clicked
     */
    @FXML
    private void handleConfirm(ActionEvent evt) {
        // Step 0: Check if any required fields are missing
        boolean phy = !categoryComboBox.isDisabled(); // true if physical product
        boolean missing = productNameField.getText().trim().isEmpty()
                || productCodeField.getText().trim().isEmpty()
                || wholesalePriceField.getText().trim().isEmpty()
                || retailPriceField.getText().trim().isEmpty()
                || quantitySoldField.getText().trim().isEmpty()
                || (phy && quantityInventoryField.getText().trim().isEmpty())
                || (phy && categoryComboBox.getValue() == null);
        if (missing) {
            // Show error if anything's empty
            Alert a = new Alert(Alert.AlertType.ERROR,
                    "Please fill in all fields and choose a category before confirming.",
                    ButtonType.OK);
            a.initOwner(productNameField.getScene().getWindow());  // Link to parent window
            a.setResizable(false);  // Disable resizing to avoid fullscreen issues
            a.showAndWait();

            return;
        }

        // Step 1: Parse input values
        String name = productNameField.getText().trim();
        int code = Integer.parseInt(productCodeField.getText().trim());
        double wp = Double.parseDouble(wholesalePriceField.getText().trim());
        double rp = Double.parseDouble(retailPriceField.getText().trim());
        int sold = Integer.parseInt(quantitySoldField.getText().trim());
        int inv;
        if (phy) {
            inv = Integer.parseInt(quantityInventoryField.getText().trim());
        } else {
            inv = 0;
        }


        // Step 2: Check if product code already exists (and it's not the one we're editing)
        boolean dup = ProductManager.productCodeHashMap.containsKey(code) && (editing == null || editing.getProductCode() != code);
        if (dup) {
            // Ask user if they want to overwrite
            Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                    "Product code “" + code + "” already exists.\nOverwrite?",
                    ButtonType.YES, ButtonType.NO);
            a.setHeaderText("Duplicate Code");
            a.initOwner(productNameField.getScene().getWindow());  // Link to parent window
            a.setResizable(false);  // Disable resizing to avoid fullscreen issues
            a.showAndWait();
            if (a.getResult() == ButtonType.NO) return; // Cancel if user says no

            // deletes the old one
            Product existing = ProductManager.productCodeHashMap.get(code);
            ProductManager.deleteProduct(existing);

        }

        // Step 3: Add new product or update existing one
        if (editing == null) {
            // New product
            if (phy) {
                ProductManager.addPhysicalProduct(
                        name, inv, wp, rp, sold, code,
                        categoryComboBox.getValue()
                );
            } else {
                ProductManager.addDigitalProduct(
                        name, wp, rp, sold, code
                );
            }
        } else {
            // Update the code only after duplication is checked
            if (editing.getProductCode() != code) {
                ProductManager.modifyProductCode(editing.getProductCode(), code);
                editing.setProductCode(code);
            }

            // Editing existing product
            editing.setName(name);
            //editing.setProductCode(code);
            editing.setWholesalePrice(wp);
            editing.setRetailPrice(rp);
            editing.setQuantitySold(sold);
            if (editing instanceof PhysicalProduct pp) {
                pp.setInventoryQuantity(inv);
                pp.setCategory(categoryComboBox.getValue());

            }
        }

        // Step 4: Close the window after saving
        Stage st = (Stage) productNameField.getScene().getWindow();
        st.close();
    }

    /**
     * Runs when the Cancel button is clicked — just closes the window
      */

    @FXML
    private void handleClose(ActionEvent evt) {
        Stage st = (Stage) productNameField.getScene().getWindow();
        st.close();
    }
}
