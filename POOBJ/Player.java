/**
 * Représente un joueur de Blackjack, qu'il soit humain ou contrôlé par l'IA.
 * Gère le solde, la mise, la main de cartes et les décisions stratégiques.
 */
public class Player {

    private int num;                  // Identifiant unique du joueur
    private boolean active = true;    // Indique si le joueur est toujours dans le jeu
    private boolean human;            // true si le joueur est humain, false si c'est une IA
    private double balance;           // Solde courant du joueur en Euros
    private UserInterface ui;         // Lien vers l'interface utilisateur

    private double bet;               // Mise engagée pour le tour actuel
    private Hand hand = new Hand(20); // Main du joueur (capacité max de 20 cartes)

    // Indicateurs d'état pour le tour en cours
    private boolean hasBlackjack;
    private boolean doubleBet;
    private boolean insurance;
    private boolean surrender;
    private IA strategy;              // Instance de l'IA pour les décisions automatiques

    /**
     * Constructeur du joueur.
     * @param num Numéro d'ordre du joueur.
     * @param human Nature du joueur.
     * @param balance Capital de départ.
     * @param ui Interface de communication.
     */
    public Player(int num, boolean human, double balance, UserInterface ui) {
        this.num = num;
        this.human = human;
        this.balance = balance;
        this.ui = ui;
        this.reset();
    }

    /**
     * Action : Réinitialisation avant une nouvelle partie.
     */
    public void reset() {
        this.hand.reset();
        this.hasBlackjack = false;
        this.doubleBet = false;
        this.insurance = false;
        this.surrender = false;
    }

    /**
     * Fonction pour l'affichage du score.
     * Affiche les deux scores si l'As peut valoir 1 ou 11 et que le tour n'est pas fini.
     */
    public boolean displayMinScore(boolean isFinalScore) {
        return (this.minScore() != this.bestScore())
            && !isFinalScore
            && !this.doubleBet
            && (this.bestScore() < 21);
    }

    /**
     * Formate le score pour l'affichage.
     */
    public String scoreToString(boolean isFinalScore) {
        if (displayMinScore(isFinalScore)) {
            return "Tu as " + this.minScore() + " ou " + this.bestScore() + " points.";
        } else {
            return "Tu as " + this.bestScore() + " points.";
        }
    }

    /**
     * @return État complet du joueur pour l'affichage.
     */
    public String playerToString(boolean isFinalScore) {
        String type = this.human ? "Humain" : "IA";
        return "Joueur " + this.num + " (" + type + ") - Solde: " + this.balance + "€ - Mise: " + this.bet + "€\n" +
            this.hand.cardsAsString() + "\n" +
            this.scoreToString(isFinalScore);
    }

    // --- Accesseurs de score basés sur la classe Hand ---
    public int minScore() {
        return this.hand.minScore();
    }
    public boolean hasAnAce() {
        return this.hand.hasAnAce();
    }
    public int bestScore() {
        return this.hand.bestScore();
    }

    public boolean active() {
        return this.active;
    }

    public void takeCard(Card card) {
        this.hand.addCard(card);
    }

    public void eliminate() {
        this.active = false;
    }

    /**
     * Demande la mise initiale au joueur.
     */
    public boolean eliminatedWhenCollectingBet() {
        double iaBet = 0.0;
        if (!this.human) {
            iaBet = 1.0;
            if (this.balance < iaBet) iaBet = this.balance;
        }

        this.bet = this.ui.askForBet(this.human, this.num, this.balance, iaBet);

        if (this.bet == 0) {
            this.eliminate();
            return true;
        }

        this.balance -= this.bet;
        return false;
    }

    /**
     * Propose au joueur de doubler sa mise.
     */
    public void chooseDoubleBet() {
        if (this.balance >= this.bet) {
            boolean choice;
            if (this.human) {
                choice = this.ui.askForDoubleBet(true, false);
            } else {
                boolean iaChoice = this.strategy.chooseDoubleBet(this.minScore(), this.hasAnAce(), this.bestScore());
                choice = this.ui.askForDoubleBet(false, iaChoice);
            }

            if (choice) {
                this.balance -= this.bet;
                this.bet *= 2;
                this.doubleBet = true;
            }
        }
    }

    /**
     * Gère l'option d'assurance.
     */
    public void chooseInsurance() {
        double insuranceCost = this.bet / 2.0;
        if (this.balance >= insuranceCost) {
            boolean choice;
            if (this.human) {
                choice = this.ui.askForInsurance(true, insuranceCost, false);
            } else {
                boolean iaChoice = this.strategy.chooseInsurance();
                choice = this.ui.askForInsurance(false, insuranceCost, iaChoice);
            }

            if (choice) {
                this.balance -= insuranceCost;
                this.insurance = true;
            }
        }
    }

