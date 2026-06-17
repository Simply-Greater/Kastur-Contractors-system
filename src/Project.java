import java.util.ArrayList;
import java.util.List;

/**
 * Project.java
 * Represents a sub-contract project awarded to the winning bidder.
 * Tracks: tender reference, agreed contract value, outstanding balance,
 *         all client deposits received, and all expenses incurred.
 * Computes the final profit or loss once the balance is cleared.
 */
public class Project {

    // -----------------------------------------------------------------------
    private String tenderReference;
    private double agreedContractValue;
    private double outstandingBalance;
    private Bidder  winningBidder;

    // Financial tracking
    private List<Double> paymentsReceived;   // client deposits / payments in
    private List<String> paymentLabels;      // description for each payment

    private List<Double> expensesIncurred;   // costs out: materials, labour, etc.
    private List<String> expenseLabels;      // description for each expense

    // Constructor
    /**
     * Creates a new Project.
     *
     * @param tenderReference    Unique tender / contract reference number
     * @param agreedContractValue The total value agreed with the winning bidder
     * @param outstandingBalance  Balance still owed by the client at project start
     * @param winningBidder       The Bidder object that won the tender
     */
    public Project(String tenderReference,
                   double agreedContractValue,
                   double outstandingBalance,
                   Bidder winningBidder) {
        this.tenderReference    = tenderReference;
        this.agreedContractValue = agreedContractValue;
        this.outstandingBalance = outstandingBalance;
        this.winningBidder      = winningBidder;

        this.paymentsReceived = new ArrayList<>();
        this.paymentLabels    = new ArrayList<>();
        this.expensesIncurred = new ArrayList<>();
        this.expenseLabels    = new ArrayList<>();
    }

    // Getters
    public String getTenderReference()     { return tenderReference;     }
    public double getAgreedContractValue() { return agreedContractValue; }
    public double getOutstandingBalance()  { return outstandingBalance;  }
    public Bidder getWinningBidder()       { return winningBidder;       }

    // Financial operations

    /**
     * Records a client payment (deposit).
     *
     * @param amount      Amount received (must be positive)
     * @param description e.g. "Initial deposit", "Progress payment 1"
     */
    public void addPayment(double amount, String description) {
        if (amount <= 0) {
            System.out.println("  [WARNING] Payment of R " + amount
                    + " is invalid and was NOT recorded.");
            return;
        }
        paymentsReceived.add(amount);
        paymentLabels.add(description);

        // Reduce outstanding balance
        outstandingBalance -= amount;
        if (outstandingBalance < 0) outstandingBalance = 0;

        System.out.printf("  Payment recorded: %-30s  R %,.2f%n", description, amount);
    }

    /**
     * Records a project expense.
     *
     * @param amount      Cost incurred (must be positive)
     * @param description e.g. "Roofing materials", "Labour day 1"
     */
    public void addExpense(double amount, String description) {
        if (amount <= 0) {
            System.out.println("  [WARNING] Expense of R " + amount
                    + " is invalid and was NOT recorded.");
            return;
        }
        expensesIncurred.add(amount);
        expenseLabels.add(description);
        System.out.printf("  Expense recorded: %-30s  R %,.2f%n", description, amount);
    }

    /** Returns the sum of all valid payments received. */
    public double getTotalPayments() {
        return paymentsReceived.stream().mapToDouble(Double::doubleValue).sum();
    }

    /** Returns the sum of all valid expenses incurred. */
    public double getTotalExpenses() {
        return expensesIncurred.stream().mapToDouble(Double::doubleValue).sum();
    }

    /**
     * Computes profit or loss.
     * Formula: profit/loss = total payments received − total expenses incurred
     *
     * @return positive value = PROFIT, negative value = LOSS, zero = BREAK-EVEN
     */
    public double calculateProfitOrLoss() {
        return getTotalPayments() - getTotalExpenses();
    }

    // Reporting

    /** Prints a full financial summary of the project to the console. */
    public void printProjectSummary() {
        String line = "=".repeat(62);
        System.out.println("\n" + line);
        System.out.println("        KASTUR CONTRACTORS LTD - PROJECT SUMMARY");
        System.out.println(line);
        System.out.printf("  Tender Reference    : %s%n", tenderReference);
        System.out.printf("  Winning Bidder      : %s%n", winningBidder.getName());
        System.out.printf("  Agreed Contract Val : R %,.2f%n", agreedContractValue);
        System.out.printf("  Outstanding Balance : R %,.2f%n", outstandingBalance);

        // Payments
        System.out.println("\n  -- PAYMENTS RECEIVED -----------------------------------");
        if (paymentsReceived.isEmpty()) {
            System.out.println("  (none)");
        } else {
            for (int i = 0; i < paymentsReceived.size(); i++) {
                System.out.printf("    %-3d  %-30s  R %,.2f%n",
                        i + 1, paymentLabels.get(i), paymentsReceived.get(i));
            }
        }
        System.out.printf("  TOTAL PAYMENTS                                   R %,.2f%n",
                getTotalPayments());

        // Expenses
        System.out.println("\n  -- EXPENSES INCURRED -----------------------------------");
        if (expensesIncurred.isEmpty()) {
            System.out.println("  (none)");
        } else {
            for (int i = 0; i < expensesIncurred.size(); i++) {
                System.out.printf("    %-3d  %-30s  R %,.2f%n",
                        i + 1, expenseLabels.get(i), expensesIncurred.get(i));
            }
        }
        System.out.printf("  TOTAL EXPENSES                                   R %,.2f%n",
                getTotalExpenses());

        // Profit / Loss
        double result = calculateProfitOrLoss();
        System.out.println("\n  " + line.substring(2));
        if (result > 0) {
            System.out.printf("  NET PROFIT  :  R %,.2f%n", result);
        } else if (result < 0) {
            System.out.printf("  NET LOSS    :  R %,.2f  (loss)%n", Math.abs(result));
        } else {
            System.out.println("  BREAK-EVEN  :  R 0.00");
        }
        System.out.println(line + "\n");
    }
}
