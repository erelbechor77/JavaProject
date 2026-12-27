package tragil1;
/**
 * מסעדת יוקרה: מוסיפה עלות מינימום להזמנה ואחוז עמלה.
 * מחיר סופי = בסיס + דמי משלוח + (בסיס * אחוז עמלה / 100).
 */
public class PremiumRestaurant extends Restaurant {
    private double minOrderCost; // עלות מינימום להזמנה
    private double additionalServiceFeePercent;
//בנאי לתכונות 
    public PremiumRestaurant(String name, String cuisineType, double rate, boolean opened, 
            double deliveryFee, double minOrderCost, double additionalServiceFeePercent) {
        super(name, cuisineType, rate, opened, deliveryFee);
        this.minOrderCost = minOrderCost;
        this.additionalServiceFeePercent = additionalServiceFeePercent;
    }

    // --- דריסת הפונקציה: בסיס + משלוח + אחוז עמלה ---
    @Override
    public double calculateFinalPrice(double basePrice) {
        return super.calculateFinalPrice(basePrice) + (basePrice * (this.additionalServiceFeePercent / 100.0));
    }
//Getters and Setters 
    public double getMinOrderCost() { return minOrderCost; }
    public void setMinOrderCost(double minOrderCost) { this.minOrderCost = minOrderCost; }
    public double getAdditionalServiceFeePercent() { return additionalServiceFeePercent; }
    public void setAdditionalServiceFeePercent(double additionalServiceFeePercent) { this.additionalServiceFeePercent = additionalServiceFeePercent; }

    @Override
    public String toString() {
        return super.toString() + " [Premium: MinOrder=" + minOrderCost + ", ServiceFee=" + additionalServiceFeePercent + "%]";
    }
}
