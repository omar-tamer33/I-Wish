/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.services;

/**
 *
 * @author shima
 */


import com.iwish.client.network.ServerConnection;
import com.iwish.client.utils.Session;
import dto.requests.ContributionRequest;
import com.iwish.shared.dto.ContributionItemDTO;
import dto.response.ContributionResponse;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

public class ContributionService {

    public List<ContributionItemDTO> getItems(List<Long> itemIds) throws IOException, ClassNotFoundException {
        return send(ContributionRequest.info(Session.getCurrentUserId(), itemIds)).getItems();
    }

    
    public String contribute(Map<Long, BigDecimal> amounts, File video) throws IOException, ClassNotFoundException {
        String name = null;
        byte[] bytes = null;
        if (video != null) {
            name = video.getName();
            bytes = Files.readAllBytes(video.toPath());
        }
        return send(ContributionRequest.contribute(Session.getCurrentUserId(), amounts, name, bytes)).getMessage();
    }

    private ContributionResponse send(ContributionRequest request) throws IOException, ClassNotFoundException {
        ContributionResponse response = (ContributionResponse) ServerConnection.send(request);
        if (!response.isSuccess()) throw new IOException(response.getMessage());   // the server's reason
        return response;
    }
}
