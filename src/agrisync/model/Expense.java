// Expense.java
// The PARENT class of every expense.
// It keeps what ALL expenses have in common : id, date, crop and amount.
// Child classes : CropExpense, LabourExpense, OtherExpense (they "extend" Expense)

package agrisync.model;

import agrisync.exceptions.InvalidAmountException;

public class Expense {

    // ----- data (private = can only be changed inside this class : encapsulation) -----
    private int id;            // number given by MySQL (AUTO_INCREMENT)
    private String date;       // e.g. "14-12-2026"
    private String crop;       // e.g. "Wheat"
    protected double amount;   // protected = child classes can also use it

    // Constructor : runs when an expense object is created.
    // It checks the amount first - a wrong amount is never stored.
    public Expense(String date, String crop, double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero");
        }
        this.date = date;
        this.crop = crop;
        this.amount = amount;
    }

    // ----- getters (read the data) and setter (change the id) -----
    public int getId()        { return id; }
    public void setId(int id) { this.id = id; }   // id is set after reading from the database

    public String getDate()   { return date; }
    public String getCrop()   { return crop; }
    public double getAmount() { return amount; }

    // ----- methods that child classes OVERRIDE (polymorphism) -----

    // what kind of expense it is (shown in the "Category" column)
    public String getCategory() {
        return "General";
    }

    // how the amount was made (shown in the "Details" column)
    public String getDetails() {
        return "";
    }

    // the expense as one line of text (comma separated)
    public String toFileString() {
        return "GENERAL," + date + "," + crop + "," + amount;
    }

    // prints the expense in the console (used by the Test files)
    public void show() {
        System.out.printf("%-18s %-12s %-10s Rs. %.2f%n", getCategory(), date, crop, amount);
    }
}
