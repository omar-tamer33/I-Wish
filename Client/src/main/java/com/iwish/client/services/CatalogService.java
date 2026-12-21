/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.services;

import dto.requests.CatalogRequest;
import dto.response.CatalogResponse;
import java.io.IOException;
import network.ServerClient;

/**
 *
 * @author Hany
 */
public class CatalogService {
    public CatalogResponse getCatalog(CatalogRequest request) throws IOException, ClassNotFoundException {
        Object answer = ServerClient.send(request);
        if(answer instanceof CatalogResponse response){
            return response;
        }
        throw new IOException("Unexpected answer from the server");
    }
}
