/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto.requests;

/**
 *
 * @author shima
 */


import enums.NotificationAction;
import java.io.Serializable;

public class NotificationRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private NotificationAction action;
    private int userId;
    private long targetId;   

    public NotificationRequest() { }
    public NotificationRequest(NotificationAction action, int userId, long targetId) {
        this.action = action; this.userId = userId; this.targetId = targetId;
    }

    public NotificationAction getAction() { return action; }
    public void setAction(NotificationAction action) { this.action = action; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public long getTargetId() { return targetId; }
    public void setTargetId(long targetId) { this.targetId = targetId; }
}