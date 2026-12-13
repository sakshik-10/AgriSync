// TestDAO.java
// A console test of ExpenseDAO : saves 2 expenses to MySQL and reads them all back.
// Note : every run ADDS 2 more rows to the database.
// The real app does not use this file.

package agrisync;

import agrisync.db.ExpenseDAO;
import agrisync.exceptions.InvalidAmountException;
import agrisync.model.CropExpense;
import agrisync.model.Expense;
import agrisync.model.LabourExpense;
import java.sql.SQLException;
import java.util.ArrayList;

public class TestDAO {
    public static void main(String[] args) {
        ExpenseDAO dao = new ExpenseDAO();
        try {
            // CREATE : save 2 expenses
            dao.addExpense(new CropExpense("12-06-2026", "Wheat", "Seeds", 40, 55));
            dao.addExpense(new LabourExpense("25-06-2026", "Wheat", 4, 3, 450));
            System.out.println("2 expenses saved");

            // READ : get everything back and print it
            ArrayList<Expense> list = dao.getAllExpenses();
            System.out.println("Expenses in database : " + list.size());
            for (Expense e : list) {
                System.out.print("id " + e.getId() + "  ");
                e.show();
            }
        } catch (SQLException e) {                // MySQL off, wrong table, etc.
            System.out.println("Database error : " + e.getMessage());
        } catch (InvalidAmountException e) {      // amount 0 or less
            System.out.println("Error : " + e.getMessage());
        }
    }
}
