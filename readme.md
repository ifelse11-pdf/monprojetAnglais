# Darija Diali

Site d'apprentissage du darija marocain pour francophones.
Inspiré du prototype fourni (Next.js / Payload) : même identité visuelle, mêmes leçons, phrases, quiz, niveaux et thèmes.

- `frontend/` : Svelte 5 + Vite (SPA, routeur à base de hash)
- `backend/` : Spring Boot 3 (Java 17), Spring Security + JWT, JPA, base H2 fichier (PostgreSQL en option)

## Démarrage

Prérequis : Java 17+, Maven 3.9+, Node 20+.

```bash
# 1. API (http://localhost:8081)
cd backend
mvn spring-boot:run

# 2. Site (http://localhost:5173)
cd frontend
npm install
npm run dev
```

Au premier démarrage, l'API crée la base (`backend/data/`), charge 8 leçons (`src/main/resources/seed/lessons.json`)
et un compte administrateur :

| Email | Mot de passe |
| --- | --- |
| `admin@darijadiali.ma` | `Admin123!` |

Changez-les via les variables `ADMIN_EMAIL` et `ADMIN_PASSWORD` (avant le premier démarrage) et définissez `JWT_SECRET` en production.

## Fonctionnalités

- Catalogue de leçons avec recherche et filtres (niveau, thème)
- Vocabulaire en arabe, darija latin, prononciation et français, avec lecture audio (synthèse vocale du navigateur)
- Mode auto-test (français masqué) et quiz corrigé côté serveur (60 % pour valider)
- Cartes mémoire de révision, les mots non maîtrisés reviennent en priorité
- Comptes utilisateurs (inscription, connexion JWT), progression, mots maîtrisés et série de jours
- Espace administrateur : créer, modifier, publier et supprimer des leçons

## API

| Méthode | Route | Accès |
| --- | --- | --- |
| POST | `/api/auth/register`, `/api/auth/login` | public |
| GET | `/api/auth/me` | connecté |
| GET | `/api/lessons`, `/api/lessons/{slug}`, `/api/phrases/daily` | public |
| POST | `/api/lessons/{slug}/quiz` | public (progression enregistrée si connecté) |
| GET | `/api/progress` | connecté |
| GET | `/api/review/deck` | public |
| PUT | `/api/review/phrases/{phraseId}` | connecté |
| GET POST PUT DELETE | `/api/admin/lessons[/{id}]` | ADMIN |

## Production

- PostgreSQL : `mvn spring-boot:run -Dspring-boot.run.profiles=prod` avec `DB_URL`, `DB_USER`, `DB_PASSWORD`.
- Front : `npm run build`, puis servir `frontend/dist/` (nginx, etc.) avec un proxy `/api` vers le backend,
  ou définir `VITE_API_URL` et `CORS_ORIGINS` si les domaines sont différents.

## Conventions de nommage

Dossiers et fichiers en camelCase sans accent. Seule exception : les classes Java (`LessonService.java`, etc.)
gardent le PascalCase imposé par la convention du langage.
