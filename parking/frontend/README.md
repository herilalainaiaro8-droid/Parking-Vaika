# Frontend Parking-Vaika (Angular 20)

```bash
npm install
npm start        # http://localhost:4200  (proxy /api -> http://localhost:8081, voir proxy.conf.json)
npm run build    # production -> dist/frontend/browser
```
Design : feuille de style unique `src/styles.css` (variables CSS en tête de fichier pour changer les couleurs).
Structure : `src/app/core` (modèles, services API, auth, intercepteur, guards), `src/app/shared` (pipes, badge, pager),
`src/app/pages` (une page = un composant). Le backend Spring Boot doit tourner sur le port 8081.
