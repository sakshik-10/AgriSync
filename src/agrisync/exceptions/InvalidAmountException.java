// InvalidAmountException.java
// Our OWN (custom) exception.
// It is thrown when an expense amount is 0 or negative.
// Example: quantity 0 x rate 50 = 0  ->  "Amount must be greater than zero"

package agrisync.exceptions;

// "extends Exception" makes it a checked exception :
// Java forces us to handle it with try-catch (or "throws")
public class InvalidAmountException extends Exception {

    // message = the error text shown to the farmer
    public InvalidAmountException(String message) {
        super(message);   // give the message to the parent Exception class
    }
}
