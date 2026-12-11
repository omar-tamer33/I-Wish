module com.iwish.client {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;

    opens com.iwish.client to javafx.fxml;
    exports com.iwish.client;
    requires Shared;
}
