import java.util.ArrayList;
import java.util.Collections;

/**
 * Représente le sabot (ensemble de cartes) utilisé par le croupier.
 * Remarque :
 * Dans le rendu 1, le mot deck désignait le sabot,
 * ici, il désigne un paquet de 52 cartes... et c'est mieux en anglais ! ;-)
 */

public class Shoe {

    private CardSequence cards;   // Ensemble des cartes disponibles
    private int numberOfDecks;    // Nombre de paquets de 52 cartes utilisés

    /**
     * Constructeur : Remplit le sabot avec n paquets de 52 cartes.
     * @param n Nombre de paquets (entre 1 et 8).
     */
    public Shoe(int n) {
        if (n < 1 || n > 8) {
            n = 6;
        }
        this.numberOfDecks = n;
        // Le booléen 'false' indique que ce n'est pas une main (donc c'est un sabot)
        this.cards = new CardSequence(n * 52, false);
        this.reset();
    }

    /**
     * Action : Remet toutes les cartes initiales dans le sabot et les mélange.
     */
    public void reset() {
        this.cards.reset(); // Vide le sabot

        // Remplissage manuel : Boucle sur le nombre de Decks
        for (int i = 0; i < this.numberOfDecks; i++) {
            // Boucle implicite pour les 4 couleurs (Carreau, Coeur, Pique, Trèfle)
            // On ajoute 4 fois chaque rang de 1 à 13
            for (int k = 0; k < 4; k++) {
                for (int rank = 1; rank <= 13; rank++) {
                    this.cards.addCard(new Card(rank));
                }
            }
        }
        this.cards.shuffleCards();
    }

    /**
     * Action : Retire la carte du dessus du sabot.
     * @return La carte tirée.
     */
    public Card drawCard() {
        // Pas de vérification isEmpty() possible, on tire et si c'est null tant pis
        // (la logique du jeu doit gérer le reset avant que ça n'arrive)
        return this.cards.removeCard();
    }

} // end class Shoe
