/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.client.controllers.friends;

import com.iwish.client.services.FriendService;
import com.iwish.shared.dto.FriendDTO;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * FXML Controller class
 *
 * @author OMAR
 */
public class FriendsController implements Initializable {
    @FXML
    private VBox friendsContainer;

    @FXML
    private Label friendsCountLabel;

    @FXML
    private TextField searchField;

    private FriendService friendService;

    private List<FriendDTO> friends = new ArrayList<>();
    
    private void addFriendCard(FriendDTO friend) throws IOException{
    
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/components/FriendCard.fxml"));
        Parent card = loader.load();
        
        FriendCardController controller = loader.getController();
        
        controller.setData(friend);
        friendsContainer.getChildren().add(card);
    }
    
    private void displayFriends(List<FriendDTO> friends) throws IOException{
        friendsContainer.getChildren().clear();
        friendsCountLabel.setText("Friends (" + friends.size() + ")");
        for (FriendDTO friend : friends) {
            addFriendCard(friend);
        }
    }
    
    
private void filterFriends(String searchText) {

    String searchValue = "";

    if (searchText != null) {
        searchValue = searchText.trim().toLowerCase();
    }

    final String query = searchValue;

    List<FriendDTO> filteredFriends = friends.stream()
            .filter(friend -> {

                String fullName = friend.getFullName();

                if (fullName == null) {
                    return false;
                }

                fullName = fullName.toLowerCase();

                if (fullName.contains(query)) {
                    return true;
                }

                return false;
            })
            .collect(Collectors.toList());

    try {
        displayFriends(filteredFriends);
    } catch (IOException ex) {
        ex.printStackTrace();
    }
}

    
    private void loadFriends(){
        Task<List<FriendDTO>> task = new Task<>() {
            @Override
            protected List<FriendDTO> call() throws Exception {
                return friendService.getFriends();
            }
        };
        
        task.setOnSucceeded(event -> {
            friends = task.getValue();
            
            filterFriends(searchField.getText());
        });
        
        task.setOnFailed(event -> {
            task.getException().printStackTrace();
            
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Connection Error");
            alert.setHeaderText("Unable to load friends");
            alert.setContentText("Please try again");
            
            alert.showAndWait();
        });
        
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
        
    }
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        friendService = new FriendService();
        
        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> {
                    filterFriends(newValue);
                });
        loadFriends();
    }    
    
}
