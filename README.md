# Facturix

Système de gestion client et services développé en Java avec JavaFX.
Permet de gérer les clients, abonnements, factures (eau & électricité), recharges et de générer des rapports PDF.

---

## Fonctionnalités

- Gestion des clients (ajout, modification, suppression, recherche)
- Gestion des abonnements / contrats
- Facturation eau & électricité
- Gestion des recharges
- Rapports et statistiques
- Export PDF des factures et tickets
- Paramètres de l'application (identifiants, configuration)

---

## Prérequis

| Outil | Version minimale |
|-------|-----------------|
| Java (JDK) | 17 ou supérieur |
| Maven | 3.8+ (ou utiliser le wrapper `mvnw`) |

> Java 21 est recommandé. Téléchargeable sur [adoptium.net](https://adoptium.net).

---

## Installation et lancement

### 1. Cloner le projet

```bash
git clone https://github.com/votre-utilisateur/facturix.git
cd facturix
```

### 2. Lancer l'application

**Windows — méthode recommandée :**

```bat
run-facturix.bat
```

**Windows — PowerShell :**

```powershell
.\run-facturix.ps1
```

**Ligne de commande (tous OS) :**

```bash
./mvnw clean javafx:run
```

---

## Connexion

Au premier lancement, utilisez les identifiants par défaut :

```
Email      : admin@gmail.com
Mot de passe : 1234
```

> Ces identifiants peuvent être modifiés depuis le menu **Paramètres > Sécurité et Connexion** dans l'application.
> La configuration est sauvegardée dans `C:\Users\<VotreNom>\.facturix\config.properties`.

---

## Structure du projet

```
facturix/
├── src/main/java/com/facturix/facturixapp/
│   ├── MainApp.java              # Point d'entrée, UI principale
│   ├── controller/               # Contrôleurs JavaFX (FXML)
│   │   ├── ClientController.java
│   │   ├── ContratController.java
│   │   ├── FactureController.java
│   │   ├── LoginController.java
│   │   ├── ParametresController.java
│   │   ├── RapportController.java
│   │   └── RechargeController.java
│   ├── model/                    # Entités métier
│   │   ├── Client.java
│   │   ├── Contrat.java
│   │   ├── Facture.java
│   │   ├── Recharge.java
│   │   └── ...
│   ├── dao/                      # Accès base de données (JDBC)
│   │   ├── ClientDAO.java
│   │   ├── FactureDAO.java
│   │   └── ...
│   ├── service/                  # Logique métier
│   │   ├── ClientService.java
│   │   ├── FactureService.java
│   │   └── ...
│   └── util/                     # Utilitaires
│       ├── DatabaseManager.java  # Connexion SQLite/MySQL
│       ├── ParametresManager.java
│       ├── PDFGenerator.java
│       └── TicketGenerator.java
├── src/main/resources/
│   ├── fxml/                     # Vues JavaFX
│   ├── css/style.css             # Styles globaux
│   └── images/                   # Ressources graphiques
├── pom.xml                       # Configuration Maven
├── run-facturix.bat              # Script de lancement Windows
└── run-facturix.ps1              # Script de lancement PowerShell
```

---

## Technologies utilisées

| Technologie | Rôle |
|-------------|------|
| Java 17+ | Langage principal |
| JavaFX 17 | Interface graphique |
| SQLite / MySQL | Base de données |
| iText 5 | Génération de PDF |
| FontAwesomeFX | Icônes |
| Maven | Gestion des dépendances |

---

## Résolution des problèmes courants

**L'application ne démarre pas**
- Vérifiez que Java 17+ est installé : `java -version`
- Assurez-vous de lancer le script depuis le dossier racine du projet

**Erreur de connexion à la base de données**
- Pour MySQL : vérifiez que le service MySQL est démarré (port 3306)
- Pour SQLite : aucun service requis, la base est créée automatiquement

**Identifiants oubliés**
- Supprimez ou éditez le fichier `C:\Users\<VotreNom>\.facturix\config.properties`
- Les valeurs par défaut (`admin@gmail.com` / `1234`) seront restaurées au prochain lancement

---

## Licence

Projet privé — tous droits réservés.
