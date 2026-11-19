# Product backlog

Estimations en points de complexité (suite de Fibonacci : 1, 2, 3, 5, 8). Total : **108 points**, dont 81 en priorité Must, 25 en Should et 2 en Could. Priorités MoSCoW : M = Must, S = Should, C = Could.

## E1 – Authentification et profil

| ID | User story | BF | Priorité | Points |
|---|---|---|---|---|
| US01 | En tant que client, je veux créer un compte afin de pouvoir commander. | BF01 | M | 3 |
| US02 | En tant qu’utilisateur, je veux me connecter et me déconnecter afin d’accéder à l’espace de mon rôle. | BF02 | M | 5 |
| US03 | En tant qu’utilisateur, je veux modifier mon profil et ma langue afin d’adapter l’application à mes besoins. | BF03 | S | 2 |

## E2 – Catalogue

| ID | User story | BF | Priorité | Points |
|---|---|---|---|---|
| US04 | En tant que client, je veux consulter les restaurants et filtrer par cuisine afin de trouver ce que je veux manger. | BF04 | M | 3 |
| US05 | En tant que client, je veux consulter le menu d’un restaurant afin de choisir mes plats. | BF05 | M | 2 |
| US06 | En tant que client, je veux gérer mon panier afin de préparer ma commande. | BF06 | M | 3 |
| US07 | En tant que client, je veux ajouter des restaurants en favoris afin de les retrouver rapidement. | BF12 | C | 2 |

## E3 – Commande et paiement

| ID | User story | BF | Priorité | Points |
|---|---|---|---|---|
| US08 | En tant que client, je veux valider ma commande avec mon adresse afin d’être livré. | BF07 | M | 3 |
| US09 | En tant que client, je veux payer 50 % par carte à la commande afin de la confirmer. | BF08, BF30 | M | 8 |
| US10 | En tant que client, je veux choisir de payer le solde en espèces ou en ligne afin d’utiliser le moyen qui me convient. | BF09 | M | 3 |
| US11 | En tant que client, je veux suivre le statut de ma commande afin de savoir où elle en est. | BF10 | M | 3 |
| US12 | En tant que client, je veux annuler ma commande avant son acceptation et être remboursé afin de ne rien perdre en cas de changement d’avis. | BF11, BF30 | S | 5 |
| US13 | En tant que client, je veux consulter l’historique de mes commandes afin de recommander facilement. | BF15 | S | 2 |
| US14 | En tant que client, je veux noter le restaurant et le livreur après la livraison afin de partager mon avis. | BF13 | S | 3 |
| US15 | En tant que client, je veux appeler le restaurant ou le livreur afin de les contacter en cas de besoin. | BF14 | S | 1 |

## E4 – Livraison

| ID | User story | BF | Priorité | Points |
|---|---|---|---|---|
| US16 | En tant que livreur, je veux voir les commandes prêtes afin de choisir celles à livrer. | BF16 | M | 2 |
| US17 | En tant que livreur, je veux accepter une livraison afin de m’en charger. | BF17 | M | 3 |
| US18 | En tant que livreur, je veux consulter les détails et les contacts de la commande afin de la livrer au bon endroit. | BF19 | M | 2 |
| US19 | En tant que livreur, je veux mettre à jour le statut afin d’informer le client. | BF18 | M | 3 |
| US20 | En tant que livreur, je veux enregistrer l’encaissement des espèces afin de clôturer la commande. | BF20 | M | 3 |

## E5 – Gestion du restaurant

| ID | User story | BF | Priorité | Points |
|---|---|---|---|---|
| US21 | En tant que restaurant, je veux gérer mon menu afin de proposer mes plats à jour. | BF21 | M | 5 |
| US22 | En tant que restaurant, je veux voir les commandes entrantes afin de les préparer. | BF22 | M | 3 |
| US23 | En tant que restaurant, je veux accepter ou refuser une commande afin de gérer ma capacité. | BF23 | M | 3 |
| US24 | En tant que restaurant, je veux marquer une commande comme prête afin de prévenir les livreurs. | BF24 | M | 1 |
| US25 | En tant que restaurant, je veux modifier mes informations et mon état ouvert ou fermé afin de refléter ma disponibilité. | BF25 | S | 2 |

