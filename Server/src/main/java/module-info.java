module com.iwish.server {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.iwish.server to javafx.fxml;
    exports com.iwish.server;
}
