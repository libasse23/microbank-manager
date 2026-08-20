# MicroBank Manager

Application web de gestion d'une institution de microfinance, développée en
**Java Jakarta EE** dans le cadre du projet de fin de module (L3 IAGE — Groupe ISI Dakar).

---

## 1. Technologies et outils utilisés

| Domaine | Technologie |
|---|---|
| Langage | Java 17 |
| Serveur d'application | Apache Tomcat 10.1+ (namespace `jakarta.*`) |
| Contrôleurs web | Jakarta Servlets 6.0 |
| Vues | JSP (JavaServer Pages) + JSTL 3.0 (`c:`, `fmt:`) |
| Persistance | JPA 3.1 (spécification) avec **Hibernate 6.4** comme fournisseur |
| Base de données | MySQL (compatible XAMPP), pilote `mysql-connector-j` |
| Build / gestion de dépendances | Apache Maven |
| Génération de PDF | OpenPDF (`com.github.librepdf:openpdf`) |
| Export de données | CSV généré manuellement (`PrintWriter`) |
| Interface | Bootstrap 5.3 (CDN) |
| Hachage des mots de passe | SHA-256 (`java.security.MessageDigest`) |
| Upload de fichiers | `jakarta.servlet.http.Part` + `@MultipartConfig` |

## 2. Architecture

Architecture **MVC + DAO + Service**, en 4 couches :

```
src/main/java/com/microbank
 ├── model        Entités JPA (User, Client, Account, Operation, Agence) + enums
 ├── dao          Accès aux données via EntityManager (recherche, filtres, pagination JPA)
 ├── service      Logique métier + validations + transactions bancaires
 ├── controller   Servlets (contrôleurs MVC)
 └── filter       AuthFilter (protection des pages par HttpSession + contrôle de rôle)

src/main/webapp
 ├── login.jsp
 ├── uploads/                Fichiers uploadés (pièces d'identité)
 ├── WEB-INF/views/          JSP (dashboard, clients, comptes, opérations, agences, users)
 └── assets/css/             Feuille de style (incluant les règles d'impression)
```

- **Model** : `User`, `Client`, `Account`, `Operation`, `Agence`, avec leurs enums
  (`Role`, `CompteType`, `CompteStatut`, `OperationType`, `ClientStatut`, `UserStatut`).
- **DAO** : une classe par entité (`UserDAO`, `ClientDAO`, `AccountDAO`, `OperationDAO`,
  `AgenceDAO`), centralise la recherche, les filtres combinés et la **pagination JPA**
  (`setFirstResult` / `setMaxResults`), jamais en mémoire.
- **Service** : `ClientService`, `AccountService`, `AgenceService` pour les validations,
  et surtout `OperationService` qui encapsule les opérations bancaires transactionnelles.
- **Controller** : 11 servlets qui reçoivent les requêtes HTTP, appellent la couche Service,
  puis transmettent (forward) vers les JSP situées dans `WEB-INF/views`.

## 3. Modèle de données

```
Client   1 ────── * Account   ────── * Operation
Agence   1 ────── * Account
User     1 ────── * Operation
```

- Un **Client** possède un ou plusieurs **Account** (comptes courant/épargne).
- Un **Account** peut être rattaché à une **Agence** (bonus) et possède un historique
  d'**Operation** (dépôt, retrait, virement émis/reçu).
- Chaque **Operation** est rattachée à l'agent (**User**) qui l'a effectuée, pour la traçabilité.

## 4. Fonctionnalités

### Authentification et sécurité
- Connexion par identifiant/mot de passe, session gérée via `HttpSession`.
- Mots de passe hachés en SHA-256, jamais affichés dans les JSP.
- Deux rôles : **AGENT** (opérations courantes) et **ADMIN** (accès en plus à la gestion
  des utilisateurs et des agences).
- Toutes les pages métier sont protégées par `AuthFilter`, qui redirige vers la page de
  connexion si aucune session valide n'est trouvée, et bloque `/users/*` et `/agences/*`
  aux non-administrateurs.

### Gestion des clients
- Création, modification, suppression, consultation (CRUD complet).
- Recherche par nom, prénom, téléphone ou numéro de pièce, avec **pagination côté base**.
- Validation des champs obligatoires et du format de l'email.
- **Upload de la pièce d'identité** (scan ou photo, formats PDF/JPG/PNG, 5 Mo max),
  consultable ensuite depuis la fiche client.

### Gestion des comptes
- Ouverture d'un compte (courant ou épargne) avec dépôt initial, rattachement optionnel
  à une **agence**.
- Génération automatique d'un numéro de compte unique.
- Fiche compte : solde, statut, dernières opérations.

### Opérations bancaires
- **Dépôt**, **retrait**, **virement** entre deux comptes, avec contrôles métier
  (compte actif, solde suffisant, comptes distincts pour un virement).
