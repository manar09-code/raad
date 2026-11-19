# Guide de démarrage

## Prérequis

- Node.js
- Un compte MongoDB Atlas (cluster gratuit) avec un utilisateur de base de données, et l’accès réseau autorisé (par exemple `0.0.0.0/0` pour un projet académique)
- Android Studio, et un téléphone Android avec le débogage USB activé (ou un émulateur)
- Git

## 1. API

```powershell
cd backend
npm install
```

Créer le fichier `backend/.env` (jamais publié sur GitHub) :

```
PORT=5000
MONGO_URI=mongodb+srv://UTILISATEUR:MOT_DE_PASSE@VOTRE_CLUSTER.mongodb.net/raad?retryWrites=true&w=majority
JWT_SECRET=un-texte-long-et-secret
PAYMENT_URL=http://localhost:5001
```

Créer les données de démonstration, puis lancer l’API :

```powershell
npm run seed
npm run dev
```

L’API répond sur `http://localhost:5000/api/health`.

## 2. Service de paiement

Dans un second terminal :

```powershell
cd payment-service
npm install
npm run dev
```

Le service écoute sur le port 5001. Il doit être relancé après toute modification de son code.

## 3. Applications web

Les applications web sont servies par l’API. Ouvrir `http://localhost:5000` dans le navigateur et se connecter avec un compte restaurant ou administrateur. Les trois langues (français, anglais, arabe) se choisissent en haut de la page.

## 4. Application mobile

1. Ouvrir le dossier `mobile` dans Android Studio et attendre la synchronisation de Gradle.
2. Brancher le téléphone en USB (débogage USB activé).
3. Rendre l’API accessible depuis le téléphone :

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:5000 tcp:5000
```

4. Lancer l’application depuis Android Studio.

Avec un émulateur Android, l’adresse de l’API est `http://10.0.2.2:5000/` au lieu de `http://localhost:5000/` (constante `BASE_URL` dans `ApiService.kt`).

La langue de l’application se change dans le menu ⋮ puis **Profil** : langue du téléphone, français, anglais ou arabe (affichage de droite à gauche).

## Comptes de démonstration

Mot de passe de tous les comptes : `raad123`

| Rôle | E-mail |
|---|---|
| Administrateur | admin@raad.tn |
| Livreur | driver@raad.tn |
| Client | client@raad.tn |
| Restaurant Dar Ennour | dar.ennour@raad.tn |
| Restaurant Brik Express | brik.express@raad.tn |
| Restaurant Carthage Pizza | carthage.pizza@raad.tn |

Les comptes administrateur et restaurant utilisent l’application web ; les comptes client et livreur utilisent l’application mobile.

## Cartes de test

Date d’expiration : une date future (par exemple 12/30). Code de sécurité : 3 chiffres (4 pour American Express).

| Carte | Numéro | Résultat |
|---|---|---|
| Visa | 4242 4242 4242 4242 | Paiement accepté |
| Mastercard | 5555 5555 5555 4444 | Paiement accepté |
| American Express | 3782 822463 10005 | Paiement accepté |
| Carte refusée | 4000 0000 0000 0002 | Paiement refusé (fonds insuffisants) |
| Solde refusé à la livraison | 4000 0000 0000 0341 | Dépôt accepté ; le débit du solde à la livraison est refusé, le livreur encaisse alors en espèces |

## Parcours complet d’une commande

1. **Client** (téléphone) : se connecter, choisir un restaurant, ajouter des plats, ouvrir le panier, commander, saisir l’adresse, choisir comment payer la seconde moitié (espèces ou en ligne), payer le dépôt par carte.
2. **Restaurant** (navigateur) : la commande apparaît dans **Commandes** ; cliquer sur **Accepter**, puis **Marquer prête**. Le client suit chaque étape sur son téléphone.
3. **Livreur** (téléphone) : dans **Commandes disponibles**, **Accepter la livraison**, puis **J’ai récupéré la commande**, puis **Commande livrée**. Le solde est encaissé en espèces ou débité en ligne.
4. **Client** : la commande est livrée, le solde apparaît comme payé, et le client peut noter le restaurant, le livreur et l’application.
5. **Administrateur** (navigateur) : les statistiques, les paiements et les utilisateurs se mettent à jour.

## Dépannage

- **`querySrv ECONNREFUSED` au lancement de l’API :** le DNS du réseau bloque la connexion à Atlas. La ligne `require('dns').setServers(['8.8.8.8', '1.1.1.1'])` en tête de `server.js` contourne le problème.
- **« Could not connect to any servers » :** l’adresse IP n’est pas autorisée dans Atlas (Network Access). Ajouter `0.0.0.0/0`.
- **L’application mobile n’atteint pas l’API :** vérifier que l’API est lancée et relancer la commande `adb reverse` (à refaire à chaque branchement du téléphone).
- **Paiement impossible :** vérifier que le service de paiement tourne sur le port 5001.
