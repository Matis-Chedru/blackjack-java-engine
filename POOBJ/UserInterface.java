import java.util.Scanner;
import java.util.Locale;
import java.io.PrintStream;

/**
 * Gère toutes les interactions avec l'utilisateur (entrées/sorties).
 */
public class UserInterface {

    private Scanner input = new Scanner(System.in).useLocale(Locale.US);
    private PrintStream output = System.out;
    private boolean displayRounds; // Si faux, désactive les affichages (mode simulation)

    public UserInterface(boolean display){
        this.displayRounds = display;
    }

    public UserInterface(){
        this(true);
    }

    //----------------------------------------------------------
    // Gestion des Messages

    public void displayMessage(String message) {
        if(this.displayRounds){
            this.output.println(message);
        }
    }

    //----------------------------------------------------------
    // Attente entrée

    public void askForGoingOn() {
        if(this.displayRounds){
            this.input.nextLine();
        }
    }

    //----------------------------------------------------------
    // Méthodes de lecture Booléenne (Oui/Non)

    public boolean readBoolean(String question) {
        String answer;
        do{
            this.output.print(question + " [oui/non] ? : ");
            answer = this.input.nextLine();
        }
        while(!answer.equalsIgnoreCase("oui") && !answer.equalsIgnoreCase("non"));
        return answer.equalsIgnoreCase("oui");
    }

    public boolean answerBoolComputer(boolean ansComputer){
        this.displayMessage(ansComputer ? "oui" : "non");
        this.askForGoingOn();
        return ansComputer;
    }

    public boolean askForYesOrNo(boolean isHuman, String question, boolean ansComputer) {
        if(isHuman){
            return this.readBoolean(question);
        }
        else{
            if (this.displayRounds) {
                this.output.print(question + " [IA] : ");
            }
            return this.answerBoolComputer(ansComputer);
        }
    }

    //----------------------------------------------------------
    // Questions spécifiques au jeu (Booléens)

    public boolean askForBeingHuman() {
        return readBoolean("Es-tu un être humain");
    }

    public boolean askForDoubleBet(boolean isHuman, boolean ansComputer) {
        return askForYesOrNo(isHuman, "\nVeux-tu doubler ta mise (et tirer une unique carte)", ansComputer);
    }

    public boolean askForInsurance(boolean isHuman, double betInsur, boolean ansComputer) {
        return askForYesOrNo(isHuman,"\nVeux-tu t'assurer pour le quart de ta mise, soit " + betInsur + " Euros contre un Black Jack du croupier", ansComputer);
    }

    public boolean askForSurrender(boolean isHuman, double bet, boolean ansComputer) {
        return askForYesOrNo(isHuman, "\nVeux-tu abandonner ce tour et récupérer la moitié de ta mise, soit " + bet/2 + " Euros ?", ansComputer);
    }

    public boolean askForHitOrStand(boolean isHuman, boolean ansComputer) {
        return askForYesOrNo(isHuman, "\nVeux-tu tirer une carte", ansComputer);
    }

    //---------------------------------------------------------
    // Lecture d'Entiers (Validation de saisie)

    private int readIntBetween(String prompt, int min, int max) {
        int value;
        do {
            this.output.println(prompt + " ? (" + min + " à " + max + " ) : ");
            while (!input.hasNextInt()) {
                this.output.println("Ce n'est pas un nombre entier !");
                this.input.nextLine();
            }
            value = this.input.nextInt();
            this.input.nextLine();
            if (value < min || value > max) {
                this.output.println("Erreur : tu dois entrer un nombre valide (entre " + min + " et " + max + ").");
            }
        } while (value < min || value > max);
        return value;
    }

    public int askForGeneralChoice() {
        return readIntBetween("Quel est ton choix", 1, 3);
    }

    public int askForPlayersNumber() {
        return readIntBetween("Combien de joueurs participeront au jeu", 1, 6);
    }

    public int askForDecksNumber() {
        return readIntBetween("Combien de jeux de 52 cartes", 1, 8);
    }

    //----------------------------------------------------------
    // Lecture de Doubles

