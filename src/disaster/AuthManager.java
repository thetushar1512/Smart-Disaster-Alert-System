package disaster;

import java.util.*;


enum UserRole {
    ADMIN,    // Full access: input data, view all reports, alerts, all logs
    STAFF,    // Can enter sensor readings; cannot view logs
    PUBLIC    // View-only: can see alerts and probability statistics
}


interface User {
    String    getUsername();
    UserRole  getRole();
    boolean   canEnterData();
    boolean   canViewLogs();
    boolean   canViewAlerts();
    boolean   canViewStats();
}


abstract class BaseUser implements User {
    protected final String   username;
    protected final UserRole role;

    public BaseUser(String username, UserRole role) {
        this.username = username;
        this.role     = role;
    }

    @Override public String   getUsername() { return username; }
    @Override public UserRole getRole()     { return role; }

    @Override
    public String toString() {
        return "[" + role + "] " + username;
    }
}


class AdminUser extends BaseUser {
    public AdminUser(String username) { super(username, UserRole.ADMIN); }

    @Override public boolean canEnterData()  { return true; }
    @Override public boolean canViewLogs()   { return true; }
    @Override public boolean canViewAlerts() { return true; }
    @Override public boolean canViewStats()  { return true; }
}


class StaffUser extends BaseUser {
    public StaffUser(String username) { super(username, UserRole.STAFF); }

    @Override public boolean canEnterData()  { return true; }
    @Override public boolean canViewLogs()   { return false; }  // Staff CANNOT view logs
    @Override public boolean canViewAlerts() { return true; }
    @Override public boolean canViewStats()  { return true; }
}


class PublicUser extends BaseUser {
    public PublicUser(String username) { super(username, UserRole.PUBLIC); }

    @Override public boolean canEnterData()  { return false; } // Public CANNOT enter data
    @Override public boolean canViewLogs()   { return false; } // Public CANNOT view logs
    @Override public boolean canViewAlerts() { return true; }
    @Override public boolean canViewStats()  { return true; }
}


public class AuthManager {

    // username → {password, role}
    private final Map<String, String[]> credentials = new HashMap<>();

    public AuthManager() {
        // Seed demo accounts: {password, role}
        credentials.put("admin",  new String[]{"admin123",  "ADMIN"});
        credentials.put("staff1", new String[]{"staff123",  "STAFF"});
        credentials.put("viewer", new String[]{"view123",   "PUBLIC"});
    }


   public User login(String username, String password) throws AccessDeniedException {
    String[] cred = credentials.get(username);


    if (cred == null || !cred[0].equals(password)) {
        throw new AccessDeniedException("unknown", "login with username: " + username);
    }


    switch (cred[1]) {
        case "ADMIN":  return new AdminUser(username);
        case "STAFF":  return new StaffUser(username);
        case "PUBLIC": return new PublicUser(username);
        default: throw new AccessDeniedException(cred[1], "login");
    }
}

    public void requirePermission(User user, String action, boolean allowed)
            throws AccessDeniedException {
        if (!allowed) {
            throw new AccessDeniedException(user.getRole().name(), action);
        }
    }
}
