// OtherExpense.java
// CHILD class of Expense, for all other costs : Fuel, Machinery, Irrigation, Transport, etc.
// The amount is TYPED DIRECTLY by the farmer (not calculated).
// Example : Fuel, "Diesel for tractor", Rs. 1500
//
// Note : ExpenseDAO also uses this class when it reads rows back from the database,
// because every row already has its category, details and amount stored as text/number.

package agrisync.model;

import agrisync.exceptions.InvalidAmountException;

public class OtherExpense extends Expense {   // extends = inherits id, date, crop, amount

    private String category;   // e.g. "Fuel"
    private String note;       // short description, e.g. "Diesel for tractor"

    public OtherExpense(String date, String crop, String category, String note, double amount)
            throws InvalidAmountException {
        super(date, crop, amount);   // parent checks the amount is > 0
        this.category = category;
        this.note = note;
    }

    // Category column shows the chosen category, e.g. "Fuel"
    @Override
    public String getCategory() {
        return category;
    }

    // Details column shows the note
    @Override
    public String getDetails() {
        return note;
    }

    @Override
    public String toFileString() {
        return "OTHER," + getDate() + "," + getCrop() + "," + category + "," + note + "," + amount;
    }

    // prints the parent's line first, then the note below it
    @Override
    public void show() {
        super.show();
        System.out.println("                   " + getDetails());
    }
}