- Chaque opération est exécutée dans **une seule transaction JPA** (`EntityTransaction`) :
  en cas d'erreur à n'importe quelle étape, rollback complet (aucune écriture partielle
  possible, notamment lors d'un virement : débit + crédit + 2 écritures sont atomiques).
- Message de confirmation affiché après chaque opération réussie.

### Historique et recherche
- Historique des opérations par compte, avec filtres combinés (type, période,
  montant min/max) et pagination JPA.
- **Recherche avancée** (bonus) : mêmes filtres mais étendus à un nom/prénom de client,
  sur l'ensemble des comptes de la banque.

### Export et documents
- **Relevé de compte au format PDF** (bibliothèque OpenPDF), avec en-tête client/compte,
  détail des opérations, totaux et solde final. Peut être généré sur une **période précise**
  (dates "du"/"au") ou sur tout l'historique.
- **Export CSV** de l'historique filtré (conserve les critères affichés à l'écran).
- **Version imprimable** des pages compte/historique (CSS d'impression dédié, masque la
  navigation et les formulaires, bouton "Imprimer").

### Tableau de bord
- Vue d'ensemble : nombre de clients, nombre de comptes, solde total, opérations du jour.
- **Statistiques complémentaires** (bonus) : répartition des comptes par statut
  (actif/bloqué/clôturé), répartition par type de compte, top 5 des clients par solde total.

### Gestion des agences (bonus)
- Création et consultation des agences (réservé à l'administrateur).
- Rattachement optionnel d'un compte à une agence lors de son ouverture.

### Gestion des utilisateurs (administrateur)
- Création d'agents/administrateurs, activation/désactivation d'un compte utilisateur.

## 5. Prérequis

- **JDK 17** ou plus
- **Apache Tomcat 10.1+** (le namespace `jakarta.*` impose Tomcat 10.1 ; Tomcat 9 ne convient pas)
- **Maven 3.8+**
- **MySQL** (via XAMP), démarré sur le port 3306

## 6. Installation

### Étape 1 — Base de données

Dans phpMyAdmin (XAMPP)  :

```
database.sql
```

Cela crée la base `microbank_db`, les 5 tables (`users`, `clients`, `accounts`,
`operations`, `agences`) et insère 2 comptes de test + 2 clients + 1 agence de démonstration.

### Étape 2 — Configuration

Le fichier `src/main/resources/META-INF/persistence.xml` contient la configuration JDBC :

```xml
<property name="jakarta.persistence.jdbc.url"
          value="jdbc:mysql://localhost:3306/microbank_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"/>
<property name="jakarta.persistence.jdbc.user" value="root"/>
<property name="jakarta.persistence.jdbc.password" value=""/>
```

Adapter `user` / `password` selon l'installation MySQL locale (par défaut XAMPP :
`root` sans mot de passe).

### Étape 3 — Compilation

```bash
mvn clean package
```

Génère `target/microbank-manager.war`.

### Étape 4 — Déploiement

Copier `target/microbank-manager.war` dans le dossier `webapps` de Tomcat, puis démarrer
Tomcat (`bin/startup.sh` ou `bin/startup.bat`). L'application se déploie automatiquement.

### Étape 5 — Accès

```
http://localhost:8080/microbank-manager/
```

## 7. Comptes de test

| Login | Mot de passe | Rôle  |
|-------|---------------|-------|
| admin | admin123      | ADMIN |
| agent | agent123      | AGENT |

## 8. Parcours fonctionnel conseillé

1. Se connecter avec `admin` / `admin123`.
2. Créer un client (avec upload d'une pièce d'identité).
3. Ouvrir un compte pour ce client, en le rattachant à une agence.
4. Effectuer un dépôt, un retrait, un virement vers un autre compte.
5. Consulter l'historique, filtrer par type/période/montant, tester la pagination.
6. Télécharger le relevé PDF (avec ou sans période), exporter en CSV, imprimer la page.
7. Ouvrir le tableau de bord pour voir les statistiques complémentaires.
8. Utiliser la recherche avancée (`Recherche avancée` dans le menu) pour retrouver des
   opérations tous comptes confondus.
9. En tant qu'ADMIN, gérer les agences et les utilisateurs.

## 9. Points techniques clés

- **Pagination** : toujours réalisée côté base de données via `setFirstResult()` /
  `setMaxResults()` dans les DAO, jamais en mémoire.
- **Transactions** : `OperationService.deposit/withdraw/transfer` utilisent un seul
  `EntityManager` et une seule transaction JPA. Rollback automatique en cas d'erreur.
- **Sécurité** : mots de passe hachés (SHA-256), contrôle d'accès par rôle via `AuthFilter`.
- **Upload** : fichiers stockés dans `webapp/uploads`, chemin relatif mémorisé sur le client.

## 10. Difficultés rencontrées

- **Atomicité du virement** : nécessite un unique `EntityManager`/transaction pour le
  débit, le crédit et les deux écritures d'opération, plutôt que de passer par les DAO
  (qui ouvrent chacun leur propre transaction et casseraient l'atomicité).
- **Pagination combinée aux filtres** : construction dynamique de la requête JPQL selon
  les filtres présents, tout en conservant `setFirstResult`/`setMaxResults`.
- **Compatibilité Jakarta EE 10** : impose Tomcat 10.1+, à vérifier avant déploiement.
- **Recherche avancée multi-comptes** (bonus) : nécessite une jointure `Operation → Account
  → Client` avec filtres optionnels combinés dans une seule requête JPQL générique.
