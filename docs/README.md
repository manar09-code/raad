# Ra’ad – Documentation

Ra’ad (« tonnerre » en arabe) est une application de livraison de repas pour les restaurants tunisiens. Ce dossier regroupe toute la documentation du projet.

| Document | Contenu |
|---|---|
| [besoins.md](besoins.md) | Acteurs, besoins fonctionnels (BF), besoins non fonctionnels (BNF), règles de gestion, cycle de vie d’une commande |
| [backlog.md](backlog.md) | Product backlog (user stories, priorités, estimations), critères d’acceptation, définition de « terminé » |
| [architecture.md](architecture.md) | Architecture technique, modèle de données, diagrammes (architecture, cas d’utilisation, entités-relations, séquence) |
| [api.md](api.md) | Référence de l’API REST et du service de paiement |
| [guide-demarrage.md](guide-demarrage.md) | Installation, lancement, comptes de démonstration et cartes de test |
| [presentation.md](presentation.md) | Contenu de la présentation du projet (7 diapositives) |
| [logo.svg](logo.svg) | Logo de l’application |

## Structure du dépôt

| Dossier | Contenu |
|---|---|
| `backend/` | API REST (Node.js, Express, MongoDB Atlas) |
| `payment-service/` | Microservice de paiement (passerelle simulée) |
| `web/` | Applications web restaurant et administrateur (HTML, CSS, JavaScript) |
| `mobile/` | Application mobile Android (Kotlin, Jetpack Compose) pour les clients et les livreurs |
| `docs/` | Documentation |
