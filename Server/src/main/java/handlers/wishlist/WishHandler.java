/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handlers.wishlist;

import com.iwish.server.dao.WishlistItemDao;
import dto.requests.AddWishRequest;
import dto.requests.EditWishRequest;
import dto.requests.GetWishesRequest;
import dto.response.AddWishResponse;
import dto.response.EditWishResponse;
import dto.response.GetWishesResponse;
import java.sql.SQLException;

/**
 *
 * @author Hany
 */
public class WishHandler {
    private final WishlistItemDao dao = new WishlistItemDao();

    public AddWishResponse handle(AddWishRequest request) {
        try {
            dao.add(request.getOwnerId(), request.getCatalogProductId(),
                    request.getListId());
            return AddWishResponse.ok();
        } catch (IllegalArgumentException e) {
            return AddWishResponse.error(e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            return AddWishResponse.error("Database error. Please try again.");
        }
    }

    public GetWishesResponse handle(GetWishesRequest request) {
        try {
            return GetWishesResponse.ok(
                    dao.findByList(request.getOwnerId(), request.getListId()));
        } catch (SQLException e) {
            e.printStackTrace();
            return GetWishesResponse.error("Database error. Please try again.");
        }
    }

    public EditWishResponse handle(EditWishRequest request) {
        try {
            if (request.isRemove()) {
                dao.delete(request.getOwnerId(), request.getWishId());
            } else {
                String name = request.getName() == null ? "" : request.getName().trim();
                if (name.isEmpty() || name.length() > 255) {
                    return EditWishResponse.error("Please enter a name (max 255 characters).");
                }
                dao.update(request.getOwnerId(), request.getWishId(), name,
                        request.getListId());
            }
            return EditWishResponse.ok();
        } catch (IllegalArgumentException e) {
            return EditWishResponse.error(e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            return EditWishResponse.error("Database error. Please try again.");
        }
    }
}
