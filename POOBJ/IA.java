import java.util.Random;

public class IA {

    // attributs
    private int dealerCardMinValue; // de 0 a 9
    private static Random random = new Random();

    private static double[][] dealerScoreProba = new double[10][7];
    private static double[][] gainExpectedIfStands = new double[22][10];
    private static double[][][] gainExpectedIfDraws = new double[21][2][10];

    // constructeur
    // Pre-requis : 1 <= aCardMinValue <= 10
    public IA(int aCardMinValue) {
        this.dealerCardMinValue = aCardMinValue - 1;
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
     * Pre-requis : 0 <= i <= 9
     * Resultat : un entier de 0 a 6 representant le score final du
     * roupi apres une simulation d'un tour de jeue
     * du croupier, la premiere carte tiree etant de valeur minimum i+1
     */
    public static int simulation(int i) {
        int card1Value = i + 1;
        int currentScore = card1Value;
        boolean hasAce = (card1Value == 1);
        int nbCartes = 1;

        int card2Rank = random.nextInt(13) + 1;
        int card2Value = (card2Rank >= 10) ? 10 : card2Rank;

        currentScore += card2Value;
        if (card2Rank == 1) hasAce = true;
        nbCartes++;

        int bestScore = currentScore;
        if (hasAce && currentScore + 10 <= 21) {
            bestScore += 10;
        }

        if (nbCartes == 2 && bestScore == 21) {
            return 6; // Blackjack (y=6)
        }

        while (bestScore < 17) {
            int nextCardRank = random.nextInt(13) + 1;
            int nextCardValue = (nextCardRank >= 10) ? 10 : nextCardRank;

            currentScore += nextCardValue;
            if (nextCardRank == 1) hasAce = true;

            bestScore = currentScore;
            // Attention : ici le bestScore ne doit pas prendre l'As à 11 s'il saute
            // Mais la définition de "bestScore" dit : si ça ne dépasse pas 21.

            // Recalcul strict du bestScore avec l'as
            int scoreAvecAs = (hasAce) ? currentScore + 10 : currentScore;
            if(scoreAvecAs <= 21) bestScore = scoreAvecAs;
            else bestScore = currentScore;

            if (bestScore > 21) {
                return 0; // > 21 (y=0)
            }
        }

        return bestScore - 16;
    }

    /**
     * Pre-requis : 0 <= i <= 9 et nbSimul > 0
     * Resultat : un tableau contenant la ligne d'indice i de la matrice dealerScoreProba
     * obtenu par nbSimul simulations
     */
    public static double[] computeLineDealerSP(int i, int nbSimul) {
        double[] lineProbas = new double[7];

        for (int k = 0; k < nbSimul; k++) {
            int resultY = simulation(i);
            lineProbas[resultY]++;
        }

        for (int k = 0; k < 7; k++) {
            lineProbas[k] /= nbSimul;
        }
        return lineProbas;
    }

    /**
     * Pre-requis : nbSimul > 0
     * Resultat : la matrice dealerScoreProba, obtenue par nbSimul simulations pour chaque ligne
     */
    public static double[][] computeDealerScoreProba(int nbSimul) {
        for (int i = 0; i < 10; i++) {
            dealerScoreProba[i] = computeLineDealerSP(i, nbSimul);
        }
        return dealerScoreProba;
    }

    /**
     * Pre-requis : 0 <= bestScore <= 21 et 0 <= y < 7
     * Resultat : le gain du joueur (-1, 0 ou 1.5) si son
     * score final est bestScore et celui du croupier est
     * represente par y
     */
    public static double gain(int bestScore, int y) {
        if (bestScore == 0) return -1.0;
        if (y == 0) return 1.5;
        if (y == 6) return -1.0;

        int dealerScore = 16 + y;

        if (bestScore > dealerScore) return 1.5;
        if (bestScore < dealerScore) return -1.0;
        return 0.0;
    }

    /**
     * Action : remplit la matrice IA.gainExpectedIfStands
     */
    public static void computeGainExpectedIfStands() {
        computeDealerScoreProba(100000);

        for (int scoreJoueur = 0; scoreJoueur <= 21; scoreJoueur++) {
            for (int carteCroupier = 0; carteCroupier < 10; carteCroupier++) {

                double sommeEsperance = 0.0;

                for (int y = 0; y < 7; y++) {
                    double probaCeResultat = dealerScoreProba[carteCroupier][y];
                    double gainCeResultat = gain(scoreJoueur, y);

                    sommeEsperance += (probaCeResultat * gainCeResultat);
                }

                gainExpectedIfStands[scoreJoueur][carteCroupier] = sommeEsperance;
            }
        }
    }

    /**
     * Pre-requis : 1<=minScore<=20, 0<=hasAnAce<=1, 1<=rank<=13
     * Resultat : le meilleur score obtenu en tirant la carte identifiee
     * par ranksur le score  defini par minScore et hasAnAce
     */
    public static int theBestScore(int minScore, int hasAnAce, int rank) {
        int cardValue = (rank >= 10) ? 10 : rank;
        int newMinScore = minScore + cardValue;

        boolean newHasAnAce = (hasAnAce == 1) || (rank == 1);

        if (newMinScore > 21) return 0; // Si le score minimal dépasse 21, c'est perdu

        if (newHasAnAce && newMinScore + 10 <= 21) {
            return newMinScore + 10;
        }
        return newMinScore;
    }

    /**
     * Action : remplit le tableau IA.gainExpectedIfDraws
     * Cette methode appelle d'abord gainExpectedIfStands
     * (pour les tests automatiques).
     */
    public static void computeGainExpectedIfDraws() {
        computeGainExpectedIfStands();

        for (int minScore = 1; minScore <= 20; minScore++) {
            for (int ace = 0; ace <= 1; ace++) {
                for (int dealerCard = 0; dealerCard < 10; dealerCard++) {

                    double sommeEsperanceTirage = 0.0;

                    for (int rank = 1; rank <= 13; rank++) {
                        int nouveauBestScore = theBestScore(minScore, ace, rank);

                        if (nouveauBestScore > 21 || nouveauBestScore == 0) {
                            // Si > 21, on considère le gain de "Stand" avec un score de 0 (perdu)
                            // Ou directement -1. Ici gainExpectedIfStands[0] doit valoir -1 normalement.
                            sommeEsperanceTirage += gainExpectedIfStands[0][dealerCard];
                        } else {
                            sommeEsperanceTirage += gainExpectedIfStands[nouveauBestScore][dealerCard];
                        }
                    }

                    gainExpectedIfDraws[minScore][ace][dealerCard] = sommeEsperanceTirage / 13.0;
                }
            }
        }
    }

    /**
     * Action : remplit les deux tableaux (a appeler au debut du jeu)
     */
    public static void computeIAarrays() {
        computeGainExpectedIfDraws();
    }

    // --- Methodes de decision de l'IA ---

    /**
     * Resultat : true si le joueur choisit de tirer et false sinon
     */
    public boolean chooseToDraw(int minScore, boolean hasAnAce, int bestScore) {
        // Protection basique
        if (bestScore >= 21) return false;

        int aceInt = hasAnAce ? 1 : 0;

        double esperanceSiTire = gainExpectedIfDraws[minScore][aceInt][dealerCardMinValue];
        double esperanceSiArrete = gainExpectedIfStands[bestScore][dealerCardMinValue];

        return esperanceSiTire > esperanceSiArrete;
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
        // Protection
        if (bestScore > 21) return false;

        double esperanceSiArrete = gainExpectedIfStands[bestScore][dealerCardMinValue];
        return esperanceSiArrete < -0.5;
    }

    /**
     * Pre-requis : la carte visible du croupier est un as
     * Resultat : true si le joueur choisit de s'assurer et false sinon
     * Mettre en commentaire ici la justification de votre resultat
     * (calcul d'esperance simple) ==> Non rentable statistiquement
     */
    public boolean chooseInsurance() {
        return false;
    }

} // end class IA
