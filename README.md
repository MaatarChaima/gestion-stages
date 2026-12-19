# Gestion des stages et du suivi des étudiants

Mini-projet Framework Spring, IIT Sfax, 2026-2027.

Application qui permet à un établissement universitaire de gérer les étudiants en stage, les entreprises d'accueil, les enseignants encadrants et le suivi des stages.

## Fonctionnalités

| Acteur | Interface | Fonctionnalités |
|---|---|---|
| Administrateur | Thymeleaf (SSR) | Gérer étudiants, enseignants, entreprises et stages, affecter un encadrant, statistiques |
| Enseignant | Thymeleaf (SSR) | Suivre ses étudiants, évaluer les tâches (validation ou correction), réunions, bilans de suivi |
| Étudiant | JavaScript (CSR) + API REST | Consulter et modifier son stage et son email, gérer son plan de travail (phases et tâches), déposer et modifier ses livrables |

Les pages se mettent à jour sans actualiser le navigateur : `app.js` remplace le contenu après chaque action et vérifie les nouveautés toutes les 4 secondes.

## Technologies

Spring Boot 4, Spring MVC, Spring Data JPA, Spring Security (session et JWT), Thymeleaf, CSS, MySQL, JavaScript (fetch), JUnit, Docker Compose.

## Lancer avec Docker

```bash
docker compose up --build
```

## Lancer sans Docker

1. Démarrer MySQL (XAMPP).
2. Importer `bd/portail_stages.sql` dans phpMyAdmin, ou double clic sur `installer-base.bat`.
3. Lancer `GestionStagesApplication`.

## Adresse et comptes de démonstration

Tous les rôles utilisent la même adresse : http://localhost:8080

- Administrateur : `admin`
- Enseignant : `sami`, `leila`...
- Étudiant : `ali`, `mariem`, `yasmine`...
- Le mot de passe de tous les comptes est `123`.
