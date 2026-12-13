// ExpenseCalculator.java
// Adds up expense amounts. Used for the "Total" label and the Summary popup.
//
// It has 3 methods with the SAME name getTotal() but DIFFERENT parameters.
// This is called METHOD OVERLOADING - Java picks the right one by the parameters given.

package agrisync.util;

import agrisync.model.Expense;
import java.util.ArrayList;

public class ExpenseCalculator {

    // static = call it directly : ExpenseCalculator.getTotal(list)  (no object needed)

    // 1) total of ALL expenses
    //    getTotal(list)  ->  e.g. Rs. 14390
    public static double getTotal(ArrayList<Expense> list) {
        double total = 0;
        for (Expense e : list) {          // go through every expense
            total = total + e.getAmount();
        }
        return total;
    }

    // 2) total of ONE crop
    //    getTotal(list, "Wheat")  ->  only Wheat expenses are added
    public static double getTotal(ArrayList<Expense> list, String crop) {
        double total = 0;
        for (Expense e : list) {
            if (e.getCrop().equalsIgnoreCase(crop)) {   // equalsIgnoreCase : "wheat" = "Wheat"
                total = total + e.getAmount();
            }
        }
        return total;
    }

    // 3) total of ONE crop AND ONE category
    //    getTotal(list, "Wheat", "Labour")  ->  only Wheat labour expenses are added
    public static double getTotal(ArrayList<Expense> list, String crop, String category) {
        double total = 0;
        for (Expense e : list) {
            if (e.getCrop().equalsIgnoreCase(crop) && e.getCategory().equalsIgnoreCase(category)) {
                total = total + e.getAmount();
            }
        }
        return total;
    }
}
