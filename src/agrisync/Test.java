// Test.java
// A small console test of the MODEL classes only (no window, no database).
// It checks that amounts are calculated correctly and that a 0 amount is stopped.
// Run it on its own; the real app does not use this file.

package agrisync;

import agrisync.exceptions.InvalidAmountException;
import agrisync.model.CropExpense;
import agrisync.model.Expense;
import agrisync.model.LabourExpense;
import agrisync.model.OtherExpense;
import java.util.ArrayList;

public class Test {
    public static void main(String[] args) {
        // one list can hold all 3 child types, because they are all "Expense" (polymorphism)
        ArrayList<Expense> list = new ArrayList<>();
        try {
            list.add(new CropExpense("12-06-2026", "Wheat", "Seeds", 40, 55));          // 40 x 55 = 2200
            list.add(new LabourExpense("25-06-2026", "Wheat", 4, 3, 450));              // 4 x 3 x 450 = 5400
            list.add(new OtherExpense("02-07-2026", "General", "Fuel", "Diesel for tractor", 1800));
            // amount 0 -> InvalidAmountException is thrown here, so this one is NOT added
            list.add(new OtherExpense("05-07-2026", "Rice", "Irrigation", "Pump electricity bill", 0));
        } catch (InvalidAmountException e) {
            System.out.println("Error : " + e.getMessage());
        }

        System.out.println("Expenses in the list : " + list.size());   // prints 3
        for (Expense e : list) {
            e.show();   // each object runs its own show() method
        }
    }
}