## E6 – Administration

| ID | User story | BF | Priorité | Points |
|---|---|---|---|---|
| US26 | En tant qu’administrateur, je veux créer et gérer les restaurants et leurs comptes afin d’alimenter la plateforme. | BF28 | M | 3 |
| US27 | En tant qu’administrateur, je veux gérer les utilisateurs afin de contrôler les accès. | BF27 | S | 3 |
| US28 | En tant qu’administrateur, je veux consulter des statistiques afin de suivre l’activité. | BF26 | S | 5 |
| US29 | En tant qu’administrateur, je veux consulter les paiements afin de vérifier les transactions. | BF29 | S | 2 |

## E7 – Socle technique et transversal

| ID | User story | BF / BNF | Priorité | Points |
|---|---|---|---|---|
| US30 | En tant que développeur, je veux mettre en place l’API, la base MongoDB Atlas et la structure du projet afin d’avoir un socle commun. | BNF11, BNF12, BNF13 | M | 5 |
| US31 | En tant que développeur, je veux un service de paiement simulé (cartes de test, débit, remboursement) afin d’intégrer le paiement. | BF30, BNF14 | M | 5 |
| US32 | En tant qu’utilisateur, je veux utiliser l’application en arabe, français ou anglais afin de la comprendre. | BF31, BNF08 | M | 5 |
| US33 | En tant que développeur, je veux des données de démonstration (restaurants tunisiens, plats, comptes de test) afin de présenter l’application. | – | M | 2 |
| US34 | En tant que développeur, je veux un contrôle d’accès par rôle sur l’API afin de protéger les données. | BNF04, RG08 | M | 3 |

## Critères d’acceptation des stories clés

**US09 – Paiement du dépôt**

- Le montant débité est exactement 50 % du total de la commande.
- Si le paiement échoue, la commande reste « à payer » et le restaurant ne la voit pas.
- Si le paiement réussit, la commande passe à « en attente » et apparaît chez le restaurant.
- Aucun numéro de carte n’est enregistré dans la base de données de l’application.

**US12 – Annulation**

- Le bouton d’annulation est visible uniquement quand la commande est « en attente ».
- Après l’annulation, le dépôt est remboursé en totalité et la commande passe à « annulée ».
- Une commande déjà acceptée ne peut plus être annulée par le client.

**US23 – Acceptation ou refus**

- Le restaurant voit uniquement ses propres commandes.
- Un refus rembourse automatiquement le dépôt et informe le client.

**US20 – Encaissement du solde**

- Si le client a choisi les espèces, le livreur confirme l’encaissement à la livraison et le paiement du solde est enregistré.
- Si le client a choisi le paiement en ligne, le solde est débité par le service de paiement avant la clôture de la commande.

## Définition de « terminé »

Une user story est terminée lorsque :

- la fonctionnalité marche de bout en bout (application, API et base de données) ;
- les règles de gestion associées sont respectées ;
- les textes sont disponibles dans les trois langues ;
- le code est poussé sur GitHub ;
- le comportement a été testé manuellement avec les comptes de démonstration.

## Avancement

Toutes les user stories sont terminées et testées de bout en bout (application, API et base de données).

| Epic | Stories | Points terminés |
|---|---|---|
| E1 – Authentification et profil | US01 à US03 | 10 sur 10 |
| E2 – Catalogue | US04 à US07 | 10 sur 10 |
| E3 – Commande et paiement | US08 à US15 | 28 sur 28 |
| E4 – Livraison | US16 à US20 | 13 sur 13 |
| E5 – Gestion du restaurant | US21 à US25 | 14 sur 14 |
| E6 – Administration | US26 à US29 | 13 sur 13 |
| E7 – Socle technique et transversal | US30 à US34 | 20 sur 20 |
| **Total** | **34 stories** | **108 sur 108** |
