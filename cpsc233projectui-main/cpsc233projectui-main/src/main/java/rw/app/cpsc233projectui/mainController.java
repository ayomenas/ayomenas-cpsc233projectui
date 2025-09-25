package rw.app.cpsc233projectui;

import Product.PhysicalProduct;
import Product.Product;
import Product.ProductManager;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import util.Writer;
import util.Reader;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import javafx.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.util.Optional;

/**
 * Main controller for the application.
 *
 * Manages the product table, menu actions, and opening dialogs.
 */
public class mainController {

    // Table view to display products
    @FXML
    private TableView<Product> ProductTable;
    // Column for product name
    @FXML
    private TableColumn<Product, String> TableName;
    // Column for inventory quantity
    @FXML
    private TableColumn<Product, Integer> TableInventory;
    // Column for wholesale price
    @FXML
    private TableColumn<Product, Double> TableWholesalePrice;
    // Column for retail price
    @FXML
    private TableColumn<Product, Double> TableRetailPrice;
    // Column for product code
    @FXML
    private TableColumn<Product, Integer> TableProductCode;
    // Column for product category
    @FXML
    private TableColumn<Product, String> TableCategory;
    // Column for units sold
    @FXML
    private TableColumn<Product, Integer> TableQuantitySold;

    /**
     * Label showing status messages on the left side.
     */
    @FXML
    private Label leftStatus;

    /**
     * Button to switch to digital product view.
     */
    @FXML
    private Button DigitalProduct;

    /**
     * Button to switch to physical product view.
     */
    @FXML
    private Button PhysicalProduct;

    /**
     * Menu button for analysis options.
     */
    @FXML
    private MenuButton analysisMenuButton;

    // Tracks which view is active: "PhysicalProduct" or "DigitalProduct"
    private String ButtonState = "PhysicalProduct";

    /**
     * Switches to the physical product view.
     */
    public void setButtonStatePhysical() {
        ButtonState = "PhysicalProduct";
    }

    /**
     * Switches to the digital product view.
     */
    public void setButtonStateDigital() {
        ButtonState = "DigitalProduct";
    }

    /**
     * Returns the current view state.
     */
    public String getButtonState() {
        return ButtonState;
    }

    /**
     * Called automatically after FXML is loaded.
     * Sets initial status, configures table, and builds analysis menu.
     */
    @FXML
    public void initialize() {
        if (leftStatus != null) {
            leftStatus.setText("Application Successfully Opened."); // Initial status
        }
        tableSetUp(); // Configure table columns
        setupAnalysisMenu(); // Populate analysis menu
    }

    /**
     * Shows an "About" dialog with program info.
     */
    @FXML
    private void aboutMenu() {
        Alert anAlert;  // Declare alert variable
        try {
            anAlert = new Alert(Alert.AlertType.INFORMATION); // Info alert
            anAlert.setTitle("About"); // Window title
            anAlert.setHeaderText("About Program"); // Header text
            anAlert.setContentText("Authors:\n" +
                    "Mark Matti (mark.matti@uclgary.ca,\n" +
                    "Menas Gebhremedhin (menas.gebremedhin@ucalgary.ca),\n" +
                    "Uche Ogudu (uche.ogudu@ucalgary.ca)\n"
                    + "\nThis is a Product Inventory Manager and Data Analysis Tool\n" +
                    "Contains Digital and Physical Products (Corresponding Buttons to Switch)"
                    + "\n\nUse the Menu Options to Add or Modify Products, Use the Backspace or Delete buttons to Delete products\n\n" +
                    "To Save or Load use the corresponding Menu buttons\n\n" +
                    "To view data tools use the Analysis drop down menu\n" +
                    "You may need to click on a product to perform a certain analysis "); // Content text
            anAlert.show(); // Display it
            leftStatus.setText("Opened About Menu"); // Update status
        } catch (Exception e) { // If something goes wrong
            leftStatus.setStyle("-fx-text-fill: red;");// Make status red
            leftStatus.setText("Error loading the About Page.");
        }
    }

