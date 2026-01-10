import java.util.Random;

/**
 * Structure de données stockant une suite de cartes.
 * Sert de base pour les mains (Hand) et le sabot (Shoe).
 */
public class CardSequence {

    protected Card[] cards;   // Tableau de cartes
    protected int nbCards;    // Nombre effectif de cartes

    /**
     * Constructeur simple (utilisé par Hand nettoyé).
     * @param capacity Taille maximale du tableau.
     */
    public CardSequence(int capacity) {
        this.cards = new Card[capacity];
        this.nbCards = 0;
    }

    /**
     * Constructeur de compatibilité (utilisé par Shoe de Tiphaine).
     * @param capacity Taille maximale.
     * @param isHand Inutilisé ici mais requis par le code de Shoe.
     */
    public CardSequence(int capacity, boolean isHand) {
        this(capacity);
    }

    /**
     * Action : Ajoute une carte à la suite.
     */
    public void addCard(Card card) {
        if (this.nbCards < this.cards.length) {
            this.cards[this.nbCards] = card;
            this.nbCards++;
        }
    }

    /**
     * Action : Retire une carte à un index donné.
     * (Utilisé par Shoe si on adapte, ou par Hand).
     */
    public void removeCard(int index) {
        if (index < 0 || index >= this.nbCards) {
            return;
        }
        for (int i = index; i < this.nbCards - 1; i++) {
            this.cards[i] = this.cards[i + 1];
        }
        this.cards[this.nbCards - 1] = null;
        this.nbCards--;
    }

    /**
     * Action : Retire et renvoie la dernière carte (utilisé par Shoe).
     */
    public Card removeCard() {
        if (this.nbCards == 0) return null;

        int lastIndex = this.nbCards - 1;
        Card c = this.cards[lastIndex];

        // On met à null pour le GC, pas besoin de décaler car c'est la fin
        this.cards[lastIndex] = null;
        this.nbCards--;

        return c;
    }

    /**
     * Action : Vide entièrement la séquence.
     */
    public void clear() {
        for (int i = 0; i < this.nbCards; i++) {
            this.cards[i] = null;
        }
        this.nbCards = 0;
    }

    /**
     * Action : Réinitialise la séquence (vide tout).
     */
    public void reset() {
        this.clear();
    }

    /**
     * @return Vrai si la séquence est vide.
     */
    public boolean isEmpty() {
        return this.nbCards == 0;
    }

    public int getCount() {
        return this.nbCards;
    }

    /**
     * Action : Mélange les cartes présentes.
     */
    public void shuffle() {
        Random rand = new Random();
        for (int i = this.nbCards - 1; i > 0; i--) {
            int j = rand.nextInt(i + 1);
            Card temp = this.cards[i];
            this.cards[i] = this.cards[j];
            this.cards[j] = temp;
        }
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < this.nbCards; i++) {
            if (this.cards[i] != null) {
                sb.append(this.cards[i].toString()).append(" ");
            }
        }
        return sb.toString();
    }
}
