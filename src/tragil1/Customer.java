package tragil1;


/**
 * לקוח במערכת: פרטים אישיים, כתובת ויתרת זיכוי.
 * מממש Comparable - הסדר הטבעי הוא לפי יתרת הזיכוי.
 */
public class Customer implements Comparable<Customer> {
    private static int idCounter = 1000;
    public static final String DEFAULT_PHONE = "0500000000";
    public static final String DEFAULT_EMAIL = "default@domain.com";
    
    private String customerID;
    private String firstName;
    private String lastName;
    private String street;         
    private String city;           
    private String zipCode;
    private String phoneNumber;
    private String email;
    private double creditBalance;
    
    //הבנאי של לקוח 
    public Customer(String firstName, String lastName, String street, String city, String zipCode,
            String phoneNumber, String email, double creditBalance) {
        super();
        this.customerID = "C" + (++idCounter);
        
        this.firstName = firstName;
        this.lastName = lastName;
        this.street = street;
        this.city = city;
        this.zipCode = zipCode;
        setPhoneNumber(phoneNumber);
        setEmail(email);
        this.creditBalance = creditBalance;
    }
    
    // גטים וסטים 
    public void setPhoneNumber(String phone) {
        String cleanPhone = (phone != null) ? phone.replaceAll("[^0-9]", "") : "";
        
        if (cleanPhone.length() == 10) {
            this.phoneNumber = cleanPhone;
        } else {
            this.phoneNumber = DEFAULT_PHONE; // קלט לא תקין - ערך ברירת מחדל
        }
    }
    
    public void setEmail(String email) {
        if (email != null && !email.isEmpty() && email.contains("@") && email.contains(".")) {
            this.email = email;
        } else {
            this.email = DEFAULT_EMAIL;
        }
    }
    public void setCustomerID(String id) { this.customerID = id; }
    
    public String getPhoneNumber() { return phoneNumber; }
    public String getEmail() { return email; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public String getZipCode() { return zipCode; }
    public void setZipCode(String zipCode) { this.zipCode = zipCode; }
    public double getCreditBalance() { return creditBalance; }
    public void setCreditBalance(double creditBalance) { this.creditBalance = creditBalance; }
    public String getCustomerID() { return customerID; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    
    // --- הוספת הפונקציה למיון לפי יתרת זכות מהגבוה לנמוך ---
    @Override
    public int compareTo(Customer other) {
        // התיקון: השוואה נכונה כך שיתרה גדולה יותר תיחשב כ"גדול יותר"
        return Double.compare(this.getCreditBalance(), other.getCreditBalance());
    }
    
    // דריסה של הדיפולטי 
    @Override
    public String toString() {
        return "ID: " + customerID + " | Name: " + firstName + " " + lastName + 
                   " | Phone: " + phoneNumber + " | Email: " + email + " | Address: " + this.city + ", " + this.street + " | Balance: " + this.creditBalance;
    }
}
