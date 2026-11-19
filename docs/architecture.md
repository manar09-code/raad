# Architecture et modèle de données

## 1. Architecture technique

Quatre applications clientes communiquent uniquement avec une API REST. Cette API est la seule à accéder à la base de données MongoDB Atlas et au service de paiement.

```mermaid
flowchart TD
    C["App client<br/>Kotlin"] --> API
    D["App livreur<br/>Kotlin"] --> API
    R["Web restaurant<br/>HTML, CSS, JavaScript"] --> API
    A["Web admin<br/>HTML, CSS, JavaScript"] --> API
    API["API REST<br/>Node.js, Express, JWT, rôles"] --> DB[("MongoDB Atlas")]
    API --> P["Service de paiement<br/>passerelle simulée"]
```

| Couche | Technologie |
|---|---|
| Application mobile (client et livreur) | Kotlin, Jetpack Compose, Retrofit |
| Application web (restaurant et administrateur) | HTML, CSS, JavaScript |
| API | Node.js, Express, authentification JWT, contrôle des rôles |
| Base de données | MongoDB Atlas |
| Paiement | Microservice Node.js simulant une passerelle (cartes de test, débit, remboursement) |

**Choix de conception :** une seule API pour les quatre applications, avec un champ de rôle sur chaque utilisateur. Les applications se mettent à jour en interrogeant régulièrement l’API (polling) plutôt qu’avec des WebSockets, pour rester simples.

## 2. Cas d’utilisation

```mermaid
flowchart LR
    subgraph Client
        direction TB
        c1["S’inscrire, se connecter"]
        c2["Parcourir les menus"]
        c3["Passer une commande"]
        c4["Payer 50 % de dépôt"]
        c5["Suivre la commande"]
        c6["Annuler la commande"]
        c7["Favoris, notes"]
        c8["Changer de langue"]
    end
    subgraph Livreur
        direction TB
        l1["Se connecter"]
        l2["Voir les commandes"]
        l3["Accepter la livraison"]
        l4["Mettre à jour le statut"]
        l5["Encaisser les espèces"]
        l6["Appeler le client"]
    end
    subgraph Restaurant
        direction TB
        r1["Se connecter"]
        r2["Gérer le menu"]
        r3["Voir les commandes"]
        r4["Accepter ou refuser"]
        r5["Marquer comme prête"]
    end
    subgraph Admin
        direction TB
        a1["Se connecter"]
        a2["Voir les statistiques"]
        a3["Gérer les utilisateurs"]
        a4["Modifier les restaurants"]
        a5["Voir les paiements"]
    end
```

## 3. Modèle de données

```mermaid
erDiagram
    USERS ||--o{ ORDERS : "passe (client)"
    USERS ||--o{ ORDERS : "livre (livreur)"
    USERS ||--o| RESTAURANTS : possède
    USERS ||--o{ REVIEWS : écrit
    RESTAURANTS ||--o{ MENU_ITEMS : propose
    RESTAURANTS ||--o{ ORDERS : reçoit
    ORDERS ||--o{ PAYMENTS : a
    ORDERS ||--o{ REVIEWS : reçoit
    USERS {
        ObjectId _id PK
        string name
        string email
        string passwordHash
        string phone
        string role
        string address
        string language
        array favoriteRestaurantIds
        boolean isActive
    }
    RESTAURANTS {
        ObjectId _id PK
        ObjectId ownerId FK
        string name
        string cuisine
        string city
        string phone
        string imageUrl
        boolean isOpen
    }
    MENU_ITEMS {
        ObjectId _id PK
        ObjectId restaurantId FK
        string name
        string description
        number price
        string category
        boolean available
    }
    ORDERS {
        ObjectId _id PK
        ObjectId clientId FK
        ObjectId restaurantId FK
        ObjectId driverId FK
        array items
        number total
        number depositAmount
        number balanceAmount
        string balanceMethod
        string cardToken
        string status
        string deliveryAddress
        date createdAt
    }
    PAYMENTS {
        ObjectId _id PK
        ObjectId orderId FK
        string type
        string method
        number amount
        string status
        string providerRef
        date createdAt
    }
    REVIEWS {
        ObjectId _id PK
        ObjectId orderId FK
        ObjectId authorId FK
        string targetType
        ObjectId targetId
        number rating
        string comment
    }
```

Les articles d’une commande sont intégrés à celle-ci avec le nom et le prix au moment de l’achat, afin que les anciennes commandes restent exactes si le menu change. Les favoris sont un tableau dans `users`, et les avis utilisent `targetType` (restaurant, livreur ou application) avec `targetId`.

## 4. Parcours d’une commande

```mermaid
sequenceDiagram
    actor Client
    participant API
    participant Paiement
    participant Restaurant
    actor Livreur
    Client->>API: Passer la commande
    API->>Paiement: Débiter 50 % (dépôt)
    Paiement-->>API: Dépôt réussi
    API->>Restaurant: Nouvelle commande (en attente)
    Restaurant->>API: Accepter
    API-->>Client: Statut accepté
    Restaurant->>API: Marquer prête
    API->>Livreur: Commande disponible
    Livreur->>API: Accepter la livraison
    Livreur->>API: Commande récupérée
    API-->>Client: Statut en livraison
    Livreur->>API: Commande livrée, espèces encaissées
    API->>Paiement: Débiter le solde si paiement en ligne
    API-->>Client: Statut livrée
    Client->>API: Noter le restaurant et le livreur
    alt Annulation avant acceptation
        Client->>API: Annuler la commande
        API->>Paiement: Rembourser le dépôt
    end
```

## 5. Service de paiement

Le service est un microservice séparé de l’API (port 5001). Il accepte les cartes dont le numéro passe le contrôle standard (algorithme de Luhn), détecte le type (Visa, Mastercard, American Express), vérifie la date d’expiration et le code de sécurité, et conserve uniquement les quatre derniers chiffres et une référence de paiement. Une clé d’idempotence empêche de débiter deux fois la même commande, et un endpoint de remboursement est utilisé en cas d’annulation ou de refus.

Lorsque le client choisit de payer le solde en ligne, le service renvoie, lors du paiement du dépôt, un jeton qui représente la carte (son type et ses quatre derniers chiffres, jamais le numéro). L’API garde ce jeton, masqué, sur la commande et l’utilise pour débiter le solde à la livraison. Si ce second paiement est refusé, le livreur peut encaisser le solde en espèces.

Cartes de test : `4000 0000 0000 0002` est toujours refusée, pour démontrer un paiement échoué ; `4000 0000 0000 0341` est acceptée pour le dépôt mais refusée pour le solde à la livraison, pour démontrer le repli en espèces.
