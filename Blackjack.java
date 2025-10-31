import java.util.Random;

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
        while(nbJ<1 || nbJ>6){
                output.println("Réponse incorrecte!");
                output.println("Donnez un nombre de joueur entre 1 et 6");
                nbJ=input.nextInt();
            }
        return nbJ;
    }

    public static int nbPaquet(){
        output.println("Donnez un nombre de paquet de carte utilise (de 52 cartes) entre 1 et 8");
        int nbP=input.nextInt();
        while(nbP<1 || nbP>8){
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
                output.println("Et le combat cessa faute de combattants.");
            }
        }
        for (int i = 0; i < nbJoueurs; i++) {
            soldes[1][i] = cagnotteActuelles[i];
        }
        return soldes;
    }

    public static boolean[] playGround(boolean[] participant, double[] soldes, int[][] sabot){
        int[][] mainJoueur=new int[participant.length+1][21];
        //Je défini le numérro du croupier, ce sera utile pour les mains.
        int croupier=participant.length;
        double[] mise=new double[participant.length];
        for(int i=0; i<participant.length; i++){
            //Définir la mise des joueurs
            if(participant[i]!=false){
                output.println("Veuillez entrer votre mise entre 0 et "+soldes[i]);
                mise[i]=input.nextDouble();
                while(mise[i]<0.0 || mise[i]>soldes[i]){
                    output.println("Réponse incorrecte!");
                    output.println("Veuillez entrer votre mise entre 0 et "+soldes[i]);
                    mise=input.nextDouble();
                }
                soldes[i]=soldes[i]-mise[i];
                if(mise[i]==0.0){
                    participant[i]=false;
                }
            }
        }
        //Pour ce qui en est du sabot (voir mail du 26 oct, je ne sais pas
        //s'il faut en faire un nouveau mélanger ou juste prendre aléatoirement des cartes du sabot de base)
        for(int i=0; i<participant.length; i++){
            //Je configure la main des joueurs dans une matrice (mainJoueur)
            if(participant[i]!=false){
                for(int k=0; k<2; k++){
                    do{
                        int paquet=random.nextInt(sabot.length);
                        int carte=random.nextInt(52);
                    }while(sabot[paquet][carte]==0);
                    mainJoueur[i][k]=sabot[paquet][carte];
                    sabot[paquet][carte]=0;
                }
            }
        }
        for(int k=0; k<2; k++){
            do{
                int paquet=random.nextInt(sabot.length);
                int carte=random.nextInt(52);
            }while(sabot[paquet][carte]==0);
            mainJoueur[croupier][k]=sabot[paquet][carte];
            sabot[paquet][carte]=0;
        }
        output.println("Le croupier à comme première carte: "+mainJoueur[croupier][0]);
        for(int i=0; i<participant.length; i++){
            if(participant[i]!=false){
                output.println("Joueur "+(i+1)+" votre main est composée de: "+mainJoueur[i][0]+" et "+mainJoueur[i][1]);
                output.println("Voulez vous tirer une carte suplémentaire ? (true/false)");
                boolean tirage=input.nextBoolean();
                k=3;
                while(tirage==true){
                    do{
                        int paquet=random.nextInt(sabot.length);
                        int carte=random.nextInt(52);
                    }while(sabot[paquet][carte]==0);
                    mainJoueur[i][k]=sabot[paquet][carte];
                    sabot[paquet][carte]=0;
                    k++;
                    output.println("Joueur "+(i+1)+" votre main à un total de : "+getTotal(mainJoueur[i]));
                    //jsp si on a droit à la commande getTotal
                    output.println("Voulez vous tirer une carte suplémentaire ? (true/false)");
                    tirage=input.nextBoolean();
                }
            }
        }
        k=3;
        while(getTotal(mainJoueur[croupier])<17){
            do{
                int paquet=random.nextInt(sabot.length);
                int carte=random.nextInt(52);
            }while(sabot[paquet][carte]==0);
            mainJoueur[croupier][k]=sabot[paquet][carte];
            sabot[paquet][carte]=0;
            k++;
        }
        //Maintenant je definis les résultats. J'èspère avoir représenter tous les cas.
        for(int i=0; i<participant.length; i++){
            if(participant[i]!=false){
                int totalJ=getTotal(mainJoueur[i]);
                int totalC=getTotal(mainJoueur[croupier]);
                if(totalJ==21 && totalC==21){
                    soldes[i]=soldes[i]+mise[i];
                }
                else if(totalJ==21){
                    soldes[i]=soldes[i]+3*mise[i];
                }
                else if(totalJ<21 && totalJ>totalC){
                    soldes[i]=soldes[i]+2.5*mise[i];
                }
                else if(totalJ==totalC){
                    soldes[i]=soldes[i]+mise[i];
                }
            }
        }
        for(int i=0; i<participant.length; i++){
            if(soldes[i]==0.0){
                participant[i]=false;
            }
        }
        return participant;
    }
}
