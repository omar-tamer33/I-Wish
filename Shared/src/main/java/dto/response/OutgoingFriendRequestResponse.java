/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto.response;

import com.iwish.shared.dto.OutgoingFriendRequestDTO;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author OMAR
 */
public class OutgoingFriendRequestResponse implements Serializable{
    
private static final long serialVersionUID = 1L;

    private boolean success;
    private String message;
    private List<OutgoingFriendRequestDTO> requests;

    public OutgoingFriendRequestResponse() {
        this.requests = new ArrayList<>();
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

    public List<OutgoingFriendRequestDTO> getRequests() {
        return requests;
    }

    public void setRequests(List<OutgoingFriendRequestDTO> requests) {
        this.requests = requests;
    }
}
