/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto.response;

/**
 *
 * @author shima
 */


import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class NotificationResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private boolean success;
    private String message;
    private List<NotificationDTO> notifications = new ArrayList<>();
    private NotifBirthdayDTO birthday;   

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public List<NotificationDTO> getNotifications() { return notifications; }
    public void setNotifications(List<NotificationDTO> notifications) { this.notifications = notifications; }
    public NotifBirthdayDTO getBirthday() { return birthday; }
    public void setBirthday(NotifBirthdayDTO birthday) { this.birthday = birthday; }
}
