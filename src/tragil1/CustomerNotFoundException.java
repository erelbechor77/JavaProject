package tragil1;

/**
 * חריגה מותאמת אישית (checked): נזרקת כאשר מחפשים לקוח לפי קוד והוא לא קיים במערכת (כניסת לקוח, חיפוש, הזמנה).
 */
public class CustomerNotFoundException extends Exception {
    public CustomerNotFoundException(String message) {
        super(message);
    }
}