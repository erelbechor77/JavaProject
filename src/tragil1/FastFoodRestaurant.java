package tragil1;

/**
 * מסעדה מהירה: מוסיפה זמן הכנה ממוצע ותוספת עלות למשלוח מהיר.
 * מחיר סופי = בסיס + דמי משלוח + תוספת משלוח מהיר.
 */
public class FastFoodRestaurant extends Restaurant {
    private int avgPrepTime; // זמן הכנה ממוצע בדקות
    private double fastDeliverySurcharge;
//בנאי למזון מהיר 
    public FastFoodRestaurant(String name, String cuisineType, double rate, boolean opened, 
            double deliveryFee, int avgPrepTime, double fastDeliverySurcharge) {
        super(name, cuisineType, rate, opened, deliveryFee);
        this.avgPrepTime = avgPrepTime;
        this.fastDeliverySurcharge = fastDeliverySurcharge;
    }
//דריסה לחישוב מזון מהר 
    @Override
    public double calculateFinalPrice(double basePrice) {
        return super.calculateFinalPrice(basePrice) + this.fastDeliverySurcharge;
    }
//גטרס וסטרס 
    public int getAvgPrepTime() { return avgPrepTime; }
    public void setAvgPrepTime(int avgPrepTime) { this.avgPrepTime = avgPrepTime; }
    
    public double getFastDeliverySurcharge() { return fastDeliverySurcharge; }
    public void setFastDeliverySurcharge(double fastDeliverySurcharge) { this.fastDeliverySurcharge = fastDeliverySurcharge; }

    @Override
    public String toString() {
        return super.toString() + " [FastFood: PrepTime=" + avgPrepTime + "m, FastFee=" + fastDeliverySurcharge + "]";
    }
}