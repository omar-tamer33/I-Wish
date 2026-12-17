/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.services;

import com.iwish.client.network.ServerConnection;

/**
 *
 * @author OMAR
 */
public class ConnectionTest {
     public static void main(String[] args) {

        try {
            Object response = ServerConnection.send("PING");

            System.out.println("Server response: " + response);

            if ("PONG".equals(response)) {
                System.out.println("Object Streams Test PASSED!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            ServerConnection.close();
        }
    }
}