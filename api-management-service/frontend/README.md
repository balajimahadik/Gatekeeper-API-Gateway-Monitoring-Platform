# GateKeeper React frontend — no demo mode

This is the full frontend folder. Stop Vite and move your previous frontend folder to a backup location outside the project. Extract this folder into C:\Gatekeeper\api-management-service so frontend/package.json is directly alongside the existing backend project structure.

## Start
Keep the existing Spring Boot service running on port 8081, then run in the IntelliJ PowerShell terminal:

    cd C:\Gatekeeper\api-management-service\frontend
    npm ci
    npm run dev

Open http://localhost:5173 and log in with your existing management account.
The Vite proxy is set to port 8081 by default; change it in vite.config.js or set GATEKEEPER_BACKEND if your service uses another port.

## Deploy via Spring Boot
The ready-built files in dist/ can be copied into src/main/resources/static/ (back up the old static files first). Rebuild after edits with npm run build. No demo data, demo login shortcuts, or fake role switching are included.

Original JWT auth flow, frontend roles, API paths and payloads remain intact. The backend is not included or changed.

## Verify
Run npm test to execute three API-client tests. The production build succeeded and all three tests passed in the development environment. Live Spring Boot backend integration must be verified locally.
