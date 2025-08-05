
package com.example.blogapp;



public class UserSession {
    private static String userType;

    public static void setUserType(String type) {
        userType = type;
    }

    public static String getUserType() {
        return userType;
    }

    public static boolean isAdmin() {
        return "Admin".equalsIgnoreCase(userType);
    }

    public static boolean isCaptain() {
        return "Captain".equalsIgnoreCase(userType);
    }

    public static boolean isUser() {
        return "User".equalsIgnoreCase(userType);
    }

    // ✅ Fix this method
    public static String getRole() {
        return userType != null ? userType : "";
    }
}
