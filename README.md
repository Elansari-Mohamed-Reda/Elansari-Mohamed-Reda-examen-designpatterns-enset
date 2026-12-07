# Expéditions logistiques — Examen Design Patterns (ENSET)

Implémentation Java du système d'expédition décrit dans le sujet d'examen
« Design Patterns » (Pr. Youssfi, ENSET) : préparation et suivi de colis
entre sites, calcul de coût par tronçon, états d'expédition, notifications,
options cumulables et aspects AOP (journalisation, contrôle d'accès).

## Technologies

| Élément | Choix |
| --- | --- |
| Langage | Java 17 |
| Build | Maven (wrapper fourni : `mvnw.cmd` sous Windows, `./mvnw` sous Linux/macOS) |
| AOP | AspectJ 1.9.22, tissage à la compilation (`aspectj-maven-plugin`) |
| Tests | JUnit 5 |
| Interface graphique | JavaFX 17 (proposition, séparée du modèle) |

Aucun Maven installé n'est requis : utilisez le wrapper.

## Compilation et tests

```bat
mvnw.cmd test
```

Résultat vérifié : **38 tests, 0 échec** (`BUILD SUCCESS`).
Les tests couvrent les validations (poids/distance strictement positifs),
la continuité d'itinéraire, les formules Standard/Express, le remplacement
de politique, l'arrondi au gramme et la conversion centimes/DH de
l'adaptateur, les options seules et cumulées, la somme dans
`estimerCout()`, les transitions d'état autorisées/refusées, l'abonnement
et la notification, la journalisation AOP et le contrôle d'accès AOP
(AGENT autorisé, autres rôles refusés avec état inchangé).

## Démonstration console

```bat
mvnw.cmd exec:java
```

Reproduit l'exemple du sujet (Casablanca —90 km→ Rabat —45 km→ Kénitra,
colis de 10 kg) : coût estimé, essai d'expédition refusé pour un CLIENT,
puis expédition et livraison confirmées avec un AGENT, avec notifications
du tableau de bord et du service d'information client.

## Interface JavaFX

```bat
mvnw.cmd javafx:run
```

Proposition d'interface (paquet `ma.enset.logistique.ui`) : formulaire de
création d'expédition, ajout de tronçons (sites, distance, politique
tarifaire, options), estimation du coût, boutons d'expédition et de
confirmation de livraison, journal du tableau de bord. Le rôle connecté
choisi dans l'interface conditionne l'accès aux opérations sensibles via
l'aspect AOP de contrôle d'accès.

## Patterns réellement implémentés

| Pattern | Rôle dans le modèle |
| --- | --- |
| **Strategy** | `PolitiqueTarifaire` (Standard : `5 + 0,08·d + 1,50·p` ; Express : `10 + 0,12·d + 2·p`, en DH) remplaçable sur chaque `Troncon` sans modifier son code. |
| **Adapter** | `AdaptateurAncienCalculateur` rend l'ancien calculateur `prixCentimes(int, double)` (grammes, centimes) utilisable comme politique : arrondi au gramme le plus proche (`Math.round(poidsKg × 1000)`), conversion centimes → DH (`/ 100`). |
| **State** | `EtatPreparation` → `EtatEnTransit` → `EtatLivree` ; seul Préparation autorise la modification de l'itinéraire ; tout appel non autorisé est refusé sans changement d'état. |
| **Observer** | `ObservateurExpedition` : abonnement/désabonnement, notification à chaque changement d'état réussi (tableau de bord, service client). |
| **Decorator** | `SuiviRenforce` (+3 DH) et `ManutentionSpeciale` (+7 DH) enveloppent le calcul d'un tronçon ; options cumulables ajoutées dynamiquement. |

Aspects AOP (AspectJ) :

- **Journalisation** : intercepte toutes les méthodes publiques du modèle,
  consigne le nom de la méthode et l'issue (succès ou exception), relance
  les exceptions inchangées. Journal consultable via
  `JournalisationAspect.getInstance().getJournal()`.
- **Contrôle d'accès** : protège `expedier()` et `confirmerLivraison()` ;
  seul le rôle **AGENT** (contexte explicite `ContexteSecurite`, aucun rôle
  accordé par défaut) est autorisé ; un refus ne change aucun état.

## Structure

```
src/main/java/ma/enset/logistique/
├── model/          Site, Colis, Troncon, Expedition, ElementTarifaire
│   ├── etat/       EtatExpedition, EtatPreparation, EtatEnTransit, EtatLivree
│   └── options/    DecorateurOption, SuiviRenforce, ManutentionSpeciale
├── tarification/   PolitiqueTarifaire, PolitiqueStandard, PolitiqueExpress,
│                   AncienCalculateurTarifaire, AdaptateurAncienCalculateur
├── observation/    ObservateurExpedition, TableauDeBord, ServiceInformationClient
├── securite/       Role, Utilisateur, ContexteSecurite, AccesRefuseException
├── aop/            JournalisationAspect, ControleAccesAspect, EntreeJournal
├── demo/           ApplicationConsole (démonstration)
└── ui/             ExpeditionApplication (JavaFX)
Rapport_Examen_DesignPatterns_Elansari_Mohamed_Reda.pdf   (diagramme UML et captures des tests intégrés)
```

## Décisions d'implémentation documentées

- L'identité d'un `Site` est son **code** : la continuité d'itinéraire
  compare les codes (deux objets `Site` de même code désignent le même site).
- Un tronçon reliant un site à lui-même est refusé à la construction.
- Les montants sont manipulés en `double` DH (pas d'arrondi monétaire
  appliqué aux formules du sujet ; seul l'adaptateur arrondit au gramme
  et convertit les centimes).
- La formule interne de l'ancien calculateur reconstitué est un exemple
  plausible ; l'objet de l'exercice est l'adaptation de son API.
- Dépôt privé pendant l'épreuve ; il sera rendu public par le propriétaire
  à la fin. Le Google Sheet fourni par l'établissement n'est pas rempli ici
  (lien non disponible dans les informations transmises).
