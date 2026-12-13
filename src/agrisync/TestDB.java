// TestDB.java
// A console test of the database CONNECTION only.
// If it prints "Connected to database : agrisync", MySQL and the .jar driver are working.
// The real app does not use this file.

package agrisync;

import agrisync.db.DBConnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class TestDB {
    public static void main(String[] args) {
        try {
            Connection con = DBConnection.getConnection();
            System.out.println("Connected to database : " + con.getCatalog());   // database name

            // count the rows in the expenses table
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM expenses");
            rs.next();                                           // move to the first (only) row
            System.out.println("Rows in expenses table : " + rs.getInt(1));

            con.close();
        } catch (SQLException e) {
            System.out.println("Database error : " + e.getMessage());
        }
    }
}
