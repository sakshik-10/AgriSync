// ExpenseDAO.java
// DAO = Data Access Object.
// ALL the SQL of the project is in this one class, so the screen (MainWindow)
// never writes SQL itself. This class does the 4 CRUD operations :
//   Create -> addExpense()        INSERT
//   Read   -> getAllExpenses()    SELECT   (and getAllCrops())
//   Update -> updateExpense()     UPDATE
//   Delete -> deleteExpense()     DELETE
//
// Every method follows the same 4 steps :
//   1. open a connection   2. prepare the SQL   3. run it   4. close everything

package agrisync.db;

import agrisync.exceptions.InvalidAmountException;
import agrisync.model.Expense;
import agrisync.model.OtherExpense;
import java.sql.Connection;          // link to the database
import java.sql.PreparedStatement;   // SQL with ? places to fill (safe from SQL injection)
import java.sql.ResultSet;           // the rows that come back from a SELECT
import java.sql.SQLException;        // database error
import java.sql.Statement;           // plain SQL without ? (used for simple SELECTs)
import java.util.ArrayList;

public class ExpenseDAO {

    // ---------- CREATE : save one new expense ----------
    public void addExpense(Expense e) throws SQLException {
        // the ? marks are filled in below, one by one (1st ?, 2nd ?, ...)
        String sql = "INSERT INTO expenses (exp_date, crop, category, details, amount) VALUES (?, ?, ?, ?, ?)";
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, e.getDate());
        ps.setString(2, e.getCrop());
        ps.setString(3, e.getCategory());   // Seeds / Labour / Fuel ... (polymorphism)
        ps.setString(4, e.getDetails());    // "40.0 x Rs. 55.0" etc.
        ps.setDouble(5, e.getAmount());
        ps.executeUpdate();                 // runs the INSERT
        ps.close();
        con.close();
    }

    // ---------- UPDATE : change an expense which is already saved (found using its id) ----------
    public void updateExpense(Expense e) throws SQLException {
        String sql = "UPDATE expenses SET exp_date = ?, crop = ?, category = ?, details = ?, amount = ? WHERE id = ?";
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, e.getDate());
        ps.setString(2, e.getCrop());
        ps.setString(3, e.getCategory());
        ps.setString(4, e.getDetails());
        ps.setDouble(5, e.getAmount());
        ps.setInt(6, e.getId());            // WHERE id = ?  -> only this one row is changed
        ps.executeUpdate();                 // runs the UPDATE
        ps.close();
        con.close();
    }

    // ---------- READ : get all expenses from the database ----------
    public ArrayList<Expense> getAllExpenses() throws SQLException {
        ArrayList<Expense> list = new ArrayList<>();
        Connection con = DBConnection.getConnection();
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM expenses ORDER BY id");

        // rs.next() moves to the next row; it returns false when there are no more rows
        while (rs.next()) {
            try {
                // turn one database row into one Expense object.
                // OtherExpense is used because the row already has its category,
                // details and amount ready - nothing needs to be calculated again.
                Expense e = new OtherExpense(
                        rs.getString("exp_date"),
                        rs.getString("crop"),
                        rs.getString("category"),
                        rs.getString("details"),
                        rs.getDouble("amount"));
                e.setId(rs.getInt("id"));
                list.add(e);
            } catch (InvalidAmountException ex) {
                // a row with amount 0 or less is skipped instead of crashing the app
                System.out.println("Skipped bad row : " + ex.getMessage());
            }
        }
        rs.close();
        st.close();
        con.close();
        return list;
    }

    // ---------- DELETE : remove one expense using its id ----------
    public void deleteExpense(int id) throws SQLException {
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement("DELETE FROM expenses WHERE id = ?");
        ps.setInt(1, id);
        ps.executeUpdate();                 // runs the DELETE
        ps.close();
        con.close();
    }

    // ---------- READ : every different crop name used so far (for the Crop dropdowns) ----------
    public ArrayList<String> getAllCrops() throws SQLException {
        ArrayList<String> crops = new ArrayList<>();
        Connection con = DBConnection.getConnection();
        Statement st = con.createStatement();
        // DISTINCT = each crop name only once, even if it is in many rows
        ResultSet rs = st.executeQuery("SELECT DISTINCT crop FROM expenses ORDER BY crop");
        while (rs.next()) {
            crops.add(rs.getString("crop"));
        }
        rs.close();
        st.close();
        con.close();
        return crops;
    }
}
