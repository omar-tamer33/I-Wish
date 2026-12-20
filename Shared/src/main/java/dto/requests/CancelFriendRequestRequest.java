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
public class CancelFriendRequestRequest implements Serializable{
 private static final long serialVersionUID = 1L;

    private int requestId;

    public CancelFriendRequestRequest() {
    }

    public CancelFriendRequestRequest(int requestId) {
        this.requestId = requestId;
    }

    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }
}