// LabourExpense.java
// CHILD class of Expense, for money paid to workers.
// The amount is CALCULATED : amount = workers x days x wage
// Example : 4 workers x 3 days x Rs. 450  =  Rs. 5400

package agrisync.model;

import agrisync.exceptions.InvalidAmountException;

public class LabourExpense extends Expense {   // extends = inherits id, date, crop, amount

    private int workers;    // number of workers (whole number)
    private int days;       // number of days (whole number)
    private double wage;    // money paid to one worker for one day

    public LabourExpense(String date, String crop, int workers, int days, double wage)
            throws InvalidAmountException {
        // send workers * days * wage to the parent, which checks it is > 0
        super(date, crop, workers * days * wage);
        this.workers = workers;
        this.days = days;
        this.wage = wage;
    }

    // Category column always shows "Labour"
    @Override
    public String getCategory() {
        return "Labour";
    }

    // Details column shows e.g. "4 workers x 3 days x Rs. 450.0"
    @Override
    public String getDetails() {
        return workers + " workers x " + days + " days x Rs. " + wage;
    }

    @Override
    public String toFileString() {
        return "LABOUR," + getDate() + "," + getCrop() + "," + workers + "," + days + "," + wage;
    }

    // prints the parent's line first, then the details below it
    @Override
    public void show() {
        super.show();
        System.out.println("                   " + getDetails());
    }
}
