# CogniForge frontend

## Run locally
1. Start the database and the backend (see the main README).
2. `cd frontend && npm install && npm run dev`
3. Open http://localhost:5173 and sign in.

The frontend calls the backend at http://localhost:8080 by default. Set `VITE_API_URL` to change it.

## Sidebar and screens

The sidebar items come from `src/components/navigation.tsx`. A screen that isn't built yet shows a "coming soon" page. To add a screen, add it to `PAGES` in `src/App.tsx`.
