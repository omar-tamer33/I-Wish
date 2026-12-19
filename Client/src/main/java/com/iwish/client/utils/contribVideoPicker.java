/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.utils;

/**
 *
 * @author shima
 */

import java.io.File;
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import javafx.stage.Window;

public final class contribVideoPicker {
    private static final long MAX_BYTES = 50L * 1024 * 1024;

    private contribVideoPicker() { }

    
    public static File choose(Window owner) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose a gift video");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Video (mp4, m4v)", "*.mp4", "*.m4v"));
        File file = chooser.showOpenDialog(owner);
        if (file == null) return null;
        if (file.length() > MAX_BYTES) {
            new Alert(Alert.AlertType.WARNING, "The video is bigger than 50 MB.").show();
            return null;
        }
        return file;
    }
}