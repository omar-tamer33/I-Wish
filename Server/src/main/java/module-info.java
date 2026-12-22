module com.iwish.server {
    requires javafx.controls;
    requires javafx.fxml;
    requires Shared;
    requires java.sql;
    requires org.apache.derby.client;
    requires javafx.media;

opens ui;
    opens com.iwish.server to javafx.fxml;
    exports com.iwish.server;

}
