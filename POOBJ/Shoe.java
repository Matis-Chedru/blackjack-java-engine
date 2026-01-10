/**
 * Représente le sabot (ensemble de cartes) utilisé par le croupier.
 */
public class Shoe {

    private CardSequence cards;   // Ensemble des cartes disponibles
    private int numberOfDecks;    // Nombre de paquets de 52 cartes utilisés

    /**
     * Constructeur : Remplit le sabot avec n paquets de 52 cartes.
     * @param n Nombre de paquets (entre 1 et 8).
     */
    public Shoe(int n) {
        // Validation basique comme dans le squelette
        if (n < 1 || n > 8) {
            n = 6; // Valeur par défaut si hors bornes
        }
        this.numberOfDecks = n;
        // On initialise la séquence avec la capacité totale (52 * n)
        // Le booléen 'false' indique que ce n'est pas une main (donc c'est un sabot)
        this.cards = new CardSequence(n * 52, false);
        this.reset();
    }

    /**
     * Action : Remet toutes les cartes initiales dans le sabot et les mélange.
     */
    public void reset() {
        this.cards.clear(); // On vide d'abord

        // Remplissage manuel ici car CardSequence.reset ne sait pas gérer "nbDecks"
        for (int i = 0; i < this.numberOfDecks; i++) {
            for (String suit : Card.SUITS) {
                for (int rank = 1; rank <= 13; rank++) {
                    this.cards.addCard(new Card(rank, suit));
                }
            }
        }
        this.cards.shuffle();
    }

    /**
     * Action : Retire la carte du dessus du sabot.
     * @return La carte tirée.
     */
    public Card drawCard() {
        // Protection vitale pour la simulation : auto-remplissage si vide
        if (this.cards.isEmpty()) {
            this.reset();
        }
        return this.cards.removeCard(); // removeCard prend la dernière carte
    }

} // end class Shoe
