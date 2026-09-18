import java.util.Random;

/**
 * Structure de données de base stockant une suite de cartes.
 * Utilisée à la fois pour les mains (Hand) et pour le sabot (Shoe).
 */
public class CardSequence {

    private Card[] seq;         // Tableau de stockage des objets Card
    private int nbCards;        // Nombre effectif de cartes actuellement dans la séquence
    private boolean isInAHand;  // Distingue le comportement (Main vs Sabot)

    public static Random random = new Random();

    /**
     * Pré-requis : nbCardsMax >= 0
     * @param nbCardsMax Capacité maximale du tableau.
     * @param isInAH Indique si la séquence appartient à une main (true) ou un sabot (false).
     */
    public CardSequence(int nbCardsMax, boolean isInAH){
        this.seq = new Card[nbCardsMax];
        this.nbCards = 0;
        this.isInAHand = isInAH;
    }

    /**
     * Action : Réinitialise la séquence.
     * Si c'est une main, elle devient vide.
     * Si c'est un sabot, elle redevient pleine et est mélangée.
     */
    public void reset(){
        if(this.isInAHand){
            // Vider la main
            for (int i = 0; i < this.nbCards; i++) {
                this.seq[i] = null;
            }
            this.nbCards = 0;
        } else {
            // Remet le sabot à 0 : dans ce cas, le reset vide juste les compteurs.
            // La logique de remplissage spécifique aux "decks" doit être gérée ailleurs ou via addCard
            // MAIS comme on ne peut pas modifier la signature, on vide tout ici pour le sabot aussi,
            // et on s'attend à ce que le code appelant (Shoe) refasse le plein via addCard.
            for (int i = 0; i < this.nbCards; i++) {
                this.seq[i] = null;
            }
            this.nbCards = 0;
        }
    }

    /**
     * @return Chaîne listant le nom de toutes les cartes présentes.
     */
    public String toString(){
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < this.nbCards; i++) {
            if (this.seq[i] != null) {
                sb.append(this.seq[i].toString()).append(" ");
            }
        }
        return sb.toString();
    }

    /**
     * Pré-requis : this.nbCards < this.seq.length
     * Action : Ajoute une carte à la fin de la séquence.
     * @param newCard La carte à ajouter.
     */
    public void addCard(Card newCard){
        if (this.nbCards < this.seq.length) {
            this.seq[this.nbCards] = newCard;
            this.nbCards++;
        }
    }

    /**
     * Pré-requis : this.nbCards > 0
     * Action : Retire et renvoie la dernière carte de la séquence.
     * @return La carte retirée.
     */
    public Card removeCard(){
        if (this.nbCards == 0) return null;

        int lastIndex = this.nbCards - 1;
        Card c = this.seq[lastIndex];

        this.seq[lastIndex] = null;
        this.nbCards--;

        return c;
    }

    /**
     * Pré-requis : this.isInAHand = false
     * Action : Mélange aléatoirement les cartes du tableau (algorithme de permutation).
     */
    public void shuffleCards(){
        for (int i = this.nbCards - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Card temp = this.seq[i];
            this.seq[i] = this.seq[j];
            this.seq[j] = temp;
        }
    }

} // end class CardSequence
