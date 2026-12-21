
package com.iwish.client.utils;

public final class Session {

    private static int currentUserId = -1;
    private static String sessionToken;

    private Session() {
    }

    public static int getCurrentUserId() {
        return currentUserId;
    }

    public static void setCurrentUserId(int userId) {
        currentUserId = userId;
    }

    public static String getSessionToken() {
        return sessionToken;
    }

    public static void setSessionToken(String token) {
        sessionToken = token;
    }
    

    public static boolean isLoggedIn() {
    return currentUserId > 0 && sessionToken != null
            && !sessionToken.isBlank();
}

    public static void clear() {
        currentUserId = -1;
        sessionToken = null;
    }
}
