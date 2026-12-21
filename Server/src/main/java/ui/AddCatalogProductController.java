/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui;

/**
 *
 * @author shima
 */


import com.iwish.server.dao.AdminDAO;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.UUID;
import java.util.function.Consumer;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class AddCatalogProductController {

    private static final Path IMAGE_DIR = Paths.get("catalog-images");   
    private static final long MAX_IMAGE_BYTES = 5L * 1024 * 1024;

    @FXML private TextField productName;
    @FXML private TextField productPrice;
    @FXML private ImageView imagePreview;
    @FXML private Label imageName;
    @FXML private Label formMessage;
    @FXML private Button saveButton;

    private final AdminDAO dao = new AdminDAO();
    private File chosenImage;
    private Consumer<String> onSaved = name -> { };

    @FXML
    private void initialize() {
        
        productPrice.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("\\d{0,7}([.]\\d{0,2})?") ? change : null));
    }

    public void setOnSaved(Consumer<String> onSaved) {
        this.onSaved = onSaved;
    }

    @FXML
    private void onChooseImage() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose a product image");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images (png, jpg, gif)", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File file = chooser.showOpenDialog(productName.getScene().getWindow());
        if (file == null) {
            return;
        }
        if (file.length() > MAX_IMAGE_BYTES) {
            showError("The image is bigger than 5 MB.");
            return;
        }
        chosenImage = file;
        imageName.setText(file.getName());
        imagePreview.setImage(new Image(file.toURI().toString(), 90, 70, true, true));
        hideError();
    }

    @FXML
    private void onSave() {
        String name = productName.getText().trim();
        if (name.isEmpty()) {
            showError("Enter the product name.");
            return;
        }
        if (name.length() > 200) {
            showError("The name is too long (200 characters at most).");
            return;
        }

        String priceText = productPrice.getText().trim();
        BigDecimal parsed;
        try {
            parsed = new BigDecimal(priceText.endsWith(".") ? priceText + "0" : priceText);
        } catch (NumberFormatException e) {
            showError("Enter a valid price.");
            return;
        }
        if (parsed.signum() <= 0) {
            showError("The price must be greater than 0.");
            return;
        }
        BigDecimal price = parsed.setScale(2, RoundingMode.HALF_UP);

        if (chosenImage == null) {
            showError("Choose an image.");
            return;
        }
        File image = chosenImage;

        saveButton.setDisable(true);
        hideError();

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                Path copy = copyImage(image);
                try {
                    dao.insertCatalogProduct(name, price, copy.toUri().toString());
                } catch (SQLException e) {
                    Files.deleteIfExists(copy);     
                    throw e;
                }
                return null;
            }
        };
        task.setOnSucceeded(e -> {
            onSaved.accept(name);
            close();
        });
        task.setOnFailed(e -> {
            saveButton.setDisable(false);
            task.getException().printStackTrace();
            showError("Could not save: " + task.getException().getMessage());
        });
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    private void onCancel() {
        close();
    }

    
    private static Path copyImage(File source) throws IOException {
        String fileName = source.getName();
        String ext = fileName.contains(".") ? fileName.substring(fileName.lastIndexOf('.')).toLowerCase() : ".png";
        if (!ext.matches("\\.[a-z0-9]{2,4}")) {
            ext = ".png";
        }
        Files.createDirectories(IMAGE_DIR);
        Path target = IMAGE_DIR.resolve(UUID.randomUUID() + ext).toAbsolutePath();
        Files.copy(source.toPath(), target);
        return target;
    }

    private void close() {
        ((Stage) productName.getScene().getWindow()).close();
    }

    private void showError(String text) {
        formMessage.setText(text);
        formMessage.setVisible(true);
        formMessage.setManaged(true);
    }

    private void hideError() {
        formMessage.setVisible(false);
        formMessage.setManaged(false);
    }
}