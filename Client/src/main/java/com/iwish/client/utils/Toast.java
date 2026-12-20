
package com.iwish.client.utils;

import javafx.animation.PauseTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.util.Duration;

public class Toast {

    public static void show(Stage stage, String message, boolean success) {

        Label label = new Label(message);
        label.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;"
        );

        StackPane container = new StackPane(label);
        container.setAlignment(Pos.CENTER);
        container.setStyle(
            "-fx-background-color: " +
            (success ? "#21865A" : "#C0392B") + ";" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 14 28 14 28;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 12, 0, 0, 4);"
        );

        Popup popup = new Popup();
        popup.getContent().add(container);
        popup.setAutoHide(true);

        double x = stage.getX() +
                (stage.getWidth() - 300) / 2;

        double y = stage.getY() + 85;

        popup.show(stage, x, y);

        PauseTransition delay =
                new PauseTransition(Duration.seconds(3));

        delay.setOnFinished(event -> popup.hide());
        delay.play();
    }
}
