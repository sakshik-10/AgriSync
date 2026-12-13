package agrisync.ui;

// ===== Our own classes (from our project's packages) =====
import agrisync.db.ExpenseDAO;                      // add / read / update / delete in MySQL
import agrisync.exceptions.InvalidAmountException;  // our custom error : amount must be > 0
import agrisync.model.Expense;                      // parent class of all expenses
import agrisync.model.CropExpense;                  // seeds, fertilizer, pesticide
import agrisync.model.LabourExpense;                // workers x days x wage
import agrisync.model.OtherExpense;                 // fuel, machinery, etc.
import agrisync.util.ExpenseCalculator;             // totals for Total label and Summary
import agrisync.util.BackupThread;                  // writes the CSV backup in a separate thread

// ===== Layouts (how things are arranged on the screen) =====
import java.awt.BorderLayout;    // window : tabs on top, table in centre, buttons at bottom
import java.awt.GridLayout;      // each form : 2 rows (labels, input boxes)
import java.awt.Component;       // any screen item (used in makeForm)

// ===== Database error =====
import java.sql.SQLException;    // error when MySQL is off or a query fails

// ===== Date =====
import java.time.LocalDate;                  // today's date
import java.time.format.DateTimeFormatter;  // shows the date as dd-MM-yyyy

// ===== Lists =====
import java.util.ArrayList;      // list of expenses, list of crop names
import java.util.Arrays;         // to search in the cropItems array
import java.util.LinkedHashSet;  // unique category names in Summary
import java.util.List;           // List.of(...) to loop over the 3 crop boxes

// ===== Swing : the screen components =====
import javax.swing.JFrame;        // the main window
import javax.swing.JTabbedPane;   // the 3 tabs
import javax.swing.JPanel;        // a container that holds other items
import javax.swing.JLabel;        // plain text (headings, Total)
import javax.swing.JTextField;    // a box to type in
import javax.swing.JComboBox;     // a dropdown list
import javax.swing.DefaultComboBoxModel;  // the items inside a dropdown (for the dynamic crop list)
import javax.swing.JButton;       // a button
import javax.swing.JTable;        // the expense table
import javax.swing.table.DefaultTableModel;  // the rows and columns inside the table
import javax.swing.JScrollPane;   // adds a scroll bar
import javax.swing.JTextArea;     // multi-line text (Summary popup)
import javax.swing.JOptionPane;   // popup messages and Yes/No questions
import javax.swing.BorderFactory; // empty space (padding) around the forms
import javax.swing.SwingUtilities; // runs code safely on the GUI thread

public class MainWindow extends JFrame {

    // dao does all the database work (INSERT / SELECT / UPDATE / DELETE)
    private ExpenseDAO dao = new ExpenseDAO();

    // ---------- the choices shown in the dropdowns ----------
    // starting crop list - more crops are added from the database (see refreshCropLists)
    private String[] crops = {"General", "Wheat", "Rice", "Sugarcane", "Cotton", "Maize", "Soybean", "Onion"};
    private String[] cropItems = {"Seeds", "Fertilizer & Manure", "Pesticide"};
    private String[] otherCategories = {"Machinery & Equipment", "Fuel", "Irrigation & Water",
            "Transport & Packing", "Land & Finance", "Livestock & Fodder", "Storage", "Other"};

    // Tab 1 : crop inputs
    private JTextField cropDate = new JTextField();
    private JComboBox<String> cropCrop = new JComboBox<>(crops);
    private JComboBox<String> itemBox = new JComboBox<>(cropItems);
    private JTextField quantityField = new JTextField();
    private JTextField rateField = new JTextField();

    // Tab 2 : labour
    private JTextField labourDate = new JTextField();
    private JComboBox<String> labourCrop = new JComboBox<>(crops);
    private JTextField workersField = new JTextField();
    private JTextField daysField = new JTextField();
    private JTextField wageField = new JTextField();

