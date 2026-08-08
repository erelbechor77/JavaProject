package tragil1;

import java.util.ArrayList;

public class BackGround {
	
    public static void initialize(DeliveryDataBase db) {//קורא לפונקציות 
        addCouriers(db);
        addCustomers(db);
        addRestaurants(db);
        addRestAdmins(db);
        addTestOrders(db); 
    }
	
    private static void addCouriers(DeliveryDataBase db) {//ממאתחל שליחים 
        db.addCourier(new Courier("Shoko", "Segall", "Motorbike", "0501111111"));
        db.addCourier(new Courier("Shelve", "Levi", "Car", "0502222222"));
        db.addCourier(new Courier("Joka", "Begin", "Motorbike", "0503333333"));
        db.addCourier(new Courier("Begin", "Shok", "Bicycle", "0504444444"));
        db.addCourier(new Courier("Jolan", "Beg", "Car", "0505555555"));
    }
	
    private static void addCustomers(DeliveryDataBase db) {//מוסיף לקוחות
        db.addCustomer(new Customer("Erel", "Bechor", "Bonar", "Ata", "215818", "0587479374", "erel77@gmail.com", 1000.0));
        db.addCustomer(new Customer("Shoko", "Lemon", "Begin", "Kiryat Haim", "12456", "0587479375", "shok@gmail.com", 1550.0));
        db.addCustomer(new Customer("Rotem", "Sg", "Lemon", "Kiryat Shmona", "478569", "0585896775", "rotem@gmail.com", 2000.0));
        db.addCustomer(new Customer("Lolo", "Sg", "Lemon", "Kiryat Shmona", "478569", "0585896255", "lolo@gmail.com", 2000.0));
        db.addCustomer(new Customer("Rotem", "Sagi", "Lemonid", "Kiryat Shmona", "789456", "0585786776", "sikshok@gmail.com", 3000.0)); 
        db.addCustomer(new Customer("Meshi", "Shalom", "Lemon", "Kiryat Shmona", "478569", "0585896777", "mesh@gmail.com", 2000.0)); 
        db.addCustomer(new Customer("Ella", "Nezzer", "Hashalom", "Kiryat Bialik", "895647", "0524418963", "ella@gmail.com", 2500.0));
        db.addCustomer(new Customer("Nizan", "Bechor", "Shoko", "Kiryat Motzkin", "7852369", "0524859696", "nizan@gmail.com", 45008.0));
        db.addCustomer(new Customer("Motti", "Bechor", "Rabin", "Haifa", "8965147", "0507349782", "motti1901@gmail.com", 5500.0));
        db.addCustomer(new Customer("Keren", "Cheban", "Ben Zevi", "Tiberias", "4589632", "0544768066", "keren2008@gmail.com", 4500.0));
    }
	
