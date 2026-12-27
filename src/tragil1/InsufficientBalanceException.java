package tragil1;

/**
 * חריגה מותאמת אישית (checked): נזרקת כאשר ללקוח אין מספיק יתרה לביצוע הזמנה או למשיכת כסף.
 */
public class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}