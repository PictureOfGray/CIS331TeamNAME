package teamname.teamnamegui;

import java.time.LocalDate;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/10/2026
 * @purpose Amortization logic. Instead of printing to the console,
 *          it builds the table as one String that the GUI shows in a TextArea.
 */
public class Amortization {

    // Smallest monthly payment that pays off "price" in exactly "months" months
    public static double minimumPayment(double price, double monthlyRate, int months) {
        if (monthlyRate == 0) {
            return price / months;   // no interest splits evenly
        }
        return price * monthlyRate / (1 - Math.pow(1 + monthlyRate, -months));
    }

    /*
     * Builds the month-by-month table.
     * extraPayment is paid on top of the minimum each month (0 for none),
     * which can pay the plan off early.
     */
    public static String buildTable(double price, double monthlyRate, int months,
                                    double extraPayment, String startDate) {
        double minimum = minimumPayment(price, monthlyRate, months);
        double payment = minimum + extraPayment;
        double balance = price;
        double totalPaid = 0;
        double totalInterest = 0;
        LocalDate start = LocalDate.parse(startDate);

        // String that's the amortization table
        String table = "Amount financed: " + Ui.money(price)
                + "     Minimum payment: " + Ui.money(minimum) + " per month"
                + "     You pay: " + Ui.money(payment) + " per month\n\n";
        table = table + String.format("%-6s %-11s %13s %11s %11s %11s %13s\n",
                "Month", "Due Date", "Start Balance", "Interest", "Principal", "Payment", "Remaining");

        int month = 0;
        // keep going until it's paid off (extra payments can end it early)
        while (balance > 0.005 && month < months) {
            month++;
            double startingBalance = balance;
            double interest = startingBalance * monthlyRate;
            double thisPayment = payment;

            // last payment pays off whatever is left
            if (thisPayment > startingBalance + interest || month == months) {
                thisPayment = startingBalance + interest;
            }

            double principal = thisPayment - interest;   // only the principal lowers the balance
            balance = startingBalance - principal;
            if (balance < 0.005) {
                balance = 0;
            }
            totalPaid = totalPaid + thisPayment;
            totalInterest = totalInterest + interest;

            // first payment is due one month after the plan starts
            table = table + String.format("%-6d %-11s %13s %11s %11s %11s %13s\n",
                    month, start.plusMonths(month).toString(), Ui.money(startingBalance),
                    Ui.money(interest), Ui.money(principal), Ui.money(thisPayment), Ui.money(balance));
        }

        table = table + "\nPaid off in " + month + " months.  Total paid: " + Ui.money(totalPaid)
                + "  (interest: " + Ui.money(totalInterest) + ")";
        return table;
    }
}