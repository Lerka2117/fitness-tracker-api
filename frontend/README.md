# FitTrack mobile client

The client is a responsive progressive web app (PWA). It uses the existing Spring Boot API and can be installed from a secure browser on Android and iOS.

## Run the complete app

Copy `.env.example` to `.env`, set a unique database password, and replace `JWT_SECRET` with a Base64-encoded random 32-byte value. In PowerShell you can generate one with:

```powershell
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
[Convert]::ToBase64String($bytes)
```

Then, from the repository root, start PostgreSQL, the API, and the frontend served by Spring Boot:

```powershell
Copy-Item .env.example .env
# Edit .env and set POSTGRES_PASSWORD, JWT_SECRET, and (optionally) AI_API_KEY.
docker compose up --build
```

Open `http://localhost:8080` on the development computer. The frontend is packaged into the Spring Boot application, so it uses the same origin as the API. To start the containers and print the computer's local phone URL, run `.\run-mobile.ps1` from the repository root. Open the printed `http://<computer-ip>:8080` address on a phone connected to the same Wi-Fi network. Do not use `localhost` on the phone: it refers to the phone itself. If the page still cannot connect, allow inbound port 8080 for the private network in Windows Firewall. For access outside the local Wi-Fi, publish the app behind HTTPS.

## Install on a phone

Publish the app at an HTTPS address, open that address in the phone browser, and use the browser's Add to Home Screen / Install option. The browser must support service workers and web app manifests. The current client stores authentication tokens in browser local storage and uses the configured backend API.

## AI configuration

Set `AI_API_KEY` in `.env` on the backend. Optional variables are `AI_BASE_URL` (defaults to `https://api.openai.com/v1`) and `AI_MODEL` (defaults to `gpt-4o-mini`). Never put the provider key in the frontend. Set `APP_CORS_ALLOWED_ORIGINS` to the comma-separated browser origins when serving the client from a separate host.

The client calls `POST /ai/chat` for coach questions and `POST /ai/plan` when the request asks for a weekly plan. It calls the existing `/registration`, `/sign-in`, `/refresh`, and `/workouts` routes for accounts and training history.
