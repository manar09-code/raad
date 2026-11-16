# Référence de l’API

L’API REST (Node.js, Express) écoute sur le port **5000**. Les réponses sont en JSON. Sauf indication contraire, chaque route demande un jeton JWT dans l’en-tête `Authorization: Bearer <jeton>`, obtenu à la connexion. Chaque route vérifie aussi le rôle de l’utilisateur.

## Santé

| Méthode | Route | Accès | Description |
|---|---|---|---|
| GET | `/api/health` | Public | Vérifie que l’API répond |

## Authentification

| Méthode | Route | Accès | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Crée un compte client ou livreur (`name`, `email`, `password`, `phone`, `role`, `language`) |
| POST | `/api/auth/login` | Public | Connexion de tous les rôles ; renvoie le jeton et l’utilisateur |
| GET | `/api/auth/me` | Connecté | Renvoie l’utilisateur connecté |

Les comptes restaurant et administrateur ne peuvent pas être créés par inscription : ils sont créés par l’administrateur ou par le script de données de démonstration.

## Restaurants et menus

| Méthode | Route | Accès | Description |
|---|---|---|---|
| GET | `/api/restaurants` | Connecté | Liste des restaurants (filtre optionnel `?cuisine=`) |
| GET | `/api/restaurants/:id` | Connecté | Un restaurant avec ses plats disponibles |
| GET | `/api/restaurants/mine` | Restaurant | Son restaurant avec tout son menu |
| PATCH | `/api/restaurants/mine` | Restaurant | Modifie ses informations, ouvert ou fermé |
| POST | `/api/menu` | Restaurant | Ajoute un plat |
| PATCH | `/api/menu/:id` | Restaurant | Modifie un plat ou le rend indisponible |
| DELETE | `/api/menu/:id` | Restaurant | Supprime un plat |

Un restaurant ne peut modifier que ses propres plats (RG08).

## Commandes

| Méthode | Route | Accès | Description |
|---|---|---|---|
| POST | `/api/orders` | Client | Crée une commande (`restaurantId`, `items`, `deliveryAddress`, `balanceMethod`, `card`) et débite le dépôt de 50 % |
| GET | `/api/orders/mine` | Client | Historique des commandes |
| GET | `/api/orders/:id` | Client | Une commande avec ses paiements |
| POST | `/api/orders/:id/pay` | Client | Réessaie le paiement du dépôt après un échec |
| PATCH | `/api/orders/:id/cancel` | Client | Annule tant que la commande est « en attente » ; dépôt remboursé |
| GET | `/api/orders/restaurant` | Restaurant | Commandes du restaurant (filtre optionnel `?status=`) |
| PATCH | `/api/orders/:id/accept` | Restaurant | Accepte une commande en attente |
| PATCH | `/api/orders/:id/reject` | Restaurant | Refuse une commande en attente ; dépôt remboursé |
| PATCH | `/api/orders/:id/ready` | Restaurant | Marque une commande acceptée comme prête |

Les prix sont toujours relus dans la base de données : le total envoyé par l’application n’est jamais utilisé.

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
| POST | `/charge` | Débite une carte (`amount`, `card`, `idempotencyKey`) ; renvoie une référence de paiement ou un refus (`invalid_card`, `invalid_cvc`, `expired_card`, `insufficient_funds`) |
| POST | `/refund` | Rembourse un paiement à partir de sa référence |

Seuls les quatre derniers chiffres de la carte et une référence sont conservés. Une même clé d’idempotence ne débite jamais deux fois.

## Routes prévues

- Livreur : commandes prêtes, accepter une livraison, mettre à jour le statut, encaisser les espèces.
- Paiement du solde en ligne à la livraison.
- Avis sur le restaurant, le livreur et l’application.
