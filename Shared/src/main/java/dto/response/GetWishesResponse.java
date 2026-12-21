/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto.response;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import models.Wish;

/**
 *
 * @author Hany
 */
public class GetWishesResponse implements Serializable{
    private static final long serialVersionUID = 1L;

    private final boolean success;
    private final String message;
    private final ArrayList<Wish> wishes;

    public GetWishesResponse(boolean success, String message, ArrayList wishes) {
        this.success = success;
        this.message = message;
        this.wishes = wishes;
    }
    public static GetWishesResponse ok(List<Wish> wishes) {
        return new GetWishesResponse(true, null, new ArrayList<>(wishes));
    }
    public static GetWishesResponse error(String message) {
        return new GetWishesResponse(false, message, new ArrayList<>());
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public ArrayList<Wish> getWishes() {
        return wishes;
    }
    
}
