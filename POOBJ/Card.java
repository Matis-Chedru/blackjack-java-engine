package POOBJ;

/**
 * Représente une carte à jouer unique définie par son rang.
 */
public class Card {

    // Le rang de la carte (1 pour As, 11 pour Valet, 12 pour Dame, 13 pour Roi)
    private final int rank;

    // Noms littéraux des rangs pour l'affichage
    private static final String[] stringRankNames = {
        "?", "as", "2", "3", "4", "5", "6", "7", "8", "9", "10", "valet", "dame", "roi"
    };

    /**
     * Constructeur de la carte.
     * @param rank Le rang de la carte (entier de 1 à 13).
     */
    public Card(int rank) {
        if (rank < 1 || rank > 13) {
            this.rank = 1;
        } else {
            this.rank = rank;
        }
    }

    public int getRank() {
        return this.rank;
    }

    /**
     * @return Le nom de la carte sous forme de chaîne de caractères (ex: "as", "roi").
     */
    public String toString() {
        return stringRankNames[this.rank];
    }

    /**
     * Calcule la valeur minimale de la carte pour le score.
     * @return 1 pour un As, 10 pour les figures (V, D, R), ou la valeur du rang sinon.
     */
    public int minValue(){
        if (this.rank > 10) {
            return 10;
        }
        return this.rank;
    }

    /**
     * @return Vrai si la carte est un As, faux sinon.
     */
    public boolean isAnAce() {
        return this.rank == 1;
    }  // end class Card
}

