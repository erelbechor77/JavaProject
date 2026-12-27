package tragil1;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;

/**
 * מסד הנתונים המרכזי של המערכת (עבודה 2): מנהל המערכת הראשי,
 * רשימות ArrayList של כל הישויות, ושלושה מילונים לשליפה מהירה לפי קוד לקוח.
 */
public class DeliveryDataBase {
    
    // 1. מנהל מערכת ראשי
    private Admin systemAdministrator;

    // 2. אוספים מסוג ArrayList לפי הדרישות
    private ArrayList<Customer> customers;
    private ArrayList<RestAdmin> restAdmins;
    private ArrayList<Restaurant> restaurants; 
    private ArrayList<Courier> couriers;
    private ArrayList<Order> orders;

    // 3. מילונים (Maps) לפי הדרישות
    private HashMap<String, ArrayList<Order>> customerOrdersMap;
    private Hashtable<String, ArrayList<Restaurant>> customerRestaurantsMap;
    private HashMap<String, Double> customerTotalPaidMap;

    // ==========================================
    // בנאי המחלקה 
    // ==========================================
    public DeliveryDataBase() {
        // אתחול כל האוספים כריקים
        this.customers = new ArrayList<>();
        this.restAdmins = new ArrayList<>();
        this.restaurants = new ArrayList<>();
        this.couriers = new ArrayList<>();
        this.orders = new ArrayList<>();
        
        this.customerOrdersMap = new HashMap<>();
        this.customerRestaurantsMap = new Hashtable<>();
        this.customerTotalPaidMap = new HashMap<>();

        // ייצור מנהל מערכת ראשי לפי ההוראות המדויקות
        this.systemAdministrator = new Admin("System Manager", "admin", "12345");
    }

    // ==========================================
    // פונקציות חובה מתוך הדרישות (א' - ו')
    // ==========================================

    // דרישה א': פונקציה שמקבלת קוד לקוח ומופע של הזמנה, ומוסיפה ל-HashMap
    public void addOrderToCustomerMap(String customerID, Order order) {
        if (customerID == null || order == null) return;
        
        // אם הלקוח עדיין לא קיים במילון, ניצור עבורו רשימה חדשה
        this.customerOrdersMap.putIfAbsent(customerID, new ArrayList<>());
        
        ArrayList<Order> ordersList = this.customerOrdersMap.get(customerID);
        
        // נוודא שההזמנה לא קיימת כבר
        if (!ordersList.contains(order)) {
            ordersList.add(order);
        }
    }

    // דרישה ב': מקבלת קוד שליח ומחזירה אוסף של הזמנות בסטטוס "נשלח" או "בדרך"
    public ArrayList<Order> getSentOrdersForCourier(String courierID) {
        ArrayList<Order> sentOrders = new ArrayList<>();
        Courier courier = findCourierById(courierID);
        
        if (courier != null) {
            for (Order o : courier.getOrders()) {
                if (o.getStatus().equalsIgnoreCase("Sent") || o.getStatus().equalsIgnoreCase("On The Way")) {
                    sentOrders.add(o);
                }
            }
        }
        return sentOrders;
    }

    // דרישה ג': מקבלת מופע לקוח ומחזירה אוסף של מסעדות פרימיום שהזמין מהן
    public ArrayList<Restaurant> getPremiumRestaurantsForCustomer(Customer customer) {
        ArrayList<Restaurant> premiumRests = new ArrayList<>();
        if (customer != null) {
            String custID = customer.getCustomerID();
            ArrayList<Restaurant> customerRests = customerRestaurantsMap.get(custID);
            
            if (customerRests != null) {
                for (Restaurant r : customerRests) {
                    // בדיקת פולימורפיזם - האם המסעדה היא מסוג פרימיום
                    if (r instanceof PremiumRestaurant) {
                        premiumRests.add(r);
                    }
                }
            }
        }
        return premiumRests;
    }

    // דרישה ד': הלקוח שביצע הכי הרבה הזמנות במערכת
    public Customer getCustomerWithMostOrders() {
        Customer topCustomer = null;
        int maxOrders = -1;

        for (Customer c : this.customers) {
            String custID = c.getCustomerID();
            ArrayList<Order> custOrders = this.customerOrdersMap.get(custID);
            int orderCount = (custOrders != null) ? custOrders.size() : 0;
            
            if (orderCount > maxOrders) {
                maxOrders = orderCount;
                topCustomer = c;
            }
        }
        return topCustomer;
    }

