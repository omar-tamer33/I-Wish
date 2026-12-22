/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto.response;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import models.WishList;

/**
 *
 * @author Hany
 */
public class ListResponse implements Serializable {
    private static final long serialVersionUID = 1L;
    private final boolean success;
    private final String message;
    private final ArrayList<WishList> lists;

    public ListResponse(boolean success, String message, ArrayList<WishList> lists) {
        this.success = success;
        this.message = message;
        this.lists = lists;
    }
    
    public static ListResponse ok(List<WishList> lists) {
        return new ListResponse(true, null, new ArrayList<>(lists));
    }
    public static ListResponse error(String message) {
        return new ListResponse(false, message, new ArrayList<>());
    }
    
    public boolean isSuccess(){
        return success;
    }
    public String getMessage(){
        return message;
    }
    public ArrayList<WishList> getLists(){
        return lists;
    }
}
