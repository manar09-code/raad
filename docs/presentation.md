# Présentation de Ra’ad

Contenu des 14 diapositives de la présentation, dans l’ordre. La version finale est disponible en PDF : [Raad_delivery_app.pdf](Raad_delivery_app.pdf). Le support a été réalisé avec Canva aux couleurs de l’application (rouge #E70013, jaune #F5B921, noir #111114) et le logo de l’application figure sur les diapositives principales.

## 1. Ra’ad Delivery App

2 applications mobiles + 2 applications web. Présenté par Manar Degachi.

## 2. Pourquoi Ra’ad ?

Ra’ad (« tonnerre » en arabe) relie les clients, les restaurants et les livreurs : commander, payer un dépôt de 50 % par carte, suivre la livraison et noter le restaurant.

## 3. Diagramme de cas d’utilisation

Quatre acteurs dans la plateforme Ra’ad, chacun relié à ses cas d’utilisation. Tous les rôles ont une connexion sécurisée et le choix de la langue (3 langues).

| Acteur | Cas d’utilisation |
|---|---|
| Client | Parcourir restaurants et menus, gérer le panier et commander, payer le dépôt de 50 % et le solde, suivre, annuler et noter ses commandes |
| Livreur | Voir les livraisons disponibles, accepter et récupérer une commande, la marquer comme livrée |
| Restaurant | Gérer son menu et les photos des plats, accepter et préparer les commandes, les marquer comme prêtes |
| Administrateur | Consulter les statistiques de la plateforme, superviser les restaurants et les commandes |

## 4. Diagramme de classes

Six classes : `User`, `Restaurant`, `MenuItem`, `Order` (avec ses `OrderItem`), `Payment` et `Review`. Les relations sont de type un à plusieurs. `Order` pointe deux fois vers `User` (client et livreur) et `Review` pointe vers `User` (l’auteur). Voir [architecture.md](architecture.md).

## 5. Une seule API au centre

2 applications mobiles, 2 tableaux de bord web, 1 API et 1 service de paiement. Seule l’API parle à la base de données.

## 6. Architecture

Les quatre applications envoient des requêtes HTTP (JSON) à l’API Node.js + Express, qui gère la connexion des 4 rôles, le menu et les photos, les commandes et les avis. L’API lit et écrit dans MongoDB Atlas et appelle le service de paiement (serveur Node.js séparé, port 5001). Les applications n’appellent jamais la base ni le service de paiement directement.

## 7. Cycle de vie d’une commande

Passée, acceptée, prête, récupérée, livrée. Le client peut annuler tant que le restaurant n’a pas accepté, et le dépôt est remboursé.

## 8. Technologies utilisées

| Domaine | Technologie |
|---|---|
| Applications mobiles (client et livreur) | Kotlin, Jetpack Compose |
| Applications web (restaurant et administrateur) | HTML, CSS, JavaScript |
| API | Node.js, Express, JWT |
| Base de données | MongoDB Atlas, accessible avec Mongoose |
| Paiement | Serveur Node.js séparé : dépôt par carte, solde, remboursements |
| Langues | Arabe tunisien, français, anglais |

## 9. Commande et paiement

Paiement en deux temps : 50 % de dépôt par carte à la commande, puis le solde en espèces ou en ligne à la livraison. La commande n’arrive au restaurant qu’après le dépôt. En cas d’annulation par le client ou de refus par le restaurant, le dépôt est remboursé en totalité.

## 10. Pages principales

- **Application client :** restaurants, menu, panier, paiement, commandes, profil.
- **Application livreur :** livraisons et profil (accepter, récupérer, livrer).
- **Tableaux de bord web :** commandes et menu du restaurant, statistiques de l’administrateur.

## 11. Travail réalisé

34 user stories sur 34 réalisées : 4 rôles, catalogue avec photos, panier, paiement, suivi, notes avec commentaires, mode sombre et 3 langues. Voir [backlog.md](backlog.md).

## 12. Ce qui a été laissé de côté

Écarté volontairement : codes promo, photo de profil et noms de restaurants en arabe.

## 13. Démonstration en vidéo

Enregistrement d’écran de l’application : une commande complète, du choix du plat à la livraison.

## 14. Merci

Questions ? Place à la démonstration en direct (voir [demo-script.md](demo-script.md)).
