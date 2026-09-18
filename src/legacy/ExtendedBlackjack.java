import java.io.PrintStream;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;

public class ExtendedBlackjack {

    public static Scanner input = new Scanner(System.in).useLocale(Locale.US);
    public static PrintStream output = System.out;
    public static Random random = new Random();

    public static void main(String[] args) {
        // Point d'entrée : on demande juste le nombre de joueurs et de paquets puis on lance.
        int nbJoueurs = askNbJoueurs();
        int nbPaquets = askNbPaquets();
        playGame(nbJoueurs, nbPaquets);
    }

    // Demande à l'utilisateur un nombre de joueurs correct.
    public static int askNbJoueurs() {
        int nbJ;
        do {
            output.print("Donner le nombre de joueurs (entre 1 et 6) : ");
            nbJ = input.nextInt();
            if (nbJ < 1 || nbJ > 6) {
                output.println("Réponse incorrecte !");
            }
        } while (nbJ < 1 || nbJ > 6);
        return nbJ;
    }

    // Même logique mais pour le nombre de paquets utilisés.
    public static int askNbPaquets() {
        int nbP;
        do {
            output.print("Donner le nombre de paquets de 52 cartes utilisés (entre 1 et 8) : ");
            nbP = input.nextInt();
            if (nbP < 1 || nbP > 8) {
                output.println("Réponse incorrecte !");
            }
        } while (nbP < 1 || nbP > 8);
        return nbP;
    }

    // Gère toute la session : soldes, sabot, et enchaînement des manches.
    public static double[][] playGame(int nbJoueurs, int nbPaquets) {

        double[][] soldes = new double[2][nbJoueurs];
        double[] cagnotteActuelles = new double[nbJoueurs];
        boolean[] participantsActifs = new boolean[nbJoueurs];

        // On prépare le sabot complet.
        int[] sabot = generateCards(nbPaquets);

        // On demande la mise de départ de chaque joueur.
        for (int i = 0; i < nbJoueurs; i++) {
            double somme;
            do {
                output.print(
                        "Donner la somme en Euros que possède le joueur " + (i + 1) + " (entre 1.0 et 1000000.0) : ");
                somme = input.nextDouble();
                if (somme < 1.0 || somme > 1000000.0) {
                    output.println("Réponse incorrecte !");
                }
            } while (somme < 1.0 || somme > 1000000.0);

            soldes[0][i] = somme;
            cagnotteActuelles[i] = somme;
            participantsActifs[i] = true;
        }

        // On boucle les manches tant qu'il reste des joueurs.
        boolean partieEnCours = true;
        int numeroPartie = 1;

        while (partieEnCours) {
            output.println();
            if (numeroPartie == 1) {
                output.println("    PREMIÈRE PARTIE");
            } else {
                output.println("    NOUVELLE PARTIE ?");
            }
            output.println();

            partieEnCours = playRound(participantsActifs, cagnotteActuelles, sabot);
            numeroPartie++;
        }

        output.println("Et le combat cessa faute de combattants.");

        for (int i = 0; i < nbJoueurs; i++) {
            soldes[1][i] = cagnotteActuelles[i];
        }
        return soldes;
    }

    // Une seule manche : mises, distribution et déroulement.
    public static boolean playRound(boolean[] active, double[] money, int[] deck) {

        double[] bets = new double[active.length];

        collectBets(active, money, bets);

        if (!playersRemain(active)) {
            return false;
        }

        // Nouveau mélange.
        shuffleCards(deck);

        // Mains des joueurs + croupier (avec case 0 = nombre de cartes).
        int[][] playerHands = new int[active.length][12];
        int[] dealerHand = new int[12];

        boolean[] insurance = new boolean[active.length];
        dealInitialCards(active, playerHands, dealerHand, deck);

        displayGameInit(active, money, bets, playerHands, dealerHand[1]);

        // --- PHASE 3 : TIRAGE ---
        int[] playerScores = new int[active.length];
        int dealerScore = playTurn(active, money, bets, playerHands, dealerHand, playerScores, deck, insurance);

        // --- PHASE 4 : PAIEMENT ---
        output.println();
        output.println("--> Résultats de la partie <--");
        output.println();

        // Affiche le score du croupier
        if (dealerScore == 0) {
            output.println("Le croupier a dépassé 21 points.");
        } else {
            output.println("Le croupier a " + dealerScore + " points.");
        }
        output.println();

        // Calcule et affiche les résultats pour chaque joueur
        for (int i = 0; i < active.length; i++) {
            if (active[i]) {
                double pMoneyInitial = money[i]; // Solde après la mise
                double pBet = bets[i];
                int pScore = playerScores[i];

                // On calcule le nouveau solde
                double pNewMoney = playerNewMoney(pMoneyInitial, pBet, pScore, dealerScore, insurance[i]);
                money[i] = pNewMoney; // Mise à jour du vrai solde

                // On affiche le résultat
                displayPlayerResult(i, pMoneyInitial, pBet, playerHands[i], pScore, dealerScore, pNewMoney, insurance[i]);
            }
        }

        // On continue de jouer tant qu'il reste des joueurs
        return playersRemain(active);
    }

