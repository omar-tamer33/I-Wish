module com.iwish.server {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires Shared;

    opens com.iwish.server to javafx.fxml;
    exports com.iwish.server;
}
