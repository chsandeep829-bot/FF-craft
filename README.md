# FF-craft — Free Fire Craftland AI Assistant

An Android companion app for planning and designing Free Fire Craftland experiences with AI. It starts with chat, voice input, map-design guidance, and Craftland script drafting.

> This is an assistant, not a modified Free Fire client. It does not inject code into the game, bypass anti-cheat, or promise automatic in-game placement. Generated scripts must be checked against the official Craftland editor's supported scripting/API documentation before use.

## Included in this starter
- Kotlin + Jetpack Compose Android application.
- Chat UI connected to a backend endpoint.
- Voice input through Android speech recognition.
- Groq integration through a Cloudflare Worker. The Groq API key is kept server-side.
- Primary API domain: **https://craft.s-d.us.ci** (chat endpoint: **https://craft.s-d.us.ci/api/chat**).

## Repository structure
- `app/` — Android app.
- `backend/worker.js` — Cloudflare Worker proxy for Groq.
- `backend/wrangler.toml` — Worker deployment configuration and custom domain.

## Configure and run

### 1. Deploy the backend
The production custom domain is configured as `craft.s-d.us.ci`. Install Wrangler and authenticate with Cloudflare, then from the `backend` directory:

```bash
npx wrangler login
npx wrangler secret put GROQ_API_KEY
npx wrangler deploy
```

When prompted for the secret, paste your Groq API key into the Wrangler prompt. Do not commit it to GitHub or put it in the Android app. The API accepts POST requests at `https://craft.s-d.us.ci/api/chat`; opening the domain root in a browser may return `{\"error\":\"Not found\"}` because no GET homepage is configured.

### 2. Configure Android
The app defaults to the production API domain. To override it for local development, create or edit `local.properties` in the project root (this file is gitignored):

```properties
BACKEND_URL=https://craft.s-d.us.ci
```

Open the repository in Android Studio, allow Gradle sync, and run the `app` configuration on an Android device or emulator.

### 3. Build a debug APK
With Android SDK and JDK 17 installed:

```bash
./gradlew assembleDebug
```

The debug APK is normally written to `app/build/outputs/apk/debug/app-debug.apk`.

## Security notes
- Never put the Groq API key in Android source, resources, BuildConfig, or GitHub.
- Store the key only as the Cloudflare Worker secret `GROQ_API_KEY`.
- Before public production use, add user authentication, per-user rate limits, request quotas, and abuse monitoring to the Worker.
- Do not commit `local.properties`, signing keys, or credentials.

## Roadmap
1. Chat and voice assistant.
2. Save map projects, themes, and script drafts locally.
3. Screenshot-based editor guidance.
4. Validate generated scripts against official Craftland documentation.
5. Investigate permitted accessibility assistance for the official editor; support may vary by device and game version.

## Important compatibility note
The current starter generates design advice and script drafts only. It does not yet control the Free Fire editor. Any future editor assistance must use permitted Android capabilities and must not modify the game client or bypass its protections.
