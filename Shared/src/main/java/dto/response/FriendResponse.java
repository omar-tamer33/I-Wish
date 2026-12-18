/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto.response;

import com.iwish.shared.dto.FriendDTO;
import java.io.Serializable;
import java.util.List;

/**
 *
 * @author OMAR
 */
public class FriendResponse implements Serializable{
    private static final long serialVersionUID = 1L;
    
    private boolean success;
    private String message;
    private List<FriendDTO> friends;
    
    public boolean isSuccess(){
        return success;
    }
    
    public void setSuccess(boolean success){
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<FriendDTO> getFriends() {
        return friends;
    }

    public void setFriends(List<FriendDTO> friends) {
        this.friends = friends;
    }
    
    
    
}
