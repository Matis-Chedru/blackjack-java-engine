/**
 * Classe principale (Point d'entrée) gérant le menu global, la configuration
 * des joueurs et le lancement des sessions de jeu.
 */
public class BlackjackMain {

    /**
     * Action : Initialise les interfaces, gère le menu et configure la partie.
     */
    public static void main(String[] args) {
        // Pré-calcul des probabilités IA
        IA.computeGainExpectedIfDraws();

        // Initialisation des interfaces (ui standard, uj silencieuse)
        UserInterface ui = new UserInterface();
        UserInterface uj = new UserInterface(false);

        int nbPlayers;
        int decksNumber;
        double coefBlackjack = 3.0; // Valeur par défaut
        double initialBalance = 0.0; // Initialisation par défaut
        Player[] players;
        int choice;

        do {
            ui.displayMessage("Bienvenue au jeu du blackjack !");
            ui.displayMessage("----------------------------------------");
            ui.displayMessage("Tu peux : ");
            ui.displayMessage(" 1 : jouer au Blackjack (joueurs humains ou ordinateur)");
            ui.displayMessage(" 2 : tester l'efficacité de la stratégie");
            ui.displayMessage(" 3 : terminer");

            choice = ui.askForGeneralChoice();

            if (choice < 3) {

                // --- CAS 1 : JEU STANDARD INTERACTIF ---
                if (choice == 1) {
                    ui.displayMessage("Pour un joueur ordinateur, ses choix seront affichés,");
                    ui.displayMessage("vous devrez taper sur la touche entrée pour continuer.");
                    ui.displayMessage("Il va miser 1 € à chaque partie (ou son solde si celui-ci est inférieur à 1 €).");

                    nbPlayers = ui.askForPlayersNumber();
                    decksNumber = ui.askForDecksNumber();
                    players = new Player[nbPlayers];

                    for (int i = 0; i < nbPlayers; i++) {
                        ui.displayMessage("\nJoueur " + (i+1));
                        boolean isHuman = ui.askForBeingHuman();
                        initialBalance = ui.askForStartingBalance();
                        players[i] = new Player(i+1, isHuman, initialBalance, ui);
                    }
                    coefBlackjack = 3.0; // Valeur par défaut
                }

                // --- CAS 2 : TEST DE STRATÉGIE (SIMULATION) ---
                else {
                    nbPlayers = 1;
                    decksNumber = 8;
                    players = new Player[1];

                    ui.displayMessage("Tu es le joueur ordinateur.");
                    ui.displayMessage("Tu vas miser 1 € à chaque partie.");
                    ui.displayMessage("Arrêt si : Ruine, Solde doublé, ou limite de parties.");

                    boolean isHuman = false;

                    ui.displayMessage("");
                    initialBalance = ui.askForStartingBalance();

                    // Utilisation de l'interface silencieuse 'uj' pour le joueur IA
                    players[0] = new Player(1, isHuman, initialBalance, uj);

                    ui.displayMessage("Configuration de la simulation...");
                    ui.displayMessage("");
                    coefBlackjack = ui.askForCoefBlackjack();
                }

                // --- LANCEMENT DE LA PARTIE ---

                boolean displayRounds = (choice == 1);
                // Si simulation (choix 2), on utilise l'interface silencieuse pour le dealer aussi
                UserInterface uiGame = displayRounds ? ui : uj;

                Dealer dealer = new Dealer(new Shoe(decksNumber), uiGame);

                BlackjackGame game = new BlackjackGame(players, dealer, displayRounds, uiGame, coefBlackjack, initialBalance);
                game.play();
            }
        } while (choice < 3);

        ui.displayMessage("Au revoir !");
        System.exit(0);
    }
}
