package teamname.teamnamegui;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/10/2026
 * @purpose Class definition for the payment plan for one item a buyer won.
 */
public class PaymentPlan {

    private int planID;            // 0 = no plan saved yet for this sale
    private int saleID;
    private String itemTitle;      // from the JOINs
    private double price;          // the winning bid = the amount being financed
    private String planType;       // "Standard" or "Accelerated"
    private int termMonths;        // 12, 24 or 36
    private double monthlyRate;    // as a decimal, e.g. 0.005 means 0.5% per month
    private String startDate;      // "YYYY-MM-DD"

    // Constructor
    public PaymentPlan(int planID, int saleID, String itemTitle, double price, String planType,
                       int termMonths, double monthlyRate, String startDate) {
        this.planID = planID;
        this.saleID = saleID;
        this.itemTitle = itemTitle;
        this.price = price;
        this.planType = planType;
        this.termMonths = termMonths;
        this.monthlyRate = monthlyRate;
        this.startDate = startDate;
    }

    public int getPlanID() {
        return planID;
    }

    public int getSaleID() {
        return saleID;
    }

    public String getItemTitle() {
        return itemTitle;
    }

    public double getPrice() {
        return price;
    }

    public String getPlanType() {
        return planType;
    }

    public int getTermMonths() {
        return termMonths;
    }

    public double getMonthlyRate() {
        return monthlyRate;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setPlanType(String planType) {
        this.planType = planType;
    }

    public void setTermMonths(int termMonths) {
        this.termMonths = termMonths;
    }

    public void setMonthlyRate(double monthlyRate) {
        this.monthlyRate = monthlyRate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    // One line in the "items this buyer won" list
    @Override
    public String toString() {
        String text = itemTitle + "  -  " + Ui.money(price);
        if (planID == 0) {
            text = text + "  (no plan saved yet)";
        }
        return text;
    }
}