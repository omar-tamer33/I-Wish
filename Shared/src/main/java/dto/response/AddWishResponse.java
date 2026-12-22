/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto.response;

import java.io.Serializable;

/**
 *
 * @author Hany
 */
public class AddWishResponse implements Serializable{
    private static final long serialVersionUID = 1L;
    private final boolean success;
    private final String message;

    private AddWishResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
    public static AddWishResponse ok() {
        return new AddWishResponse(true, null);
    }
    public static AddWishResponse error(String message) {
        return new AddWishResponse(false, message);
    }
    public boolean isSuccess() { 
        return success;
    }
    public String getMessage() { 
        return message; 
    }
}
