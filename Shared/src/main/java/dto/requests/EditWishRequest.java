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
public class EditWishRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int ownerId;
    private final long wishId;
    private final boolean remove;
    private final String name;      // null when removing
    private final long listId;      // 0 when removing

    private EditWishRequest(int ownerId, long wishId, boolean remove,
                            String name, long listId) {
        this.ownerId = ownerId;
        this.wishId = wishId;
        this.remove = remove;
        this.name = name;
        this.listId = listId;
    }

    public static EditWishRequest update(int ownerId, long wishId, String name, long listId) {
        return new EditWishRequest(ownerId, wishId, false, name, listId);
    }

    public static EditWishRequest remove(int ownerId, long wishId) {
        return new EditWishRequest(ownerId, wishId, true, null, 0);
    }

    public int getOwnerId() { return ownerId; }
    public long getWishId() { return wishId; }
    public boolean isRemove() { return remove; }
    public String getName() { return name; }
    public long getListId() { return listId; }
}

