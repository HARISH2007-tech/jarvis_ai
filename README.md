# JARVIS AI — Java + JavaScript Full Stack

A voice-enabled AI assistant starter: Spring Boot serves the JavaScript frontend and `/api/chat`. Configure an AI API key on the server to enable model responses.

## Run locally

Requirements: JDK 21 and Maven 3.9+.

```bash
mvn spring-boot:run
```

Open http://localhost:8080 in Chrome. Check backend status at http://localhost:8080/api/health.

Without `AI_API_KEY`, the app reports that AI is not configured; frontend and backend are still connected.

## Configure AI locally (PowerShell)

Set the key in the current terminal session (replace the placeholder with your own secret):

```powershell
$env:AI_API_KEY="YOUR_API_KEY"
$env:AI_MODEL="gpt-4.1-mini"
mvn spring-boot:run
```

The backend uses the OpenAI Responses API. API usage may incur charges. Do not put the key in `index.html`, commit it to GitHub, or share it in chat.

## Deploy online with GitHub + Render

1. Create a new GitHub repository named `jarvis-ai`.
2. Upload the contents of this ZIP (the files inside the project folder, not the ZIP itself) to the repository root.
3. In Render, choose **New → Blueprint** and connect your GitHub repository. Render detects `render.yaml` and creates the Docker web service.
4. When prompted for `AI_API_KEY`, add your provider API key as a secret environment variable in Render. Do not commit it.
5. Deploy and wait for the service to become Live.
6. Open the Render-provided `https://...onrender.com` URL on your laptop or Android Chrome.
7. Allow microphone permission if prompted. Voice recognition availability depends on browser/device support.

Alternatively create a Render **Web Service** from the repo, choose Docker runtime, and add `AI_API_KEY` in Environment.

Render free web services may sleep when inactive; the first request after sleeping can take longer. AI API calls are separate and may be billed by the AI provider.

## API

- `GET /api/health` — service status and whether AI key is configured
- `POST /api/chat` — body: `{"message":"Hello JARVIS"}`; response: `{"reply":"..."}`

## Important security notes

- Keep API keys in hosting environment secrets only.
- Never deploy a key in frontend JavaScript.
- This starter does not control your phone, files, or other devices. Add any future actions with explicit permission and safe allowlists.