    private double readDoubleBetween(String prompt, double min, double max) {
        double value;
        do {
            this.output.println(prompt + " ? (" + min + " à " + max + " ) : ");
            while (!input.hasNextDouble()) {
                this.output.println("Ce n'est pas un nombre !");
                this.input.nextLine();
            }
            value = input.nextDouble();
            this.input.nextLine();
            if (value < min || value > max) {
                this.output.println("Erreur tu dois entrer un nombre supérieur ou égal à " + min + " et inférieur ou égal à " + max);
            }
        } while (value < min || value > max);
        return value;
    }

    public double answerDoubleComputer(double ansComputer){
        this.displayMessage("" + ansComputer);
        this.askForGoingOn();
        return ansComputer;
    }

    public double askForStartingBalance() {
        return readDoubleBetween("Quel est ton solde", 1, 10000);
    }

    public double askForBet(boolean isHuman, int playerNum, double balance, double ansComputer) {
        if(isHuman){
            return this.readDoubleBetween("\nJoueur " + playerNum + " - solde " + balance + " - quelle est ta mise", 0.0, balance);
        }
        else{
            if (this.displayRounds) {
                this.displayMessage("\nJoueur " + playerNum + " - solde " + balance + " - quelle est ta mise ? (0.0 à " + balance + ") ");
            }
            return this.answerDoubleComputer(ansComputer);
        }
    }

    public double askForCoefBlackjack() {
        return readDoubleBetween("Quel est le coefficient Blackjack", 1, 5);
    }

    //----------------------------------------------------------
    // Affichages

    public static String unOrUneCardName(Card card){
        return (card.toString().toLowerCase().startsWith("dame") ? "une " : "un ") + card.toString();
    }

    public void displayDealerUpCard(Card upCard) {
        int visibleScore = upCard.minValue();
        this.displayMessage("\n" + "--- Carte Découverte du Croupier ---");
        this.displayMessage("Le Croupier a une carte visible : " + upCard.toString());
        this.displayMessage("... et une carte cachée (Hole Card).");
        this.displayMessage("Score visible : " + (upCard.isAnAce() ? 11 : visibleScore) + " points.");
        this.displayMessage("-------------------------------------" + "\n");
    }

    public void displayHandAndScoreDealer(Dealer dealer) {
        this.displayMessage(dealer.toString());
    }

    public void displayCardDrawnAndScoreDealer(Card card, int bestScore) {
        this.displayMessage("Le croupier a tiré "   +  unOrUneCardName(card) + ", il a " + bestScore + " points.");
    }

    public void displayDealerFinalScore(int score) {
        this.displayMessage("--- Score Final du Croupier : " + score + " points ---");
    }

    public void displayPlayerStatus(Player p, boolean isFinalScore) {
        this.displayMessage(p.playerToString(isFinalScore));
    }

    public void displayCardDrawnAndScorePlayer(Card card, String scorePlayer) {
        this.displayMessage("Tu as tiré " +  unOrUneCardName(card)     + ". " + scorePlayer);
    }

    public void displayPlayerResult(double gain, double gainInsur, double balance, double bet, boolean insurance) {
        String message;
        if (gain == bet) message = "Égalité : tu récupères ta mise";
        else if (gain > 0) message = "Gagné ! Tu remportes " + gain + " Euros.";
        else message = "Perdu : tu perds ta mise !";
        this.displayMessage(message);

        if (insurance) {
            this.displayMessage("Tu t'es assuré contre un Black Jack du croupier.");
            if(gainInsur > 0){
                this.displayMessage("Le croupier a fait un Blackjack, tu récupères 2 fois ta prime d'assurance, soit " + gainInsur + " Euros");
            }
            else{
                this.displayMessage("Le croupier n'a pas fait de Black Jack, tu ne récupères rien.");
            }
        }
        this.displayMessage("Nouveau Solde : " + balance + " Euros");
        if(balance <= 0.0) {
            this.displayMessage("Tu n'as plus d'argent, tu ne peux plus jouer !");
        }
        this.displayMessage("-------------------------------------");
    }

}