    // Tab 3 : other expenses
    private JTextField otherDate = new JTextField();
    private JComboBox<String> otherCrop = new JComboBox<>(crops);
    private JComboBox<String> categoryBox = new JComboBox<>(otherCategories);
    private JTextField noteField = new JTextField();
    private JTextField amountField = new JTextField();

    // the Add button of each tab (it changes to "Update" while editing)
    private JButton addCropButton = new JButton("Add");
    private JButton addLabourButton = new JButton("Add");
    private JButton addOtherButton = new JButton("Add");
    private JTabbedPane tabs = new JTabbedPane();

    // table
    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel totalLabel = new JLabel("Total : Rs. 0.00");

    // bottom buttons used while editing
    private JButton editButton = new JButton("Edit Selected");
    private JButton cancelButton = new JButton("Cancel Edit");
    private JButton deleteButton = new JButton("Delete Selected");

    // id of the expense being edited, -1 means "not editing" (Add mode)
    private int editingId = -1;

    // ---------- constructor : runs once, when the window is created ----------
    public MainWindow() {
        setTitle("AgriSync - Farm Expense Manager");     // text on the title bar
        setSize(1000, 600);                              // width x height in pixels
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);  // clicking X stops the program
        setLocationRelativeTo(null);                     // open in the centre of the screen
        setLayout(new BorderLayout(10, 10));             // NORTH / CENTER / SOUTH areas, 10px gaps

        // editable = farmer can choose from the list OR type any new crop name
        cropCrop.setEditable(true);
        labourCrop.setEditable(true);
        otherCrop.setEditable(true);
        refreshCropLists();            // fill the crop dropdowns (starting crops + crops from database)

        // put today's date in all three Date boxes
        cropDate.setText(today());
        labourDate.setText(today());
        otherDate.setText(today());

        // place the 3 parts of the screen
        add(createTabs(), BorderLayout.NORTH);         // top    : the 3 tabs with forms
        add(createTable(), BorderLayout.CENTER);       // middle : the table
        add(createBottomPanel(), BorderLayout.SOUTH);  // bottom : buttons + Total

