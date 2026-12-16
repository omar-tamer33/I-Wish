module com.iwish.server {
    requires javafx.controls;
    requires javafx.fxml;
    requires Shared;
    requires java.sql;
    requires org.apache.derby.client;    

    opens com.iwish.server to javafx.fxml;
    exports com.iwish.server;
}