    /**
     * Demande au joueur s'il souhaite abandonner le tour.
     */
    public void chooseToSurrender() {
        boolean choice;
        if (this.human) {
            choice = this.ui.askForSurrender(true, this.bet, false);
        } else {
            boolean iaChoice = this.strategy.chooseToSurrender(this.minScore(), this.hasAnAce(), this.bestScore());
            choice = this.ui.askForSurrender(false, this.bet, iaChoice);
        }

        if (choice) {
            this.surrender = true;
        }
    }

    /**
     * Gère la phase de pioche (Hit or Stand).
     */
    public void playDrawingPhase(Dealer dealer) {
        boolean draw = true;

        // Si double mise, on tire une seule carte et on s'arrête
        if (this.doubleBet) {
            Card newCard = dealer.drawCard();
            this.takeCard(newCard);
            this.ui.displayCardDrawnAndScorePlayer(newCard, this.scoreToString(true));
            draw = false;
        } else if (this.bestScore() >= 21) {
            draw = false;
        } else {
            // Demande initiale
            if (this.human) {
                draw = this.ui.askForHitOrStand(true, false);
            } else {
                boolean iaChoice = this.strategy.chooseToDraw(this.minScore(), this.hasAnAce(), this.bestScore());
                draw = this.ui.askForHitOrStand(false, iaChoice);
            }
        }

        // Boucle de pioche
        while (draw) {
            Card newCard = dealer.drawCard();
            this.takeCard(newCard);
            this.ui.displayCardDrawnAndScorePlayer(newCard, this.scoreToString(false));

            if (this.bestScore() >= 21) {
                draw = false;
            } else {
                if (this.human) {
                    draw = this.ui.askForHitOrStand(true, false);
                } else {
                    boolean iaChoice = this.strategy.chooseToDraw(this.minScore(), this.hasAnAce(), this.bestScore());
                    draw = this.ui.askForHitOrStand(false, iaChoice);
                }
            }
        }

        if (this.bestScore() > 21) {
            this.ui.displayMessage("Tu as dépassé 21 points !");
        } else {
            this.ui.displayMessage("Tu as finalement " + this.bestScore() + " points.");
        }
    }

    /**
     * Orchestre le tour complet du joueur.
     */
    public void playTurn(Dealer dealer, int upCardMinValue) {
        // Initialisation de l'IA si nécessaire
        if (!this.human) {
            this.strategy = new IA(upCardMinValue);
            IA.computeIAarrays();
        }

        // Vérification Blackjack
        if (this.bestScore() == 21) {
            this.hasBlackjack = true;
            this.ui.displayMessage("Blackjack !");
            return;
        }

        // Assurance (si croupier a un As)
        if (upCardMinValue == 1) {
            this.chooseInsurance();
        }

        // Doubler
        if (!this.surrender && this.balance >= this.bet) {
            this.chooseDoubleBet();
        }

        // Abandonner
        if (!this.doubleBet && !this.surrender) {
            this.chooseToSurrender();
        }

        // Piocher
        if (!this.surrender && !this.hasBlackjack) {
            this.playDrawingPhase(dealer);
        }
    }

    /**
     * Calcule le gain brut.
     */
    public double calculateGain(Dealer dealer, double coefBlackjack) {
        if (this.surrender) {
            return this.bet / 2.0;
        }
        if (this.bestScore() > 21) {
            return 0.0;
        }
        if (this.hasBlackjack) {
            if (dealer.hasBlackjack()) {
                return this.bet; // Égalité BJ vs BJ
            } else {
                return this.bet * coefBlackjack; // Victoire BJ
            }
        }
        if (dealer.hasBlackjack()) {
            return 0.0; // Défaite contre BJ
        }
        if (dealer.bestScore() > 21) {
            return this.bet * 2.0; // Croupier saute
        }
        if (this.bestScore() > dealer.bestScore()) {
            return this.bet * 2.0; // Victoire aux points
        } else if (this.bestScore() == dealer.bestScore()) {
            return this.bet; // Égalité
        }
        return 0.0; // Défaite
    }

    public double calculateGainInsur(boolean dealerHasBlackjack) {
        if (this.insurance && dealerHasBlackjack) {
            return (this.bet / 2.0) * 3.0; // Gain assurance
        }
        return 0.0;
    }

    public double processAndDisplayResult(Dealer dealer, double coefBlackjack) {
        double turnGain = this.calculateGain(dealer, coefBlackjack);
        double insurGain = this.calculateGainInsur(dealer.hasBlackjack());

        double totalGain = turnGain + insurGain;
        this.balance += totalGain;

        this.ui.displayPlayerResult(turnGain, insurGain, this.balance, this.bet, this.insurance);

        if (this.balance <= 0) {
            this.eliminate();
        }

        return this.balance;
    }
}
