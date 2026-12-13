// BackupThread.java
// Saves all expenses in a CSV file (agrisync_backup.csv) that opens in Excel.
//
// Why a THREAD?  Writing a file can take time. If it ran on the GUI thread,
// the window would freeze. So this class "extends Thread" and does the work
// in the background, then tells the window when it is finished.

package agrisync.util;

import agrisync.model.Expense;
import java.io.File;                    // to get the full path of the saved file
import java.io.FileWriter;              // opens the file for writing
import java.io.IOException;             // error while writing the file
import java.io.PrintWriter;             // lets us write text lines with println()
import java.util.ArrayList;
import java.util.function.Consumer;     // a piece of code we can "call back" with a message

public class BackupThread extends Thread {

    private ArrayList<Expense> list;          // the expenses to save
    private String fileName;                  // "agrisync_backup.csv"
    private Consumer<String> whenFinished;    // code to run at the end (shows the popup message)

    public BackupThread(ArrayList<Expense> list, String fileName, Consumer<String> whenFinished) {
        this.list = list;
        this.fileName = fileName;
        this.whenFinished = whenFinished;
    }

    // run() is the code the new thread executes.
    // We call backup.start() in MainWindow - start() creates the thread and calls run().
    @Override
    public void run() {
        String message;
        try {
            PrintWriter out = new PrintWriter(new FileWriter(fileName));
            out.println("ID,Date,Crop,Category,Details,Amount");   // header row

            for (Expense e : list) {
                // details are put inside "..." because they may contain commas.
                // a " inside the text is written as "" (CSV rule)
                String details = e.getDetails().replace("\"", "\"\"");
                out.println(e.getId() + "," + e.getDate() + "," + e.getCrop() + ","
                        + e.getCategory() + ",\"" + details + "\"," + e.getAmount());
            }
            out.close();   // saves and closes the file
            message = "Backup saved : " + list.size() + " expenses\n" + new File(fileName).getAbsolutePath();
        } catch (IOException ex) {
            message = "Backup failed : " + ex.getMessage();
        }
        System.out.println(message);
        whenFinished.accept(message);   // send the message back to the window
    }
}