    // דרישה ה': השליח שביצע את מספר המשלוחים הגדול ביותר
    public Courier getCourierWithMostDeliveries() {
        Courier topCourier = null;
        int maxDeliveries = -1;

        for (Courier c : this.couriers) {
            int deliveriesCount = c.getOrders().size();
            if (deliveriesCount > maxDeliveries) {
                maxDeliveries = deliveriesCount;
                topCourier = c;
            }
        }
        return topCourier;
    }

    // דרישה ו': מחזירה אוסף של מסעדות פתוחות בלבד, מסונן לפי סוג מטבח
    public ArrayList<Restaurant> getOpenRestaurantsByCuisine(String cuisineType) {
        ArrayList<Restaurant> openRestaurants = new ArrayList<>();
        if (cuisineType == null) return openRestaurants;

        for (Restaurant r : this.restaurants) {
            if (r.isOpened() && r.getCuisineType().equalsIgnoreCase(cuisineType)) {
                openRestaurants.add(r);
            }
        }
        return openRestaurants;
    }

    // ==========================================
    // מתודות הוספה ושיוך רגילות של המערכת
    // ==========================================

    public Admin getSystemAdministrator() {
        return this.systemAdministrator;
    }

    public boolean addCustomer(Customer customer) {
        if (customer == null) return false;
        // אותם ערכי ברירת מחדל שמוגדרים במחלקה Customer (לא נחשבים כפילות)
        String defaultPhone = Customer.DEFAULT_PHONE;
        String defaultEmail = Customer.DEFAULT_EMAIL;
        
        for (Customer existing : customers) {
            if (existing.getCustomerID().equals(customer.getCustomerID())) return false;
            
            if (!existing.getPhoneNumber().equals(defaultPhone) && !customer.getPhoneNumber().equals(defaultPhone)) {
                if (existing.getPhoneNumber().equals(customer.getPhoneNumber())) return false;
            }
            if (!existing.getEmail().equals(defaultEmail) && !customer.getEmail().equals(defaultEmail)) {
                if (existing.getEmail().equals(customer.getEmail())) return false;
            }
        }
        
        this.customers.add(customer);
        return true;
    }

    public boolean addRestAdmin(RestAdmin admin) {
        if (admin == null) return false;
        for (RestAdmin a : restAdmins) {
            if (a.getUsername().equals(admin.getUsername())) return false;
        }
        this.restAdmins.add(admin);
        return true;
    }

    // בודקת אם כבר קיימת מסעדה באותו שם (מניעת כפילויות)
    public boolean isRestaurantNameTaken(String name) {
        for (Restaurant r : restaurants) {
            if (r.getName().equalsIgnoreCase(name)) return true;
        }
        return false;
    }

    public boolean addRestaurant(Restaurant restaurant) {
        if (restaurant != null && !this.restaurants.contains(restaurant) && !isRestaurantNameTaken(restaurant.getName())) {
            this.restaurants.add(restaurant);
            return true;
        }
        return false;
    }

    public boolean addCourier(Courier courier) {
        if (courier != null && !this.couriers.contains(courier)) {
            this.couriers.add(courier);
            return true;
        }
        return false;
    }

    public boolean addOrder(Order order) {
        if (order == null) return false;
        
        this.orders.add(order); 

        String custID = order.getCustomerID();

        // שימוש בפונקציה מדרישה א' כדי לעדכן את מילון ההזמנות!
        addOrderToCustomerMap(custID, order);

        // עדכון המילון של רשימת המסעדות שהלקוח הזמין מהן
        customerRestaurantsMap.putIfAbsent(custID, new ArrayList<>());
        Restaurant rest = order.getRestaurant();
        if (!customerRestaurantsMap.get(custID).contains(rest)) {
            customerRestaurantsMap.get(custID).add(rest);
        }

        // עדכון המילון של סך התשלומים של הלקוח
        double currentTotal = customerTotalPaidMap.getOrDefault(custID, 0.0);
        customerTotalPaidMap.put(custID, currentTotal + order.getFinalPrice());

        return true;
    }

    public boolean assignManagerToRestaurant(String adminID, String restaurantID) {
        RestAdmin restAdmin = findRestAdminById(adminID);
        Restaurant rest = findRestaurantById(restaurantID);

        if (restAdmin != null && rest != null) {
            rest.addManagerID(adminID);           
            restAdmin.addManagedRestaurant(rest); 
            return true;
        }
        return false;
    }

