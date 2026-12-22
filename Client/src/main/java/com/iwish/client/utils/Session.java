package com.iwish.client.utils;

public final class Session {

    private static int currentUserId = -1;

    private Session() {
    }

    public static int getCurrentUserId() {
        return currentUserId;
    }

    public static void setCurrentUserId(int userId) {
        currentUserId = userId;
    }

    public static boolean isLoggedIn() {
        return currentUserId > 0;
    }

    public static void clear() {
        currentUserId = -1;
    }
}