package tragil1;

import java.util.Comparator; // אל תשכח את הייבוא הזה!

/**
 * הזמנה: מחזיקה גם מופעים (לקוח, מסעדה, שליח) וגם את הקודים שלהם.
 * המחיר הסופי מחושב ב-setFinalPrice לפי סוג המסעדה (פולימורפיזם).
 * סטטוס: Sent / On The Way / Delivered. תאריך מסירה 0/0/0 עד שנמסרה.
 */
public class Order {

    private static int idCounter = 10000;
    
    private String orderID;
    private Customer customer;
    private String customerID;
    private Restaurant restaurant;    
    private String restaurantID;
    private Courier courier;      
    private String courierID;     
    private int orderDay, orderMonth, orderYear;
    private int deliveryDay, deliveryMonth, deliveryYear;
    private double basePrice;         
    private double finalPrice;       
    private String status;

    // בנאי של הזמנה 
    public Order(Customer customer, Restaurant restaurant, Courier courier,
                 int orderDay, int orderMonth, int orderYear, double basePrice) {
        this.orderID = "O" + (idCounter++);
        this.customer = customer;
        this.restaurant = restaurant;
        this.customerID = customer.getCustomerID();
        this.restaurantID = restaurant.getRestaurantID();
        
        if (courier != null) {
            this.courier = courier;
            this.courierID = courier.getIdCourier(); 
        } else {
            this.courierID = "Not Assigned Yet";
        }
        
        this.orderDay = orderDay;
        this.orderMonth = orderMonth;
        this.orderYear = orderYear;
        this.deliveryDay = 0;
        this.deliveryMonth = 0;
        this.deliveryYear = 0;
        
        this.basePrice = basePrice; 
        setFinalPrice(); 
        
        this.status = "Sent"; 
    }
    
    public void setFinalPrice() {
        if (restaurant == null) return;
        
        // --- התיקון המושלם: פולימורפיזם טהור במקום 
        this.finalPrice = restaurant.calculateFinalPrice(basePrice);
    }

    public void markAsDelivered(int day, int month, int year) {
        this.deliveryDay = day;
        this.deliveryMonth = month;
        this.deliveryYear = year;
        this.status = "Delivered"; 
    }
    public void setOrderID(String id) { this.orderID = id; }

    // Getters & Setters
    public String getOrderID() { return orderID; }
    public Customer getCustomer() { return customer; }
    public String getCustomerID() { return customerID; }
    public Restaurant getRestaurant() { return restaurant; }
    public String getRestaurantID() { return restaurantID; }
    public Courier getCourier() { return courier; }
    public void setCourier(Courier courier) { 
        this.courier = courier; 
        this.courierID = (courier != null) ? courier.getIdCourier() : "Not Assigned Yet";
    }
    public String getCourierID() { return courierID; }
    public int getOrderDay() { return orderDay; }
    public int getOrderMonth() { return orderMonth; }
    public int getOrderYear() { return orderYear; }
    public int getDeliveryDay() { return deliveryDay; }
    public int getDeliveryMonth() { return deliveryMonth; }
    public int getDeliveryYear() { return deliveryYear; }
    public double getBasePrice() { return basePrice; }
    public void setBasePrice(double basePrice) { 
        this.basePrice = basePrice; 
        setFinalPrice(); 
    }
    public double getFinalPrice() { return finalPrice; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public void setCustomer(Customer customer) { if (customer != null) { this.customer = customer; this.customerID = customer.getCustomerID(); } }
    public void setRestaurant(Restaurant restaurant) { if (restaurant != null) { this.restaurant = restaurant; this.restaurantID = restaurant.getRestaurantID(); setFinalPrice(); } }
    public void setOrderDate(int day, int month, int year) { this.orderDay = day; this.orderMonth = month; this.orderYear = year; }
    public void setDeliveryDate(int day, int month, int year) { this.deliveryDay = day; this.deliveryMonth = month; this.deliveryYear = year; }

    @Override
    public String toString() {
        return "Order ID: " + orderID + " | Customer: " + customerID + 
               "\nRestaurant: " + restaurant.getName() + " (ID: " + restaurantID + ")" +
               "\nCourier: " + courierID +
               "\nBase Price: " + basePrice + " | Final Price: " + finalPrice +
               "\nStatus: " + status + " | Date: " + orderDay + "/" + orderMonth + "/" + orderYear;
    }
    
    // =============================================================
    // המחלקה הפנימית למיון (Comparator) לפי מחיר סופי מהגבוה לנמוך
    // =============================================================
    public static class PriceComparator implements Comparator<Order> {
        @Override
        public int compare(Order o1, Order o2) {
            return Double.compare(o2.getFinalPrice(), o1.getFinalPrice());
        }
    }
}