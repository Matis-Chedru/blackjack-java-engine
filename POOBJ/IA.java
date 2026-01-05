package POOBJ;
import java.util.Random;

import javax.smartcardio.Card;

//test
public class IA {

    // attributs
    private int dealerCardMinValue; // de 0 a 9
    private static Random random = new Random();

    private static double[][] gainExpectedIfStands = new double[22][10];
    private static double[][][] gainExpectedIfDraws = new double[21][2][10];

    // constructeur
    // Pre-requis : 1 <= aCardMinValue <= 10
    public IA(int aCardMinValue) {
        this.dealerCardMinValue = aCardMinValue;
    }

    // methodes (toutes publiques pour les tests)

    /**
     * Pre-requis : m1 et m2 ont memes dimensions, et epsilon > 0
     * Resultat : true si pour tout i,j, |m1[i][j] - m2[i][j]| <= epsilon
     */
    public static boolean checkSameProba(double[][] m1, double[][] m2, double epsilon) {
        for (int i = 0; i < m1.length; i++) {
            for (int j = 0; j < m1[0].length; j++) {
                if (Math.abs(m1[i][j] - m2[i][j]) > epsilon) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Pre-requis : 0 <= i <= 9 et nbSimul > 0
     * Resultat : un tableau contenant la ligne d'indice i de la matrice dealerScoreProba
     *            obtenu par nbSimul simulations
     */
    public static int simulation(int i) {
        int[] main = new int[20];
        int nbCartes = 0;

        int premiereCarte;
        if (i == 0) {
            premiereCarte = 1;
        } else if (i <= 8) {
            premiereCarte = i + 1;
        } else {
            premiereCarte = 10;
        }

        main[nbCartes] = premiereCarte;
        nbCartes++;

        main[nbCartes] = random.nextInt(13) + 1;
        nbCartes++;

        int score = calculerBestScore(main, nbCartes);

        while (score > 0 && score < 17) {
            main[nbCartes] = random.nextInt(13) + 1;
            nbCartes++;

            score = calculerBestScore(main, nbCartes);
        }

        if (score == 0) return 0;
        if (score == 22) return 6;

        return score - 16;
    }

    private static int calculerBestScore(int[] main, int nbCartes) {
        int minScore = 0;
        boolean hasAnAce = false;

        for (int k = 0; k < nbCartes; k++) {
            int carte = main[k];

            if (carte >= 10) {
                minScore += 10;
            } else {
                minScore += carte;
            }

            if (carte == 1) {
                hasAnAce = true;
            }
        }

        if (nbCartes == 2 && hasAnAce && minScore == 11) {
            return 22;
        }

        if (minScore > 21) {
            return 0;
        }

        if (hasAnAce && minScore + 10 <= 21) {
            return minScore + 10;
        }

        return minScore;
    }

    public static double[] computeLineDealerSP(int i, int nbSimul) {
        double[][] dealerScoreProba = computeDealerScoreProba(nbSimul);
        double[] LineDealerSP = new double[dealerScoreProba[i].length];
        for (int j = 0; j < dealerScoreProba[i].length; j++) {
            LineDealerSP[j] = dealerScoreProba[i][j];
        }
        return LineDealerSP;
    }

    /**
     * Pre-requis : nbSimul > 0
     * Resultat : la matrice dealerScoreProba, obtenue par nbSimul simulations pour chaque ligne
     */
    public static double[][] computeDealerScoreProba(int nbSimul) {
        double[][] dealerScoreProba = new double[10][7];
        return dealerScoreProba;
    }

    /**
     * Pre-requis : 0 <= bestScore <= 21 et 0 <= y < 7
     * Resultat : le gain du joueur (-1, 0 ou 1.5) si son
     *   score final est bestScore et celui du croupier est
     *   represente par y
     */
    public static double gain(int bestScore, int y) {
        return 1.0;
    }

    /**
     * Action : remplit la matrice IA.gainExpectedIfStands
     */
    public static void computeGainExpectedIfStands() {
        double[][] dealerScoreProba = computeDealerScoreProba(...); // Ex: 100k simulations
        // ...
    }

    /**
     * Pre-requis : 1<=minScore<=20, 0<=hasAnAce<=1, 1<=rank<=13
     * Resultat : le meilleur score obtenu en tirant la carte identifiee
     * par ranksur le score  defini par minScore et hasAnAce
     */
    public static int theBestScore(int minScore, int hasAnAce, int rank) {
        Card c = new Card(rank); // Suppose une classe Card existante
        // ...
        return 1;
    }

    /**
     * Action : remplit le tableau IA.gainExpectedIfDraws
     * Cette methode appelle d'abord gainExpectedIfStands
     * (pour les tests automatiques).
     */
    public static void computeGainExpectedIfDraws() {
        computeGainExpectedIfStands();
        // ...
    }

    /**
     * Action : remplit les deux tableaux (a appeler au debut du jeu)
     */
    public static void computeIAarrays() {
        computeGainExpectedIfDraws();
    }

    // --- Methodes de decision de l'IA ---

    /**
     *  Resultat : true si le joueur choisit de tirer et false sinon
     */
    public boolean chooseToDraw(int minScore, boolean hasAnAce, int bestScore) {
        return false;
    }

    /**
     * Resultat : true si le joueur choisit de doubler la mise et false sinon
     */
    public boolean chooseDoubleBet(int minScore, boolean hasAnAce, int bestScore) {
        return false;
    }

    /**
     * Resultat : true si le joueur choisit d'abandonner et false sinon
     */
    public boolean chooseToSurrender(int minScore, boolean hasAnAce, int bestScore) {
        return false;
    }

    /**
     * Pre-requis : la carte visible du croupier est un as
     * Resultat : true si le joueur choisit de s'assurer et false sinon
     * Mettre en commentaire ici la justification de votre resultat
     *  (calcul d'esperance simple) ==>
     */
    public boolean chooseInsurance() {
        return false;
    }

} // end class IA












