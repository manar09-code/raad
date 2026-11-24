# Référence de l’API

L’API REST (Node.js, Express) écoute sur le port **5000**. Les réponses sont en JSON. Sauf indication contraire, chaque route demande un jeton JWT dans l’en-tête `Authorization: Bearer <jeton>`, obtenu à la connexion. Chaque route vérifie aussi le rôle de l’utilisateur.

## Santé

| Méthode | Route | Accès | Description |
|---|---|---|---|
| GET | `/api/health` | Public | Vérifie que l’API répond |

## Authentification et profil

| Méthode | Route | Accès | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Crée un compte client ou livreur (`name`, `email`, `password`, `phone`, `role`, `language`) |
| POST | `/api/auth/login` | Public | Connexion de tous les rôles ; renvoie le jeton et l’utilisateur |
| GET | `/api/auth/me` | Connecté | Renvoie l’utilisateur connecté |
| PATCH | `/api/auth/me` | Connecté | Modifie le nom, le téléphone, l’adresse ou la langue (`ar`, `fr`, `en`) |

Les comptes restaurant et administrateur ne peuvent pas être créés par inscription : ils sont créés par l’administrateur ou par le script de données de démonstration.

## Restaurants et menus

| Méthode | Route | Accès | Description |
|---|---|---|---|
| GET | `/api/restaurants` | Connecté | Liste des restaurants (filtre optionnel `?cuisine=`), chacun avec `rating` (moyenne, `null` si aucune note) et `ratingCount` |
| GET | `/api/restaurants/:id` | Connecté | Un restaurant (avec `rating` et `ratingCount`) et ses plats disponibles |
| GET | `/api/restaurants/mine` | Restaurant | Son restaurant avec tout son menu |
| PATCH | `/api/restaurants/mine` | Restaurant | Modifie ses informations, ouvert ou fermé |
| POST | `/api/menu` | Restaurant | Ajoute un plat |
| PATCH | `/api/menu/:id` | Restaurant | Modifie un plat ou le rend indisponible |
| DELETE | `/api/menu/:id` | Restaurant | Supprime un plat |

Un restaurant ne peut modifier que ses propres plats (RG08).

## Favoris

| Méthode | Route | Accès | Description |
|---|---|---|---|
| GET | `/api/favorites` | Client | Liste des identifiants des restaurants favoris |
| PUT | `/api/favorites/:id` | Client | Ajoute un restaurant aux favoris |
| DELETE | `/api/favorites/:id` | Client | Retire un restaurant des favoris |

## Commandes

### Client

| Méthode | Route | Description |
|---|---|---|
| POST | `/api/orders` | Crée une commande (`restaurantId`, `items`, `deliveryAddress`, `balanceMethod`, `card`) et débite le dépôt de 50 % |
| GET | `/api/orders/mine` | Historique des commandes |
| GET | `/api/orders/:id` | Une commande avec ses paiements et les contacts du restaurant et du livreur |
| POST | `/api/orders/:id/pay` | Réessaie le paiement du dépôt après un échec |
| PATCH | `/api/orders/:id/cancel` | Annule tant que la commande est « en attente » ; dépôt remboursé |

### Restaurant

| Méthode | Route | Description |
|---|---|---|
| GET | `/api/orders/restaurant` | Commandes du restaurant (filtre optionnel `?status=`) |
| PATCH | `/api/orders/:id/accept` | Accepte une commande en attente |
| PATCH | `/api/orders/:id/reject` | Refuse une commande en attente ; dépôt remboursé |
| PATCH | `/api/orders/:id/ready` | Marque une commande acceptée comme prête |

### Livreur

| Méthode | Route | Description |
|---|---|---|
| GET | `/api/orders/available` | Commandes prêtes qu’aucun livreur n’a prises (RG05) |
| GET | `/api/orders/deliveries` | Ses livraisons, avec les contacts du restaurant et du client |
| PATCH | `/api/orders/:id/take` | Accepte une livraison ; un seul livreur peut la prendre (erreur 409 sinon) |
| PATCH | `/api/orders/:id/pickup` | La commande est récupérée au restaurant |
| PATCH | `/api/orders/:id/deliver` | La commande est livrée et le solde est réglé (voir ci-dessous) |

À la livraison :

- solde **en espèces** : le livreur confirme l’encaissement et un paiement `balance` en espèces est enregistré ;
- solde **en ligne** : l’API débite la carte du client avec le jeton du service de paiement ;
- si ce débit est refusé (erreur 402), le livreur peut renvoyer la requête avec `{ "collectCash": true }` pour encaisser le solde en espèces.

Seul le livreur assigné peut modifier une livraison (RG06). Les prix sont toujours relus dans la base de données : le total envoyé par l’application n’est jamais utilisé.

## Avis

| Méthode | Route | Accès | Description |
|---|---|---|---|
| POST | `/api/reviews` | Client | Note de 1 à 5 sur le restaurant, le livreur ou l’application (`orderId`, `targetType`, `rating`, `comment` facultatif, 300 caractères au maximum) |
| GET | `/api/reviews/order/:orderId` | Client | Les notes déjà données pour une commande |
| GET | `/api/reviews/restaurant/:id` | Client | Les notes d’un restaurant : moyenne, nombre de notes et les 20 derniers avis (note, commentaire, prénom de l’auteur) |

Seule une commande livrée peut être notée (RG07). Noter à nouveau la même cible de la même commande met à jour la note et le commentaire existants (le client peut changer d’avis autant de fois qu’il veut).

## Administration

| Méthode | Route | Accès | Description |
|---|---|---|---|
| GET | `/api/admin/users` | Admin | Liste des utilisateurs (sans mot de passe) |
| PATCH | `/api/admin/users/:id/active` | Admin | Active ou désactive un compte |
| GET | `/api/admin/restaurants` | Admin | Liste des restaurants avec leur propriétaire |
| POST | `/api/admin/restaurants` | Admin | Crée un restaurant et le compte de son propriétaire |
| PATCH | `/api/admin/restaurants/:id` | Admin | Modifie un restaurant ou l’ouvre et le ferme |
| GET | `/api/admin/payments` | Admin | Derniers paiements |
| GET | `/api/admin/stats` | Admin | Statistiques du tableau de bord |

## Service de paiement

Microservice séparé (port **5001**), appelé uniquement par l’API.

| Méthode | Route | Description |
|---|---|---|
| GET | `/health` | Vérifie que le service répond |
| POST | `/charge` | Débite une carte (`amount`, `card` ou `cardToken`, `idempotencyKey`, `saveToken`) ; renvoie une référence de paiement, et un `cardToken` si `saveToken` est demandé, ou un refus (`invalid_card`, `invalid_cvc`, `expired_card`, `insufficient_funds`, `invalid_token`) |
| POST | `/refund` | Rembourse un paiement à partir de sa référence |

Seuls le type de carte, les quatre derniers chiffres et une référence sont conservés : jamais le numéro complet. Une même clé d’idempotence ne débite jamais deux fois. Le jeton représente la carte pour un second débit (le solde à la livraison) ; l’API le garde masqué sur la commande.
