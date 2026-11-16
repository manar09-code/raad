# Besoins et règles de gestion

## 1. Présentation et périmètre

Ra’ad est une plateforme composée de quatre applications qui partagent une même API et une même base de données :

- une application mobile **Client** (Kotlin) ;
- une application mobile **Livreur** (Kotlin) ;
- un tableau de bord web **Restaurant** ;
- un tableau de bord web **Administrateur**.

L’application est disponible en arabe (dialecte tunisien), en français et en anglais.

**Inclus :** authentification par rôle, catalogue, panier, commande, paiement en deux temps (50 % en ligne, 50 % en espèces ou en ligne), suivi du statut, annulation, livraison, avis, gestion du menu, statistiques.

**Hors périmètre :** suivi GPS en temps réel du livreur, messagerie intégrée (remplacée par un appel téléphonique), vrai paiement bancaire (remplacé par un service de paiement simulé), notifications push.

## 2. Acteurs

| Acteur | Application | Rôle |
|---|---|---|
| Client | Mobile | Commande des repas, paie, suit sa livraison, note |
| Livreur | Mobile | Prend en charge et livre les commandes, encaisse les espèces |
| Restaurant | Web | Gère son menu et traite les commandes |
| Administrateur | Web | Supervise la plateforme |
| Service de paiement | Microservice | Traite les paiements par carte et les remboursements |

## 3. Besoins fonctionnels (BF)

Priorités MoSCoW : **M** = Must (indispensable), **S** = Should (important), **C** = Could (souhaitable).

### 3.1 Comptes et authentification

| ID | Besoin | Acteur | Priorité |
|---|---|---|---|
| BF01 | S’inscrire avec nom, e-mail, téléphone et mot de passe | Client | M |
| BF02 | Se connecter et se déconnecter ; l’accès dépend du rôle | Tous | M |
| BF03 | Modifier son profil et choisir sa langue (arabe, français, anglais) | Tous | S |

### 3.2 Client

| ID | Besoin | Priorité |
|---|---|---|
| BF04 | Consulter la liste des restaurants et filtrer par type de cuisine | M |
| BF05 | Consulter le menu d’un restaurant | M |
| BF06 | Gérer un panier (ajouter, retirer, modifier les quantités) | M |
| BF07 | Passer une commande avec une adresse de livraison | M |
| BF08 | Payer 50 % du montant en ligne par carte bancaire (tout type de carte) | M |
| BF09 | Choisir de régler le solde de 50 % en espèces à la livraison ou en ligne | M |
| BF10 | Suivre le statut de sa commande | M |
| BF11 | Annuler une commande tant que le restaurant ne l’a pas acceptée, avec remboursement du dépôt | S |
| BF12 | Ajouter des restaurants en favoris | C |
| BF13 | Noter le restaurant, le livreur et l’application | S |
| BF14 | Appeler le restaurant ou le livreur depuis l’application | S |
| BF15 | Consulter l’historique de ses commandes | S |

### 3.3 Livreur

| ID | Besoin | Priorité |
|---|---|---|
| BF16 | Voir les commandes prêtes à être livrées | M |
| BF17 | Accepter une livraison | M |
| BF18 | Mettre à jour le statut (commande récupérée, commande livrée) | M |
| BF19 | Consulter les détails de la commande et les contacts du client et du restaurant | M |
| BF20 | Enregistrer l’encaissement des espèces à la livraison | M |

### 3.4 Restaurant

| ID | Besoin | Priorité |
|---|---|---|
| BF21 | Gérer le menu : ajouter, modifier, supprimer un plat, le rendre indisponible | M |
| BF22 | Recevoir et consulter les commandes entrantes | M |
| BF23 | Accepter ou refuser une commande | M |
| BF24 | Marquer une commande comme prête | M |
| BF25 | Modifier les informations du restaurant et son état ouvert ou fermé | S |

### 3.5 Administrateur

| ID | Besoin | Priorité |
|---|---|---|
| BF26 | Consulter un tableau de bord de statistiques (commandes, utilisateurs, chiffre d’affaires) | S |
| BF27 | Gérer les utilisateurs (consulter, modifier, désactiver) | S |
| BF28 | Créer et gérer les restaurants et leurs comptes | M |
| BF29 | Consulter les paiements | S |

