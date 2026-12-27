package tragil1;

/**
 * מנהל מערכת. מחלקת האב של RestAdmin.
 * מנהל מערכת יכול לנהל את כל המסעדות (canManage מחזירה תמיד true).
 */
public class Admin {
    
    // משתנים סטטיים
    private static int idCounter = 1;
    
    // תכונות
    protected String adminID;
    protected String adminName;
    protected String username;
    protected String password;

    // בנאי
    public Admin(String adminName, String username, String password) {
        this.adminID = "A" + (idCounter++);
        this.adminName = adminName;
        this.username = username;
        this.password = password;
    }
    
    public boolean canManage(String restaurantID) {
        return true; 
    }

    // Getters & Setters
    public String getAdminID() { return adminID; }
    public void setAdminID(String id) { this.adminID = id; }
    public String getAdminName() { return adminName; }
    public void setAdminName(String adminName) { this.adminName = adminName; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; } 

    @Override
    public String toString() {
        return "Admin [ID=" + adminID + ", Name=" + adminName + ", Username=" + username + "]";
    }
}