    private static void addRestaurants(DeliveryDataBase db) {//מוסיף מסעדה 
        db.addRestaurant(new Restaurant("Giraffe", "Asian", 4.5, true, 25.0));
        db.addRestaurant(new Restaurant("Cafe Cafe", "Italian", 3.8, true, 20.0));
        db.addRestaurant(new Restaurant("Landwer", "Bistro", 4.2, true, 22.0));
        db.addRestaurant(new Restaurant("Sushia", "Japanese", 4.1, true, 18.0));
        db.addRestaurant(new Restaurant("The Brasserie", "French", 4.6, true, 30.0));
        db.addRestaurant(new Restaurant("BBB", "Meat", 4.3, true, 25.0));
        db.addRestaurant(new Restaurant("Moses", "Burgers", 4.2, true, 25.0));
        db.addRestaurant(new Restaurant("Nono", "Italian", 4.7, true, 28.0));
        db.addRestaurant(new Restaurant("River", "Asian", 4.0, true, 20.0));
        db.addRestaurant(new Restaurant("Vivino", "Italian", 4.5, true, 25.0));

        db.addRestaurant(new FastFoodRestaurant("Burger King", "Burgers", 4.2, true, 15.0, 15, 5.0));
        db.addRestaurant(new FastFoodRestaurant("McDonalds", "Burgers", 4.0, true, 12.0, 10, 4.0));
        db.addRestaurant(new FastFoodRestaurant("Pizza Hut", "Pizza", 4.5, true, 20.0, 25, 10.0));
        db.addRestaurant(new FastFoodRestaurant("Dominoes", "Pizza", 4.3, true, 18.0, 20, 8.0));
        db.addRestaurant(new FastFoodRestaurant("KFC", "Chicken", 3.9, true, 15.0, 15, 5.0));
        db.addRestaurant(new FastFoodRestaurant("Taco Bell", "Mexican", 4.1, true, 15.0, 12, 6.0));
        db.addRestaurant(new FastFoodRestaurant("Falafel 4 Flavors", "Israeli", 4.7, true, 10.0, 5, 3.0));
        db.addRestaurant(new FastFoodRestaurant("Golda", "Ice Cream", 4.8, true, 25.0, 10, 12.0));
        db.addRestaurant(new FastFoodRestaurant("Schnitzel Lab", "Meat", 4.4, true, 15.0, 15, 5.0));
        db.addRestaurant(new FastFoodRestaurant("Wok to Walk", "Asian", 4.2, true, 18.0, 15, 7.0));

        db.addRestaurant(new PremiumRestaurant("Messa", "Chef", 4.9, true, 50.0, 300.0, 15.0));
        db.addRestaurant(new PremiumRestaurant("Topolopompo", "Asian Fire", 4.8, true, 45.0, 250.0, 12.0));
        db.addRestaurant(new PremiumRestaurant("Taizu", "Asian", 4.9, true, 45.0, 280.0, 14.0));
        db.addRestaurant(new PremiumRestaurant("Shila", "Seafood", 4.7, true, 40.0, 200.0, 10.0));
        db.addRestaurant(new PremiumRestaurant("Claro", "Farm to Table", 4.6, true, 40.0, 220.0, 12.0));
        db.addRestaurant(new PremiumRestaurant("Popina", "Chef", 4.8, true, 50.0, 260.0, 15.0));
        db.addRestaurant(new PremiumRestaurant("Mashya", "Modern", 4.7, true, 45.0, 240.0, 13.0));
        db.addRestaurant(new PremiumRestaurant("OCD", "Tasting Menu", 5.0, true, 60.0, 500.0, 20.0));
        db.addRestaurant(new PremiumRestaurant("George & John", "Fine Dining", 4.9, true, 55.0, 350.0, 18.0));
        db.addRestaurant(new PremiumRestaurant("Alena", "Mediterranean", 4.8, true, 40.0, 230.0, 12.0));
    }
	
    private static void addRestAdmins(DeliveryDataBase db) {//מוסיף מנהלי מסעדות 
        RestAdmin admin1 = new RestAdmin("Yossi Cohen", "yossi1", "1234");
        RestAdmin admin2 = new RestAdmin("Dana Levy", "dana2", "5678");
        RestAdmin admin3 = new RestAdmin("Ran Sarig", "ran3", "abcd");

        db.addRestAdmin(admin1);
        db.addRestAdmin(admin2);
        db.addRestAdmin(admin3);

        ArrayList<RestAdmin> adminsList = db.getRestAdmins();
        ArrayList<Restaurant> allRests = db.getRestaurants();

        for (int i = 0; i < allRests.size(); i++) {
            RestAdmin currentAdmin = adminsList.get(i % adminsList.size());
            Restaurant currentRest = allRests.get(i);
            db.assignManagerToRestaurant(currentAdmin.getAdminID(), currentRest.getRestaurantID());
        }
        System.out.println("Success: All " + allRests.size() + " restaurants linked to admins.");
    }

