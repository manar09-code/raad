# Présentation de Ra’ad

Contenu des 7 diapositives de la présentation (15 minutes).

## 1. Ra’ad

Application de livraison de repas en Tunisie. Projet de développement mobile, Kotlin.

## 2. Une plateforme, quatre applications

Ra’ad signifie « tonnerre » en arabe : commander auprès de restaurants tunisiens et être livré rapidement.

| Application | Plateforme | Rôle |
|---|---|---|
| Client | Mobile | Commander, payer et suivre sa livraison |
| Livreur | Mobile | Prendre des commandes et les livrer |
| Restaurant | Web | Gérer son menu et ses commandes |
| Administrateur | Web | Superviser toute la plateforme |

## 3. Ce que chaque rôle peut faire

- **Client :** inscription et connexion, parcourir restaurants et menus, commander et payer 50 % en ligne, suivre, annuler, noter.
- **Livreur :** voir les commandes disponibles, accepter une livraison, mettre à jour le statut, encaisser le solde en espèces.
- **Restaurant :** gérer le menu, recevoir les commandes, accepter ou refuser, marquer comme prête.
- **Administrateur :** statistiques, gestion des utilisateurs, gestion des restaurants, suivi des paiements.

## 4. Architecture

Quatre applications (client et livreur en Kotlin, restaurant et administrateur en web) communiquent avec une API REST (Node.js, Express, JWT, vérification des rôles). L’API accède à MongoDB Atlas et au service de paiement (passerelle simulée). Voir [architecture.md](architecture.md).

## 5. Du panier à la livraison

Statuts : À payer → En attente → Acceptée → Prête → En livraison → Livrée.

- **Paiement en deux temps :** 50 % en ligne par carte à la commande ; 50 % restants en espèces ou en ligne à la livraison. La commande n’arrive au restaurant qu’après le dépôt.
- **Annulation :** le client annule tant que le restaurant n’a pas accepté ; le dépôt est remboursé en totalité. Même règle si le restaurant refuse.

## 6. Modèle de données MongoDB

Six collections : `users`, `restaurants`, `menu_items`, `orders`, `payments`, `reviews`. Voir [architecture.md](architecture.md).

## 7. Technologies utilisées

| Domaine | Technologie |
|---|---|
| Mobile | Kotlin, Jetpack Compose, application Android |
| Web | HTML, CSS, JavaScript |
| API | Node.js, Express, JWT |
| Données | MongoDB Atlas |
| Paiement | Microservice dédié, passerelle simulée |
| Langues | Arabe tunisien, français, anglais |

Merci de votre attention.
