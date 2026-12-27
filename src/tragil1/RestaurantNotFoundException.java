package tragil1;

/**
 * חריגה מותאמת אישית (checked): נזרקת כאשר מחפשים מסעדה לפי קוד והיא לא קיימת (הזמנה, הצגת מסעדה, שיוך מנהל).
 */
public class RestaurantNotFoundException extends Exception {
    public RestaurantNotFoundException(String message) {
        super(message);
    }
}
