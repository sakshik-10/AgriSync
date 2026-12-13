// DBConnection.java
// Opens a connection to the MySQL database "agrisync".
// Every database method in ExpenseDAO calls getConnection() first.

package agrisync.db;

import java.sql.Connection;       // an open link to the database
import java.sql.DriverManager;    // creates that link using the MySQL driver (the .jar in lib)
import java.sql.SQLException;     // error if MySQL is off / wrong password, etc.

public class DBConnection {

    // static final = fixed values that never change
    // jdbc:mysql:// = use MySQL,  localhost = this computer,  3306 = MySQL port,  agrisync = database name
    private static final String URL = "jdbc:mysql://localhost:3306/agrisync";
    private static final String USER = "root";      // XAMPP's default MySQL user
    private static final String PASSWORD = "";      // XAMPP's default : no password

    // static = we can call it without creating an object : DBConnection.getConnection()
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