        loadTable();                   // show the saved expenses straight away
    }

    // ---------- building the screen ----------

    // builds the 3 tabs. Each tab is a form made by makeForm().
    // addActionListener(e -> ...) = "when this button is clicked, run this method"
    private JTabbedPane createTabs() {
        // Tab 1
        addCropButton.addActionListener(e -> addCropExpense());
        JPanel tab1 = makeForm(
                new String[]{"Date", "Crop", "Item", "Quantity", "Rate per unit (Rs.)"},
                new Component[]{cropDate, cropCrop, itemBox, quantityField, rateField},
                addCropButton);

        // Tab 2
        addLabourButton.addActionListener(e -> addLabourExpense());
        JPanel tab2 = makeForm(
                new String[]{"Date", "Crop", "Workers", "Days", "Wage per day (Rs.)"},
                new Component[]{labourDate, labourCrop, workersField, daysField, wageField},
                addLabourButton);

        // Tab 3
        addOtherButton.addActionListener(e -> addOtherExpense());
        JPanel tab3 = makeForm(
                new String[]{"Date", "Crop", "Category", "Note", "Amount (Rs.)"},
                new Component[]{otherDate, otherCrop, categoryBox, noteField, amountField},
                addOtherButton);

        tabs.addTab("Crop Inputs", tab1);
        tabs.addTab("Labour", tab2);
        tabs.addTab("Other Expenses", tab3);
        return tabs;
    }

    // one row of labels, one row of input boxes, and an Add button at the end
    // (one method used for all 3 tabs, so the same code is not written 3 times)
    private JPanel makeForm(String[] labels, Component[] inputs, JButton button) {
        // GridLayout(2 rows, 6 columns, 10px gap across, 5px gap down)
        JPanel panel = new JPanel(new GridLayout(2, labels.length + 1, 10, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));   // padding around the form
        for (String text : labels) {      // row 1 : headings
            panel.add(new JLabel(text));
        }
        panel.add(new JLabel(""));        // empty cell above the button
        for (Component c : inputs) {      // row 2 : input boxes
            panel.add(c);
        }
        panel.add(button);                // the Add button at the end of row 2
        return panel;
    }

    // builds the table that shows all expenses
    private JScrollPane createTable() {
        String[] columns = {"ID", "Date", "Crop", "Category", "Details", "Amount (Rs.)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;   // changes are made only through "Edit Selected"
            }
        };
        table = new JTable(tableModel);   // the model holds the data, the JTable draws it
        table.setRowHeight(24);
        return new JScrollPane(table);    // scroll bar appears when there are many rows
    }

    // builds the bottom bar : buttons and the Total label
    private JPanel createBottomPanel() {
        JButton refreshButton = new JButton("Refresh");
        JButton summaryButton = new JButton("Summary");
        JButton backupButton = new JButton("Backup to File");
        refreshButton.addActionListener(e -> loadTable());
        editButton.addActionListener(e -> editSelected());
        cancelButton.addActionListener(e -> stopEditing());
        deleteButton.addActionListener(e -> deleteSelected());
        summaryButton.addActionListener(e -> showSummary());
        backupButton.addActionListener(e -> backupExpenses());
        cancelButton.setEnabled(false);   // only used while editing

        JPanel bottom = new JPanel();     // JPanel's default FlowLayout : items in a row, left to right
        bottom.add(refreshButton);
        bottom.add(editButton);
        bottom.add(cancelButton);
        bottom.add(deleteButton);
        bottom.add(summaryButton);
        bottom.add(backupButton);
        bottom.add(totalLabel);
        return bottom;
    }

    // ---------- Add buttons ----------
    // Each method : read the boxes -> make an expense object -> saveExpense()
    // getText()         = the text in a box,   trim() = remove extra spaces
    // Double.parseDouble = text -> decimal number,  Integer.parseInt = text -> whole number
    // If the text is not a number, Java throws NumberFormatException (caught below).

    // Tab 1 "Add" : amount = quantity x rate (calculated inside CropExpense)
    private void addCropExpense() {
        try {
            String date = cropDate.getText().trim();
            String crop = readCrop(cropCrop);
            String item = (String) itemBox.getSelectedItem();
            double quantity = Double.parseDouble(quantityField.getText().trim());
            double rate = Double.parseDouble(rateField.getText().trim());

            if (saveExpense(new CropExpense(date, crop, item, quantity, rate))) {
                quantityField.setText("");   // saved -> empty the boxes for the next entry
                rateField.setText("");
            }
        } catch (NumberFormatException ex) {
            showMessage("Please enter valid numbers");
        } catch (InvalidAmountException ex) {
            showMessage(ex.getMessage());
        }
    }

    // Tab 2 "Add" : amount = workers x days x wage (calculated inside LabourExpense)
    private void addLabourExpense() {
        try {
            String date = labourDate.getText().trim();
            String crop = readCrop(labourCrop);
            int workers = Integer.parseInt(workersField.getText().trim());
            int days = Integer.parseInt(daysField.getText().trim());
            double wage = Double.parseDouble(wageField.getText().trim());

            if (saveExpense(new LabourExpense(date, crop, workers, days, wage))) {
                workersField.setText("");
                daysField.setText("");
                wageField.setText("");
            }
        } catch (NumberFormatException ex) {
            showMessage("Please enter valid numbers (workers and days must be whole numbers)");
        } catch (InvalidAmountException ex) {
            showMessage(ex.getMessage());
        }
    }

    // Tab 3 "Add" : amount is typed directly by the farmer
    private void addOtherExpense() {
        try {
            String date = otherDate.getText().trim();
            String crop = readCrop(otherCrop);
            String category = (String) categoryBox.getSelectedItem();
            String note = noteField.getText().trim();
            double amount = Double.parseDouble(amountField.getText().trim());

            if (saveExpense(new OtherExpense(date, crop, category, note, amount))) {
                noteField.setText("");
                amountField.setText("");
            }
        } catch (NumberFormatException ex) {
            showMessage("Please enter a valid amount");
        } catch (InvalidAmountException ex) {
            showMessage(ex.getMessage());
        }
    }

    // saves any kind of expense (Crop, Labour or Other) - returns true if saved
    // Add mode    -> INSERT a new row
    // Update mode -> UPDATE the row which is being edited
    // (parameter type is the PARENT class Expense, so it accepts all 3 children : polymorphism)
    private boolean saveExpense(Expense e) {
        // ----- checks before saving -----
        if (e.getDate().isEmpty()) {
            showMessage("Please enter the date");
            return false;
        }
        if (e.getCrop().isEmpty()) {
            showMessage("Please enter the crop name");
            return false;
        }
        if (e.getCrop().length() > 30) {      // the crop column in MySQL holds 30 letters
            showMessage("Crop name is too long (maximum 30 letters)");
            return false;
        }
        // ----- save -----
        try {
            if (editingId == -1) {
                dao.addExpense(e);            // Add mode : new row
            } else {
                e.setId(editingId);           // Update mode : same id as the row being edited
                dao.updateExpense(e);
                showMessage("Expense " + editingId + " updated");
                stopEditing();
            }
            loadTable();
            refreshCropLists();   // a new crop now appears in all three tabs
            return true;
        } catch (SQLException ex) {
            showMessage("Database error : " + ex.getMessage());
            return false;
        }
    }

    // ---------- table ----------

    // fill the table with all expenses from the database
    // (called at start, by Refresh, and after every Add / Update / Delete)
    private void loadTable() {
        tableModel.setRowCount(0);                       // remove the old rows first
        double total = 0;
        try {
            ArrayList<Expense> list = dao.getAllExpenses();   // SELECT from MySQL
            for (Expense e : list) {
                // one expense = one table row, in the same order as the columns
                Object[] row = {e.getId(), e.getDate(), e.getCrop(),
                                e.getCategory(), e.getDetails(), e.getAmount()};
                tableModel.addRow(row);
            }
            total = ExpenseCalculator.getTotal(list);    // add up all amounts
        } catch (SQLException ex) {
            showMessage("Database error : " + ex.getMessage());
        }
        totalLabel.setText(String.format("Total : Rs. %.2f", total));   // %.2f = 2 decimal places
    }

    // delete the row which is selected in the table
    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            showMessage("Please select a row first");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);    // column 0 = ID
        // ask Yes / No so nothing is deleted by mistake
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete expense with id " + id + " ?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            try {
                dao.deleteExpense(id);
                loadTable();
            } catch (SQLException ex) {
                showMessage("Database error : " + ex.getMessage());
            }
        }
    }

    // ---------- Update (edit) ----------

    // puts the selected row back into its form so the farmer can correct it
    private void editSelected() {
        int row = table.getSelectedRow();     // -1 means no row is selected
        if (row == -1) {
            showMessage("Please select a row first");
            return;
        }
        // read every column of the selected row
        int id = (int) tableModel.getValueAt(row, 0);
        String date = cell(row, 1);
        String crop = cell(row, 2);
        String category = cell(row, 3);
        String details = cell(row, 4);
        String amount = cell(row, 5);

        // the category tells us which tab the expense came from
        if (Arrays.asList(cropItems).contains(category)) {     // Seeds / Fertilizer / Pesticide -> Tab 1
            // split() cuts the text into pieces wherever it finds the given words
            // details look like "40.0 x Rs. 55.0"  ->  quantity, rate
            String[] parts = details.split(" x Rs. ");
            if (parts.length != 2) {
                showMessage("This expense cannot be edited");
                return;
            }
            cropDate.setText(date);
            cropCrop.setSelectedItem(crop);
            itemBox.setSelectedItem(category);
            quantityField.setText(parts[0]);
            rateField.setText(parts[1]);
            startEditing(id, 0, addCropButton);

        } else if (category.equals("Labour")) {                // Labour -> Tab 2
            // details look like "4 workers x 3 days x Rs. 300.0"  ->  workers, days, wage
            // ( | means "or" : cut at " workers x " OR at " days x Rs. " )
            String[] parts = details.split(" workers x | days x Rs. ");
            if (parts.length != 3) {
                showMessage("This expense cannot be edited");
                return;
            }
            labourDate.setText(date);
            labourCrop.setSelectedItem(crop);
            workersField.setText(parts[0]);
            daysField.setText(parts[1]);
            wageField.setText(parts[2]);
            startEditing(id, 1, addLabourButton);

        } else {                                               // anything else -> Tab 3
            // other expenses: details is the note, amount is typed directly
            otherDate.setText(date);
            otherCrop.setSelectedItem(crop);
            categoryBox.setSelectedItem(category);
            noteField.setText(details);
            amountField.setText(amount);
            startEditing(id, 2, addOtherButton);
        }
    }

    // switch the screen to "Update mode"
    private void startEditing(int id, int tabIndex, JButton button) {
        editingId = id;                  // remember which row we are changing
        button.setText("Update");        // the tab's "Add" button becomes "Update"
        for (int i = 0; i < tabs.getTabCount(); i++) {
            tabs.setEnabledAt(i, i == tabIndex);   // lock the other tabs
        }
        tabs.setSelectedIndex(tabIndex); // open that tab
        editButton.setEnabled(false);    // setEnabled(false) = button is greyed out (cannot click)
        deleteButton.setEnabled(false);
        cancelButton.setEnabled(true);
    }

    // switch the screen back to normal "Add mode" and empty the forms
    // (called after a successful Update, and by the "Cancel Edit" button)
    private void stopEditing() {
        editingId = -1;                  // back to Add mode
        addCropButton.setText("Add");
        addLabourButton.setText("Add");
        addOtherButton.setText("Add");
        for (int i = 0; i < tabs.getTabCount(); i++) {
            tabs.setEnabledAt(i, true);
        }
        editButton.setEnabled(true);
        deleteButton.setEnabled(true);
        cancelButton.setEnabled(false);

        cropDate.setText(today());
        labourDate.setText(today());
        otherDate.setText(today());
        for (JTextField field : List.of(quantityField, rateField, workersField, daysField,
                                        wageField, noteField, amountField)) {
            field.setText("");           // empty every number / note box
        }
    }

    // ---------- small helpers ----------

    // text of one table cell ("" if empty)
    private String cell(int row, int column) {
        Object value = tableModel.getValueAt(row, column);
        return value == null ? "" : value.toString();   // ? : is a short if-else
    }

    // today's date as text, e.g. "14-12-2026"
    private String today() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
    }

    // ---------- Summary button ----------
    // shows total of everything, then crop-wise and category-wise totals, e.g.
    //   Total spent : Rs. 14390.00
    //   Wheat : Rs. 5800.00
    //         Seeds : Rs. 2200.00
    //         Labour : Rs. 3600.00
    private void showSummary() {
        try {
            ArrayList<Expense> list = dao.getAllExpenses();
            StringBuilder text = new StringBuilder();   // StringBuilder = joins many pieces of text
            text.append(String.format("Total spent : Rs. %.2f\n\n", ExpenseCalculator.getTotal(list)));

            // "wheat" and "Wheat" count as the same crop
            ArrayList<String> cropNames = new ArrayList<>();
            for (Expense e : list) {
                addIfNew(cropNames, e.getCrop());
            }
            for (String crop : cropNames) {
                // total of this crop  (overloaded getTotal with 2 parameters)
                text.append(String.format("%s : Rs. %.2f\n", crop, ExpenseCalculator.getTotal(list, crop)));

                // the categories used for this crop (a Set keeps each name only once)
                LinkedHashSet<String> categoryNames = new LinkedHashSet<>();
                for (Expense e : list) {
                    if (e.getCrop().equalsIgnoreCase(crop)) {
                        categoryNames.add(e.getCategory());
                    }
                }
                for (String category : categoryNames) {
                    // total of this crop + this category  (getTotal with 3 parameters)
                    text.append(String.format("      %s : Rs. %.2f\n", category,
                            ExpenseCalculator.getTotal(list, crop, category)));
                }
                text.append("\n");
            }

            // show the text in a popup : 15 lines high, 35 letters wide, read-only
            JTextArea area = new JTextArea(text.toString(), 15, 35);
            area.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(area),
                    "Expense Summary", JOptionPane.PLAIN_MESSAGE);
        } catch (SQLException ex) {
            showMessage("Database error : " + ex.getMessage());
        }
    }

    // ---------- Backup to File button ----------
    // saves all expenses in a CSV file using a separate thread
    private void backupExpenses() {
        try {
            ArrayList<Expense> list = dao.getAllExpenses();
            // the last part is what to do when the thread finishes :
            // show the message, using invokeLater because popups must be shown on the GUI thread
            BackupThread backup = new BackupThread(list, "agrisync_backup.csv",
                    message -> SwingUtilities.invokeLater(() -> showMessage(message)));
            backup.start();   // start() runs the thread's run() method in the background
        } catch (SQLException ex) {
            showMessage("Database error : " + ex.getMessage());
        }
    }

    // ---------- dynamic crop list ----------

    // fills all three Crop dropdowns with the starting crops + every crop saved in the database
    private void refreshCropLists() {
        ArrayList<String> names = new ArrayList<>();
        for (String c : crops) {
            addIfNew(names, c);
        }
        try {
            for (String c : dao.getAllCrops()) {
                addIfNew(names, cleanCropName(c));
            }
        } catch (SQLException ex) {
            // database not reachable - the starting crops are still shown
        }

        // put the same list into all 3 Crop dropdowns
        for (JComboBox<String> box : List.of(cropCrop, labourCrop, otherCrop)) {
            String current = readCrop(box);   // keep what the farmer had chosen/typed
            box.setModel(new DefaultComboBoxModel<>(names.toArray(new String[0])));
            box.setSelectedItem(current.isEmpty() ? names.get(0) : current);
        }
    }

    // reads the crop from the box - works for a chosen crop AND a typed crop
    private String readCrop(JComboBox<String> box) {
        Object item = box.getEditor().getItem();
        return cleanCropName(item == null ? "" : item.toString());
    }

    // "  groundnut   SEEDS " -> "Groundnut Seeds"  (so the same crop is not saved twice)
    private String cleanCropName(String name) {
        if (name == null) {
            return "";
        }
        StringBuilder result = new StringBuilder();
        // "\\s+" = one or more spaces, so the name is cut into words
        for (String word : name.trim().split("\\s+")) {
            if (word.isEmpty()) {
                continue;                // skip, go to the next word
            }
            if (result.length() > 0) {
                result.append(" ");      // one space between words
            }
            // first letter CAPITAL + the rest small
            result.append(Character.toUpperCase(word.charAt(0)))
                  .append(word.substring(1).toLowerCase());
        }
        return result.toString();
    }

    // adds the name to the list only if it is not already there (ignoring capital letters)
    private void addIfNew(ArrayList<String> list, String name) {
        if (name == null || name.isEmpty()) {
            return;
        }
        for (String existing : list) {
            if (existing.equalsIgnoreCase(name)) {
                return;
            }
        }
        list.add(name);
    }

    // shows a small popup message with an OK button
    private void showMessage(String text) {
        JOptionPane.showMessageDialog(this, text);
    }

    // a second way to start the app (opening MainWindow directly).
    // The normal start is Main.java, which run.bat uses.
    public static void main(String[] args) {
        new MainWindow().setVisible(true);
    }
}
