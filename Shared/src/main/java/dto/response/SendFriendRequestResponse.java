/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto.response;

import java.io.Serializable;

/**
 *
 * @author OMAR
 */
public class SendFriendRequestResponse implements Serializable{
    
    private static final long serialVersionUID = 1L;
    
    private boolean success;
    private String message;
    
    public SendFriendRequestResponse(){
        
    }
    
    public SendFriendRequestResponse(boolean success, String message){
        this.message = message;
        this.success = success;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    
    

    
}
