package ec.edu.espe.ivstudio.unihelper.utils;

import ec.edu.espe.ivstudio.unihelper.model.MongoConnection;
import ec.edu.espe.ivstudio.unihelper.model.UserAccount;

public final class UserSession {
    private static String currentUsername;
    private static UserAccount currentUser;

    private UserSession() {
    }

    public static void setCurrentUser(String username) {
        currentUsername = username == null || username.trim().isEmpty()
                ? "guest"
                : username.trim();
        if (!"guest".equals(currentUsername)) {
            MongoConnection.currentUser = currentUsername;
            currentUser = new UserAccount(currentUsername, "");
        } else {
            currentUser = null;
        }
    }

    public static void setCurrentUser(UserAccount user) {
        currentUser = user;
        setCurrentUser(user == null ? null : user.getUsername());
        currentUser = user;
    }

    public static UserAccount getCurrentUser() {
        getCurrentUsername();
        return currentUser;
    }

    public static String getCurrentUsername() {
        if (currentUsername != null && !currentUsername.trim().isEmpty()
                && !"guest".equalsIgnoreCase(currentUsername.trim())) {
            return currentUsername.trim();
        }
        String legacyUsername = MongoConnection.currentUser;
        if (legacyUsername != null && !legacyUsername.trim().isEmpty()) {
            currentUsername = legacyUsername.trim();
            currentUser = new UserAccount(currentUsername, "");
            return currentUsername;
        }
        currentUsername = "guest";
        return currentUsername;
    }

    public static void clear() {
        currentUsername = null;
        currentUser = null;
        MongoConnection.currentUser = "";
    }
}
