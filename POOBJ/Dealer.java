/**
 * Représente le Croupier (la banque) du jeu.
 * Le Croupier suit des règles strictes : il tire jusqu'à atteindre 17.
 */
public class Dealer {

    private Shoe shoe;
    private UserInterface ui;
    private Hand hand;
    private boolean hasBlackjack;

    /**
     * Constructeur du Croupier.
     * @param shoe Le sabot de cartes.
     * @param ui L'interface utilisateur.
     */
    public Dealer(Shoe shoe, UserInterface ui) {
        this.shoe = shoe;
        this.ui = ui;
        this.hand = new Hand(20); // Capacité suffisante pour une main
        this.hasBlackjack = false;
    }

    /**
     * Réinitialise le croupier pour une nouvelle partie.
     */
    public void reset() {
        this.hand.reset();
        this.hasBlackjack = false;
    }

    public String toString() {
        return "Croupier : " + this.hand.cardsAsString() + " (Score: " + this.bestScore() + ")";
    }

    public boolean hasBlackjack() {
        return this.hasBlackjack;
    }

    public int bestScore() {
        return this.hand.bestScore();
    }

    /**
     * Pioche une carte dans le sabot.
     */
    public Card drawCard() {
        return this.shoe.drawCard();
    }

    /**
     * Ajoute une carte à la main du croupier.
     */
    public void takeCard(Card card) {
        this.hand.addCard(card);
    }

    /**
     * Phase de pioche automatique : tire tant que score < 17.
     */
    public void playDrawingPhase() {
        while (this.hand.bestScore() < 17 && this.hand.bestScore() != 0) {
            Card newCard = this.drawCard();
            this.takeCard(newCard);
            this.ui.displayCardDrawnAndScoreDealer(newCard, this.hand.bestScore());
        }
    }

    /**
     * Gère le tour complet du croupier.
     */
    public void playTurn() {
        this.ui.displayHandAndScoreDealer(this);
        this.ui.displayMessage("Le croupier retourne sa carte cachée.\nIl a " + this.hand.bestScore() + " points.");

        // Vérification immédiate du Blackjack
        if (this.hand.bestScore() == 21 && this.hand.minScore() == 11) {
            this.hasBlackjack = true;
            this.ui.displayMessage("Le croupier a un Blackjack !");
            return;
        }

        // Si pas de Blackjack, on joue la phase de tirage si nécessaire
        if (this.hand.bestScore() < 17 || this.hand.bestScore() == 0) {
            this.playDrawingPhase();
        }

        // Bilan du tour
        if (this.hand.bestScore() > 21 || this.hand.bestScore() == 0) {
            this.ui.displayMessage("Le croupier a dépassé 21 !");
        } else {
            this.ui.displayMessage("Le croupier s'arrête à " + this.hand.bestScore() + " points.");
        }
    }
}
