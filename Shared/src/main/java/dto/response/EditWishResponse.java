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
public class EditWishResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private final boolean success;
    private final String message;

    private EditWishResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public static EditWishResponse ok() {
        return new EditWishResponse(true, null);
    }

    public static EditWishResponse error(String message) {
        return new EditWishResponse(false, message);
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
}
