# Java Blackjack Engine & Statistical AI ♠️

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Paradigm](https://img.shields.io/badge/Paradigm-OOP%20%26%20Procedural-blue?style=for-the-badge)
![AI](https://img.shields.io/badge/AI-Monte--Carlo%20Simulation-brightgreen?style=for-the-badge)
![License](https://img.shields.io/badge/License-MIT-gray?style=for-the-badge)

Moteur de jeu complet de Blackjack en console développé en Java. Le projet simule fidèlement les règles du casino (mises, double mise, assurance, abandon) et intègre une **intelligence artificielle probabiliste basée sur 100 000 simulations Monte-Carlo**.

Ce dépôt illustre une démarche de refactorisation logicielle complète : le passage d'une implémentation impérative/procédurale initiale à une **architecture Orientée Objet robuste et modulaire**, dotée d'un banc d'essai statistique pour évaluer la rentabilité d'une stratégie de jeu sur le long terme.

---

## 📸 Aperçu

![Démonstration du Blackjack en console](docs/demo.png)

---

## 🌟 Fonctionnalités Clés

* **Règles officielles de casino :**
  * Sabot réaliste et paramétrable (1 à 8 jeux de 52 cartes) avec brassage aléatoire.
  * Gestion dynamique de la valeur de l'As (1 ou 11 points) et détection instantanée du Blackjack naturel.
  * Actions du joueur : *Hit*, *Stand*, *Double Down* (double mise avec tirage d'une carte unique), *Insurance* (assurance contre l'As visible du croupier) et *Surrender* (abandon pour sauver la moitié de la mise).
* **Modes de jeu hybrides :**
  * **Mode interactif :** Prise en charge de 1 à 6 joueurs (humains et/ou agents IA autonomes) sur console.
  * **Banc d'essai statistique :** Simulation automatisée de milliers de parties pour tester la stratégie de l'IA (conditions d'arrêt : ruine, doublement du capital ou seuil de parties atteint).
* **Architecture découplée :** Séparation stricte entre les entités métier (`Player`, `Dealer`, `Shoe`), le moteur décisionnel (`IA`) et les flux d'entrées/sorties (`UserInterface`).

---

## 🧠 Modélisation de l'IA (Simulation de Monte-Carlo)

L'agent IA ne repose pas sur de simples conditions arbitraires, mais sur le calcul rigoureux de l'**espérance mathématique de gain** :

1. **Simulation de Monte-Carlo (`computeDealerScoreProba`) :**
   * Pré-calcul statistique exécutant **100 000 simulations** de tours du croupier pour chaque carte visible possible (de l'As au 10).
   * Construction d'une matrice de probabilités de distribution des scores finaux du croupier (`dealerScoreProba[10][7]`).
2. **Matrices d'espérance conditionnelle :**
   * Calcul de l'espérance de gain en cas d'arrêt (`gainExpectedIfStands[score][dealerCard]`).
   * Calcul de l'espérance de gain en cas de tirage (`gainExpectedIfDraws[minScore][hasAce][dealerCard]`) en intégrant l'ensemble des 13 cartes potentielles du sabot.
3. **Prise de décision rationnelle :**
   * **Hit vs Stand :** Choix systématique de l'action maximisant l'espérance de gain ($E(\text{Tirer}) > E(\text{Rester})$).
   * **Surrender :** Déclenché automatiquement lorsque l'espérance de gain de la main est strictement inférieure à $-0.5$.
   * **Insurance :** Refus systématique basé sur l'espérance négative prouvée de ce pari secondaire sur le long terme.

---

## 🏗 Architecture du Projet

```text
blackjack-java-engine/
├── .gitignore
├── README.md
├── docs/
│   └── demo.png                # Capture d'écran du terminal
└── src/
    ├── legacy/                 # Version procédurale initiale (tableaux primitifs)
    │   ├── Blackjack.java
    │   └── ExtendedBlackjack.java
    └── oop/                    # Architecture Orientée Objet & IA
        ├── BlackjackMain.java  # Point d'entrée, menus et configuration des modes
        ├── BlackjackGame.java  # Contrôleur de flux et cycle de jeu
        ├── Player.java         # Modélisation du joueur (balance, mise, décisions)
        ├── Dealer.java         # Croupier avec règle de tirage stricte (< 17)
        ├── Shoe.java           # Gestion du sabot multi-paquets
        ├── CardSequence.java   # Structure de données sous-jacente des cartes
        ├── Card.java           # Modélisation immuable d'une carte
        ├── Hand.java           # Calcul dynamique et optimal des scores
        ├── IA.java             # Moteur probabiliste et arbre de décision
        └── UserInterface.java  # Abstraction des entrées/sorties console
```

---

## 🚀 Installation & Exécution

### Prérequis
* **JDK 17** ou supérieur.
* Git.

### 1. Cloner le dépôt
```bash
git clone [https://github.com/Matis-Chedru/blackjack-java-engine.git](https://github.com/Matis-Chedru/blackjack-java-engine.git)
cd blackjack-java-engine
```

### 2. Compilation
```bash
# Compilation de la version Orientée Objet
javac -d bin src/oop/*.java
```

### 3. Lancement
```bash
# Lancement de l'application principale
java -cp bin BlackjackMain

# (Optionnel) Exécution de l'ancienne version procédurale
javac -d bin src/legacy/*.java
java -cp bin ExtendedBlackjack
```

---

## 👥 Auteurs & Contexte Académique

Projet universitaire réalisé en binôme dans le cadre du **BUT Informatique (parcours RACDV)** à l'**IUT de Montpellier**.

* [**Matis CHEDRU**](https://github.com/Matis-Chedru) : Contrôleur de partie (`BlackjackGame`), gestion des joueurs (`Player`), formalisation des règles de gain et intégration des algorithmes de décision de l'IA.
* **Tiphaine GREZE** : Modélisation des structures de données (`Card`, `CardSequence`, `Shoe`, `Hand`, `Dealer`) et calculs de la matrice de simulation Monte-Carlo (`computeLineDealerSP`, `checkSameProba`).
