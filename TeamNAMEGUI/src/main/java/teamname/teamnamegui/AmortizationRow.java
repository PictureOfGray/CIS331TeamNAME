package teamname.teamnamegui;

import java.time.LocalDate;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/9/2026
 * @purpose Class definition for one row (i.e. one month) of an amortization table, shown in a TableView.
 */
public class AmortizationRow {

    private int month;
    private LocalDate dueDate;
    private double startingBalance;
    private double interest;
    private double principal;
    private double payment;
    private double remainingBalance;

    public AmortizationRow(int month, LocalDate dueDate, double startingBalance, double interest,
                           double principal, double payment, double remainingBalance) {
        this.month = month;
        this.dueDate = dueDate;
        this.startingBalance = startingBalance;
        this.interest = interest;
        this.principal = principal;
        this.payment = payment;
        this.remainingBalance = remainingBalance;
    }

    public int getMonth() {
        return month;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public double getStartingBalance() {
        return startingBalance;
    }

    public double getInterest() {
        return interest;
    }

    public double getPrincipal() {
        return principal;
    }

    public double getPayment() {
        return payment;
    }

    public double getRemainingBalance() {
        return remainingBalance;
    }
}