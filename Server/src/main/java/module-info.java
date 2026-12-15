module com.iwish.server {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.iwish.server to javafx.fxml;
    exports com.iwish.server;
    requires Shared;
}