### 3.6 Paiement et transversal

| ID | Besoin | Priorité |
|---|---|---|
| BF30 | Débiter le dépôt de 50 % et rembourser en cas d’annulation ou de refus, via le service de paiement | M |
| BF31 | Proposer toutes les interfaces en arabe, français et anglais | M |

## 4. Règles de gestion

| ID | Règle |
|---|---|
| RG01 | Le dépôt est égal à 50 % du total de la commande ; le solde est égal au reste. |
| RG02 | Une commande n’est transmise au restaurant qu’après réussite du paiement du dépôt. |
| RG03 | Le client peut annuler tant que le restaurant n’a pas accepté la commande ; le dépôt est alors remboursé en totalité. |
| RG04 | Si le restaurant refuse la commande, le dépôt est remboursé en totalité. |
| RG05 | Une commande ne peut être prise en charge par un livreur qu’une fois marquée « prête ». |
| RG06 | Seul le livreur assigné peut modifier le statut de livraison d’une commande. |
| RG07 | Un client ne peut noter qu’une commande livrée. |
| RG08 | Un restaurant ne voit et ne modifie que son propre menu et ses propres commandes. |

## 5. Cycle de vie d’une commande

```mermaid
stateDiagram-v2
    [*] --> awaiting_payment
    awaiting_payment --> pending : dépôt payé
    pending --> accepted : restaurant accepte
    pending --> rejected : restaurant refuse (remboursement)
    pending --> cancelled : client annule (remboursement)
    accepted --> ready : restaurant marque prête
    ready --> picked_up : livreur récupère
    picked_up --> delivered : livreur livre
    delivered --> [*]
    rejected --> [*]
    cancelled --> [*]
```

Statuts : `awaiting_payment` (à payer), `pending` (en attente), `accepted` (acceptée), `ready` (prête), `picked_up` (en livraison), `delivered` (livrée), `rejected` (refusée), `cancelled` (annulée).

## 6. Besoins non fonctionnels (BNF)

Les valeurs chiffrées sont des cibles raisonnables pour un projet académique.

| ID | Catégorie | Exigence |
|---|---|---|
| BNF01 | Performance | Les réponses de l’API arrivent en moins de 2 secondes dans des conditions normales. |
| BNF02 | Performance | La liste des restaurants et les menus s’affichent en moins de 3 secondes dans l’application. |
| BNF03 | Sécurité | Les mots de passe sont stockés hachés (bcrypt) et jamais en clair. |
| BNF04 | Sécurité | L’authentification utilise des jetons JWT et chaque route de l’API vérifie le rôle de l’utilisateur. |
| BNF05 | Sécurité | Aucune donnée de carte bancaire n’est stockée par l’API ni par la base de données : seul le service de paiement les traite. |
| BNF06 | Sécurité | Les échanges avec l’API se font en HTTPS en production. |
| BNF07 | Ergonomie | L’interface est simple, cohérente et utilisable sans formation, avec une charte graphique commune aux applications. |
| BNF08 | Internationalisation | Les interfaces sont disponibles en arabe (affichage de droite à gauche), français et anglais. |
| BNF09 | Compatibilité | L’application mobile fonctionne sur Android 8.0 (API 26) et plus ; les applications web fonctionnent sur les navigateurs récents. |
| BNF10 | Fiabilité | Un paiement n’est jamais débité deux fois pour la même commande, et le statut d’une commande reste cohérent avec ses paiements. |
| BNF11 | Disponibilité | La base de données est hébergée dans le cloud (MongoDB Atlas). |
| BNF12 | Maintenabilité | Le code est organisé en couches (routes, modèles, écrans), commenté et compréhensible. |
| BNF13 | Maintenabilité | Le projet est versionné avec Git sur GitHub. |
| BNF14 | Évolutivité | Le service de paiement est isolé derrière une interface unique pour pouvoir être remplacé par une vraie passerelle. |
| BNF15 | Portabilité | L’API et le service de paiement se configurent par variables d’environnement. |
