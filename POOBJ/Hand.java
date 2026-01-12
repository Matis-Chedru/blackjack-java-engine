/**
 * Représente la main d'un joueur ou du croupier.
 */
public class Hand {

    private CardSequence cards;
    private int minScore;
    private boolean hasAnAce;
    private int bestScore;

    public Hand(int nbCardsMax) {
        this.cards = new CardSequence(nbCardsMax, true); // true = c'est une main
        this.reset();
    }

    public void reset() {
        this.cards.reset(); // CardSequence.reset(true) met nbCards à 0
        this.minScore = 0;
        this.hasAnAce = false;
        this.bestScore = 0;
    }

    public void addCard(Card c) {
        this.cards.addCard(c);
        this.updateScores();
    }

    private void updateScores() {
        this.minScore = 0;
        this.hasAnAce = false;
        this.bestScore = 0;
        int count = this.cards.getCount();

        for (int i = 0; i < count; i++) {
            Card c = this.cards.getCard(i);

             // CORRECTION : On retire le check !c.isHidden() car isHidden n'existe plus dans Card
             // On vérifie juste que la carte existe (non null)
            if (c != null) {
                this.minScore += c.minValue();
                if (c.isAnAce()) {
                    this.hasAnAce = true;
                }
                this.bestScore += c.minValue();
            }
        }

        if (this.hasAnAce && this.minScore + 10 <= 21) {
            this.bestScore += 10;
        } else {
            this.bestScore = this.minScore;
        }
    }

    public int minScore() { return this.minScore; }
    public boolean hasAnAce() { return this.hasAnAce; }
    public int bestScore() { return this.bestScore; }

    public String cardsAsString() {
        return this.cards.toString();
    }

    public String toString() {
        return cardsAsString() + " (Score: " + bestScore + ")";
    }
}
