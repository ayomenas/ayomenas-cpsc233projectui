package rw.app.cpsc233projectui;

import Product.PhysicalProduct;
import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import util.Reader;

import java.io.File;
import java.io.IOException;

public class mainApplication extends Application {
    /**
     * Entry point for the JavaFX application.
     * This method sets up the initial stage (window), loads the main FXML view,
     * sets the scene size, title, and displays the GUI.
     *
     * @param stage The primary stage for this application, provided by the JavaFX runtime.
     * @throws IOException If the FXML file cannot be loaded (e.g., missing or invalid).
     */
    @Override
    public void start(Stage stage) throws IOException {
        // Load the FXML file for the home view (main screen of the application)
        FXMLLoader fxmlLoader = new FXMLLoader(mainApplication.class.getResource("home-view.fxml"));

        // Create a new scene with the loaded FXML root, set width to 675 and height to 375
        Scene scene = new Scene(fxmlLoader.load(), 675, 375);

        // Set the title of the application window
        stage.setTitle("InMa");

        // Set the scene on the stage
        stage.setScene(scene);

        // Display the stage to the user
        stage.show();
    }


    /**
     * Main method — launches the JavaFX application.
     * This method delegates control to the JavaFX runtime, which then calls {@code start()}.
     *
     * @param args Command-line arguments passed to the application (not used here).
     */
    public static void main(String[] args) {

        String ButtonState = "PhysicalProduct";
        if (args.length == 1) {

            try {
                String fileString = args[0];
                File fileOpen = new File(fileString);
                if (fileOpen.exists() && fileOpen.isFile() && fileOpen.canRead()) {

                    // Load products from the file
                    Reader.loadProducts(fileOpen);  // Assuming fileOpen is the path to the file

                }
            } catch (Exception e) {
                System.err.println(e);
            }


        }
        // Launch the JavaFX application; calls the start() method internally
        launch();
    }

}