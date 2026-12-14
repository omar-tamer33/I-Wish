module com.iwish.client {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;

    opens com.iwish.client to javafx.fxml;

    opens com.iwish.client.controllers.authentication to javafx.fxml;

    opens com.iwish.client.controllers.wishlist to javafx.fxml;
    
   opens com.iwish.client.controllers.friends to javafx.fxml;

    exports com.iwish.client;
    requires Shared;
}