    public boolean assignCourierToOrder(String courierID, String orderID) {
        Courier courier = findCourierById(courierID);
        Order order = findOrderById(orderID);

        // 1. קודם כל מוודאים שהאובייקטים בכלל קיימים
        if (courier == null || order == null) {
            return false;
        }

        // 2. הבדיקה המלאה: מוודאים גם שהשליח פנוי, ו*גם* שההזמנה עדיין ללא שליח
        // השליח זמין, ההזמנה עדיין ללא שליח, וההזמנה לא נמסרה כבר
        if (courier.isIs_avil() && !order.getStatus().equalsIgnoreCase("Delivered")
                && (order.getCourier() == null || order.getCourierID().equals("Not Assigned Yet"))) {
            
            // פעולות השיוך
            order.setCourier(courier);  
            courier.addOrder(order);    
            
            // 3. התיקון החשוב: עדכון סטטוס השליח לתפוס (לא זמין)
            courier.setIs_avil(false);
            
            // 4. התיקון החשוב: עדכון סטטוס ההזמנה
            order.setStatus("Sent");
            
            return true;
        }
        
        // אם השליח תפוס או שההזמנה כבר תפוסה
        return false;
    }

    // ==========================================
    // חיפוש שזורק חריגות מותאמות אישית (throw + throws)
    // ==========================================

    // מחזירה לקוח לפי קוד, או זורקת CustomerNotFoundException אם לא קיים
    public Customer findCustomerOrThrow(String id) throws CustomerNotFoundException {
        for (Customer c : customers) {
            if (c.getCustomerID().equals(id)) return c;
        }
        throw new CustomerNotFoundException("Customer with ID " + id + " was not found!");
    }

    // מחזירה מסעדה לפי קוד, או זורקת RestaurantNotFoundException אם לא קיימת
    public Restaurant findRestaurantOrThrow(String id) throws RestaurantNotFoundException {
        Restaurant r = findRestaurantById(id);
        if (r == null) throw new RestaurantNotFoundException("Restaurant with ID " + id + " was not found!");
        return r;
    }

    // בונה מחדש את שלושת המילונים מתוך רשימת ההזמנות (משמש אחרי טעינה מקבצים)
    public void rebuildMaps() {
        customerOrdersMap.clear();
        customerRestaurantsMap.clear();
        customerTotalPaidMap.clear();
        for (Order o : orders) {
            String custID = o.getCustomerID();
            addOrderToCustomerMap(custID, o);
            customerRestaurantsMap.putIfAbsent(custID, new ArrayList<>());
            Restaurant rest = o.getRestaurant();
            if (rest != null && !customerRestaurantsMap.get(custID).contains(rest)) {
                customerRestaurantsMap.get(custID).add(rest);
            }
            customerTotalPaidMap.put(custID, customerTotalPaidMap.getOrDefault(custID, 0.0) + o.getFinalPrice());
        }
    }

    // ==========================================
    // פונקציות עזר לחיפוש (Internal Helpers)
    // ==========================================

    private RestAdmin findRestAdminById(String id) {
        for (RestAdmin a : restAdmins) {
            if (a.getAdminID().equals(id)) return a;
        }
        return null;
    }

    private Restaurant findRestaurantById(String id) {
        for (Restaurant r : restaurants) {
            if (r.getRestaurantID().equals(id)) return r;
        }
        return null;
    }

    private Courier findCourierById(String id) {
        for (Courier c : couriers) {
            if (c.getIdCourier().equals(id)) return c;
        }
        return null;
    }

    private Order findOrderById(String id) {
        for (Order o : orders) {
            if (o.getOrderID().equals(id)) return o;
        }
        return null;
    }

    // ==========================================
    // Getters למבני הנתונים
    // ==========================================
    
    public ArrayList<Customer> getCustomers() { return customers; }
    public ArrayList<RestAdmin> getRestAdmins() { return restAdmins; }
    public ArrayList<Restaurant> getRestaurants() { return restaurants; }
    public ArrayList<Courier> getCouriers() { return couriers; }
    public ArrayList<Order> getOrders() { return orders; }
    
    public HashMap<String, ArrayList<Order>> getCustomerOrdersMap() { return customerOrdersMap; }
    public Hashtable<String, ArrayList<Restaurant>> getCustomerRestaurantsMap() { return customerRestaurantsMap; }
    public HashMap<String, Double> getCustomerTotalPaidMap() { return customerTotalPaidMap; }

    @Override
    public String toString() {
        return "DeliveryDataBase [Customers=" + customers.size() + ", Restaurants=" + restaurants.size()
                + ", Couriers=" + couriers.size() + ", Orders=" + orders.size() + ", RestAdmins=" + restAdmins.size() + "]";
    }
}