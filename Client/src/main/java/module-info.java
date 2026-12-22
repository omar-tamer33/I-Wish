
module com.iwish.client {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;
    requires javafx.media;
    requires Shared;
    requires java.sql;

    opens com.iwish.client to javafx.fxml;
    opens com.iwish.client.controllers.authentication to javafx.fxml;
    opens com.iwish.client.controllers.wishlist to javafx.fxml;
    opens com.iwish.client.controllers.friends to javafx.fxml;
    opens com.iwish.client.controllers.components to javafx.fxml;
    opens com.iwish.client.controllers.profile to javafx.fxml;
    opens com.iwish.client.controllers.notifications to javafx.fxml;
    opens com.iwish.client.controllers.catalog to javafx.fxml;
    opens com.iwish.client.controllers.chat to javafx.fxml;
    opens com.iwish.client.controllers.contributions to javafx.fxml;

    exports com.iwish.client;
}
