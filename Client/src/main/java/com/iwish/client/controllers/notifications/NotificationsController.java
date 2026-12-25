package com.iwish.client.controllers.notifications;

import com.iwish.client.services.NotificationService;
import com.iwish.client.utils.AlertHelper;
import com.iwish.client.utils.Session;
import dto.response.NotificationDTO;
import dto.response.NotificationResponse;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Callable;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class NotificationsController {

    // 1) YOUR OWN FILE NAMES (keep the values from your current file)
    private static final String FOLDER = "/views/notifications/components/";
    private static final String BIRTHDAY_FXML = "NotifBirthday.fxml";
    private static final String FRIEND_REQUEST_FXML = "NotifFriendRequest.fxml";
    private static final String CONTRIBUTION_FXML = "NotifContributionSameGift.fxml";
    private static final String MY_GIFT_FXML = "NotifMyGiftCompleted.fxml";
    private static final String FRIEND_GIFT_FXML = "NotifFriendGiftCompleted.fxml";

    // 2) YOUR CSS CLASS NAMES FROM STEP 1 (no dot)
    private static final String UNREAD_CARD_CLASS = "notification-unread";
private static final String BADGE_CLASS = "unread-badge";
    private static final int REFRESH_SECONDS = 15;

    @FXML private VBox notificationList;
    @FXML private VBox emptyState;
    @FXML private Label unreadBadge;

    private final NotificationService service = new NotificationService();
    private final int userId = Session.getCurrentUserId();

    private final Set<Long> highlighted = new HashSet<>(); // unread when they arrived, this visit
    private String lastSignature;
    private boolean loading;
    private Timeline refreshTimer;

    @FXML
    private void initialize() {
        notificationList.setSpacing(10);
        setVisible(emptyState, false);
        if (unreadBadge != null) setVisible(unreadBadge, false);

        runOnServer(() -> service.getNotifications(userId), false);

        refreshTimer = new Timeline(new KeyFrame(Duration.seconds(REFRESH_SECONDS), e -> refresh()));
        refreshTimer.setCycleCount(Animation.INDEFINITE);
        refreshTimer.play();

        notificationList.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) refreshTimer.stop();
        });
    }

    private void refresh() {
        if (!loading) runOnServer(() -> service.getNotifications(userId), true);
    }

    private void runOnServer(Callable<NotificationResponse> call, boolean silent) {
        loading = true;
        Task<NotificationResponse> task = new Task<>() {
            @Override
            protected NotificationResponse call() throws Exception {
                return call.call();
            }
        };
        task.setOnSucceeded(e -> {
            loading = false;
            render(task.getValue());
        });
        task.setOnFailed(e -> {
            loading = false;
            if (silent) System.err.println("Refresh failed: " + task.getException().getMessage());
            else showError(task.getException());
        });
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void render(NotificationResponse response) {
        for (NotificationDTO dto : response.getNotifications()) {
            if (dto.isUnread()) highlighted.add(dto.getId());
        }

        String signature = signatureOf(response);
        if (signature.equals(lastSignature)) return; // nothing changed
        lastSignature = signature;

        notificationList.getChildren().clear();
        int unreadCount = 0;
        try {
            if (response.getBirthday() != null) {
                NotifBirthdayController c = addCard(BIRTHDAY_FXML, false);
                c.setData(response.getBirthday());
            }
            for (NotificationDTO dto : response.getNotifications()) {
                boolean unread = highlighted.contains(dto.getId());
                if (unread) unreadCount++;
                switch (dto.getType()) {
                    case FRIEND_REQUEST -> {
                        NotifFriendRequestController c = addCard(FRIEND_REQUEST_FXML, unread);
                        c.setData(dto, this::accept, this::decline);
                    }
                    case NEW_CONTRIBUTION -> {
                        NotifContributionSameGiftController c = addCard(CONTRIBUTION_FXML, unread);
                        c.setData(dto);
                    }
                    case MY_GIFT_COMPLETED -> {
                        NotifMyGiftCompletedController c = addCard(MY_GIFT_FXML, unread);
                        c.setData(dto);
                    }
                    case FRIEND_GIFT_COMPLETED -> {
                        NotifFriendGiftCompletedController c = addCard(FRIEND_GIFT_FXML, unread);
                        c.setData(dto);
                    }
                }
            }
        } catch (IOException e) {
            showError(e);
        }

        boolean empty = notificationList.getChildren().isEmpty();
        setVisible(emptyState, empty);
        setVisible(notificationList, !empty);

        if (unreadBadge != null) {
            unreadBadge.setText(unreadCount + " new");
            setVisible(unreadBadge, unreadCount > 0);
        }
    }

    private String signatureOf(NotificationResponse response) {
        StringBuilder sb = new StringBuilder();
        if (response.getBirthday() != null) {
            sb.append(response.getBirthday().getFriendId())
              .append(':').append(response.getBirthday().getDaysLeft());
        }
        for (NotificationDTO dto : response.getNotifications()) {
            sb.append('|').append(dto.getId()).append(dto.isPending()).append(dto.getProgress());
        }
        return sb.toString();
    }

    private void accept(long requestId) {
        runOnServer(() -> service.acceptFriendRequest(userId, requestId), false);
    }

    private void decline(long requestId) {
        runOnServer(() -> service.declineFriendRequest(userId, requestId), false);
    }

    private <T> T addCard(String file, boolean unread) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(FOLDER + file));
        Parent card = loader.load();

        if (unread) {
            card.getStyleClass().add(UNREAD_CARD_CLASS);
            Label badge = new Label("NEW");
            badge.getStyleClass().add(BADGE_CLASS);
            badge.setMouseTransparent(true);
            StackPane wrapper = new StackPane(card, badge);
            wrapper.setMaxWidth(Region.USE_PREF_SIZE);
            StackPane.setAlignment(badge, Pos.TOP_RIGHT);
            StackPane.setMargin(badge, new Insets(8, 10, 0, 0));
            notificationList.getChildren().add(wrapper);
        } else {
            notificationList.getChildren().add(card);
        }
        return loader.getController();
    }

    private void setVisible(Region node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }

    private void showError(Throwable e) {
        e.printStackTrace();
        if (notificationList.getScene() != null) {
            AlertHelper.error(notificationList.getScene().getWindow(),
                    "Notifications problem", "Something went wrong. Please try again.");
        }
    }
}