# Blackjack en Java et IA probabiliste

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Paradigm](https://img.shields.io/badge/Paradigm-OOP%20%26%20Procedural-blue?style=for-the-badge)
![AI](https://img.shields.io/badge/AI-Monte--Carlo%20Simulation-brightgreen?style=for-the-badge)
![License](https://img.shields.io/badge/License-MIT-gray?style=for-the-badge)

Jeu de Blackjack en console écrit en Java, avec les règles de casino classiques (mises, double mise, assurance, abandon) et une IA qui joue selon des probabilités calculées par simulation de Monte-Carlo.

Le dépôt contient aussi l'historique de la refonte du projet : on est parti d'une première version procédurale dans `src/legacy` avant de tout réécrire en orienté objet dans `src/oop`, puis d'ajouter un mode de simulation automatique pour mesurer la rentabilité de l'IA sur des milliers de parties.

## Aperçu

![Démonstration du Blackjack en console](docs/demo.png)

## Fonctionnalités

- **Règles de casino**
  - Sabot configurable de 1 à 8 jeux de 52 cartes avec mélange aléatoire.
  - Calcul automatique de la valeur de l'As (1 ou 11) et détection du Blackjack naturel.
  - Actions gérées : *Hit*, *Stand*, *Double Down* (double mise avec une seule carte tirée), *Insurance* (contre un As du croupier) et *Surrender* (abandon contre récupération de la moitié de la mise).
- **Deux modes d'exécution**
  - **Mode interactif** : de 1 à 6 joueurs en console (humains et/ou bots).
  - **Mode simulation** : enchaînement automatique de milliers de parties pour tester la stratégie de l'IA jusqu'à une condition d'arrêt (ruine, capital doublé ou limite de tours).
- **Séparation des rôles** : les entités de jeu (`Player`, `Dealer`, `Shoe`), la prise de décision (`IA`) et l'affichage console (`UserInterface`) sont découplés.

## Fonctionnement de l'IA

Les choix de l'IA reposent sur l'espérance de gain calculée à partir de simulations :

1. **Simulations de Monte-Carlo (`computeDealerScoreProba`)** : le programme pré-calcule 100 000 tours de croupier pour chaque carte visible possible (de l'As au 10) et remplit la matrice `dealerScoreProba[10][7]`.
2. **Espérance de gain** : calcul du gain moyen en restant (`gainExpectedIfStands[score][dealerCard]`) et en tirant une carte (`gainExpectedIfDraws[minScore][hasAce][dealerCard]`) sur les 13 valeurs possibles du sabot.
3. **Règles de décision**
   - *Hit* vs *Stand* : choix de l'action avec la meilleure espérance ($E(\text{Tirer}) > E(\text{Rester})$).
   - *Surrender* : déclenché si l'espérance de la main descend sous $-0.5$.
   - *Insurance* : toujours refusée, son espérance étant négative sur le long terme.

## Structure du projet

```text
blackjack-java-engine/
├── .gitignore
├── README.md
├── docs/
│   └── demo.png                # Capture d'écran du terminal
└── src/
    ├── legacy/                 # Première version procédurale (tableaux primitifs)
    │   ├── Blackjack.java
    │   └── ExtendedBlackjack.java
    └── oop/                    # Version orientée objet et IA
        ├── BlackjackMain.java  # Point d'entrée et menus
        ├── BlackjackGame.java  # Boucle de jeu et déroulement des manches
        ├── Player.java         # Joueur (solde, mises, actions)
        ├── Dealer.java         # Croupier (tire tant que score < 17)
        ├── Shoe.java           # Sabot multi-paquets
        ├── CardSequence.java   # Gestion interne des listes de cartes
        ├── Card.java           # Carte immuable
        ├── Hand.java           # Calcul du score optimal d'une main
        ├── IA.java             # Simulations Monte-Carlo et décisions
        └── UserInterface.java  # Entrées/sorties console
```

## Installation et lancement

### Prérequis

- JDK 17 ou supérieur
- Git

### 1. Cloner le dépôt

```bash
git clone [https://github.com/Matis-Chedru/blackjack-java-engine.git](https://github.com/Matis-Chedru/blackjack-java-engine.git)
cd blackjack-java-engine
```

### 2. Compiler et lancer

```bash
# Version orientée objet (recommandée)
javac -d bin src/oop/*.java
java -cp bin BlackjackMain
```

```bash
# Ancienne version procédurale (optionnel)
javac -d bin src/legacy/*.java
java -cp bin ExtendedBlackjack
```

## Auteurs et contexte

Projet réalisé en binôme en **BUT Informatique (parcours RACDV)** à l'**IUT de Montpellier-Sète**.

- [**Matis Chedru**](https://github.com/Matis-Chedru) : déroulement des parties (`BlackjackGame`), gestion des joueurs (`Player`), règles de calcul des gains et intégration des décisions de l'IA.
- **Tiphaine Greze** : structures de cartes et entités (`Card`, `CardSequence`, `Shoe`, `Hand`, `Dealer`) et calcul des matrices Monte-Carlo (`computeLineDealerSP`, `checkSameProba`).
