/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.services;

import com.iwish.client.utils.Session;
import dto.requests.AddWishRequest;
import dto.requests.EditWishRequest;
import dto.requests.GetWishesRequest;
import dto.response.AddWishResponse;
import dto.response.EditWishResponse;
import dto.response.GetWishesResponse;
import java.io.IOException;
import network.ServerClient;
/**
 *
 * @author Hany
 */
public class WishService {
    public AddWishResponse addWish(long catalogProductId, long listId)
            throws IOException, ClassNotFoundException {
        AddWishRequest request = new AddWishRequest(
                Session.getCurrentUserId(), catalogProductId, listId);
        return (AddWishResponse) ServerClient.send(request);
    }
    public GetWishesResponse getWishes(int ownerId, long listId)
            throws IOException, ClassNotFoundException {
        return (GetWishesResponse) ServerClient.send(
                new GetWishesRequest(ownerId, listId));
    }
    public GetWishesResponse getWishes(long listId)
            throws IOException, ClassNotFoundException {
        GetWishesRequest request = new GetWishesRequest(
                Session.getCurrentUserId(), listId);
        return (GetWishesResponse) ServerClient.send(request);
    }
    public EditWishResponse updateWish(long wishId, String name, long listId)
            throws IOException, ClassNotFoundException {
        return (EditWishResponse) ServerClient.send(EditWishRequest.update(
                Session.getCurrentUserId(), wishId, name, listId));
    }
    public EditWishResponse removeWish(long wishId)
            throws IOException, ClassNotFoundException {
        return (EditWishResponse) ServerClient.send(EditWishRequest.remove(
                Session.getCurrentUserId(), wishId));
    }
}