    // On demande à chaque joueur combien il mise.
    public static void collectBets(boolean[] playerIsActive, double[] playerMoney, double[] playerBet) {

        output.println("Choix des mises ");
        output.println();
        output.println("Pour arrêter de jouer, choisir la mise 0, cet arrêt sera définitif.");
        output.println("Sinon, choisir une mise positive.");
        output.println();

        for (int i = 0; i < playerIsActive.length; i++) {
            if (playerIsActive[i]) {
                double mise;
                do {
                    output.print(
                            "Joueur " + (i + 1) + ", donne ta mise en Euros (entre 0.0 et " + playerMoney[i] + ") : ");
                    mise = input.nextDouble();

                    if (mise < 0.0 || mise > playerMoney[i]) {
                        output.println("Réponse incorrecte !");
                    }
                } while (mise < 0.0 || mise > playerMoney[i]);

                playerBet[i] = mise;

                if (mise == 0.0) {
                    playerIsActive[i] = false;
                }

                playerMoney[i] -= mise;
            }
        }
    }

    public static boolean playersRemain(boolean[] playerIsActive) {
        for (boolean b : playerIsActive) {
            if (b) return true;
        }
        return false;
    }

    // Renvoie combien de cartes sont dans une main.
    public static int cardsNumber(int[] T) {
        return T[0];
    }

    // Génère le sabot complet (1 à 13 répété selon le nombre de paquets).
    public static int[] generateCards(int n) {
        int nbCartesTotal = n * 52;
        int[] sabot = new int[nbCartesTotal + 1];
        sabot[0] = nbCartesTotal;
        int index = 1;

        for (int p = 0; p < n; p++) {
            for (int s = 0; s < 4; s++) {
                for (int v = 1; v <= 13; v++) {
                    sabot[index] = v;
                    index++;
                }
            }
        }
        return sabot;
    }

    // Mélange simple basé sur des échanges aléatoires.
    public static void shuffleCards(int[] deck) {
        for (int i = 1; i <= deck[0]; i++) {
            int j = random.nextInt(deck[0]) + 1;
            int tmp = deck[i];
            deck[i] = deck[j];
            deck[j] = tmp;
        }
    }

    // Pioche une carte et la place dans la main.
    public static int drawCard(int[] deck, int[] hand) {
        int carte = deck[deck[0]];
        deck[0]--;
        hand[0]++;
        hand[hand[0]] = carte;
        return carte;
    }

    // Affiche la situation initiale des joueurs et du croupier.
    public static void displayGameInit(boolean[] playerIsActive, double[] playerMoney, double[] playerBet, int[][] playerHand, int dealerVisibleCard) {
        for (int i = 0; i < playerIsActive.length; i++) {
            if (playerIsActive[i]) {
                output.println("Joueur " + (i + 1) + " : solde = " + playerMoney[i] + " € / mise = " + playerBet[i] + " € / cartes : " + cardName(playerHand[i][1]) + " et " + cardName(playerHand[i][2]));
            }
        }
        output.println("Le croupier a les cartes " + cardName(dealerVisibleCard) + " et ? .");
    }

    // Distribution standard : une carte chaque joueur, une au croupier, puis on recommence.
    public static void dealInitialCards(boolean[] playerIsActive, int[][] playerHand, int[] dealerHand, int[] deck) {
        for (int i = 0; i < playerIsActive.length; i++) {
            if (playerIsActive[i]) drawCard(deck, playerHand[i]);
        }
        drawCard(deck, dealerHand);

        for (int i = 0; i < playerIsActive.length; i++) {
            if (playerIsActive[i]) drawCard(deck, playerHand[i]);
        }
        drawCard(deck, dealerHand);
    }

