# Jaal Bol - Voice First Coastal Assistant

Jaal Bol is a mobile-first prototype for small-scale fishers in West Bengal, Kerala, Karnataka and Tamil Nadu. Users speak to ask about sea safety, compare nearby fish prices, or dictate a catch and earnings entry. The prototype supports Bengali, Malayalam, Kannada, Tamil and English, with selected mixed-language examples.

## Run with Docker Compose

From the repository root, run:

```bash
docker compose up --build
```

Open http://localhost:8000. No .env file, API keys, database setup or external account is required. Catch records persist in a named Docker volume. To use a different host port, set HOST_PORT (for example, HOST_PORT=8080 docker compose up --build).

Stop with Ctrl+C, then run docker compose down. The data volume remains.

## Voice demo

1. Choose a language and allow microphone access.
2. Tap the microphone and ask: How is the sea today near Malpe? Or, what is today's price of Hilsa in Digha?
3. For earnings, say: I caught 20 kg of Hilsa and sold it for 600 rupees per kg. The assistant reads back the total and waits for spoken yes/no or button confirmation before saving.

Live speech recognition uses the browser/device speech service in the selected locale. Use Chrome, Edge or Android Chrome; microphone access requires localhost or HTTPS. Speech support, recognition quality and available voices vary by browser, device, language pack, network and accent. Noise, unsupported locales and unclear input produce a repeat/error message. The home screen sample phrases demonstrate the same local intent flow when browser speech recognition is unavailable. Mixed-language understanding is limited to the included demo vocabulary; it is not open-ended translation.

## Data limits

Weather bulletins and fish prices are bundled sample data, not live feeds. The UI identifies sample data. Never use this prototype as an official marine safety warning or a source of current market prices. API keys are optional; absent integrations display ?key not set?.

## Environment variables

The .env.example file lists supported variables with placeholders. The app starts without it. Never commit real secrets.

| Variable | Default | Purpose |
| --- | --- | --- |
| HOST_PORT | 8000 | Host port exposed by Compose |
| PORT | 8000 | App port inside container |
| DB_PATH | /app/data/jaal_bol.db | SQLite catch-log path |
| GEMINI_API_KEY | empty | Optional cloud NLU |
| OPENWEATHER_API_KEY | empty | Optional weather integration |
| BHASHINI_API_KEY | empty | Optional regional voice integration |

## Local development

```bash
python -m venv .venv
# Windows: .venv\Scripts\activate
# macOS/Linux: source .venv/bin/activate
pip install -r requirements.txt
uvicorn backend.app:app --host 0.0.0.0 --port 8000
```

Run checks with pytest -q.

## Prototype scope

This prototype demonstrates voice interaction, local intent parsing, sample coastal data, confirm-before-save earnings and catch-record storage. It is not a production warning service or a live market-data product. WhatsApp and toll-free call delivery, field validation and live data integrations remain future work.
