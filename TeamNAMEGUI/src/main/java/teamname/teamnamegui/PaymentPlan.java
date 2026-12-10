package teamname.teamnamegui;

import java.time.LocalDate;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/9/2026
 * @purpose A payment plan for one won item (one Sale). Matches the Payment_Plan table.
 *          A sale that has no plan saved yet still gets one of these, with planID = 0,
 *          so the Payment Plan window can show it and let the user create the plan.
 */
public class PaymentPlan {

    private int planID;            // 0 = no plan saved yet for this sale
    private int saleID;
    private String itemTitle;      // from JOINs: Sale -> Bid -> Item
    private String buyerName;      // from JOINs: Sale -> Bid -> User_Account
    private double price;          // the winning bid = amount being financed
    private String planType;       // "Standard" or "Accelerated"
    private int termMonths;        // 12, 24 or 36
    private double monthlyRate;    // as a decimal, e.g. 0.005 = 0.5% per month
    private LocalDate startDate;

    public PaymentPlan(int planID, int saleID, String itemTitle, String buyerName, double price,
                       String planType, int termMonths, double monthlyRate, LocalDate startDate) {
        this.planID = planID;
        this.saleID = saleID;
        this.itemTitle = itemTitle;
        this.buyerName = buyerName;
        this.price = price;
        this.planType = planType;
        this.termMonths = termMonths;
        this.monthlyRate = monthlyRate;
        this.startDate = startDate;
    }

    public boolean hasSavedPlan() {
        return planID != 0;
    }

    // Smallest monthly payment that pays it off in exactly termMonths months
    public double getMinimumPayment() {
        return Amortization.minimumPayment(price, monthlyRate, termMonths);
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

    public String getBuyerName() {
        return buyerName;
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

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setPlanID(int planID) {
        this.planID = planID;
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

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    @Override
    public String toString() {
        return itemTitle + "  -  " + Ui.money(price) + (hasSavedPlan() ? "" : "  (no plan yet)");
    }
}