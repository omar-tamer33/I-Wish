package com.iwish.client.utils;

import com.iwish.client.controllers.components.AlertController;
import javafx.stage.Window;

public class AlertHelper {

    private static final String ALERT_FXML = "/views/components/alert.fxml";

    public static void success(Window owner, String title, String message) {
        show(owner, AlertController.Type.SUCCESS, title, message, "OK", null);
    }
    public static void error(Window owner, String title, String message) {
        show(owner, AlertController.Type.ERROR, title, message, "OK", null);
    }
    public static void warning(Window owner, String title, String message) {
        show(owner, AlertController.Type.WARNING, title, message, "OK", null);
    }
    public static void confirm(Window owner, String title, String message,
                               String okText, Runnable onConfirm) {
        show(owner, AlertController.Type.CONFIRM, title, message, okText, onConfirm);
    }
    public static void delete(Window owner, String title, String message,
                              Runnable onDelete) {
        show(owner, AlertController.Type.DELETE, title, message, "Delete", onDelete);
    }
    public static void remove(Window owner, String title, String message,
                              String okText, Runnable onRemove) {
        show(owner, AlertController.Type.DELETE, title, message, okText, onRemove);
    }
    
    private static void show(Window owner, AlertController.Type type, String title,
                             String message, String okText, Runnable onConfirm) {
        DialogHelper.<AlertController>show(ALERT_FXML, owner,
                c -> c.setData(type, title, message, okText, onConfirm));
    }
}