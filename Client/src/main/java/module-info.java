module com.iwish.client {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.iwish.client to javafx.fxml;
    exports com.iwish.client;
    requires Shared;
}
