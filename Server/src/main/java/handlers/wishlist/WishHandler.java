/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handlers.wishlist;

import com.iwish.server.dao.WishlistItemDao;
import dto.requests.AddWishRequest;
import dto.requests.GetWishesRequest;
import dto.response.AddWishResponse;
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
}
