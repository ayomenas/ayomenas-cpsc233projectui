module rw.rw.app.cpsc233projectui.app.cpsc233projectui {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;


    opens rw.app.cpsc233projectui to javafx.fxml;
    exports rw.app.cpsc233projectui;
}