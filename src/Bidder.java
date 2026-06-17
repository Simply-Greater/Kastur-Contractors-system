/**
 * Bidder.java
 * Represents a single bidder in the Kastur Contractors Ltd tender process.
 * Encapsulates the bidder's name and submitted bid amount.
 */
public class Bidder {

    // Encapsulated fields
    private String name;
    private double bidAmount;
    private boolean valid;          // true only when bidAmount > 0

    // Constructor
    /**
     * Creates a new Bidder.
     *
     * @param name      Full name of the bidder / company
     * @param bidAmount The monetary amount submitted as a bid
     */
    public Bidder(String name, double bidAmount) {
        this.name      = name;
        this.bidAmount = bidAmount;
        this.valid     = bidAmount > 0;   // reject zero or negative bids
    }

    // Getters
    public String getName()      { return name;      }
    public double getBidAmount() { return bidAmount; }
    public boolean isValid()     { return valid;     }

    // Behaviour
    /**
     * Compares this bidder's amount to another and returns the one with
     * the LOWER valid bid (Kastur awards to the lowest valid bidder).
     *
     * @param other another Bidder to compare against
     * @return the Bidder whose bid is lower; if one is invalid, the other wins
     */
    public Bidder compareLowest(Bidder other) {
        if (!this.valid)  return other;
        if (!other.valid) return this;
        return (this.bidAmount <= other.bidAmount) ? this : other;
    }

    /**
     * Selects the winning (lowest valid) bidder from an array of Bidder objects.
     *
     * @param bidders array of Bidder objects
     * @return the winning Bidder, or null if no valid bid exists
     */
    public static Bidder selectWinner(Bidder[] bidders) {
        Bidder winner = null;
        for (Bidder b : bidders) {
            if (!b.isValid()) continue;          // skip invalid bids
            if (winner == null || b.getBidAmount() < winner.getBidAmount()) {
                winner = b;
            }
        }
        return winner;  // null means no valid bids were submitted
    }

    // toString
    @Override
    public String toString() {
        return String.format("%-25s  R %,.2f  [%s]",
                name,
                bidAmount,
                valid ? "VALID" : "REJECTED");
    }
}
