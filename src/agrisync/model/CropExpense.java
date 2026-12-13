// CropExpense.java
// CHILD class of Expense, for things bought for a crop : Seeds, Fertilizer & Manure, Pesticide.
// The amount is CALCULATED : amount = quantity x rate
// Example : 40 kg seeds x Rs. 55  =  Rs. 2200

package agrisync.model;

import agrisync.exceptions.InvalidAmountException;

public class CropExpense extends Expense {   // extends = inherits id, date, crop, amount

    private String item;       // Seeds / Fertilizer & Manure / Pesticide
    private double quantity;   // how much was bought
    private double rate;       // price of one unit

    public CropExpense(String date, String crop, String item, double quantity, double rate)
            throws InvalidAmountException {
        // super(...) calls the parent (Expense) constructor.
        // We send quantity * rate as the amount, and the parent checks it is > 0.
        super(date, crop, quantity * rate);
        this.item = item;
        this.quantity = quantity;
        this.rate = rate;
    }

    // @Override = we replace the parent's version of this method

    // Category column shows the item name, e.g. "Seeds"
    @Override
    public String getCategory() {
        return item;
    }

    // Details column shows e.g. "40.0 x Rs. 55.0"
    @Override
    public String getDetails() {
        return quantity + " x Rs. " + rate;
    }

    @Override
    public String toFileString() {
        return "CROP," + getDate() + "," + getCrop() + "," + item + "," + quantity + "," + rate;
    }

    // prints the parent's line first, then the details below it
    @Override
    public void show() {
        super.show();
        System.out.println("                   " + getDetails());
    }
}