    // Retourne le nom d'une carte selon sa valeur.
    public static String cardName(int carte) {
        String[] names = { "as", "2", "3", "4", "5", "6", "7", "8", "9", "10", "valet", "dame", "roi" };
        return names[carte - 1];
    }

    // Calcule le nouveau solde du joueur après la manche.
    public static double playerNewMoney(double pMoney, double pBet, int pScore, int dealerScore, boolean pInsurance) {
        // Cas Blackjack (22)
        if (pScore == 22) {
            if (dealerScore == 22) {
                return pMoney + pBet; // Égalité
            } else {
                return pMoney + (pBet * 3.0); // Gain 3x
            }
        }
        if (pScore == -1) {
            return pMoney; // Mise perdue
        }
        if (dealerScore == 0) {
            return pMoney + (pBet * 2.5); // Gain 2.5x
        }

        // Comparaison des scores
        if (pScore > dealerScore) {
            return pMoney + (pBet * 2.5); // Gain 2.5x
        } else if (pScore == dealerScore) {
            return pMoney + pBet; // Égalité
        } else if (pScore < dealerScore && dealerScore == 22 && pInsurance == true) {
            return pMoney + (pBet / 2.0); //en cas d'assurance + black Jack du croupier
        } else {
            return pMoney; // Perdu
        }
    }

    // Gère le tour de jeu du croupier
    public static int dealerPlayTurn(int[] dealerHand, int[] deck) {
        announceDealerTurn();
        displayDealerGameState(dealerHand);
        int minScore = initialMinScore(dealerHand);
        int bestScore = initialBestScore(dealerHand);
        boolean hasAnAce = initialHasAnAce(dealerHand);
        if (bestScore == 21 && dealerHand[0] == 2) {
            return 22;
        } else {
            displayNewCardAndPoints(0, minScore, bestScore, false, false);
            return playDrawingPhase(dealerHand, minScore, hasAnAce, bestScore, false, deck, false);
        }
    }

    // Gère le tour de jeu du joueur i+1
    public static int playerPlayTurn(int i, double[] money, double[] bet, int[] pHand, int[] deck, boolean[] insurance, boolean dealerHasAnAce) {
        double pMoney = money[i];
        double pBet = bet[i];

        announcePlayerTurn(i+1);
        displayPlayerGameState(pMoney, pBet, pHand, insurance[i]);

        int minScore = 0;
        boolean hasAnAce = false;
        for(int k=1; k<=pHand[0]; k++) {
            minScore = updateMinScore(minScore, pHand[k]);
            hasAnAce = updateHasAnAce(hasAnAce, pHand[k]);
        }
        int bestScore = bestScore(minScore, hasAnAce);

        if (bestScore == 21 && pHand[0] == 2) {
            displayBlackJack();
            return 22;
        } else {
            boolean doubleBet = false;

            // 1. Double Mise
            if (pMoney >= pBet) {
                doubleBet = chooseDoubleBet(i, money, bet, pHand);
                if (doubleBet) {
                    money[i] -= bet[i];
                    pMoney = money[i];
                    bet[i] *= 2;
                    pBet = bet[i];
                    displayPlayerGameState(pMoney, pBet, pHand, insurance[i]);
                }
            } else {
                output.println("Tu n'as plus assez d'argent pour doubler ta mise.");
            }

            // 2. Assurance
            // Seulement si le croupier a un As ET qu'on n'a pas doublé
            if (dealerHasAnAce) {
                boolean wantsInsurance = chooseInsurance(i, money, bet[i], pHand);
                if (wantsInsurance) {
                    insurance[i] = true;
                    double insuranceCost = bet[i] / 4.0;
                    money[i] -= insuranceCost;
                    pMoney = money[i];
                    displayPlayerGameState(pMoney, pBet, pHand, insurance[i]);
                }
            }

            // 3. Abandon
            // Seulement si on n'a pas doublé
            if (!doubleBet) {
                boolean surrender = chooseSurrender(bet[i]);
                if (surrender) {
                    money[i] += bet[i] / 2.0;
                    return 0;
                }
            }
            displayNewCardAndPoints(0, minScore, bestScore, true, doubleBet);
            return playDrawingPhase(pHand, minScore, hasAnAce, bestScore, true, deck, doubleBet);
        }
    }

