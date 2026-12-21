/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handlers.wishlist;

import com.iwish.server.dao.WishlistDao;
import dto.requests.ListRequest;
import dto.response.ListResponse;
import enums.ListAction;
import java.sql.SQLException;

/**
 *
 * @author Hany
 */
public class ListHandler {
    private static final int MAX_NAME_LENGTH = 60;
    private final WishlistDao dao = new WishlistDao();
    
    public ListResponse handle(ListRequest request){
        try{
            ListAction action = request.getAction();
            int ownerId = request.getOwnerId();
            String name = 
                    request.getName() == null ? "" : request.getName().trim();
            if(action == ListAction.CREATE || action == ListAction.RENAME){
                if(name.isEmpty()){
                    return ListResponse.error("Please enter a list name.");
                }
                if(name.length() > MAX_NAME_LENGTH){
                    return ListResponse.error("The name is too long (max "
                            + MAX_NAME_LENGTH + " characters).");
                }
            }
            if(action == ListAction.CREATE) {
                dao.create(ownerId, name);
            }else if(action == ListAction.RENAME){
                dao.rename(ownerId, request.getListId(), name);
            }else if(action == ListAction.DELETE){
                dao.delete(ownerId, request.getListId());
            }
            return ListResponse.ok(dao.findByOwner(ownerId));
        }catch (IllegalArgumentException e){
            return ListResponse.error(e.getMessage());
        }catch (SQLException e){
            e.printStackTrace();
            return ListResponse.error("Database error. Please try again.");
        }
    }
}
