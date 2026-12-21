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
public class AddWishRequest implements Serializable{
    private static final long serialVersionUID = 1L;
    private final int ownerId;
    private final long catalogProductId;
    private final long listId;

    public AddWishRequest(int ownerId, long catalogProductId, long listId) {
        this.ownerId = ownerId;
        this.catalogProductId = catalogProductId;
        this.listId = listId;
    }
    public int getOwnerId() { 
        return ownerId; 
    }
    public long getCatalogProductId() { 
        return catalogProductId; 
    }
    public long getListId() { 
        return listId; 
    }
}
