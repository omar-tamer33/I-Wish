/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.client.controllers.friends;

import com.iwish.client.MainLayoutController;
import com.iwish.client.services.FriendService;
import com.iwish.client.utils.Session;
import com.iwish.shared.dto.FriendDTO;
import com.iwish.shared.dto.IncomingFriendRequestDTO;
import com.iwish.shared.dto.OutgoingFriendRequestDTO;
import dto.response.ProfileResponse;
import dto.response.SendFriendRequestResponse;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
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
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import models.User;
import network.ClientNetwork;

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
    
    @FXML
    private TextField emailField;
    
    @FXML
    private Button sendRequestBtn;
    
    @FXML
    private VBox outgoingContainer;

    @FXML
    private Label outgoingCountLabel;
    
    @FXML
    private VBox incomingContainer;

    @FXML
    private Label incomingCountLabel;
    
    @FXML
    private Label myBirthdayLabel;

    @FXML
    private Label nearestFriendLabel;

    @FXML
    private Label birthdayCountdownLabel;

    @FXML
    private Circle nearestAvatarCircle;

    @FXML
    private Button viewWishlistBtn;
    
    @FXML
    private Button editBirthdayBtn;

    private MainLayoutController mainLayoutController;
    
    private FriendService friendService;

    private List<FriendDTO> friends = new ArrayList<>();

    private FriendDTO birthdayFriend;

    private void openWishlist(FriendDTO friend) {
        if (friend != null && mainLayoutController != null) {
            mainLayoutController.showFriendWishes(friend);
        }
    }
    
    private void displayOutgoingRequests(
        List<OutgoingFriendRequestDTO> requests) {

    outgoingContainer.getChildren().clear();

    outgoingCountLabel.setText("Outgoing pending (" + requests.size() + ")");

    for (OutgoingFriendRequestDTO request : requests) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/components/FriendRequest.fxml"));

            Parent card = loader.load();

            FriendRequestController controller =
                    loader.getController();

            controller.setOutgoingRequest(request.getRequestId(), request.getEmail(),this::loadOutgoingRequests);

            outgoingContainer.getChildren().add(card);

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
    
    private void loadOutgoingRequests() {

    Task<List<OutgoingFriendRequestDTO>> task = new Task<>() {
        @Override
        protected List<OutgoingFriendRequestDTO> call()
                throws Exception {
            return friendService.getOutgoingRequests();
        }
    };

    task.setOnSucceeded(event -> {
        displayOutgoingRequests(task.getValue());
    });

    task.setOnFailed(event -> {
        task.getException().printStackTrace();

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Connection Error");
        alert.setHeaderText("Unable to load outgoing requests");
        alert.setContentText("Please try again.");
        alert.showAndWait();
    });

    Thread thread = new Thread(task);
    thread.setDaemon(true);
    thread.start();
}
    
    private void addFriendCard(FriendDTO friend) throws IOException {

    FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/views/components/FriendCard.fxml")
    );

    Parent card = loader.load();

    FriendCardController controller = loader.getController();

    controller.setData(friend);
    controller.setOnViewWishlist(this::openWishlist);
    controller.setMainLayoutController(mainLayoutController);

    friendsContainer.getChildren().add(card);
}
    
    private void displayFriends(List<FriendDTO> friends) throws IOException{
        friendsContainer.getChildren().clear();
        friendsCountLabel.setText("Friends (" + friends.size() + ")");
        for (FriendDTO friend : friends) {
            addFriendCard(friend);
        }
    }
    
    private void sendFriendRequest(){
        System.out.println("SEND BUTTON CLICKED");
        String email = emailField.getText().trim();
        if (email.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Invalid input");
            alert.setHeaderText("Missing Email");
            alert.setContentText("Please enter your friend's email");
            alert.showAndWait();
        }
        sendRequestBtn.setDisable(true);
        
        Task<SendFriendRequestResponse> task = new Task<>() {
            @Override
            protected SendFriendRequestResponse call() throws Exception {
                return friendService.sendFriendRequest(email);
            }
        };
        
        task.setOnSucceeded(event -> {
            sendRequestBtn.setDisable(false);
            Alert.AlertType alertType;
            
            SendFriendRequestResponse response = task.getValue();
            if (response.isSuccess()) {
                alertType = Alert.AlertType.INFORMATION;
                emailField.clear();
            } else{
                alertType = Alert.AlertType.WARNING;
            }
            
            Alert alert = new Alert(alertType);
            alert.setTitle("Freiend Request");
            alert.setHeaderText(response.getMessage());
            alert.showAndWait();
        });
        
        task.setOnFailed(event -> {
            sendRequestBtn.setDisable(false);
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Connection Error");
            alert.setHeaderText("Could not send friend request");
            alert.setContentText("Please try again");
            alert.showAndWait();
            task.getException().printStackTrace();
        });
        
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
        
        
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
            
            updateNearestBirthday();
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
    
    
    private void loadIncomingRequests() {

    Task<List<IncomingFriendRequestDTO>> task = new Task<>() {
        @Override
        protected List<IncomingFriendRequestDTO> call()
                throws Exception {
            return friendService.getIncomingRequests();
        }
    };

    task.setOnSucceeded(event -> {
        displayIncomingRequests(task.getValue());
    });

    task.setOnFailed(event -> {
        task.getException().printStackTrace();

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Connection Error");
        alert.setHeaderText("Unable to load incoming requests");
        alert.setContentText("Please try again.");
        alert.showAndWait();
    });

    Thread thread = new Thread(task);
    thread.setDaemon(true);
    thread.start();
}
    
    private void refreshAfterIncomingAction() {
    loadIncomingRequests();
    loadFriends();
}
    
    private void displayIncomingRequests(
        List<IncomingFriendRequestDTO> requests) {

    incomingContainer.getChildren().clear();

    incomingCountLabel.setText("Incoming requests (" + requests.size() + ")");

    for (IncomingFriendRequestDTO request : requests) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/components/FriendRequest.fxml"));
            Parent card = loader.load();
            FriendRequestController controller = loader.getController();

            controller.setIncomingRequest(request.getRequestId(), request.getFullName(), request.getEmail(), this::refreshAfterIncomingAction, this::refreshAfterIncomingAction);

            incomingContainer.getChildren().add(card);

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
    
    private void updateNearestBirthday() {

    LocalDate today = LocalDate.now();

    FriendDTO nearestFriend = null;
    LocalDate nearestDate = null;
    long minimumDays = Long.MAX_VALUE;

    for (FriendDTO friend : friends) {

        if (friend.getBirthDate() == null) {
            continue;
        }

        LocalDate birthday = friend.getBirthDate()
                .withYear(today.getYear());

        if (birthday.isBefore(today)) {
            birthday = birthday.plusYears(1);
        }

        long days = ChronoUnit.DAYS.between(today, birthday);

        if (days < minimumDays) {
            minimumDays = days;
            nearestFriend = friend;
            nearestDate = birthday;
        }
    }

    if (nearestFriend == null) {
        nearestFriendLabel.setText("No upcoming birthdays");
        birthdayCountdownLabel.setText(
                "No friends with birthdays available.");
        return;
    }

    birthdayFriend = nearestFriend;
    viewWishlistBtn.setDisable(false);
    nearestFriendLabel.setText(nearestFriend.getFullName());

    String birthdayText = nearestDate.format(
         DateTimeFormatter.ofPattern("MMMM d", Locale.ENGLISH));

    if (minimumDays == 0) {
        birthdayCountdownLabel.setText(
                birthdayText + " • Birthday today!");
    } else {
        birthdayCountdownLabel.setText(
                birthdayText + " • " + minimumDays + " days remaining");
    }

    String avatarUrl = nearestFriend.getAvatarUrl();

    if (avatarUrl != null && !avatarUrl.trim().isEmpty()) {

        try {
            URL imageUrl;

            if (avatarUrl.startsWith("/")) {
                imageUrl = getClass().getResource(avatarUrl);
            } else {
                imageUrl = new URL(avatarUrl);
            }

            if (imageUrl != null) {
                Image image = new Image(imageUrl.toExternalForm(), true);
                if (image.getProgress() >= 1.0) {
                    nearestAvatarCircle.setFill(new ImagePattern(image));
                } else {
                    image.progressProperty().addListener((obs, old, now) -> {
                        if (now.doubleValue() >= 1.0 && !image.isError()) {
                            nearestAvatarCircle.setFill(new ImagePattern(image));
                        }
                    });
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
    
    private void loadMyBirthday() {

    int userId = Session.getCurrentUserId();

    if (userId <= 0) {
        myBirthdayLabel.setText("Not set");
        return;
    }

    Task<ProfileResponse> task = new Task<>() {

        @Override
        protected ProfileResponse call() throws Exception {
            return new ClientNetwork().getProfile(userId);
        }
    };

    task.setOnSucceeded(event -> {

        ProfileResponse response = task.getValue();

        if (response == null ||
                !response.isSuccess() ||
                response.getUser() == null) {

            myBirthdayLabel.setText("Not set");
            return;
        }

        User user = response.getUser();
        LocalDate birthDate = user.getBirthDate();

        if (birthDate == null) {
            myBirthdayLabel.setText("Not set");
        } else {
            myBirthdayLabel.setText(
                    birthDate.format(
                            DateTimeFormatter.ofPattern(
                                    "MMMM d",
                                    Locale.ENGLISH
                            )
                    )
            );
        }
    });

    task.setOnFailed(event -> {
        myBirthdayLabel.setText("Not set");
        task.getException().printStackTrace();
    });

    Thread thread = new Thread(task);
    thread.setDaemon(true);
    thread.setName("My-Birthday-Loading-Thread");
    thread.start();
}
    
    public void setMainLayoutController(
        MainLayoutController mainLayoutController) {

    this.mainLayoutController = mainLayoutController;
}
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        friendService = new FriendService();
        loadMyBirthday();
        
        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> {
                    filterFriends(newValue);
                });
        loadFriends();
        loadOutgoingRequests();
        loadIncomingRequests();
        sendRequestBtn.setOnAction(event -> {
                sendFriendRequest();
                loadOutgoingRequests();
        } 
        );
        
        viewWishlistBtn.setDisable(true);
        viewWishlistBtn.setOnAction(event -> openWishlist(birthdayFriend));

        editBirthdayBtn.setOnAction(event -> {

        if (mainLayoutController != null) {

        mainLayoutController.changeScreen(
                "/views/profile/EditProfile.fxml"
        );

         } else {
                System.err.println("MainLayoutController is not connected.");
            }
        });
    }    
}