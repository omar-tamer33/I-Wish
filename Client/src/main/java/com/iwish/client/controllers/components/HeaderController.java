/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.client.controllers.components;

import com.iwish.client.MainLayoutController;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;

/**
 * FXML Controller class
 *
 * @author OMAR
 */
public class HeaderController implements Initializable {

   @FXML
   private ToggleGroup navigationGroup;
   @FXML
   private ToggleButton myWishesBtn,giftCatalogBtn,friendsBtn,messagesBtn,notificationsBtn;
   
    private MainLayoutController mainLayout;
    
    public void setMainLayoutController(MainLayoutController mainLayout){
            this.mainLayout = mainLayout;
        }
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        navigationGroup.selectedToggleProperty().addListener(
        (Observable, oldValue, newValue) ->{
            ToggleButton selectedBtn = (ToggleButton) newValue;
            if (selectedBtn == null) {
                navigationGroup.selectToggle(oldValue);
                return;
            }
            switch (selectedBtn.getId()) {
                case "myWishesBtn":{
                    mainLayout.changeScreen("/views/wishlist/MyWishes.fxml");
                    break;
                }
                case "giftCatalogBtn":{
                    mainLayout.changeScreen("/views/catalog/GiftCatalog.fxml");
                    break;
                }
                case "friendsBtn":{
                    mainLayout.changeScreen("/views/friends/Friends.fxml");
                    break;
                }
                case "messagesBtn":{
                    mainLayout.changeScreen("/views/chat/Chat.fxml");
                    break;
                }
                case "notificationsBtn":{
                    mainLayout.changeScreen("/views/notifications/notifications.fxml");
                    break;
                }
                default : throw new IllegalStateException("Unexpected value: " + newValue);
            }
    });
    }    
    
}