    // Gère le déroulement d'une partie (un tour de jeu)
    public static int playTurn(boolean[] playerIsActive, double[] money, double[] bet, int[][] playerHand, int[] dealerHand,int[] playerScore, int[] deck, boolean[] insurance){
        output.println("Faites vos jeux !");
        output.println();
        boolean dealerHasAnAce = (dealerHand[1] == 1);

        // 1. Tour des joueurs
        for (int i = 0; i < playerIsActive.length; i++) {
            if (playerIsActive[i]) {
                playerScore[i] = playerPlayTurn(i, money, bet, playerHand[i], deck, insurance, dealerHasAnAce);
            }
        }

        // 2. Tour du croupier
        int dealerScore = dealerPlayTurn(dealerHand, deck);
        return dealerScore;
    }

    public static void announcePlayerTurn(int playerIndex) {
        output.println("--> Tour du joueur " + playerIndex);
    }

    public static void announceDealerTurn() {
        output.println("--> Tour du croupier");
    }

    public static void displayDealerGameState(int[] pHand) {
        output.print("Le croupier a les cartes ");
        for (int i = 1; i <= pHand[0]; i++) {
            output.print(cardName(pHand[i]));
            if (i == 1 && pHand[0] >= 2) {
                output.print(" et ");
            } else if (i > 1 && i < pHand[0]) {
                output.print(", ");
            }
        }
        output.println();
    }

    public static void displayPlayerGameState(double pMoney, double pBet, int[] pHand, boolean pInsur) {
        output.print("solde = " + pMoney + " € / mise = " + pBet + " €");
        if (pInsur) {
            output.print(" / assurance = " + (pBet / 4.0) + " €");
        }
        output.print(" / cartes : ");
        for (int i = 1; i <= pHand[0]; i++) {
            output.print(cardName(pHand[i]));
            if (i == 1 && pHand[0] >= 2) {
                output.print(" et ");
            } else if (i > 1 && i < pHand[0]) {
                output.print(", ");
            }
        }
        output.println();
    }

    public static int initialMinScore(int[] pHand) {
        int score = 0;
        for (int i = 1; i <= pHand[0]; i++) {
            int carte = pHand[i];
            if (carte == 1) score += 1;
            else if (carte >= 10) score += 10;
            else score += carte;
        }
        return score;
    }

    public static int initialBestScore(int[] pHand) {
        int min = initialMinScore(pHand);
        boolean aAs = initialHasAnAce(pHand);
        if (aAs && min + 10 <= 21) return min + 10;
        return min;
    }

    public static boolean initialHasAnAce(int[] pHand) {
        for (int i = 1; i <= pHand[0]; i++) {
            if (pHand[i] == 1) return true;
        }
        return false ;
    }

    // Met à jour le minScore en ajoutant juste la nouvelle carte
    public static int updateMinScore(int minScore, int newCard) {
        if (newCard == 1) return minScore + 1;
        if (newCard >= 10) return minScore + 10;
        return minScore + newCard;
    }

    // Met à jour la présence d'un As
    public static boolean updateHasAnAce(boolean hasAnAce, int newCard) {
        return hasAnAce || (newCard == 1);
    }

    public static int bestScore(int minScore, boolean hasAnAce) {
        if (hasAnAce && minScore + 10 <= 21) {
            return minScore + 10;
        }
        return minScore;
    }

    public static void displayBlackJack() {
        output.println("Tu as un Black Jack.");
    }

    public static void displayNewCardAndPoints(int newCard, int minScore, int bestScore, boolean isPlayer, boolean doubleBet) {
        if (newCard != 0) {
            if (isPlayer) output.print("Tu as tiré un " + cardName(newCard) + ". ");
            else output.print("Le croupier a tiré un " + cardName(newCard) + ". ");
        }
        if (isPlayer) {
            if (minScore != bestScore) output.println("Tu as " + minScore + " ou " + bestScore + " points.");
            else output.println("Tu as " + bestScore + " points.");
        } else {
            output.println("Il a " + bestScore + " points.");
        }
    }

