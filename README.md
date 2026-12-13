# AgriSync – Farm Expense Manager

A Core Java desktop application that helps a farmer record and track farm expenses crop by crop.
Built with **Java Swing** (GUI) and **MySQL** (database, through JDBC).

## Features

- **Three types of expenses**, each in its own tab
  - **Crop Inputs**: seeds, fertilizer & manure, pesticide (amount = quantity × rate)
  - **Labour**: amount = workers × days × daily wage
  - **Other Expenses**: fuel, machinery, irrigation, transport, storage and more (amount typed directly)
- **Dynamic crop list**: the farmer can type any crop name; new crops are remembered and appear in every tab
- **Full CRUD**: Add, view, **edit (Update)** and delete expenses
- **Summary**: total spent, crop-wise totals and category-wise totals
- **Backup to File**: exports all expenses to a CSV file (opens in Excel), using a separate thread
- **Input validation**: wrong numbers, empty fields and zero/negative amounts are rejected with clear messages

## Java concepts used

| Concept | Where |
|---|---|
| Inheritance | `CropExpense`, `LabourExpense`, `OtherExpense` extend `Expense` |
| Polymorphism (method overriding) | `getCategory()`, `getDetails()` in each child class |
| Method overloading | `ExpenseCalculator.getTotal()` (3 versions) |
| Encapsulation | private fields with getters/setters in `Expense` |
| Custom exception | `InvalidAmountException` |
| Exception handling | `NumberFormatException`, `SQLException`, `IOException` |
| JDBC | `DriverManager`, `PreparedStatement`, `ResultSet` |
| DAO pattern | `ExpenseDAO` keeps all SQL in one class |
| Multithreading | `BackupThread extends Thread` |
| Collections | `ArrayList`, `LinkedHashSet` |
| File I/O | `FileWriter`, `PrintWriter` |
| Swing GUI | `JFrame`, `JTabbedPane`, `JTable`, `JComboBox`, `JOptionPane`, layouts |

## Project structure

```
src/agrisync/
├── Main.java                  starts the application
├── ui/MainWindow.java         the GUI (tabs, table, buttons)
├── model/                     Expense (parent) + CropExpense, LabourExpense, OtherExpense
├── db/                        DBConnection, ExpenseDAO (INSERT / SELECT / UPDATE / DELETE)
├── util/                      ExpenseCalculator (totals), BackupThread (CSV backup)
├── exceptions/                InvalidAmountException
└── Test.java, TestDAO.java, TestDB.java   console tests
lib/mysql-connector-j-9.1.0.jar   MySQL JDBC driver
database.sql                      creates the database and table
run.bat                           compiles and runs the app
```

## How to run

1. Install **JDK 17 or newer** and **XAMPP**.
2. Start **MySQL** from the XAMPP Control Panel.
3. Open phpMyAdmin → SQL tab, and run the contents of `database.sql`.
4. Double-click **`run.bat`** (or run it from a terminal in this folder).

Database settings (in `src/agrisync/db/DBConnection.java`): `localhost:3306`, database `agrisync`, user `root`, no password.

## Database table

```sql
expenses (id INT AUTO_INCREMENT PRIMARY KEY, exp_date VARCHAR(12), crop VARCHAR(30),
          category VARCHAR(30), details VARCHAR(100), amount DOUBLE)
```
