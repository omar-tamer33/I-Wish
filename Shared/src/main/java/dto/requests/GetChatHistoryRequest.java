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
public class GetChatHistoryRequest implements Serializable{
    private static final long serialVersionUID = 1L;
    private int friendId;

    public GetChatHistoryRequest() {
    }

    public GetChatHistoryRequest(int friendId) {
        this.friendId = friendId;
    }

    public int getFriendId() {
        return friendId;
    }

    public void setFriendId(int friendId) {
        this.friendId = friendId;
    }
}
