/**
 * Classe Contrôleur qui orchestre le déroulement d'une session de Blackjack.
 * Gère les phases de jeu (mises, distribution, tours, résultats) et la simulation.
 */
public class BlackjackGame {

    private Player[] players;       // Tableau des joueurs
    private Dealer dealer;          // Le croupier
    private int nbActive;           // Nombre de joueurs encore en jeu
    private boolean displayRounds;  // Mode interactif (true) ou simulation (false)
    private UserInterface ui;
    private double coefBlackjack;   // Multiplicateur en cas de Blackjack

    // Variables pour les statistiques de simulation
    private double initialBalance;
    private double currentBalance;
    private int nbRounds;
    private int nbWinningRounds;

    /**
     * Initialise une nouvelle session de jeu.
     */
    public BlackjackGame(Player[] players, Dealer dealer, boolean displayRounds, UserInterface ui, double coefBlackjack, double initialBalance) {
        this.players = players;
        this.dealer = dealer;
        this.displayRounds = displayRounds;
        this.ui = ui;
        this.coefBlackjack = coefBlackjack;
        this.initialBalance = initialBalance;

        this.nbActive = 0;
        for (Player p : players) {
            if (p.active()) {
                this.nbActive++;
            }
        }

        this.nbRounds = 0;
        this.nbWinningRounds = 0;
        this.currentBalance = initialBalance;
    }

    /**
     * Réinitialise les mains pour un nouveau tour.
     */
    public void reset() {
        for (Player p : this.players) {
            if (p.active()) {
                p.reset();
            }
        }
        this.dealer.reset();
    }

    /**
     * Demande les mises aux joueurs actifs.
     */
    public void collectBets() {
        for (Player p : this.players) {
            if (p.active()) {
                boolean isEliminated = p.eliminatedWhenCollectingBet();
                if (isEliminated) {
                    this.nbActive--;
                }
            }
        }
    }

    /**
     * Distribue les deux premières cartes (classique).
     * @return La carte visible du croupier.
     */
    public Card dealInitialCards() {
        // 1ère carte pour les joueurs
        for (Player p : this.players) {
            if (p.active()) {
                p.takeCard(this.dealer.drawCard());
            }
        }

        // 1ère carte pour le croupier (visible)
        Card upCard = this.dealer.drawCard();
        this.dealer.takeCard(upCard);

        // 2ème carte pour les joueurs
        for (Player p : this.players) {
            if (p.active()) {
                p.takeCard(this.dealer.drawCard());
            }
        }

        // 2ème carte pour le croupier (cachée)
        this.dealer.takeCard(this.dealer.drawCard());

        return upCard;
    }

    public void displayAllVisibleCards(Card upCard) {
        this.ui.displayDealerUpCard(upCard);
        for (Player p : this.players) {
            if (p.active()) {
                this.ui.displayPlayerStatus(p, false);
            }
        }
        this.ui.displayMessage("\n");
    }

    /**
     * Gère les tours de parole.
     */
    public void playTurns(int upCardMinValue) {
        // Tour des joueurs
        for (Player p : this.players) {
            if (p.active()) {
                this.ui.displayMessage("\n--- Tour du Joueur " + p.playerToString(false).split(" ")[1] + " ---");
                p.playTurn(this.dealer, upCardMinValue);
            }
        }

        // Tour du croupier
        this.ui.displayMessage("\n--- Tour du Croupier ---");
        this.dealer.playTurn();
    }

    /**
     * Calcule les gains et met à jour les soldes.
     */
    public double processAndDisplayResults() {
        double lastBalance = 0.0;
        for (Player p : this.players) {
            if (p.active()) {
                lastBalance = p.processAndDisplayResult(this.dealer, this.coefBlackjack);
            }
        }

        // Mise à jour simplifiée des stats (on considère le dernier joueur comme référence pour la simu)
        if (lastBalance > this.currentBalance) {
            this.nbWinningRounds++;
        }
        this.currentBalance = lastBalance;

        return lastBalance;
    }

    /**
     * Vérifie si le jeu doit continuer.
     */
    public boolean endOfRound(double balance) {
        if (this.nbActive == 0) {
            this.ui.displayMessage("Plus aucun joueur actif. Fin de la partie.");
            return false;
        }

        if (!this.displayRounds) {
            return roundsSimulation(balance);
        }

        return this.ui.readBoolean("Voulez-vous jouer une nouvelle manche");
    }

    public static double round2digits(double x) {
        return ((double) Math.round(x * 100)) / 100;
    }

    /**
     * Logique d'arrêt pour la simulation IA.
     */
    public boolean roundsSimulation(double balance) {
        this.nbRounds++;

        // Conditions d'arrêt du sujet IA
        if (balance <= 0) {
            System.out.println("SIMULATION TERMINÉE : Ruine après " + this.nbRounds + " parties.");
            return false;
        }

        if (balance >= this.initialBalance * 2) {
            System.out.println("SIMULATION TERMINÉE : Objectif atteint en " + this.nbRounds + " parties !");
            return false;
        }

        if (this.nbRounds >= 10000) {
            System.out.println("SIMULATION TERMINÉE : Limite de 10 000 parties atteinte. Solde : " + balance);
            return false;
        }

        return true;
    }

    /**
     * Déroulement d'une partie complète.
     */
    public boolean playRound() {
        this.reset();

        if (this.displayRounds) {
            this.ui.displayMessage("\n--- Nouvelle partie ---\n");
            this.ui.displayMessage("Collecte des mises...");
        }

        this.collectBets();

        if (this.nbActive == 0) {
            this.ui.displayMessage("Aucun joueur actif.");
            return false;
        }

        if (this.displayRounds) {
            this.ui.displayMessage("Distribution des cartes...");
        }

        Card upCard = this.dealInitialCards();

        // Sécurité critique (Sabot vide)
        if (upCard == null) {
            return false;
        }

        this.displayAllVisibleCards(upCard);

        if (this.displayRounds) {
            this.ui.displayMessage("Tours de jeu...");
        }

        this.playTurns(upCard.minValue());

        this.ui.displayMessage("\n--> Résultats <--");
        double balance = this.processAndDisplayResults();

        return this.endOfRound(balance);
    }

    public void play() {
        this.ui.displayMessage("\n    DÉBUT DU JEU");
        while (this.playRound()) {
            if (this.displayRounds) {
                this.ui.displayMessage("\n    PARTIE SUIVANTE");
            }
        }
    }

    // Accesseurs pour les stats si besoin externe
    public double getCurrentBalance() { return this.currentBalance; }
    public int getNbRounds() { return this.nbRounds; }
    public int getNbWinningRounds() { return this.nbWinningRounds; }

} // end class BlackjackGame
