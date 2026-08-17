package com.ecommerce.context;

public class UserContext {

    private static final ThreadLocal<Long> USER_ID_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<Long> ADMIN_ID_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> ADMIN_ROLE_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> TOKEN_TYPE_HOLDER = new ThreadLocal<>();

    public static void setUserId(Long userId) {
        USER_ID_HOLDER.set(userId);
    }

    public static Long getUserId() {
        return USER_ID_HOLDER.get();
    }

    public static void clearUserId() {
        USER_ID_HOLDER.remove();
    }

    public static void setAdminId(Long adminId) {
        ADMIN_ID_HOLDER.set(adminId);
    }

    public static Long getAdminId() {
        return ADMIN_ID_HOLDER.get();
    }

    public static void setAdminRole(String role) {
        ADMIN_ROLE_HOLDER.set(role);
    }

    public static String getAdminRole() {
        return ADMIN_ROLE_HOLDER.get();
    }

    public static void clearAdmin() {
        ADMIN_ID_HOLDER.remove();
        ADMIN_ROLE_HOLDER.remove();
    }

    public static void setTokenType(String type) {
        TOKEN_TYPE_HOLDER.set(type);
    }

    public static String getTokenType() {
        return TOKEN_TYPE_HOLDER.get();
    }

    public static void clearTokenType() {
        TOKEN_TYPE_HOLDER.remove();
    }

    public static void clearAll() {
        USER_ID_HOLDER.remove();
        ADMIN_ID_HOLDER.remove();
        ADMIN_ROLE_HOLDER.remove();
        TOKEN_TYPE_HOLDER.remove();
    }
}
