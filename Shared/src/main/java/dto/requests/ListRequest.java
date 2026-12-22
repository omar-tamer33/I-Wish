/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto.requests;

import enums.ListAction;
import java.io.Serializable;

/**
 *
 * @author Hany
 */
public class ListRequest implements Serializable{
    private static final long serialVersionUID = 1L;
    private final ListAction action;
    private final int ownerId;
    private final long listId;      
    private final String name;
    
    
    private ListRequest(ListAction action, int ownerId, long listId, String name) {
        this.action = action;
        this.ownerId = ownerId;
        this.listId = listId;
        this.name = name;
    }
    
    public static ListRequest get(int ownerId){
        return new ListRequest(ListAction.GET, ownerId, 0, null);
    }
    public static ListRequest create(int ownerId, String name) {
        return new ListRequest(ListAction.CREATE, ownerId, 0, name);
    }
    public static ListRequest rename(int ownerId, long listId, String name) {
        return new ListRequest(ListAction.RENAME, ownerId, listId, name);
    }
    public static ListRequest delete(int ownerId, long listId) {
        return new ListRequest(ListAction.DELETE, ownerId, listId, null);
    }

    public ListAction getAction() {
        return action;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public long getListId() {
        return listId;
    }

    public String getName() {
        return name;
    }
    
    
}
