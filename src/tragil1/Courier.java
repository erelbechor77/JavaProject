package tragil1;

import java.util.ArrayList; // ייבוא של רשימה דינמית במקום מערכים

public class Courier {
    
    private static int idCounter = 10;
    private static final String DEFAULT_PHONE = "0587479375";
    
    private String idCourier;
    private String firstName;
    private String lastName;
    private String vehicle;
    private String phoneNumber;
    private boolean is_avil;
    
    // --- השינוי של עבודה 2: מערך הפך לרשימה דינמית ---
    private ArrayList<Order> orders;

    public Courier(String firstName, String lastName, String vehicle, String phoneNumber) {
        this.idCourier = "CR" + (idCounter++);
        this.firstName = firstName;
        this.lastName = lastName;
        this.vehicle = vehicle;
        setPhoneNumber(phoneNumber);
        this.is_avil = true; 
        
        // אתחול הרשימה
        this.orders = new ArrayList<>();
    }
    
    public void setPhoneNumber(String phone) {
        String cleanPhone = (phone != null) ? phone.replaceAll("[^0-9]", "") : "";
        if (cleanPhone.length() == 10) {
            this.phoneNumber = cleanPhone;
        } else {
            this.phoneNumber = DEFAULT_PHONE;
            System.out.println("Notice: Invalid input. Phone set to default: " + DEFAULT_PHONE);
        }
    }
    public void setIdCourier(String id) { this.idCourier = id; }
    public String getIdCourier() { return idCourier; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getVehicle() { return vehicle; }
    public void setVehicle(String vehicle) { this.vehicle = vehicle; }
    public boolean isIs_avil() { return is_avil; }
    public void setIs_avil(boolean is_avil) { this.is_avil = is_avil; }
    public String getPhoneNumber() { return phoneNumber; }
    public ArrayList<Order> getOrders() { return orders; }
    public void setOrders(ArrayList<Order> orders) { this.orders = orders; }
//הוספת הזמנה 
    public void addOrder(Order newOrder) {
        if (newOrder != null) {
            this.orders.add(newOrder); 
            System.out.println("Order added to courier. Current total orders: " + this.orders.size());
        }
    }

    public void validateAndCleanOrders() {
        ArrayList<Order> validOrders = new ArrayList<>();
        
        for (Order o : this.orders) {
            if (o.getCourierID().equals(this.idCourier)) {
                validOrders.add(o);
            } else {
                System.out.println("Removing order " + o.getOrderID() + 
                                   " - it does not belong to courier " + this.firstName);
            }
        }
        
        this.orders = validOrders; // החלפת הרשימה הישנה ברשימה הנקייה
        System.out.println("Cleanup complete. " + this.firstName + " now has " + this.orders.size() + " valid orders.");
    }

    @Override
    public String toString() {
        return "Courier: " + firstName + " " + lastName + " | ID: " + idCourier + " | Vehicle: " + vehicle;
    }
//דריסה לאיקוולס 
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Courier other = (Courier) obj;
        
        if (!this.phoneNumber.equals(DEFAULT_PHONE) && !other.phoneNumber.equals(DEFAULT_PHONE)) {
            return this.phoneNumber.equals(other.phoneNumber);
        }
        
        return this.idCourier.equals(other.idCourier);
    }
}