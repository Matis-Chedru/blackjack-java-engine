/**
 * Représente le Croupier (la banque) du jeu.
 * Le Croupier suit des règles de jeu automatiques et rigides :
 * il doit tirer des cartes tant qu'il n'a pas atteint un score de 17.
 */
public class Dealer {

    private Shoe shoe;            // Le sabot contenant les paquets de cartes
    private UserInterface ui;     // L'interface pour afficher les actions du croupier

    private Hand hand;            // La main courante du croupier
    private boolean hasBlackjack; // Indicateur de Blackjack (21 points avec les 2 premières cartes)

    /**
     * Constructeur du Croupier.
     * @param shoe Le sabot de cartes à utiliser pour la partie.
     * @param ui L'interface utilisateur pour les affichages.
     */
    public Dealer(Shoe shoe, UserInterface ui) {
        this.shoe = shoe;
        this.ui = ui;
        this.hand = new Hand(20);
        this.hasBlackjack = false;
    }

    /**
     * Action : Réinitialise l'état du croupier avant de commencer une nouvelle partie.
     * Vide la main, mélange le sabot et remet le flag Blackjack à faux.
     */
    public void reset() {
        this.hand.reset();
        this.shoe.reset(); // Ajout crucial : mélange le sabot comme demandé par DealerBASE
        this.hasBlackjack = false;
    }

    /**
     * @return Une représentation textuelle de la main et du score du croupier.
     */
    public String toString() {
        return "Croupier : " + this.hand.cardsAsString() + " (Score: " + this.bestScore() + ")";
    }

    /**
     * @return Vrai si le croupier possède un Blackjack, faux sinon.
     */
    public boolean hasBlackjack() {
        return this.hasBlackjack;
    }

    /**
     * @return Le meilleur score possible de la main du croupier (gestion de l'As).
     */
    public int bestScore() {
        return this.hand.bestScore();
    }

    /**
     * Action : Pioche la carte suivante directement depuis le sabot.
     * @return La carte piochée.
     */
    public Card drawCard() {
        return this.shoe.drawCard();
    }

    /**
     * Action : Ajoute physiquement une carte dans la main du Croupier.
     * @param card La carte à ajouter.
     */
    public void takeCard(Card card) {
        this.hand.addCard(card);
    }

    /**
     * Action : Phase de pioche automatique du croupier.
     * La règle est stricte : tant que le score est inférieur à 17, le croupier tire.
     */
    public void playDrawingPhase(){
        while (this.hand.bestScore() < 17 && this.hand.bestScore() != 0) {
            Card newCard = this.drawCard();
            this.takeCard(newCard);
            this.ui.displayCardDrawnAndScoreDealer(newCard, this.hand.bestScore());
        }
    }

    /**
     * Action : Gère l'intégralité du tour du croupier.
     * 1. Révèle sa main complète (incluant la carte cachée).
     * 2. Vérifie s'il y a un Blackjack immédiat.
     * 3. Sinon, lance la phase de pioche du dealer.
     */
    public void playTurn(){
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

} // end class Dealer