    private static void addTestOrders(DeliveryDataBase db) {//הזמנה לבדיקה 
        ArrayList<Customer> customers = db.getCustomers();
        ArrayList<Restaurant> restaurants = db.getRestaurants();
        ArrayList<Courier> couriers = db.getCouriers();

        // מוודאים שיש לנו מספיק נתונים לייצר 10 הזמנות
        if (customers.size() >= 10 && restaurants.size() >= 25 && couriers.size() >= 5) {
            
            // הזמנה 1 (מסעדה רגילה)
            Order o1 = new Order(customers.get(0), restaurants.get(0), null, 1, 5, 2026, 150.0);
            customers.get(0).setCreditBalance(customers.get(0).getCreditBalance() - o1.getFinalPrice());
            db.addOrder(o1);

            // הזמנה 2 (מסעדה רגילה) 
            Order o2 = new Order(customers.get(1), restaurants.get(1), null, 2, 5, 2026, 120.0);
            customers.get(1).setCreditBalance(customers.get(1).getCreditBalance() - o2.getFinalPrice());
            db.addOrder(o2);

            // הזמנה 3 (מזון מהיר)
            Order o3 = new Order(customers.get(2), restaurants.get(10), null, 3, 5, 2026, 85.0);
            customers.get(2).setCreditBalance(customers.get(2).getCreditBalance() - o3.getFinalPrice());
            db.addOrder(o3);

            // הזמנה 4 (מזון מהיר)
            Order o4 = new Order(customers.get(3), restaurants.get(11), null, 4, 5, 2026, 95.0);
            customers.get(3).setCreditBalance(customers.get(3).getCreditBalance() - o4.getFinalPrice());
            db.addOrder(o4);

            // הזמנה 5 (מסעדה רגילה)
            Order o5 = new Order(customers.get(4), restaurants.get(2), null, 5, 5, 2026, 210.0);
            customers.get(4).setCreditBalance(customers.get(4).getCreditBalance() - o5.getFinalPrice());
            db.addOrder(o5);

            // הזמנה 6 (מסעדה רגילה)
            Order o6 = new Order(customers.get(5), restaurants.get(3), null, 6, 5, 2026, 300.0);
            customers.get(5).setCreditBalance(customers.get(5).getCreditBalance() - o6.getFinalPrice());
            db.addOrder(o6);

            // הזמנה 7 (מסעדת פרימיום - שים לב למחיר בסיס גבוה של 600 כדי לעמוד במינימום שלה!)
            Order o7 = new Order(customers.get(6), restaurants.get(20), null, 7, 5, 2026, 600.0);
            customers.get(6).setCreditBalance(customers.get(6).getCreditBalance() - o7.getFinalPrice());
            db.addOrder(o7);

            // הזמנה 8 (מסעדת פרימיום)
            Order o8 = new Order(customers.get(7), restaurants.get(21), null, 8, 5, 2026, 450.0);
            customers.get(7).setCreditBalance(customers.get(7).getCreditBalance() - o8.getFinalPrice());
            db.addOrder(o8);

            // הזמנה 9 (מזון מהיר)
            Order o9 = new Order(customers.get(8), restaurants.get(15), null, 9, 5, 2026, 110.0);
            customers.get(8).setCreditBalance(customers.get(8).getCreditBalance() - o9.getFinalPrice());
            db.addOrder(o9);

            // הזמנה 10 (מסעדה רגילה)
            Order o10 = new Order(customers.get(9), restaurants.get(5), null, 10, 5, 2026, 180.0);
            customers.get(9).setCreditBalance(customers.get(9).getCreditBalance() - o10.getFinalPrice());
            db.addOrder(o10);

            // שיוך אוטומטי של 5 שליחים ל-5 הזמנות אקראיות, כדי שיהיה דאטה נוח לבדיקות במערכת
            db.assignCourierToOrder(couriers.get(0).getIdCourier(), o2.getOrderID());
            db.assignCourierToOrder(couriers.get(1).getIdCourier(), o4.getOrderID());
            db.assignCourierToOrder(couriers.get(2).getIdCourier(), o6.getOrderID());
            db.assignCourierToOrder(couriers.get(3).getIdCourier(), o8.getOrderID());
            db.assignCourierToOrder(couriers.get(4).getIdCourier(), o10.getOrderID());
            
            System.out.println("Success: Added 10 test orders and assigned 5 couriers successfully.");
        } else {
            System.out.println("Error: Not enough data to create test orders.");
        }
    }
}
