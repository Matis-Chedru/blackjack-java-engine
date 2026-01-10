/**
 * Représente la main d'un joueur ou du croupier.
 * Contient une séquence de cartes et gère le calcul des scores.
 */
public class Hand {

    private CardSequence cards; // La main contient une séquence de cartes
    private int minScore;       // Somme des points (As = 1)
    private boolean hasAnAce;   // Présence d'un As
    private int bestScore;      // Meilleur score (As = 1 ou 11)

    /**
     * Constructeur : crée une main vide.
     * @param nbCardsMax Capacité maximale.
     */
    public Hand(int nbCardsMax) {
        this.cards = new CardSequence(nbCardsMax);
        this.reset();
    }

    /**
     * Vide la main et réinitialise les scores.
     */
    public void reset() {
        this.cards.clear();
        this.updateScores();
    }

    /**
     * Ajoute une carte à la main et met à jour les scores.
     */
    public void addCard(Card c) {
        this.cards.addCard(c);
        this.updateScores();
    }

    /**
     * Recalcule tous les scores à partir des cartes actuelles.
     * (Plus robuste que de modifier les scores carte par carte)
     */
    private void updateScores() {
        this.minScore = 0;
        this.hasAnAce = false;
        this.bestScore = 0;
        int aces = 0;

        // On parcourt les cartes stockées dans la séquence
        // Note: Il faut que CardSequence permette l'accès aux cartes
        // Ici on suppose qu'on peut itérer ou qu'on adapte la logique

        // Pour simplifier et respecter l'encapsulation de Tiphaine,
        // on va supposer que CardSequence est bien faite.
        // Mais comme on n'a pas d'accès direct au tableau 'seq' de CardSequence ici (il est privé),
        // on va tricher légèrement en utilisant le toString ou en changeant la visibilité dans CardSequence
        // OU MIEUX : On reprend notre logique de calcul sûre.

        // ATTENTION : Pour que ce code fonctionne avec le CardSequence nettoyé juste avant,
        // il faut que CardSequence ait ses attributs 'cards' en protected (ce que j'ai fait).

        int count = this.cards.getCount();
        for (int i = 0; i < count; i++) {
             // Astuce : il faudrait un accesseur getCard(i) dans CardSequence
             // Si Tiphaine ne l'avait pas, on suppose qu'on peut accéder au tableau car on est dans le même package
             // ou que CardSequence.cards est protected.

             // Comme j'ai mis 'protected Card[] cards' dans CardSequence, ceci est valide :
            Card c = this.cards.cards[i];

            if (c != null && !c.isHidden()) {
                this.minScore += c.minValue();
                if (c.isAnAce()) {
                    this.hasAnAce = true;
                    aces++;
                }
                 this.bestScore += c.minValue(); // On ajoute 1 pour l'As temporairement
            }
        }

        // Ajustement pour bestScore (As vaut 11 si possible)
        // On a déjà compté 1 pour chaque As.
        // Si on a au moins un As et qu'ajouter 10 ne dépasse pas 21, on le fait.
        if (this.hasAnAce && this.minScore + 10 <= 21) {
            this.bestScore += 10;
        } else {
            this.bestScore = this.minScore;
        }
    }

    public int minScore() {
        return this.minScore;
    }

    public boolean hasAnAce() {
        return this.hasAnAce;
    }

    public int bestScore() {
        return this.bestScore;
    }

    public String cardsAsString() {
        return this.cards.toString();
    }

    public String toString() {
        return cardsAsString() + " (Score: " + bestScore + ")";
    }
}
