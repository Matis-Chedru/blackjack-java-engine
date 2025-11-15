import java.io.PrintStream;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;

public class Blackjack {

    public static Scanner input = new Scanner(System.in).useLocale(Locale.US);
    public static PrintStream output = System.out;
    public static Random random = new Random();

    public static void main(String[] args) {
        int[] t = generateCards(2);
        showTab(t);
        int nbJoueurs = askNbJoueurs();
        int nbPaquets = askNbPaquets();
        playGame(nbJoueurs, nbPaquets);
    }

    // Demande le nombre de joueurs et le valide.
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

    // Demande le nombre de paquets et le valide.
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

    // Gère la session de jeu complète.
    public static double[][] playGame(int nbJoueurs, int nbPaquets) {

        double[][] soldes = new double[2][nbJoueurs];
        double[] cagnotteActuelles = new double[nbJoueurs];
        boolean[] participantsActifs = new boolean[nbJoueurs];

        // 1 Créer le sabot
        // Convention T[0] = nombre de cartes
        int nbCartesTotal = nbPaquets * 52;
        int[] sabot = new int[nbCartesTotal + 1]; // +1 pour T[0]
        sabot[0] = nbCartesTotal;
        int index = 1; // Les cartes commencent à l'indice 1

        for (int p = 0; p < nbPaquets; p++) {
            for (int s = 0; s < 4; s++) { // 4 couleurs
                for (int v = 1; v <= 13; v++) { // Valeurs 1 (As) à 13 (Roi)
                    sabot[index] = v;
                    index++;
                }
            }
        }

        // 2 Demander les soldes initiaux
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

        // Boucle de Jeu
        boolean partieEnCours = true;
        int numeroPartie = 1;

        while (partieEnCours) {
            output.println(); // Ligne vide avant le titre de la partie
            if (numeroPartie == 1) {
                output.println("    PREMIÈRE PARTIE"); // 4 espaces
            } else {
                output.println("    NOUVELLE PARTIE ?"); // 4 espaces
            }
            output.println(); // Ligne vide après le titre

            partieEnCours = playRound(participantsActifs, cagnotteActuelles, sabot);
            numeroPartie++;
        }
        // Fin de Jeu
        // Message de fin
        output.println("Et le combat cessa faute de combattants.");
        // Préparer la matrice de retour
        for (int i = 0; i < nbJoueurs; i++) {
            soldes[1][i] = cagnotteActuelles[i];
        }
        return soldes;
    }

    // Gère une seule manche de jeu.
    public static boolean playRound(boolean[] active, double[] money, int[] deck) {

        // PHASE 1 : MISES
        // On crée le tableau pour stocker les mises de ce tour
        double[] bets = new double[active.length];

        // Affichage des en-têtes (Trace 1)
        output.println("Choix des mises ");
        output.println();
        output.println("Pour arrêter de jouer, choisir la mise 0, cet arrêt sera définitif.");
        output.println("Sinon, choisir une mise strictement positive.");
        output.println(); // Ligne vide avant le premier joueur

            collectBets(active, money, bets);
            // On vérifie s'il reste des joueurs
            if (!playersRemain(active)) {
                return false; // Plus de joueurs, la partie s'arrête
            }

            // PHASE 2 : MÉLANGE ET DISTRIBUTION
            shuffleCards(deck); // Mélange le sabot

            // Initialisation des mains
            int[][] playerHands = new int[active.length][11]; // Max 11 cartes (4 as + 7 petites cartes)
            int[] dealerHand = new int[11];

            dealInitialCards(active, playerHands, dealerHand, deck);

            // Affichage de l'état initial du jeu
            displayGameInit(active, money, bets, playerHands, dealerHand[0]);

        // PHASE 3 : TIRAGE

        // PHASE 4 : PAIEMENT

        // Pour l'instant, on retourne 'false' pour passer la Trace 1
        return false;
    }

    // Gère la saisie des mises pour tous les joueurs actifs.
    public static void collectBets(boolean[] playerIsActive, double[] playerMoney, double[] playerBet) {

        // D'abord, on affiche les en-têtes (comme dans la Trace 1)
        // Le prof veut qu'on affiche ça avant de demander la 1ere mise
        output.println("Choix des mises "); // Espace à la fin
        output.println();
        output.println("Pour arrêter de jouer, choisir la mise 0, cet arrêt sera définitif.");
        output.println("Sinon, choisir une mise strictement positive.");
        output.println(); // Ligne vide avant le premier joueur

        for (int i = 0; i < playerIsActive.length; i++) {
            if (playerIsActive[i] == true) { // On check si le joueur joue encore

                double mise; // On déclare la mise ici pour la boucle

                // J'ajoute une boucle do-while pour la validation (le prof le demande dans la
                // Trace 2 et c'est logique)
                do {
                    // J'ai corrigé le texte pour qu'il soit comme la trace
                    // et j'ai mis 'print' pour que la réponse soit sur la même ligne
                    // ton ancien code avait Veyez enttrer mdrrrr
                    output.print(
                            "Joueur " + (i + 1) + ", donne ta mise en Euros (entre 0.0 et " + playerMoney[i] + ") : ");
                    mise = input.nextDouble();

                    // On vérifie si c'est pas bon
                    if (mise < 0.0 || mise > playerMoney[i]) {
                        output.println("Réponse incorrecte !"); // Le texte exact du prof
                    }
                } while (mise < 0.0 || mise > playerMoney[i]); // On redemande si c'est en dehors

                // On stocke la mise
                playerBet[i] = mise;

                if (playerBet[i] == 0.0) {
                    playerIsActive[i] = false; // Le joueur arrête
                }
                // On enlève la mise du solde
                playerMoney[i] = playerMoney[i] - playerBet[i];
            }
        }
    }

