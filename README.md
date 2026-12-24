# AstraX AI — Android starter project

A native Android (Kotlin + Jetpack Compose) starter with a futuristic chat UI, Hindi speech-to-text input, chat reset, demo mode, and an optional server-side AI connection.

## Open the Android app
1. Install Android Studio (a recent stable version) and Android SDK 35.
2. Open this folder in Android Studio.
3. Let Gradle sync finish.
4. Run the `app` configuration on an Android emulator (API 26+).

The app opens in backend mode by default. Tap **Demo mode** to try the interface without a server. Demo mode is a UI preview, not a real AI model.

## Enable real AI replies
1. Install Node.js 20 or newer.
2. In a terminal, enter the `backend` folder and run `npm install`.
3. Copy `.env.example` to `.env`.
4. Put your AI provider API key in `backend/.env` as `OPENAI_API_KEY=...`. Never put this key in Android code or commit the `.env` file.
5. Run `npm start`.
6. For the Android emulator, the app is configured to call `http://10.0.2.2:3000/`.
7. For a physical Android phone, change `API_BASE_URL` in `app/build.gradle.kts` to your computer/server LAN address (for example `http://192.168.1.10:3000/`) and ensure both devices share the network. For production, use HTTPS and deploy the backend.

The backend uses an OpenAI-compatible Chat Completions request. Set `OPENAI_MODEL` in `.env` to a model available to your API account.

## Current scope
- Chat screen and message bubbles
- Recent conversation context sent to backend (last 20 messages)
- Hindi speech recognition input (requires Android speech recognition service)
- Demo mode for UI testing
- Server-side API key handling

## Next development milestones
- Persistent chat history and multiple conversations
- Text-to-speech spoken answers
- Image generation endpoint and image display
- User sign-in, rate limits, abuse protection, and privacy controls
- Production HTTPS deployment and app signing

## Security notes
This is a starter, not a production-ready public service. Before public launch add authentication, per-user rate limiting, request size limits, monitoring, and appropriate privacy/data retention controls. Do not expose provider API keys in the APK.
