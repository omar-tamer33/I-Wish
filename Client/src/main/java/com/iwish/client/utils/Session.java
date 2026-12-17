/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.utils;

/**
 *
 * @author shima
 */

public final class Session {
    private static int currentUserId = 1; 

    private Session() { }

    public static int getCurrentUserId() { return currentUserId; }
    public static void setCurrentUserId(int userId) { currentUserId = userId; }
}