    /**
     * Configures table columns: alignment, data bindings, and cell factories.
     */
    @FXML
    private void tableSetUp() {
        // Center-align all columns
        TableName.setStyle("-fx-alignment: center;");
        TableInventory.setStyle("-fx-alignment: center;");
        TableWholesalePrice.setStyle("-fx-alignment: center;");
        TableRetailPrice.setStyle("-fx-alignment: center;");
        TableProductCode.setStyle("-fx-alignment: center;");
        TableCategory.setStyle("-fx-alignment: center;");
        TableQuantitySold.setStyle("-fx-alignment: center;");

        // Name column binds to product.getName()
        TableName.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue().getName())); //gets the value

        // Wholesale price column binding
        TableWholesalePrice.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().getWholesalePrice()));
        TableWholesalePrice.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { //if empty then its null
                    setText(null);
                } else {
                    setText(String.format("%.2f", item)); // Format to 2 decimals
                }
            }
        });

        // Retail price column binding
        TableRetailPrice.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().getRetailPrice())); //gets the value
        TableRetailPrice.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { //if empty then its null
                    setText(null);
                } else {
                    setText(String.format("%.2f", item)); // Format to 2 decimals
                }
            }
        });

        // Product code column binding
        TableProductCode.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().getProductCode())); //gets the value

        // Product code column binding
        TableQuantitySold.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().getQuantitySold()));//gets the value

        // Inventory column: show inventory for PhysicalProduct or 0 for digital
        TableInventory.setCellValueFactory(cell -> {
            if (cell.getValue() instanceof PhysicalProduct) {
                return new ReadOnlyObjectWrapper<>( //gets the value
                        ((PhysicalProduct) cell.getValue()).getInventoryQuantity());
            } else { //if not physical
                return new ReadOnlyObjectWrapper<>(-1);
            }
        });

        // Category column: show category or "-" for digital
        TableCategory.setCellValueFactory(cell -> {
            if (cell.getValue() instanceof PhysicalProduct) {
                return new ReadOnlyObjectWrapper<>( //takes it as a string
                        ((PhysicalProduct) cell.getValue()).getCategory().toString());
            } else { //if not physical
                return new ReadOnlyObjectWrapper<>("-");
            }
        });

        // Load initial data
        refreshTable(getButtonState());
    }

    /**
     * Loads products into the table based on current view state.
     *
     * @param ButtonState "PhysicalProduct" or "DigitalProduct"
     */
    @FXML
    private void refreshTable(String ButtonState) {
        if (ButtonState.equalsIgnoreCase("PhysicalProduct")) {
            // Highlight Physical button
            PhysicalProduct.setStyle("-fx-background-color: #191818;");
            DigitalProduct.setStyle("-fx-background-color: #4E4D4DFF;");

            // Load physical products
            ObservableList<Product> observableProductList = FXCollections
                    .observableArrayList(ProductManager.getPhysicalProductArrayList());
            ProductTable.setItems(observableProductList);
            leftStatus.setStyle("-fx-text-fill: black;");// Make status black
            leftStatus.setText("Physical Product Tab");
        } else if (ButtonState.equalsIgnoreCase("DigitalProduct")) {
            // Highlight Digital button
            DigitalProduct.setStyle("-fx-background-color: #191818;");
            PhysicalProduct.setStyle("-fx-background-color: #4E4D4DFF;");

            // Load digital products
            ObservableList<Product> observableProductList = FXCollections
                    .observableArrayList(ProductManager.getDigitalProductArrayList());
            ProductTable.setItems(observableProductList);
            leftStatus.setStyle("-fx-text-fill: black;");// Make status black
            leftStatus.setText("Digital Product Tab");
        }
    }

    /**
     * Handles the toggle buttons to switch between physical/digital views.
     */
    @FXML
    public void digitalPhysicalButtonPress(ActionEvent event) {
        Object source = event.getSource();
        if (source instanceof Button clickedButton) { //if source is clicked button
            String fxid = clickedButton.getId();
            if ("PhysicalProduct".equals(fxid)) { //if its physical then sets accordingly and refreshes the table
                setButtonStatePhysical();
                TableCategory.setVisible(true);
                TableInventory.setVisible(true);
                refreshTable(getButtonState());
            } else if ("DigitalProduct".equals(fxid)) { //if its digital then sets accordingly and refreshes the table
                setButtonStateDigital();
                TableCategory.setVisible(false);
                TableInventory.setVisible(false);
                refreshTable(getButtonState());
            }
        }
    }

    /**
     * Opens the Add Product dialog.
     * Passes the current view state so it can enable/disable fields.
     */
    @FXML
    private void openNewWindow(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader( //prepares to load the fxml for the window
                    getClass().getResource("/rw/app/cpsc233projectui/AddWindow.fxml")
            );
            Parent root = loader.load(); // loads it
            AddProductMenu addWindowController = loader.getController(); //gets the controller

            // Tell dialog which mode we're in (physical/digital)
            addWindowController.setButtonState(getButtonState());

            // Show as modal dialog
            Stage dlg = new Stage();
            dlg.initModality(Modality.APPLICATION_MODAL); //can't edit main page when add is opened
            dlg.initOwner(((Node) event.getSource()).getScene().getWindow());
            dlg.setResizable(false); //not resizeable
            dlg.setTitle("Add " + getButtonState());
            dlg.setScene(new Scene(root, 270, 320)); //size
            dlg.showAndWait(); //shows

            // Refresh when dialog closes
            refreshTable(getButtonState());
            ProductTable.refresh();
        } catch (Exception e) {
            leftStatus.setStyle("-fx-text-fill: red;");// Make status red
            leftStatus.setText("Error Adding Product");
        }
    }

    /**
     * Opens the Edit Product dialog for the selected product.
     * Prefills fields with existing data.
     */
    @FXML
    private void openModifyWindow(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader( //same as for add, prepares to load fxml
                    getClass().getResource("/rw/app/cpsc233projectui/AddWindow.fxml")
            );
            Parent root = loader.load(); //loads  it

            AddProductMenu ctrl = loader.getController(); //gets controller
            if (selectedProduct() != null) {
                ctrl.setButtonState("PhysicalProduct"); //passes in physical product
                // Pass product to edit
                ctrl.setProduct(selectedProduct());
                Stage dlg = new Stage();
                dlg.initModality(Modality.APPLICATION_MODAL); //sets modality like add
                dlg.setResizable(false);
                dlg.setTitle("Edit: " + selectedProduct().getName()); //title to edit
                dlg.setScene(new Scene(root, 270, 320)); //size
                dlg.showAndWait();

                // Refresh table after edit
                refreshTable(getButtonState());
                ProductTable.refresh();
            } else {
                leftStatus.setStyle("-fx-text-fill: red;");
                leftStatus.setText("No product selected to modify.");
            }
        } catch (Exception ex) {
            leftStatus.setStyle("-fx-text-fill: red;");// Make status red
            leftStatus.setText("Error Modifiying Product");
        }
    }

    /**
     * Prompts user to load a CSV file and loads products from it.
     */
    @FXML
    public void menuLoad() {
        try {
            FileChooser fileChooser = new FileChooser(); //file chooser to load
            fileChooser.setInitialDirectory(new File("."));// Start in current folder
            fileChooser.setTitle("Load File"); // Dialog title
            fileChooser.getExtensionFilters().add( //csv extension
                    new FileChooser.ExtensionFilter("Text Files", "*.csv")
            );

            File fileOpen = fileChooser.showOpenDialog(new Stage()); // Show dialog
            if (fileOpen == null) {
                leftStatus.setStyle("-fx-text-fill: black;");// Make status black
                leftStatus.setText("Load file cancelled.");
            } else {
                Reader.loadProducts(fileOpen); // Load data

                refreshTable(getButtonState()); // Refresh table
                leftStatus.setStyle("-fx-text-fill: black;");// Make status black
                leftStatus.setText("Products loaded from file: " + fileOpen);
            }
        } catch (Exception e) {
            leftStatus.setStyle("-fx-text-fill: red;");
            leftStatus.setText("Error loading product data from file.");
        }
    }

    /**
     * Saves current products to the default CSV file.
     */
    @FXML
    public void menuSave() {
        if (ProductManager.getProductArrayList().isEmpty()) { //if empty
            leftStatus.setText("No Product Data to save");
        } else {
            try {
                File file = new File("productData.csv");// Default filename
                Writer.saveProduct(file);// Write data
                leftStatus.setStyle("-fx-text-fill: black;");// Make status black
                leftStatus.setText("Successfully saved Product Data to default file: " + file);
            } catch (Exception e) {
                leftStatus.setStyle("-fx-text-fill: red;"); //error
                leftStatus.setText("Error performing Save operation to default file:");
            }
        }
    }

    /**
     * Saves current products to a CSV file chosen by the user.
     */
    @FXML
    public void menuSaveAs() {
        if (ProductManager.getProductArrayList().isEmpty()) {
            leftStatus.setStyle("-fx-text-fill: black;");// Make status black
            leftStatus.setText("No Product Data to save");
        } else {
            try {
                FileChooser fileChooser = new FileChooser(); //file choose
                fileChooser.setInitialDirectory(new File("."));
                fileChooser.getExtensionFilters().add( //csv path
                        new FileChooser.ExtensionFilter("Text Files", "*.csv")
                );
                File fileSave = fileChooser.showSaveDialog(new Stage());
                if (fileSave == null) {
                    leftStatus.setStyle("-fx-text-fill: black;");// Make status black
                    leftStatus.setText("Save as file cancelled.");
                } else {
                    Writer.saveProduct(fileSave);// Write data
                    leftStatus.setStyle("-fx-text-fill: black;");// Make status black
                    leftStatus.setText("Successfully saved Product Data to file: " + fileSave);
                }
            } catch (Exception e) {
                leftStatus.setStyle("-fx-text-fill: red;");
                leftStatus.setText("Error performing Save As operation");
            }
        }
    }

    /**
     * Returns the currently selected product in the table, or null if none selected.
     */
    @FXML
    public Product selectedProduct() {
        return ProductTable.getSelectionModel().getSelectedItem();
    }

    /**
     * Deletes the selected product if DELETE or BACK_SPACE is pressed.
     * Asks for confirmation before removal.
     */
    public void deleteProduct(KeyEvent keyEvent) {
        //gets the key event
        if (keyEvent.getCode() == KeyCode.DELETE || keyEvent.getCode() == KeyCode.BACK_SPACE) {
            Product selected = selectedProduct(); //gets the selected product
            if (selected != null) { //if selected product isnt null
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION); //confirmation to delete
                alert.setContentText("Delete " + selected.getName() + "?");
                alert.initOwner(ProductTable.getScene().getWindow());//gets the window
                Optional<ButtonType> result = alert.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) { //checks if the user inputted ok
                    ProductManager.deleteProduct(selected); //deletes if so
                    refreshTable(getButtonState()); //refreshes
                    leftStatus.setStyle("-fx-text-fill: black;");// Make status black
                    leftStatus.setText("Product deleted: " + selected.getName());
                } else {
                    leftStatus.setStyle("-fx-text-fill: black;");// Make status black
                    leftStatus.setText("Product deletion cancelled");
                }
            } else {
                leftStatus.setStyle("-fx-text-fill: red;");
                leftStatus.setText("No product selected to delete.");
            }
        }
    }

    /**
     * Builds the analysis menu with items for profit, revenue, and rankings.
     * Each item shows an alert or text area with the requested data.
     */
    private void setupAnalysisMenu() {
        // Create each menu item for various product analysis options
        MenuItem profitMarginItem = new MenuItem("Profit Margin"); // Show profit margin for selected product
        MenuItem revenueItem = new MenuItem("Revenue"); // Show revenue for selected product
        MenuItem top5ProfitMarginItem = new MenuItem("Top 5 Profit Margin"); // Show top 5 products by profit margin
        MenuItem bottom5ProfitMarginItem = new MenuItem("Lowest 5 Profit Margin"); // Show bottom 5 products by profit margin
        MenuItem top5RevenueItem = new MenuItem("Top 5 Revenue"); // Show top 5 products by revenue
        MenuItem bottom5RevenueItem = new MenuItem("Lowest 5 Revenue"); // Show bottom 5 products by revenue
        MenuItem top5SoldItems = new MenuItem("Top 5 Sold Products");// Show top 5 most sold products
        MenuItem bottom5SoldItems = new MenuItem("Lowest 5 Sold Products");// Show bottom 5 least sold products
        MenuItem overallProfitMarginItem = new MenuItem("Overall Profit Margin");// Show overall average profit margin
        MenuItem overallRevenueItem = new MenuItem("Overall Revenue");// Show overall total revenue
        MenuItem overallProfitsOrLosses = new MenuItem("Overall Profits or Losses");// Show overall profits or losses
        MenuItem recommendItems = new MenuItem("Items to Go On Sale");// Recommend items (lowest inventory) for sale

        // PROFIT MARGIN OF SELECTED PRODUCT
        profitMarginItem.setOnAction(event -> {
            Product sel = selectedProduct(); // Get currently selected product
            if (sel != null) {
                double m = sel.getProfitMargin(); // Calculate its profit margin
                Alert a = new Alert(Alert.AlertType.INFORMATION); // Information alert
                a.setHeaderText("Product Profit Margin"); // Set title
                a.setContentText(String.format("Margin for %s: %.2f%%", sel.getName(), m)); // Message with margin
                a.initOwner(analysisMenuButton.getScene().getWindow()); // Set alert owner window
                a.showAndWait(); // Display alert
                leftStatus.setStyle("-fx-text-fill: black;"); // Set status text color to black
                leftStatus.setText("Displayed Profit Margin"); // Update status text
            } else {
                // If no product is selected, warn the user
                Alert w = new Alert(Alert.AlertType.WARNING);
                w.setContentText("Please select a product first.");
                w.initOwner(analysisMenuButton.getScene().getWindow());
                w.showAndWait();
                leftStatus.setStyle("-fx-text-fill: red;");
                leftStatus.setText("No product selected.");
            }
        });

        // REVENUE OF SELECTED PRODUCT
        revenueItem.setOnAction(event -> {
            Product sel = selectedProduct(); // Get selected product
            if (sel != null) {
                double r = sel.getRevenue(); // Calculate revenue
                Alert a = new Alert(Alert.AlertType.INFORMATION);
                a.setHeaderText("Product Revenue");
                a.setContentText(String.format("Revenue for %s: $%.2f", sel.getName(), r)); // Show revenue
                a.initOwner(analysisMenuButton.getScene().getWindow());
                a.showAndWait();
                leftStatus.setStyle("-fx-text-fill: black;");
                leftStatus.setText("Displayed Revenue");
            } else {
                // If nothing is selected
                Alert w = new Alert(Alert.AlertType.WARNING);
                w.setContentText("Please select a product first.");
                w.initOwner(analysisMenuButton.getScene().getWindow());
                w.showAndWait();
                leftStatus.setStyle("-fx-text-fill: red;");
                leftStatus.setText("No product selected.");
            }
        });

        //  TOP 5 PRODUCTS BY PROFIT MARGIN
        top5ProfitMarginItem.setOnAction(event -> {
            if (!ProductTable.getItems().isEmpty()) { // Check if there are products
                TextArea ta = new TextArea(
                        ProductManager.topOrBottom5(
                                ProductManager.Ranking.TOP_5,
                                ProductManager.getProductArrayList(),
                                Product.byProfitMargin,
                                "Profit Margin"
                        )
                );
                ta.setEditable(false);
                ta.setWrapText(true); // Make read-only
                Alert a = new Alert(Alert.AlertType.INFORMATION);
                a.setHeaderText("Top 5 Profit Margin");
                a.getDialogPane().setContent(ta); // Set text area as dialog content
                a.initOwner(analysisMenuButton.getScene().getWindow());
                a.showAndWait();
                leftStatus.setStyle("-fx-text-fill: black;");
                leftStatus.setText("Displayed top 5 margins");
            } else {
                // If no products to analyze
                Alert w = new Alert(Alert.AlertType.WARNING);
                w.setContentText("No products available");
                w.initOwner(analysisMenuButton.getScene().getWindow());
                w.showAndWait();
                leftStatus.setStyle("-fx-text-fill: red;");
                leftStatus.setText("No products available.");
            }
        });

        // BOTTOM 5 PRODUCTS BY PROFIT MARGIN
        bottom5ProfitMarginItem.setOnAction(event -> {
            if (!ProductTable.getItems().isEmpty()) {
                TextArea ta = new TextArea(
                        ProductManager.topOrBottom5(
                                ProductManager.Ranking.BOTTOM_5,
                                ProductManager.getProductArrayList(),
                                Product.byProfitMargin,
                                "Profit Margin"
                        )
                );
                ta.setEditable(false);
                ta.setWrapText(true);
                Alert a = new Alert(Alert.AlertType.INFORMATION);
                a.setHeaderText("Bottom 5 Profit Margin");
                a.getDialogPane().setContent(ta);
                a.initOwner(analysisMenuButton.getScene().getWindow());
                a.showAndWait();
                leftStatus.setStyle("-fx-text-fill: black;");
                leftStatus.setText("Displayed bottom 5 margins");
            } else {
                Alert w = new Alert(Alert.AlertType.WARNING);
                w.setContentText("No products available");
                w.initOwner(analysisMenuButton.getScene().getWindow());
                w.showAndWait();
                leftStatus.setStyle("-fx-text-fill: red;");
                leftStatus.setText("No products available.");
            }
        });

        // TOP 5 PRODUCTS BY REVENUE
        top5RevenueItem.setOnAction(event -> {
            if (!ProductTable.getItems().isEmpty()) {
                TextArea ta = new TextArea(
                        ProductManager.topOrBottom5(
                                ProductManager.Ranking.TOP_5,
                                ProductManager.getProductArrayList(),
                                Product.byRevenue,
                                "Revenue"
                        )
                );
                ta.setEditable(false);
                ta.setWrapText(true);
                Alert a = new Alert(Alert.AlertType.INFORMATION);
                a.setHeaderText("Top 5 Revenue");
                a.getDialogPane().setContent(ta);
                a.initOwner(analysisMenuButton.getScene().getWindow());
                a.showAndWait();
                leftStatus.setStyle("-fx-text-fill: black;");
                leftStatus.setText("Displayed top 5 revenue");
            } else {
                Alert w = new Alert(Alert.AlertType.WARNING);
                w.setContentText("No products available");
                w.initOwner(analysisMenuButton.getScene().getWindow());
                w.showAndWait();
                leftStatus.setStyle("-fx-text-fill: red;");
                leftStatus.setText("No products available.");
            }
        });

        // BOTTOM 5 PRODUCTS BY REVENUE
        bottom5RevenueItem.setOnAction(event -> {
            if (!ProductTable.getItems().isEmpty()) {
                TextArea ta = new TextArea(
                        ProductManager.topOrBottom5(
                                ProductManager.Ranking.BOTTOM_5,
                                ProductManager.getProductArrayList(),
                                Product.byRevenue,
                                "Revenue"
                        )
                );
                ta.setEditable(false);
                ta.setWrapText(true);
                Alert a = new Alert(Alert.AlertType.INFORMATION);
                a.setHeaderText("Bottom 5 Revenue");
                a.getDialogPane().setContent(ta);
                a.initOwner(analysisMenuButton.getScene().getWindow());
                a.showAndWait();
                leftStatus.setStyle("-fx-text-fill: black;");
                leftStatus.setText("Displayed bottom 5 revenue");
            } else {
                Alert w = new Alert(Alert.AlertType.WARNING);
                w.setContentText("No products available");
                w.initOwner(analysisMenuButton.getScene().getWindow());
                w.showAndWait();
                leftStatus.setStyle("-fx-text-fill: red;");
                leftStatus.setText("No products available.");
            }
        });

        // TOP 5 PRODUCTS BY SALES NUMBERS
        top5SoldItems.setOnAction(event -> {
            if (!ProductTable.getItems().isEmpty()) {
                TextArea ta = new TextArea(
                        ProductManager.topOrBottom5(
                                ProductManager.Ranking.TOP_5,
                                ProductManager.getProductArrayList(),
                                Product.bySalesNumbers,
                                "Sales"
                        )
                );
                ta.setEditable(false);
                ta.setWrapText(true);
                Alert a = new Alert(Alert.AlertType.INFORMATION);
                a.setHeaderText("Top 5 Most Sold");
                a.getDialogPane().setContent(ta);
                a.initOwner(analysisMenuButton.getScene().getWindow());
                a.showAndWait();
                leftStatus.setStyle("-fx-text-fill: black;");
                leftStatus.setText("Displayed top 5 sold");
            } else {
                Alert w = new Alert(Alert.AlertType.WARNING);
                w.setContentText("No sales data available");
                w.initOwner(analysisMenuButton.getScene().getWindow());
                w.showAndWait();
                leftStatus.setStyle("-fx-text-fill: red;");
                leftStatus.setText("No sales data available.");
            }
        });

        // BOTTOM 5 PRODUCTS BY SALES NUMBERS
        bottom5SoldItems.setOnAction(event -> {
            if (!ProductTable.getItems().isEmpty()) {
                TextArea ta = new TextArea(
                        ProductManager.topOrBottom5(
                                ProductManager.Ranking.BOTTOM_5,
                                ProductManager.getProductArrayList(),
                                Product.bySalesNumbers,
                                "Sales"
                        )
                );
                ta.setEditable(false);
                ta.setWrapText(true);
                Alert a = new Alert(Alert.AlertType.INFORMATION);
                a.setHeaderText("Bottom 5 Most Sold");
                a.getDialogPane().setContent(ta);
                a.initOwner(analysisMenuButton.getScene().getWindow());
                a.showAndWait();
                leftStatus.setStyle("-fx-text-fill: black;");
                leftStatus.setText("Displayed bottom 5 sold");
            } else {
                Alert w = new Alert(Alert.AlertType.WARNING);
                w.setContentText("No sales data available");
                w.initOwner(analysisMenuButton.getScene().getWindow());
                w.showAndWait();
                leftStatus.setStyle("-fx-text-fill: red;");
                leftStatus.setText("No sales data available.");
            }
        });

        // OVERALL PROFIT MARGIN
        overallProfitMarginItem.setOnAction(event -> {
            if (ProductTable.getItems().isEmpty()) {
                Alert a = new Alert(Alert.AlertType.ERROR);
                a.setContentText("No product data available.");
                a.initOwner(analysisMenuButton.getScene().getWindow());
                a.showAndWait();
                leftStatus.setStyle("-fx-text-fill: red;");
                leftStatus.setText("No product data available.");
            } else {
                Alert a = new Alert(Alert.AlertType.INFORMATION);
                a.setHeaderText("Overall Profit Margin");
                a.setContentText(ProductManager.overallProfitMargins()); // Get result from manager
                a.initOwner(analysisMenuButton.getScene().getWindow());
                a.showAndWait();
                leftStatus.setStyle("-fx-text-fill: black;");
                leftStatus.setText("Displayed overall profit margin");
            }
        });

        // Overall REVENUE
        overallRevenueItem.setOnAction(event -> {
            if (ProductTable.getItems().isEmpty()) {
                Alert a = new Alert(Alert.AlertType.ERROR);
                a.setContentText("No revenue data available.");
                a.initOwner(analysisMenuButton.getScene().getWindow());
                a.showAndWait();
                leftStatus.setStyle("-fx-text-fill: red;");
                leftStatus.setText("No revenue data available.");
            } else {
                Alert a = new Alert(Alert.AlertType.INFORMATION);
                a.setHeaderText("Overall Revenue");
                a.setContentText(ProductManager.overallRevenue());
                a.initOwner(analysisMenuButton.getScene().getWindow());
                a.showAndWait();
                leftStatus.setStyle("-fx-text-fill: black;");
                leftStatus.setText("Displayed overall revenue");
            }
        });


        // Overall PROFITS OR LOSSES
        overallProfitsOrLosses.setOnAction(event -> {
            if (ProductTable.getItems().isEmpty()) {
                Alert a = new Alert(Alert.AlertType.ERROR);
                a.setContentText("No profit/loss data available.");
                a.initOwner(analysisMenuButton.getScene().getWindow());
                a.showAndWait();
                leftStatus.setStyle("-fx-text-fill: red;");
                leftStatus.setText("No profit/loss data available.");
            } else {
                Alert a = new Alert(Alert.AlertType.INFORMATION);
                a.setHeaderText("Overall Profits Or Losses");
                a.setContentText(ProductManager.overallProfitsOrLosses());
                a.initOwner(analysisMenuButton.getScene().getWindow());
                a.showAndWait();
                leftStatus.setStyle("-fx-text-fill: black;");
                leftStatus.setText("Displayed overall revenue");
            }
        });

        // RECOMMEND ITEMS TO GO ON SALE
        recommendItems.setOnAction(event -> {
            // Don't recommend digital products—they don't have physical inventory
            if (getButtonState().equals("DigitalProduct")) {
                leftStatus.setStyle("-fx-text-fill: red;");
                leftStatus.setText("No inventory for digital products.");
            } else {
                if (!ProductTable.getItems().isEmpty()) {
                    TextArea ta = new TextArea(
                            ProductManager.topOrBottom5(
                                    ProductManager.Ranking.BOTTOM_5,
                                    ProductManager.getProductArrayList(),
                                    Product.byInventory,
                                    "Recommend Items"
                            )
                    );
                    ta.setEditable(false);
                    ta.setWrapText(true);
                    Alert a = new Alert(Alert.AlertType.INFORMATION);
                    a.setHeaderText("Recommend Items to go on Sale");
                    a.getDialogPane().setContent(ta);
                    a.initOwner(analysisMenuButton.getScene().getWindow());
                    a.showAndWait();
                    leftStatus.setStyle("-fx-text-fill: black;");
                    leftStatus.setText("Recommended items to go on sale");
                } else {
                    Alert w = new Alert(Alert.AlertType.WARNING);
                    w.setContentText("No products available");
                    w.initOwner(analysisMenuButton.getScene().getWindow());
                    w.showAndWait();
                    leftStatus.setStyle("-fx-text-fill: red;");
                    leftStatus.setText("No products available.");
                }
            }
        });
        // ADDING THE BUTTONS TO THE MENU
        analysisMenuButton.getItems().addAll(
                profitMarginItem, revenueItem,
                top5ProfitMarginItem, bottom5ProfitMarginItem,
                top5RevenueItem, bottom5RevenueItem,
                top5SoldItems, bottom5SoldItems,
                overallProfitMarginItem, overallRevenueItem,
                overallProfitsOrLosses,
                recommendItems
        );
    }
}

