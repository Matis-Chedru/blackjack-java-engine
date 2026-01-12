/**
 * Représente une carte à jouer définie par un rang et une couleur.
 */
public class Card {

    private int rank;
    private String suit;

    private static final String[] stringRankNames = {
        "?", "As", "2", "3", "4", "5", "6", "7", "8", "9", "10", "Valet", "Dame", "Roi"
    };

    public static final String[] SUITS = {"Cœur", "Carreau", "Pique", "Trèfle"};

    public Card(int rank, String suit) {
        if (rank < 1 || rank > 13) {
            this.rank = 1;
        } else {
            this.rank = rank;
        }
        this.suit = suit;
    }

    public Card(int rank) {
        this(rank, "Pique");
    }

    public int minValue() {
        if (this.rank > 10) {
            return 10;
        }
        return this.rank;
    }

    public boolean isAnAce() {
        return this.rank == 1;
    }

    public String toString() {
        return stringRankNames[this.rank] + " de " + this.suit;
    }
}
