/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto.requests;

import java.io.Serializable;

/**
 *
 * @author Hany
 */
public class GetWishesRequest implements Serializable{
    private static final long serialVersionUID = 1L;

    private final int ownerId;
    private final long listId;

    public GetWishesRequest(int ownerId, long listId) {
        this.ownerId = ownerId;
        this.listId = listId;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public long getListId() {
        return listId;
    }
    
    
    
    
}
