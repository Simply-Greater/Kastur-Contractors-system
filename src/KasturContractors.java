import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * KasturContractors.java  -  Main driver class
 *
 * Kastur Contractors Ltd - Competitive Tender and Project Finance System
 * -----------------------------------------------------------------------
 * Flow:
 *   1. Collect bids from 4 bidders (validate each bid).
 *   2. Display all bids and announce the lowest valid winner.
 *   3. Capture project details (tender ref, contract value, outstanding balance).
 *   4. Record client payments (deposits) one by one.
 *   5. Record project expenses one by one.
 *   6. Print the full project summary with profit / loss.
 */
public class KasturContractors {

    // -----------------------------------------------------------------------
    // Constants
    // -----------------------------------------------------------------------
    private static final int    NUM_BIDDERS = 4;
    private static final String DIVIDER     = "----------------------------------------------------------";
    private static final String THICK       = "===========================================================";

    /** Prints a styled section header. */
    private static void header(String title) {
        System.out.println("\n" + THICK);
        System.out.printf("  %s%n", title);
        System.out.println(THICK);
    }

    /** Safely reads a positive double from the user; re-prompts on bad input. */
    private static double readPositiveDouble(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = sc.nextDouble();
                sc.nextLine();   // consume newline
                if (value <= 0) {
                    System.out.println("  [ERROR] Value must be greater than zero. Try again.");
                    continue;
                }
                return value;
            } catch (InputMismatchException e) {
                sc.nextLine();   // discard invalid token
                System.out.println("  [ERROR] Invalid number. Please enter digits only.");
            }
        }
    }

    /** Safely reads a non-negative double (0 is acceptable for outstanding balance). */
    private static double readNonNegativeDouble(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = sc.nextDouble();
                sc.nextLine();
                if (value < 0) {
                    System.out.println("  [ERROR] Value cannot be negative. Try again.");
                    continue;
                }
                return value;
            } catch (InputMismatchException e) {
                sc.nextLine();
                System.out.println("  [ERROR] Invalid number. Please enter digits only.");
            }
        }
    }

    /** Safely reads a positive integer within [min, max]. */
    private static int readInt(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = sc.nextInt();
                sc.nextLine();
                if (value < min || value > max) {
                    System.out.printf("  [ERROR] Please enter a number between %d and %d.%n",
                            min, max);
                    continue;
                }
                return value;
            } catch (InputMismatchException e) {
                sc.nextLine();
                System.out.println("  [ERROR] Invalid input. Please enter a whole number.");
            }
        }
    }

    // -----------------------------------------------------------------------
    // Main
    // -----------------------------------------------------------------------
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("\n" + THICK);
        System.out.println("      KASTUR CONTRACTORS LTD");
        System.out.println("      Competitive Tender & Project Finance System");
        System.out.println(THICK);

        // ==================================================================
        // PHASE 1 - Collect bids from 4 bidders
        // ==================================================================
        header("PHASE 1 : BID SUBMISSION");

        Bidder[] bidders = new Bidder[NUM_BIDDERS];
        int validCount   = 0;

        for (int i = 0; i < NUM_BIDDERS; i++) {
            System.out.printf("%n  Bidder %d of %d%n", i + 1, NUM_BIDDERS);
            System.out.println(DIVIDER);

            System.out.print("  Enter bidder name        : ");
            String name = sc.nextLine().trim();
            if (name.isEmpty()) name = "Bidder " + (i + 1);

            System.out.print("  Enter bid amount (R)     : ");
            double amount;
            try {
                amount = sc.nextDouble();
                sc.nextLine();
            } catch (InputMismatchException e) {
                sc.nextLine();
                amount = 0;   // flagged as invalid below
            }

            bidders[i] = new Bidder(name, amount);

            if (bidders[i].isValid()) {
                validCount++;
                System.out.println("  Status: Bid ACCEPTED.");
            } else {
                System.out.println("  Status: Bid REJECTED (zero or negative amount).");
            }
        }

        // ==================================================================
        // PHASE 2 - Display all bids and announce winner
        // ==================================================================
        header("PHASE 2 : BID SUMMARY & WINNER SELECTION");

        System.out.printf("  %-25s  %-14s  %s%n", "BIDDER NAME", "BID AMOUNT", "STATUS");
        System.out.println(DIVIDER);
        for (Bidder b : bidders) {
            System.out.println("  " + b);
        }
        System.out.println(DIVIDER);

        // Guard: at least one valid bid must exist
        if (validCount == 0) {
            System.out.println("\n  [ALERT] No valid bids were submitted.");
            System.out.println("  The tender cannot be awarded. Program will now exit.");
            sc.close();
            return;
        }

        Bidder winner = Bidder.selectWinner(bidders);
        System.out.printf("%n  *** WINNER: %s  with a bid of R %,.2f ***%n",
                winner.getName(), winner.getBidAmount());

        // ==================================================================
        // PHASE 3 - Capture project details
        // ==================================================================
        header("PHASE 3 : PROJECT DETAILS");

        System.out.print("  Enter Tender Reference Number  : ");
        String tenderRef = sc.nextLine().trim();
        if (tenderRef.isEmpty()) tenderRef = "TDR-001";

        double contractValue = readPositiveDouble(sc,
                "  Enter Agreed Contract Value (R): ");

        double outstandingBal = readNonNegativeDouble(sc,
                "  Enter Outstanding Balance   (R): ");

        Project project = new Project(tenderRef, contractValue, outstandingBal, winner);

        System.out.println("\n  Project created successfully.");
        System.out.printf("  Tender Ref     : %s%n", tenderRef);
        System.out.printf("  Contract Value : R %,.2f%n", contractValue);
        System.out.printf("  Outstanding    : R %,.2f%n", outstandingBal);

        // ==================================================================
        // PHASE 4 - Record client payments
        // ==================================================================
        header("PHASE 4 : RECORD CLIENT PAYMENTS (DEPOSITS)");

        int numPayments = readInt(sc,
                "  How many payment entries do you want to record? ", 0, 50);

        for (int i = 0; i < numPayments; i++) {
            System.out.printf("%n  Payment %d of %d%n", i + 1, numPayments);
            System.out.println(DIVIDER);
            System.out.print("  Payment description : ");
            String desc = sc.nextLine().trim();
            if (desc.isEmpty()) desc = "Payment " + (i + 1);
            double amt = readPositiveDouble(sc, "  Payment amount (R) : ");
            project.addPayment(amt, desc);
        }

        // ==================================================================
        // PHASE 5 - Record project expenses
        // ==================================================================
        header("PHASE 5 : RECORD PROJECT EXPENSES");
        System.out.println("  (materials, labour, transport, overheads, etc.)");

        int numExpenses = readInt(sc,
                "  How many expense entries do you want to record? ", 0, 50);

        for (int i = 0; i < numExpenses; i++) {
            System.out.printf("%n  Expense %d of %d%n", i + 1, numExpenses);
            System.out.println(DIVIDER);
            System.out.print("  Expense description : ");
            String desc = sc.nextLine().trim();
            if (desc.isEmpty()) desc = "Expense " + (i + 1);
            double amt = readPositiveDouble(sc, "  Expense amount (R) : ");
            project.addExpense(amt, desc);
        }

        // ==================================================================
        // PHASE 6 - Print final project summary (profit / loss)
        // ==================================================================
        header("PHASE 6 : FINAL PROJECT REPORT");
        project.printProjectSummary();

        System.out.println("  Thank you for using the Kastur Contractors System.");
        System.out.println(THICK + "\n");

        sc.close();
    }
}
