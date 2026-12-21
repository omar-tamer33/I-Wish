/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.services;

import com.iwish.client.utils.Session;
import dto.requests.ListRequest;
import dto.response.ListResponse;
import java.io.IOException;
import network.ServerClient;

/**
 *
 * @author Hany
 */
public class ListService {
    private static final int OWNER_ID = 1;
    
    private ListResponse send(ListRequest request)
            throws IOException, ClassNotFoundException {
        return (ListResponse) ServerClient.send(request);
    }
    
    public ListResponse getLists() throws IOException, ClassNotFoundException {
        return send(ListRequest.get(Session.getCurrentUserId()));
    }
    public ListResponse getLists(int ownerId) throws IOException, ClassNotFoundException {
        return send(ListRequest.get(ownerId));
    }
    public ListResponse createList(String name) throws IOException, ClassNotFoundException {
        return send(ListRequest.create(Session.getCurrentUserId(), name));
    }
    public ListResponse renameList(long listId, String name)
            throws IOException, ClassNotFoundException {
        return send(ListRequest.rename(Session.getCurrentUserId(), listId, name));
    }
    public ListResponse deleteList(long listId) throws IOException, ClassNotFoundException {
        return send(ListRequest.delete(Session.getCurrentUserId(), listId));
    }
}