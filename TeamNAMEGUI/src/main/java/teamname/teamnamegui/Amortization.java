package teamname.teamnamegui;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/9/2026
 * @purpose The Part 1/Part 3 amortization math. Instead of printing to the console,
 *          it now returns the rows so the GUI can show them in a TableView.
 */
public class Amortization {

    // Smallest payment that pays off "price" in exactly "months" months
    public static double minimumPayment(double price, double monthlyRate, int months) {
        if (months <= 0) {
            return price;
        }

        if (monthlyRate == 0) {
            return price / months;   // we're pretending interest isn't real
        }
        return price * monthlyRate / (1 - Math.pow(1 + monthlyRate, -months));
    }

    /*
     * Builds the month-by-month schedule.
     * extraPayment is paid on top of the minimum each month (0 for none),
     * which can pay the plan off early.
     */
    public static List<AmortizationRow> buildSchedule(double price, double monthlyRate, int months,
                                                      double extraPayment, LocalDate startDate) {
        List<AmortizationRow> rows = new ArrayList<>();
        double payment = minimumPayment(price, monthlyRate, months) + extraPayment;
        double balance = price;
        int month = 0;

        // keep going until it's paid off (extra payments can end it early)
        while (balance > 0.005 && month < months) {
            month++;
            double startingBalance = balance;
            double interest = startingBalance * monthlyRate;
            double thisPayment = payment;

            // last payment justs pay off what's left
            if (thisPayment > startingBalance + interest || month == months) {
                thisPayment = startingBalance + interest;
            }

            double principal = thisPayment - interest;
            balance = startingBalance - principal;   // only principal lowers the balance
            if (balance < 0.005) {
                balance = 0;
            }

            // first payment is due one month after the plan starts
            rows.add(new AmortizationRow(month, startDate.plusMonths(month), startingBalance,
                    interest, principal, thisPayment, balance));
        }
        return rows;
    }
}