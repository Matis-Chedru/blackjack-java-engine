import java.util.Random;

/**
 * Structure de données stockant une suite de cartes.
 * Sert de base pour les mains (Hand) et le sabot (Shoe).
 */
public class CardSequence {

    protected Card[] cards;
    protected int nbCards;

    public static Random random = new Random();

    public CardSequence(int capacity) {
        this.cards = new Card[capacity];
        this.nbCards = 0;
    }

    CardSequence(int capacity, boolean isHand) {
        this(capacity);
    }

    public void addCard(Card card) {
        if (this.nbCards < this.cards.length) {
            this.cards[this.nbCards] = card;
            this.nbCards++;
        }
    }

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

    Card removeCard() {
        if (this.nbCards == 0) return null;

        int lastIndex = this.nbCards - 1;
        Card c = this.cards[lastIndex];

        this.cards[lastIndex] = null;
        this.nbCards--;

        return c;
    }

    public void clear() {
        for (int i = 0; i < this.nbCards; i++) {
            this.cards[i] = null;
        }
        this.nbCards = 0;
    }

    public void reset() {
        this.clear();
    }

    public boolean isEmpty() {
        return this.nbCards == 0;
    }

    public int getCount() {
        return this.nbCards;
    }

    Card getCard(int index) {
        if (index >= 0 && index < this.nbCards) {
            return this.cards[index];
        }
        return null;
    }

    public void shuffle() {
        for (int i = this.nbCards - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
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
