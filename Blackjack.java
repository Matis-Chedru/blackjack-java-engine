import java.io.PrintStream;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;

public class Blackjack {

    public static Scanner input = new Scanner(System.in).useLocale(Locale.US);
    public static PrintStream output = System.out;
    public static Random random = new Random();

    public static void main(String[] args) {
        // Point d'entrée : on demande juste le nombre de joueurs et de paquets puis on
        // lance.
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

        dealInitialCards(active, playerHands, dealerHand, deck);

        displayGameInit(active, money, bets, playerHands, dealerHand[1]);

        // --- PHASE 3 : TIRAGE ---
        int[] playerScores = new int[active.length];
        int dealerScore = playTurn(active, money, bets, playerHands, dealerHand, playerScores, deck);

        // --- PHASE 4 : PAIEMENT ---
        // (A FAIRE - Etape 5)
        // ... appeler displayPlayerResult et playerNewMoney ici ...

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

    // Regarde s'il reste des joueurs actifs.
    public static boolean playersRemain(boolean[] playerIsActive) {
        for (boolean b : playerIsActive) {
            if (b)
                return true;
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
    public static void displayGameInit(boolean[] playerIsActive, double[] playerMoney, double[] playerBet,
            int[][] playerHand, int dealerVisibleCard) {
        for (int i = 0; i < playerIsActive.length; i++) {
            if (playerIsActive[i]) {
                output.println("Joueur " + (i + 1) + " : solde = " + playerMoney[i] + " € / mise = " + playerBet[i]
                        + " € / cartes : " + cardName(playerHand[i][1]) + " et " + cardName(playerHand[i][2]));
            }
        }
        output.println("Le croupier a les cartes " + cardName(dealerVisibleCard) + " et ? .");
    }

    // Distribution standard : une carte chaque joueur, une au croupier, puis on
    // recommence.
    public static void dealInitialCards(boolean[] playerIsActive, int[][] playerHand, int[] dealerHand, int[] deck) {
        for (int i = 0; i < playerIsActive.length; i++) {
            if (playerIsActive[i])
                drawCard(deck, playerHand[i]);
        }
        drawCard(deck, dealerHand);

        for (int i = 0; i < playerIsActive.length; i++) {
            if (playerIsActive[i])
                drawCard(deck, playerHand[i]);
        }
        drawCard(deck, dealerHand);
    }

    // Retourne le nom d'une carte selon sa valeur.
    public static String cardName(int carte) {
        String[] names = { "as", "2", "3", "4", "5", "6", "7", "8", "9", "10", "valet", "dame", "roi" };
        return names[carte - 1];
    }

    // Calcule le nouveau solde.
    public static double playerNewMoney(double pMoney, double pBet, int pScore, int dealerScore) {
        if (pScore == dealerScore) {
            pMoney = pMoney + pBet;
        } else if (pScore == 22 && dealerScore != 22) {
            pMoney = pMoney + pBet * 3;
        } else if (pScore > dealerScore) {
            pMoney = pMoney + pBet * 2.5;
        }
        return pMoney;
    }

    // Fait jouer le croupier (règle des 17).
    public static int dealerPlayTurn(int[] dealerHand, int[] deck) {
        announceDealerTurn();
        displayDealerGameState(dealerHand);

        int minScore = minScore(dealerHand);
        int bestScore = bestScore(dealerHand);
        boolean hasAnAce = hasAnAce(dealerHand);

        // On check le Blackjack (2 cartes qui font 21)
        if (bestScore == 21 && dealerHand[0] == 2) {
            return 22; // Code pour Blackjack
        } else {
            // Affiche le score de départ
            displayNewCardAndPoints(0, minScore, bestScore, false);
            // Appelle la fonction qui gère le tirage (oui/non)
            return playDrawingPhase(dealerHand, minScore, hasAnAce, bestScore, false, deck);
        }
    }

    // Fait jouer un joueur (code du prof).
    public static int playerPlayTurn(int i, double pMoney, double pBet, int[] pHand, int[] deck) {
        announcePlayerTurn(i + 1);
        displayPlayerGameState(pMoney, pBet, pHand);
        int minScore = minScore(pHand);
        int bestScore = bestScore(pHand);
        boolean hasAnAce = hasAnAce(pHand);

        // On check le Blackjack (2 cartes qui font 21)
        if (bestScore == 21 && pHand[0] == 2) {
            displayBlackJack();
            return 22; // Code pour Blackjack
        } else {
            // Affiche le score de départ
            displayNewCardAndPoints(0, minScore, bestScore, true);
            // Appelle la fonction qui gère le tirage (oui/non)
            return playDrawingPhase(pHand, minScore, hasAnAce, bestScore, true, deck);
        }
    }

    // "Chef" du tour de jeu (fait jouer tout le monde).
    public static int playTurn(boolean[] playerIsActive, double[] money, double[] bet, int[][] playerHand,
            int[] dealerHand, int[] playerScore, int[] deck) {
        output.println("Faites vos jeux !");
        output.println();

        // 1. Tour des joueurs
        for (int i = 0; i < playerIsActive.length; i++) {
            if (playerIsActive[i]) {
                playerScore[i] = playerPlayTurn(i, money[i], bet[i], playerHand[i], deck);
            }
        }

        // 2. Tour du croupier
        int dealerScore = dealerPlayTurn(dealerHand, deck);

        // 3. Retourner le score du croupier
        return dealerScore;
    }

    // Affiche "--> Tour du joueur X"
    public static void announcePlayerTurn(int playerIndex) {
        output.println("--> Tour du joueur " + playerIndex);
    }

    // Affiche "--> Tour du croupier"
    public static void announceDealerTurn() {
        output.println("--> Tour du croupier");
    }

    // Affiche la main complète du croupier (pas de "?").
    public static void displayDealerGameState(int[] pHand) {
        output.print("Le croupier a les cartes ");
        for (int i = 1; i <= pHand[0]; i++) {
            output.print(cardName(pHand[i]));
            // Gère l'affichage "carte1 et carte2, carte3..."
            if (i == 1 && pHand[0] >= 2) {
                output.print(" et ");
            } else if (i > 1 && i < pHand[0]) {
                output.print(", ");
            }
        }
        output.println();
    }

    // Affiche le statut du joueur (solde, mise, cartes).
    public static void displayPlayerGameState(double pMoney, double pBet, int[] pHand) {
        output.print("solde = " + pMoney + " € / mise = " + pBet + " € / cartes : ");
        for (int i = 1; i <= pHand[0]; i++) {
            output.print(cardName(pHand[i]));
            // Gère l'affichage "carte1 et carte2, carte3..."
            if (i == 1 && pHand[0] >= 2) {
                output.print(" et ");
            } else if (i > 1 && i < pHand[0]) {
                output.print(", ");
            }
        }
        output.println();
    }

    // Calcule le score (As = 1).
    public static int minScore(int[] pHand) {
        int score = 0;
        for (int i = 1; i <= pHand[0]; i++) {
            int carte = pHand[i];
            if (carte == 1)
                score += 1;
            else if (carte >= 10)
                score += 10;
            else
                score += carte;
        }
        return score;
    }

    // Calcule le meilleur score (As = 1 ou 11).
    public static int bestScore(int[] pHand) {
        int min = minScore(pHand);
        boolean aAs = hasAnAce(pHand);
        if (aAs && min + 10 <= 21)
            return min + 10;
        return min;
    }

    // Vérifie s'il y a un As.
    public static boolean hasAnAce(int[] pHand) {
        for (int i = 1; i <= pHand[0]; i++) {
            if (pHand[i] == 1)
                return true;
        }
        return false;
    }

    // Affiche "Tu as un Black Jack."
    public static void displayBlackJack() {
        output.println("Tu as un Black Jack.");
    }

    // Affiche le résultat d'un tirage (ou le score de départ).
    public static void displayNewCardAndPoints(int newCard, int minScore, int bestScore, boolean isPlayer) {
        // Si on vient de tirer (newCard != 0)
        if (newCard != 0) {
            if (isPlayer)
                output.print("Tu as tiré un " + cardName(newCard) + ". ");
            else
                output.print("Le croupier a tiré un " + cardName(newCard) + ". ");
        }

        // Affiche le score
        if (isPlayer) {
            if (minScore != bestScore)
                output.println("Tu as " + minScore + " ou " + bestScore + " points.");
            else
                output.println("Tu as " + bestScore + " points.");
        } else {
            output.println("Il a " + bestScore + " points.");
        }
    }

    // Gère la phase "oui/non" du joueur, ou le tirage auto du croupier.
    public static int playDrawingPhase(int[] hand, int minScore, boolean hasAnAce, int bestScore, boolean isPlayer,
            int[] deck) {

        if (isPlayer) {
            // Tour du joueur
            while (true) {
                output.print("Veux-tu tirer une carte [oui/non] ? ");
                String reponse = input.next();

                if (reponse.equals("oui")) {
                    int newCard = drawCard(deck, hand);
                    minScore = minScore(hand);
                    bestScore = bestScore(hand);
                    displayNewCardAndPoints(newCard, minScore, bestScore, true);

                    // Si le score min (As=1) est > 21, c'est perdu.
                    if (minScore > 21) {
                        output.println("Tu as dépassé 21 points !");
                        return -1; // Code pour "bust" joueur
                    }
                } else if (reponse.equals("non")) {
                    return bestScore; // Le joueur s'arrête
                }
            }

        } else {
            // Tour du croupier
            int currentBestScore = bestScore;

            // Il tire tant qu'il n'a pas + de 17
            while (currentBestScore < 17) {
                int newCard = drawCard(deck, hand);
                minScore = minScore(hand);
                currentBestScore = bestScore(hand);
                displayNewCardAndPoints(newCard, minScore, currentBestScore, false);
            }

            if (currentBestScore > 21) {
                output.println("Le croupier a dépassé 21 points !");
                return 0;
            } else {
                return currentBestScore; // Score final 17-21
            }
        }
    }

    // Affiche le résultat final du joueur.
    public static void displayPlayerResult(int i, double pMoney, double pBet, int[] pHand, int pScore, int dealerScore,
            double pNewMoney) {
        output.println("--> Résultats de la partie <--");
        output.println(" ");
        if (dealerScore == 22) {
            output.println("Le croupier a un Black Jack.");
        } else {
            output.println("Le croupier a " + dealerScore + " points.");
        }
        output.println(" ");
        output.println("Résultat du joueur " + i);
        output.print("solde = " + pMoney + " € / mise = " + pBet + " € / cartes : ");
        output.print(cardName(pHand[1]));
        for (int j = 2; j < pHand[0] - 1; j++) {
            output.print(" , " + cardName(pHand[j]));
        }
        output.println(" et " + cardName(pHand[pHand[0]]));
        if (pScore == 22) {
            output.println("Tu as un Black Jack.");
        } else {
            output.println("Tu as " + pScore + " points.");
        }
        if (pScore == dealerScore) {
            output.println("Tu es à égalité avec le croupier, tu récupères ta mise, soit " + pBet + " €.");
        } else if (pScore == 22 && pScore < dealerScore) {
            output.println("Tu gagnes contre le croupier avec un Black Jack, tu récupères 3.0 fois ta mise, soit "
                    + (pBet * 3) + " €.");
        } else if (pScore > dealerScore) {
            output.println("Tu gagnes contre le croupier, tu récupères 2.5 fois ta mise, soit " + (pBet * 2.5) + " €.");
        } else {
            output.println("Tu perds contre le croupier, tu ne récupères rien.");
        }
        playerNewMoney(pMoney, pBet, pScore, dealerScore);
        output.println("Ton solde est de " + pMoney + " €.");
    }
}
