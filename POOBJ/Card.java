/**
 * Représente une carte à jouer définie par un rang et une couleur.
 */
public class Card {

    // Rang de la carte : 1 (As) à 13 (Roi)
    private int rank;
    private String suit;
    private boolean isHidden;

    // Noms pour l'affichage (Index 0 inutilisé pour correspondre aux rangs 1-13)
    private static final String[] NAMES = {
        "?", "As", "2", "3", "4", "5", "6", "7", "8", "9", "10", "Valet", "Dame", "Roi"
    };

    // Couleurs disponibles (utile pour le Sabot)
    public static final String[] SUITS = {"Cœur", "Carreau", "Pique", "Trèfle"};

    /**
     * Constructeur principal.
     */
    public Card(int rank, String suit) {
        if (rank < 1 || rank > 13) {
            this.rank = 1; // Sécurité : As par défaut si invalide
        } else {
            this.rank = rank;
        }
        this.suit = suit;
        this.isHidden = false;
    }

    /**
     * Constructeur simplifié (pour compatibilité avec le squelette IA).
     * Par défaut, on met une couleur arbitraire.
     */
    public Card(int rank) {
        this(rank, "Pique");
    }

    /**
     * Retourne la valeur de la carte pour le score (1 à 10).
     * Les figures (Valet, Dame, Roi) valent 10.
     */
    public int minValue() {
        if (this.rank > 10) {
            return 10;
        }
        return this.rank;
    }

    /**
     * Indique si la carte est un As.
     */
    public boolean isAnAce() {
        return this.rank == 1;
    }

    public int getRank() {
        return rank;
    }

    public String getSuit() {
        return suit;
    }

    public boolean isHidden() {
        return isHidden;
    }

    public void setHidden(boolean hidden) {
        this.isHidden = hidden;
    }

    public String toString() {
        if (isHidden) {
            return "[Carte Cachée]";
        }
        return NAMES[this.rank] + " de " + this.suit;
    }
}
