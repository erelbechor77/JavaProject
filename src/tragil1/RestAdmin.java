package tragil1;

import java.util.ArrayList; // ייבוא של הרשימה הדינמית במקום מערכים

/**
 * מנהל מסעדה - יורש מ-Admin. מנהל רק את המסעדות שברשימה שלו,
 * ולכן דורס את canManage. מסעדה יכולה להיות מנוהלת ע"י כמה מנהלים.
 */
public class RestAdmin extends Admin {
    
    // --- השינוי של עבודה 2: מערך מחרוזות הפך לרשימת אובייקטים מסוג Restaurant ---
    private ArrayList<Restaurant> managedRestaurants;
    private int count;

    // בנאי
    public RestAdmin(String adminName, String username, String password) {
        super(adminName, username, password);
        this.managedRestaurants = new ArrayList<>(); // אתחול הרשימה הדינמית
        this.count = 0;
    }
	
    // הוספת מסעדה (אובייקט ולא רק ID) לאחריות המנהל
    public void addManagedRestaurant(Restaurant restaurant) {
        // בודקים שהמסעדה לא ריקה ושעדיין לא קיימת ברשימה (מניעת כפילויות)
        if (restaurant != null && !this.managedRestaurants.contains(restaurant)) {
            this.managedRestaurants.add(restaurant);
            this.count = this.managedRestaurants.size(); // עדכון ה-count בקלי קלות
        }
    }
    
    // דריסה (Override): עוברים על הרשימה ובודקים אם ה-ID המבוקש שייך לאחת המסעדות שבאחריותו
    @Override
    public boolean canManage(String restaurantID) {
        for (Restaurant r : managedRestaurants) {
            if (r.getRestaurantID().equals(restaurantID)) {
                return true;
            }
        }
        return false;
    }

    // Getters
    public ArrayList<Restaurant> getManagedRestaurants() { return managedRestaurants; }
    public int getCount() { return count; }
    public void setManagedRestaurants(ArrayList<Restaurant> list) {
        this.managedRestaurants = (list != null) ? list : new ArrayList<>();
        this.count = this.managedRestaurants.size();
    }

    @Override
    public String toString() {
        // יצירת רשימה של שמות המסעדות כדי שההדפסה תיראה יפה וקריאה
        ArrayList<String> restNames = new ArrayList<>();
        for (Restaurant r : managedRestaurants) {
            restNames.add(r.getName());
        }
        return super.toString() + " -> (RestAdmin) [Managing " + count + " restaurants: " + restNames + "]";
    }
}
