import java.util.Random;
<<<<<<< HEAD

import java.util.Scanner;

import java.util.Locale;

import java.io.PrintStream;


public class Blackjack {


    public static Scanner input = new Scanner(System.in).useLocale(Locale.US);

    public static PrintStream output = System.out;

    public static Random random = new Random();

    public static void main(String[] args) {

        int nbJ=nbJoueur();
        int nbP=nbPaquet();
        playGame(nbJ, nbP);

    }

    public static int nbJoueur(){
        output.println("Donnez un nombre de joueur entre 1 et 6");
        int nbJ=input.nextInt();
        while(nbJ<1 && nbJ>6){
                output.println("Réponse incorrecte!");
                output.println("Donnez un nombre de joueur entre 1 et 6");
                nbJ=input.nextInt();
            }
        return nbJ;
    }

    public static int nbPaquet(){
        System.out.println("Donnez un nombre de paquet de carte utilise (de 52 cartes) entre 1 et 8");
        int nbP=input.nextInt();
        while(nbP<1 && nbP>8){
                output.println("Réponse incorrecte!");
                output.println("Donnez un nombre de paquet de carte utilise (de 52 cartes) entre 1 et 8");
                nbP=input.nextInt();
            }
        return nbP;
    }
//J'enlève cette fonction puisqu'on la retrouve dans Playgame, non ?
    //public static double[] sommeJoueur(int nbJ){
        //double[] sommeTab = new double[nbJ];
        //for (int i=0; i<nbJ; i++){
            //System.out.println("Donner la somme en Euros que possède le joueur 1 (entre 1.0 et 1000000.0)");
            //double nb=input.nextDouble();
            //while(nb<1.0 && nb>1000000.0){
                //output.println("Réponse incorrecte!");
                //output.println("Donner la somme en Euros que possède le joueur 1 (entre 1.0 et 1000000.0)");
                //nb=input.nextDouble();
            //}
            //sommeTab[i]=nb;
        //}
        //return sommeTab;
    //}

    public static double[] miseJoueur(int nbJ, double[] somme){
        double[] miseJ = new double[nbJ];
        for (int i=0; i<nbJ; i++){
            output.println("Joueur"+(i+1)+"donne ta mise en Euros (entre 0.0 et "+somme[i]+")");
            double mise=input.nextDouble();
            while(mise<0.0 && mise>somme[i]){
                output.println("Réponse incorrecte!");
                output.println("Joueur"+(i+1)+"donne ta mise en Euros (entre 0.0 et "+somme[i]+")");
                mise=input.nextDouble();
            }
            miseJ[i]=mise;
        }
        return miseJ;
    }





    public static double [] [] playGame(int nbJoueurs, int nbPaquets) {
        int[][] sabot= new int[nbPaquets][52];
        double[][] soldes = new double[2][nbJoueurs];
        double[] cagnotteActuelles = new double[nbJoueurs];
        //J'initialise le sabot pour que chaques 4 cartes la valeur des cartes soient entre 2 et 11
        for (int i = 0; i < nbPaquets; i++) {
            for (int j = 0; j < 52; j+=4) {
                int nb=2;
                int j2=j;
                for (int k=0; k<4;k++){
                    sabot[i][j2]=nb;
                    j2+=1;
                }
                nb+=1;
            }
            for(int j=0; j<52; j++){
                if(sabot[i][j]>11){
                    sabot[i][j]=10;
                }
            }
        }
        for  (int i = 0; i < nbJoueurs; i++) {
            double somme;
            do {
                output.print("Donnez la somme en Euros que possède le joueur " + (i + 1) + " (entre 1.0 et 1000000.0): ");
                somme = input.nextDouble();
                if (somme < 1.0 || somme > 1000000.0) {
                    output.println("Réponse incorrecte ! ");
                }
            } while (somme < 1.0 || somme > 1000000.0);

            soldes[0][i] = somme;
            cagnotteActuelles[i] = somme;
        }
        boolean partieEnCours = true;
        int numeroPartie = 1;

        while(partieEnCours) {
            if (numeroPartie == 1) {
                output.println("       PREMIÈRE PARTIE");
            } else {
                output.println("       PARTIE N°" + numeroPartie);
            }
            output.println("    Choix des mises");
            output.println("Pour arrêter de jouer, entrez une mise de 0, cet arrêt sera definitif.");
            output.println("Sinon, choisir une mise strictement positive.");

            double[] mises = new double[nbJoueurs];
            for (int i = 0; i < nbJoueurs; i++) {
                double mise;
                do {
                    output.print("Joueur " + (i + 1) + ", donne ta mise en Euros (entre 0.0 et " + cagnotteActuelles[i] + "): ");
                    mise = input.nextDouble();
                    if (mise < 0.0 || mise > cagnotteActuelles[i]) {
                        output.println("Réponse incorrecte ! ");
                    }
                } while (mise < 0.0 || mise > cagnotteActuelles[i]);
                mises[i] = mise;
            }
            boolean tousMiseZero = true;
            for (int i = 0; i < nbJoueurs; i++) {
                if (mises[i] > 0) {
                    tousMiseZero = false;
                }
            }
            if (tousMiseZero) {
                partieEnCours = false;
            } else {
            }
    }
    output.println("Et le combat cessa faute de combattants.");

        for (int i = 0; i < nbJoueurs; i++) {
            soldes[1][i] = cagnotteActuelles[i];
        }
        return soldes;
}


>>>>>>> aa8984d3ee179262b14e6a5f4fc378d92b71ed11
}
