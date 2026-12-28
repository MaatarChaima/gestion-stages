# Gestion des stages et du suivi des étudiants

<!-- Vidéo de démonstration : glisser le fichier vidéo sur la ligne vide ci-dessous -->


Application web qui permet à un établissement universitaire de gérer les étudiants en stage, les entreprises d'accueil et les enseignants encadrants, puis de suivre chaque stage jusqu'à sa fin : plan de travail, tâches, réunions, bilans et livrables.

Mini-projet Framework Spring, Institut International de Technologie (IIT), Sfax, 2026-2027.

## Fonctionnalités

| Acteur | Interface | Ce qu'il peut faire |
|---|---|---|
| Administrateur | Pages web (SSR) | Gérer les étudiants, les enseignants, les entreprises et les stages, affecter un encadrant, consulter les statistiques |
| Enseignant | Pages web (SSR) | Suivre ses étudiants, gérer leur plan de travail, valider ou corriger les tâches, planifier les réunions, écrire les bilans, consulter les livrables |
| Étudiant | JavaScript + API REST (CSR) | Consulter et modifier son stage et son email, organiser son plan de travail (étapes et tâches), déposer ses livrables |

Les pages se mettent à jour sans recharger le navigateur : quand l'encadrant valide une tâche, l'étudiant voit le changement dans les secondes qui suivent.

## Architecture

L'application est un seul programme Spring Boot, découpé en couches. Les pages web et l'API REST utilisent les mêmes services : chaque règle métier n'est écrite qu'une fois.

<p align="center"><img src="docs/images/architecture-couches.png" width="520" alt="Architecture logique en couches"></p>

Deux façons de construire les pages, sur le même serveur (port 8080) :

- **SSR** pour l'administrateur et l'enseignant : le serveur crée la page HTML avec Thymeleaf.
- **CSR** pour l'étudiant : le JavaScript du navigateur demande des données JSON à l'API REST et construit la page.

<p align="center"><img src="docs/images/architecture-3-tiers.png" width="760" alt="Architecture physique 3-tiers"></p>

**Sécurité** : la connexion est obligatoire et chaque rôle a ses propres droits. Les pages web utilisent une session protégée par un jeton CSRF. L'API REST est sans état : elle vérifie à chaque requête un jeton JWT, gardé dans un cookie HttpOnly que le JavaScript ne peut pas lire.

## Modèle de données

Le stage relie un étudiant, une entreprise et un enseignant encadrant. Son suivi est composé d'étapes (avec leurs tâches), de réunions, de bilans et de livrables.

<p align="center"><img src="docs/images/diagramme-classes.png" width="620" alt="Diagramme de classes des entités"></p>

Chaque tâche suit un cycle précis : l'étudiant la fait avancer jusqu'à « En revue », puis seul l'encadrant peut la valider ou demander une correction.

<p align="center"><img src="docs/images/cycle-tache.png" width="680" alt="Cycle de vie d'une tâche"></p>

## Technologies

Java 17, Spring Boot 4.2, Spring MVC, Spring Data JPA (Hibernate), Spring Security (session et JWT), Thymeleaf, JavaScript (fetch), MySQL 8.4, JUnit (H2), Maven, Docker Compose.

## Structure du projet

```
src/main/java/spring/stages/
├── model/            entités JPA
├── repository/       accès aux données (Spring Data JPA)
├── service/          règles métier
├── dto/              objets échangés en JSON
├── security/         configuration Spring Security et JWT
├── controller/       pages web (SSR)
└── restcontroller/   API REST
src/main/resources/
├── templates/        pages Thymeleaf
└── static/           style, scripts et espace étudiant (CSR)
bd/                   script de la base portail_stages
docs/                 rapport et figures
```

## Lancer le projet

### Avec Docker

1. Démarrer Docker, par exemple avec Docker Desktop ou le service Docker en ligne de commande.
2. Dans le dossier du projet, lancer :

```bash
docker compose up --build
```

La base est créée et remplie automatiquement au premier démarrage.

### Sans Docker

1. Démarrer un serveur MySQL, par exemple avec XAMPP.
2. Importer `bd/portail_stages.sql`, par exemple avec phpMyAdmin, ou double cliquer sur `installer-base.bat`.
3. Lancer la classe `GestionStagesApplication`, par exemple depuis un éditeur Java (Eclipse, IntelliJ IDEA, VS Code...) avec *Run*, ou en ligne de commande dans le dossier du projet :

```bash
mvn spring-boot:run
```

### Ouvrir l'application

Tous les rôles utilisent la même adresse : http://localhost:8080

| Rôle | Comptes de démonstration |
|---|---|
| Administrateur | `admin` |
| Enseignant | `sami`, `leila`... |
| Étudiant | `ali`, `mariem`, `yasmine`... |

Le mot de passe de tous les comptes est `123`.

## Organisation Git

| Branche | Contenu |
|---|---|
| `main` | Version finale |
| `develop` | Intégration des fonctionnalités |
| `features/metier-persistance-integration` | Entités, repositories, services, Docker et tests |
| `features/api-rest-csr` | DTO, sécurité JWT, API REST et espace étudiant |
| `features/ssr-interface-web` | Contrôleurs MVC, pages Thymeleaf et style |

## Auteures

Chaima Maatar et Salha Hentati, 3GLID4, Institut International de Technologie (IIT), Sfax.

## Rapport

Le rapport complet du projet (analyse, architecture, diagrammes UML, réalisation, tests et déploiement) : [Rapport_Mini-projet_Spring_Gestion_des_stages.pdf](docs/Rapport_Mini-projet_Spring_Gestion_des_stages.pdf)
