/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto.response;

import com.iwish.shared.dto.IncomingFriendRequestDTO;
import java.io.Serializable;
import java.util.List;

/**
 *
 * @author OMAR
 */
public class IncomingFriendRequestResponse implements Serializable{
    
    private boolean success;
    private String message;
    private List<IncomingFriendRequestDTO> requests;

    public IncomingFriendRequestResponse() {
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

    public List<IncomingFriendRequestDTO> getRequests() {
        return requests;
    }

    public void setRequests(List<IncomingFriendRequestDTO> requests) {
        this.requests = requests;
    }
}