    // Gère la phase "oui/non" du joueur, ou le tirage du croupier.
    public static int playDrawingPhase(int[] hand, int minScore, boolean hasAnAce, int bestScore, boolean isPlayer, int[] deck, boolean  doubleBet) {

        if (isPlayer) {
            while (true) {
                output.print("Veux-tu tirer une carte [oui/non] ? ");
                String reponse = input.next();

                if (reponse.equals("oui")) {
                    int newCard = drawCard(deck, hand);

                    minScore = updateMinScore(minScore, newCard);
                    hasAnAce = updateHasAnAce(hasAnAce, newCard);
                    bestScore = bestScore(minScore, hasAnAce);

                    displayNewCardAndPoints(newCard, minScore, bestScore, true, false);

                    if (minScore > 21) {
                        output.println("Tu as dépassé 21 points !");
                        return -1;
                    }
                } else if (reponse.equals("non")) {
                    return bestScore;
                }
            }

        } else {
            // Tour du croupier
            int currentBestScore = bestScore;

            while (currentBestScore < 17) {
                int newCard = drawCard(deck, hand);

                minScore = updateMinScore(minScore, newCard);
                hasAnAce = updateHasAnAce(hasAnAce, newCard);
                currentBestScore = bestScore(minScore, hasAnAce);

                displayNewCardAndPoints(newCard, minScore, currentBestScore, false, false);
            }

            if (currentBestScore > 21) {
                output.println("Le croupier a dépassé 21 points !");
                return 0;
            } else {
                return currentBestScore;
            }
        }
    }

    // Affiche le résultat final du joueur.
    public static void displayPlayerResult(int i, double pMoney, double pBet, int[] pHand, int pScore, int dealerScore, double pNewMoney, boolean pInsurance) {

        output.println("Résultat du joueur " + (i + 1));
        double assu = 0.0;
        if (pInsurance == true) {
            assu = pBet / 4.0;
        }
        // Affiche les cartes
        output.print("solde = " + pMoney + " € / mise = " + pBet +  " € / assurance = "+ assu + " € / cartes : " + cardName(pHand[1]));
        for (int k = 2; k <= pHand[0]; k++) {
            output.print(", " + cardName(pHand[k]));
        }
        output.println();

        // Affiche le statut (score, BJ, bust)
        if (pScore == -1) {
            output.println("Tu as dépassé 21 points.");
        } else if (pScore == 22) {
            output.println("Tu as un Black Jack.");
        } else {
            output.println("Tu as " + pScore + " points.");
        }

        // Affiche le résultat (gain/perte/égalité)
        if (pNewMoney > (pMoney + pBet)) {
            if (pScore == 22) {
                output.println("Tu gagnes contre le croupier avec un Black Jack, tu récupères 3.0 fois ta mise, soit "
                        + (pBet * 3.0) + " €");
            } else {
                output.println(
                        "Tu gagnes contre le croupier, tu récupères 2.5 fois ta mise, soit " + (pBet * 2.5) + " €");
            }
        } else if (pScore == dealerScore) { // Égalité (Utilisation du score pour la précision)
            output.println("Tu es à égalité avec le croupier, tu récupères ta mise, soit " + pBet + " €");
        } else { // Perte
            output.println("Tu perds contre le croupier, tu ne récupères rien.");
        }
        if (pInsurance == true) {
            output.println("Tu t'es assuré contre un Black Jack du croupier.");
            if (dealerScore == 22) {
                output.println("Le croupier a fait un Black Jack, tu récupères 2 fois ta prime d'assurance, soit "+assu*2+ " €");
            }
        }

        output.println("Ton solde est de " + pNewMoney + " €");
        output.println();
    }

    public static void processAndDisplayResults(boolean[] playerIsActive, double[] money, double[] bet, int[][] playerHand, int[] playerScore, int dealerScore, boolean[] insurance) {

    }

    public static boolean chooseDoubleBet(int i, double[] money, double[] bet, int[] pHand) {
        if (money[i] < bet[i]) {
            output.println("Tu n'as plus assez d'argent pour doubler ta mise.");
            return false;
        }
        output.print("Veux-tu doubler ta mise (et tirer une unique carte) [oui/non] ? ");
        String rep = input.next();
        return rep.equals("oui");
    }

    public static boolean chooseInsurance(int i, double[] money, double pBet, int[] pHand) {
        double cost = pBet / 4.0;
        output.print("Veux-tu t'assurer pour le quart de ta mise, soit " + cost + " € contre un Black Jack du croupier [oui/non] ? ");
        String rep = input.next();
        return rep.equals("oui");
    }

    public static boolean chooseSurrender(double pBet) {
        double back = pBet / 2.0;
        output.print("Veux-tu abandonner ce tour et récupérer la moitié de ta mise, soit " + back + " € [oui/non] ? ");
        String rep = input.next();
        return rep.equals("oui");
    }
}
