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
import dto.requests.VideoRequest;
import dto.response.VideoResponse;
import java.nio.file.Path;
import java.nio.file.Paths;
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
        if (!response.isSuccess()) throw new IOException(response.getMessage());   
        return response;
    }
    
public File downloadVideo(long giftId) throws IOException, ClassNotFoundException {
    VideoResponse response = (VideoResponse) ServerConnection.send(
            new VideoRequest(Session.getCurrentUserId(), giftId));
    if (!response.isSuccess()) throw new IOException(response.getMessage());

    String name = response.getFileName();
    String ext = name != null && name.contains(".") ? name.substring(name.lastIndexOf('.')) : ".mp4";
    Path dir = Paths.get(System.getProperty("java.io.tmpdir"), "iwish-videos");
    Files.createDirectories(dir);
    Path file = dir.resolve("gift-" + giftId + ext);
    Files.write(file, response.getBytes());
    file.toFile().deleteOnExit();
    return file.toFile();
}
}
