package tragil1;

import java.util.ArrayList;
import java.util.Comparator; 

// תכונות פרוטקדט כי זה מוריש הלאה 
/**
 * מסעדה רגילה - מחלקת האב של FastFoodRestaurant ו-PremiumRestaurant.
 * calculateFinalPrice היא המתודה הפולימורפית: מחיר בסיס + דמי משלוח.
 */
public class Restaurant {
    protected String restaurantID;
    protected String name;
    protected String cuisineType;
    protected double rate;
    protected boolean opened;
    protected double deliveryFee;
    protected ArrayList<String> managerIDs;
    
    private static int idRestCounter = 1;

    // בנאי מסעדה 
    public Restaurant(String name, String cuisineType, double rate, boolean opened, double deliveryFee) {
        this.restaurantID = "R" + (idRestCounter++);
        this.name = name;
        this.cuisineType = cuisineType;
        this.rate = rate;
        this.opened = opened;
        this.deliveryFee = deliveryFee;
        this.managerIDs = new ArrayList<>();
    }

    // להוסיף דינמי 
    public void addManagerID(String adminID) {
        if (!this.managerIDs.contains(adminID)) {
            this.managerIDs.add(adminID);
        }
    }

    // --- הפונקציה הפולימורפית לחישוב מחיר (בסיס + משלוח) ---
    public double calculateFinalPrice(double basePrice) {
        return basePrice + this.deliveryFee;
    }
    public void setRestaurantID(String id) { this.restaurantID = id; }

    public String getRestaurantID() { return restaurantID; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCuisineType() { return cuisineType; }
    public void setCuisineType(String cuisineType) { this.cuisineType = cuisineType; }
    public double getRate() { return rate; }
    public void setRate(double rate) { this.rate = rate; }
    public boolean isOpened() { return opened; }
    public void setOpened(boolean opened) { this.opened = opened; }
    public double getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(double deliveryFee) { this.deliveryFee = deliveryFee; }
    public ArrayList<String> getManagerIDs() { return managerIDs; }
    public void setManagerIDs(ArrayList<String> managerIDs) { this.managerIDs = (managerIDs != null) ? managerIDs : new ArrayList<>(); }

    @Override
    public String toString() {
        return "Restaurant [ID=" + restaurantID + ", Name=" + name + ", Cuisine=" + cuisineType + 
               ", Rate=" + rate + ", Open=" + opened + ", Managers=" + managerIDs.toString() + "]";
    }
    
    // =========================================================
    // המחלקה הפנימית למיון (Comparator) לפי דירוג מהגבוה לנמוך
    // =========================================================
    public static class RatingComparator implements Comparator<Restaurant> {
        @Override
        public int compare(Restaurant r1, Restaurant r2) {
            return Double.compare(r2.getRate(), r1.getRate());
        }
    }
}
    
    
    
    
	