    // Vérifie s'il reste au moins un joueur actif.
    public static boolean playersRemain(boolean[] playerIsActive) {
        for (int i = 0; i < playerIsActive.length; i++) {
            if (playerIsActive[i]) {
                return true;
            }
        }
        return false;
    }

    // Retourne le nombre de cartes dans un tableau.
    public static int cardsNumber(int[] T) {
        return T[0];
    }

    //fonction provisoire pour vérifier nos tableaux
    public static void showTab(int[] t) {
        for (int i = 0; i < t.length; i++) {
            output.print(t[i] + " ");
        }
        output.println();
    }

    // Crée un sabot de N paquets.
    public static int[] generateCards(int n) {
        int[] sabot = new int[n * 52 + 1];
        sabot[0] = 0;
        for (int i = 1; i <= n; i++) {
            int nb = 1;
            for (int j = ((i * 52) + 1); j < 52*(i+1); j++) {
                int j2 = j;
                for (int k = 0; k < 4; k++) {
                    sabot[j2] = nb;
                    j2 += 1;
                }
                nb += 1;
                j = j2 - 1;
            }
        }
        return sabot;
    }

    // Mélange le sabot.
        public static void shuffleCards(int[] deck) {
        for (int i = 0; i < deck.length; i++) {
            int j = random.nextInt(deck.length);
            int tmp = deck[i];
            deck[i] = deck[j];
            deck[j] = tmp;
        }
    }

    // Tire une carte du sabot (deck) et l'ajoute à la main (hand).
    public static int drawCard(int[] deck, int[] hand) {
        int nb;
        int i = 0;
        int nbAleatoire;
        do{
            nbAleatoire = random.nextInt(0, deck.length);
        } while(deck[nbAleatoire] == 0);
        nb = deck[nbAleatoire];
        deck[nbAleatoire] = 0;
        while (hand[i] != 0) {
            i++;
        }
        hand[i] = nb;
        return nb;
    }

    public static void displayGameInit(boolean[] playerIsActive, double[] playerMoney, double[] playerBet, int[][] playerHand, int dealerVisibleCard) {
        for (int i = 0; i < playerIsActive.length; i++) {
            if (playerIsActive[i]) {
                output.println("Joueur " + (i + 1) + " : solde = " + playerMoney[i] + " € / mise = " + playerBet[i] + " € / cartes : " + cardName(playerHand[i][0]) + " et " + cardName(playerHand[i][1]));
            }
        }
        output.println("Le croupier a les cartes " + cardName(dealerVisibleCard) + " et ? .");
}

    // Distribue les 2 cartes initiales.
    public static void dealInitialCards(boolean[] playerIsActive, int[][] playerHand, int[] dealerHand, int[] deck) {
        for (int i = 0; i < playerIsActive.length; i++) {
            if (playerIsActive[i]) {
                playerHand[i][0] = drawCard(deck, playerHand[i]);
                playerHand[i][1] = drawCard(deck, playerHand[i]);
            }
        }
        dealerHand[0] = drawCard(deck, dealerHand);
        dealerHand[1] = drawCard(deck, dealerHand);
    }

    // Convertit la valeur d'une carte (1-13) en son nom (String).
    public static String cardName(int carte) {
        String[] names = { "as", "2", "3", "4", "5", "6", "7", "8", "9", "10", "valet", "dame", "roi" };
        return names[carte - 1];
    }

    // Calcule le nouveau solde du joueur après la manche.
    public static double playerNewMoney(double pMoney, double pBet, int pScore, int dealerScore) {
        return 0.0;
    }

    // Gère le tour de jeu du croupier
    public static int dealerPlayTurn(int[] mainCroupier, int[] deck) {
        int totalMain = 0;
        int carte;
        for (int i = 0; i < mainCroupier.length; i++) {
            totalMain += mainCroupier[i];
        }
        while (totalMain < 17) {
            carte = drawCard(deck, mainCroupier);
            totalMain += carte;
        }
        if (totalMain == 21) {
            return 22;
        } else if (totalMain > 21) {
            return 0;
        } else {
            return totalMain;
        }
    }

    // Gère le tour de jeu dujoueuri+1
    //Je ne comprend pas pourquoi en rentre autant de valeurs en paramètres j'ai peut-être pas très bien compris
    public static int playerPlayTurn(int i, double pMoney, double pBet, int[] pHand, int[] deck) {
        int totalMainJoueur = 0;
        boolean tirer;
        int carte;
        for (int k=0; k<pHand.length; k++) {
            totalMainJoueur += pHand[k];
        }
        output.println("Joueur " + (i + 1) + " votre score est de " + totalMainJoueur+ ". Voulez-vous tirer une carte ? (true/false) : ");
        tirer = input.nextBoolean();
        while (tirer == true) {
            carte = drawCard(deck, pHand);
            totalMainJoueur += carte;
            output.println("Joueur " + (i + 1) + " votre score est de " + totalMainJoueur
                    + ". Voulez-vous tirer une carte ? (true/false) : ");
            tirer = input.nextBoolean();
        }
        if (totalMainJoueur == 21) {
            return 22;
        } else if (totalMainJoueur > 21) {
            return -1;
        } else {
            return totalMainJoueur;
        }
    }
//Gère le déroulement d'une partie (un tour de jeu)
    public static int playTurn(boolean[] playerIsActive, double[] money, double[] bet, int[][] playerHand, int[] dealerHand,int[] playerScore, int[] deck) {
        return 2;
    }


}
