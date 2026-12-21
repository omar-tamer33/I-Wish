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
public class SendChatMessageResponse implements Serializable{
    private static final long serialVersionUID = 1L;
    private boolean success;
    private String message;
    public SendChatMessageResponse() {
    }

    public SendChatMessageResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }
}