/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto.requests;

import java.io.Serializable;

/**
 *
 * @author OMAR
 */
public class SendFriendRequestRequest implements Serializable{
    
    private static final long serialVersionUID = 1L;
    
    private String recipientEmail;
    
    public SendFriendRequestRequest(){
        
    }
    
    public SendFriendRequestRequest(String recipientEmail){
        this.recipientEmail = recipientEmail;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public void setRecipientEmail(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }
    
    

    
}
