# 🎓 TalynX — Plateforme Intelligente de Carrière

Application desktop JavaFX avec IA (Gemini) pour aider les étudiants à préparer leur entrée sur le marché du travail.

---

## 📁 Structure du projet

```
talynx/
├── pom.xml                          # Configuration Maven
├── sql/
│   └── schema.sql                   # Script BDD complet avec données de test
├── uml/
│   ├── UseCase.puml                 # Diagramme de cas d'utilisation
│   └── ClassDiagram.puml            # Diagramme de classes
└── src/main/
    ├── java/com/emploi/
    │   ├── main/
    │   │   └── MainApp.java         # Point d'entrée JavaFX
    │   ├── models/
    │   │   ├── User.java
    │   │   ├── CV.java
    │   │   ├── Skill.java
    │   │   ├── JobOffer.java
    │   │   └── Application.java
    │   ├── dao/
    │   │   ├── UserDAO.java
    │   │   ├── CVDAO.java
    │   │   ├── SkillDAO.java
    │   │   ├── JobOfferDAO.java
    │   │   └── ApplicationDAO.java
    │   ├── services/
    │   │   ├── UserService.java
    │   │   ├── CVService.java
    │   │   ├── JobOfferService.java
    │   │   ├── ApplicationService.java
    │   │   ├── GeminiAIService.java
    │   │   └── PDFExportService.java
    │   ├── ui/controllers/
    │   │   ├── LoginController.java
    │   │   ├── DashboardController.java
    │   │   ├── CVController.java
    │   │   ├── JobOffersController.java
    │   │   ├── ApplicationsController.java
    │   │   ├── ProfileController.java
    │   │   └── AIController.java
    │   └── utils/
    │       ├── DatabaseConnection.java
    │       ├── PasswordUtil.java
    │       ├── SessionManager.java
    │       └── AlertUtil.java
    └── resources/
        ├── fxml/
        │   ├── Login.fxml
        │   ├── Dashboard.fxml
        │   ├── CVView.fxml
        │   ├── JobOffersView.fxml
        │   ├── ApplicationsView.fxml
        │   ├── ProfileView.fxml
        │   └── AIView.fxml
        └── css/
            └── style.css
```

---

## 🛠 Prérequis

| Outil        | Version minimale | Téléchargement                          |
|--------------|------------------|-----------------------------------------|
| Java JDK     | 17+              | https://adoptium.net/                   |
| Maven        | 3.8+             | https://maven.apache.org/download.cgi   |
| MySQL Server | 8.0+             | https://dev.mysql.com/downloads/        |

---

## 🚀 Instructions d'installation et de lancement

### Étape 1 — Configurer la base de données

```sql
-- Connectez-vous à MySQL
mysql -u root -p

-- Exécutez le script
source /chemin/vers/talynx/sql/schema.sql
```

Ou via MySQL Workbench : **File > Run SQL Script** > choisir `sql/schema.sql`

---

### Étape 2 — Configurer la connexion JDBC

Ouvrez `src/main/java/com/emploi/utils/DatabaseConnection.java` et modifiez :

```java
private static final String URL      = "jdbc:mysql://localhost:3306/emploi_platform?...";
private static final String USER     = "root";        // votre utilisateur MySQL
private static final String PASSWORD = "votre_mdp";   // votre mot de passe MySQL
```

---

### Étape 3 — (Optionnel) Configurer la clé API Gemini

1. Obtenez une clé gratuite sur https://aistudio.google.com/
2. Ouvrez `src/main/java/com/emploi/services/GeminiAIService.java`
3. Remplacez :
```java
private static final String GEMINI_API_KEY = "YOUR_GEMINI_API_KEY_HERE";
```

> **Sans clé API**, l'application fonctionne parfaitement avec des réponses de démonstration.

---

### Étape 4 — Compiler et lancer

```bash
# Depuis le dossier racine du projet
cd talynx

# Compiler
mvn clean compile

# Lancer l'application
mvn javafx:run

# OU créer un JAR exécutable
mvn clean package
java -jar target/talynx-1.0.0-shaded.jar
```

---

## 🔑 Comptes de démonstration

| Utilisateur | Mot de passe   | Email                    |
|-------------|----------------|--------------------------|
| alice       | password123    | alice@example.com        |
| bob         | password123    | bob@example.com          |
| charlie     | password123    | charlie@example.com      |

---

## 📊 Générer les diagrammes UML

Installez PlantUML (https://plantuml.com/) puis :

```bash
# Diagramme de cas d'utilisation
java -jar plantuml.jar uml/UseCase.puml

# Diagramme de classes
java -jar plantuml.jar uml/ClassDiagram.puml
```

Ou utilisez le plugin PlantUML de VS Code / IntelliJ IDEA.

---

## 🧩 Fonctionnalités

### 1. Gestion des utilisateurs
- Inscription avec validation (unicité username/email)
- Connexion sécurisée (SHA-256)
- Modification du profil et changement de mot de passe

### 2. Gestion des CVs
- Création, modification, suppression de CVs
- Gestion des compétences avec niveaux (Débutant → Expert)
- Export PDF professionnel (iText)

### 3. Offres d'emploi
- Consultation et recherche d'offres
- Ajout d'offres par les utilisateurs
- Candidature avec sélection du CV
- Suivi des candidatures avec statuts

### 4. Intelligence Artificielle (Gemini)
- Amélioration automatique du résumé de CV
- Suggestions de compétences manquantes
- Génération de questions d'entretien personnalisées
- Application directe des suggestions dans le CV

---

## 🏗 Architecture

```
┌─────────────────────────────────────────────────────┐
│                    UI Layer (JavaFX)                 │
│         FXML + Controllers + CSS                     │
└─────────────────────┬───────────────────────────────┘
                      │ appelle
┌─────────────────────▼───────────────────────────────┐
│               Service Layer (Métier)                  │
│  UserService │ CVService │ JobOfferService │ AI...    │
└─────────────────────┬───────────────────────────────┘
                      │ appelle
┌─────────────────────▼───────────────────────────────┐
│               DAO Layer (Persistance)                 │
│  UserDAO │ CVDAO │ SkillDAO │ JobOfferDAO │ AppDAO   │
└─────────────────────┬───────────────────────────────┘
                      │ JDBC
┌─────────────────────▼───────────────────────────────┐
│                  MySQL Database                       │
│  users │ cvs │ skills │ job_offers │ applications    │
└─────────────────────────────────────────────────────┘
```

---

## 📦 Dépendances Maven

| Librairie            | Version   | Rôle                          |
|---------------------|-----------|-------------------------------|
| JavaFX Controls      | 21.0.1    | Interface graphique           |
| JavaFX FXML          | 21.0.1    | Chargement des fichiers FXML  |
| MySQL Connector/J    | 8.3.0     | Connecteur JDBC MySQL         |
| iText PDF            | 5.5.13.3  | Génération de PDF             |
| Gson                 | 2.10.1    | Parsing JSON (réponses Gemini)|

---

## ⚠️ Dépannage

**Erreur: "No suitable driver found"**
→ Vérifiez que le `mysql-connector-j` est bien dans le classpath Maven.

**Erreur: "Communications link failure"**
→ Vérifiez que MySQL est démarré et que `DatabaseConnection.java` a les bonnes credentials.

**JavaFX non trouvé**
→ Utilisez `mvn javafx:run` (plugin Maven) ou passez `--module-path` manuellement.

**PDF vide**
→ Assurez-vous d'avoir des données dans le CV avant d'exporter.
