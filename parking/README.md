# Parking-Vaika — Spring Boot + Angular

```
parking/
├── demo/       Backend Spring Boot 4 / Java 21 / MariaDB (API REST, port 8081)
└── frontend/   Frontend Angular 20 (port 4200)
```

## Prérequis
Java 21, MariaDB démarré (la base `parking` est créée automatiquement), Node.js 20.19+ / 22.12+ / 24 et npm.

Renseigne les identifiants MariaDB via les variables d'environnement `DB_USERNAME` et
`DB_PASSWORD` avant de lancer le backend :

```bash
export DB_USERNAME=mon_utilisateur
export DB_PASSWORD=mon_mot_de_passe
```

## Lancement

### 1. Backend (terminal 1)
```bash
cd demo
./mvnw spring-boot:run          # Windows : mvnw.cmd spring-boot:run
```

### 2. Frontend (terminal 2)
```bash
cd frontend
npm install                     # une seule fois
npm start                       # = ng serve, avec proxy /api -> http://localhost:8081
```
Ouvrir http://localhost:4200

Comptes de démo : `admin/admin123`, `manager/manager123`, `operator/operator123`, `user/user123`.

## Build de production du frontend
```bash
cd frontend
npm run build                   # sortie : dist/frontend/browser
```
Le dossier généré doit être servi sur la même origine que l'API (reverse proxy `/api` -> Spring Boot),
ou copié dans `demo/src/main/resources/static/` pour être servi par Spring Boot directement.

## Ce qui a changé par rapport à la version Thymeleaf
- Supprimés : `controller/web/*`, `templates/*`, `static/css`, dépendances Thymeleaf. Le backend est une API REST pure.
- Ajoutés : `POST /api/auth/login`, `GET /api/auth/me`, `POST /api/auth/logout` (session par cookie),
  `GET /api/parking/spaces/all`, `GET /api/parking/sessions/active`, `GET /api/parking/billing`,
  CORS pour `http://localhost:4200`, réponse 401 pour les mauvais identifiants.
- HTTP Basic reste actif pour `/api-tester.html`.
