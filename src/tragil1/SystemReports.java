package tragil1;

import java.util.ArrayList;

public class SystemReports {

    // 1. פונקציה המקבלת רשימה של מסעדות (או מחלקות שיורשות ממסעדה) ומדפיסה אותן
    // עובד גם עבור ArrayList<Restaurant>, גם עבור ArrayList<FastFoodRestaurant> וכו'
    public static void displayRestaurants(ArrayList<? extends Restaurant> restaurants) {
        if (restaurants == null || restaurants.isEmpty()) {
            System.out.println("No restaurants to display.");
            return;
        }
        for (Restaurant r : restaurants) {
            System.out.println(r);
        }
    }

    // 2. פונקציה המקבלת רשימה של הזמנות ומחזירה את סכום המחירים הסופיים שלהן
    public static double sumOrderPrices(ArrayList<? extends Order> orders) {
        double totalSum = 0;
        if (orders != null) {
            for (Order o : orders) {
                totalSum += o.getFinalPrice();
            }
        }
        return totalSum;
    }

    // 3. פונקציה המקבלת רשימה שיכולה להכיל FastFoodRestaurant או מחלקות אב שלה (כמו Restaurant או Object)
    // ומוסיפה מסעדת מזון מהיר חדשה לאוסף
    public static void addFastFoodRestaurant(ArrayList<? super FastFoodRestaurant> list, FastFoodRestaurant newRest) {
        if (list != null && newRest != null) {
            list.add(newRest);
            System.out.println(">>> SUCCESS: Fast Food Restaurant '" + newRest.getName() + "' added to the list! <<<");
        }
    }

    // 4. פונקציה גנרית המחזירה את האובייקט הגדול ביותר מתוך אוסף
    // עובדת עם כל מחלקה שמממשת את הממשק Comparable (כמו ה-Customer שלנו מחלק א')
    public static <T extends Comparable<T>> T getLargestObject(ArrayList<T> list) {
        if (list == null || list.isEmpty()) {
            return null; // רשימה ריקה
        }
        
        T largest = list.get(0); // נניח שהראשון הוא הגדול ביותר בהתחלה
        for (int i = 1; i < list.size(); i++) {
            T current = list.get(i);
            // אם הנוכחי גדול מה-largest ששמרנו, נעדכן את largest
            if (current.compareTo(largest) > 0) {
                largest = current;
            }
        }
        return largest;
    }
}
