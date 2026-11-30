from __future__ import annotations

import os
from contextlib import asynccontextmanager
from pathlib import Path
from typing import Optional

from fastapi import FastAPI, HTTPException
from fastapi.responses import FileResponse
from fastapi.staticfiles import StaticFiles
from pydantic import BaseModel, Field

from backend.coastal_data import (
    FISH_SPECIES,
    HARBOURS,
    LANGUAGES,
    WEATHER_BULLETINS,
    compare_prices,
    default_fish_for_language,
    default_harbour_for_language,
    find_fish,
    find_harbour,
    get_weather,
)
from backend.db import delete_entry, init_db, insert_entry, list_entries, mark_all_synced
from backend.voice_parser import (
    format_catch_confirm_speech,
    format_price_speech,
    format_repeat_speech,
    format_safety_speech,
    parse_voice_query,
)

FRONTEND_DIR = Path(__file__).resolve().parent.parent / "frontend"


def _key_status(env_name: str) -> str:
    val = os.getenv(env_name, "").strip()
    if not val or val.startswith("your_"):
        return "key not set"
    return "configured"


@asynccontextmanager
async def lifespan(_: FastAPI):
    init_db()
    yield


app = FastAPI(title="Jaal Bol Voice Assistant", version="1.0.0", lifespan=lifespan)

if FRONTEND_DIR.exists():
    app.mount("/static", StaticFiles(directory=str(FRONTEND_DIR)), name="static")


class VoiceQueryRequest(BaseModel):
    transcript: str = Field(..., min_length=0)
    lang: str = Field(default="bn")
    awaiting_confirmation: bool = False


class CatchEntryCreate(BaseModel):
    fish_name: str
    quantity_kg: float = Field(..., gt=0)
    price_per_kg: int = Field(..., gt=0)
    total_inr: int = Field(..., gt=0)
    harbour_name: str
    spoken_transcript: str = ""
    is_synced: bool = True


@app.get("/")
def serve_home():
    return FileResponse(FRONTEND_DIR / "index.html")


@app.get("/manifest.json")
def serve_manifest():
    return FileResponse(FRONTEND_DIR / "manifest.json", media_type="application/manifest+json")


@app.get("/sw.js")
def serve_sw():
    return FileResponse(FRONTEND_DIR / "sw.js", media_type="application/javascript")


@app.get("/api/health")
def health():
    return {
        "status": "ok",
        "app": "Jaal Bol",
        "integrations": {
            "gemini_ai": _key_status("GEMINI_API_KEY"),
            "openweather": _key_status("OPENWEATHER_API_KEY"),
            "bhashini_voice": _key_status("BHASHINI_API_KEY"),
        },
        "offline_engine": "ready",
    }


@app.get("/api/overview")
def overview(lang: str = "bn"):
    lang_code = lang if lang in LANGUAGES else "bn"
    default_harbour = default_harbour_for_language(lang_code)
    default_fish = default_fish_for_language(lang_code)
    return {
        "languages": [
            {
                "code": cfg.code,
                "locale_tag": cfg.locale_tag,
                "native_name": cfg.native_name,
                "english_name": cfg.english_name,
                "region_hint": cfg.region_hint,
            }
            for cfg in LANGUAGES.values()
        ],
        "default_harbour_id": default_harbour.id,
        "default_harbour_name": default_harbour.name,
        "default_weather": get_weather(default_harbour.id),
        "default_price": compare_prices(default_fish.id, default_harbour.id),
        "harbours": [
            {
                "id": h.id,
                "name": h.name,
                "state": h.state,
                "weather": WEATHER_BULLETINS.get(h.id),
            }
            for h in HARBOURS
        ],
        "fishes": [
            {
                "id": f.id,
                "display_name": f.display_name,
                "comparison": compare_prices(f.id, default_harbour.id),
            }
            for f in FISH_SPECIES
        ],
        "integrations": {
            "gemini_ai": _key_status("GEMINI_API_KEY"),
            "openweather": _key_status("OPENWEATHER_API_KEY"),
            "bhashini_voice": _key_status("BHASHINI_API_KEY"),
        },
    }


@app.post("/api/voice/query")
def process_voice_query(payload: VoiceQueryRequest):
    lang_code = payload.lang if payload.lang in LANGUAGES else "bn"
    parsed = parse_voice_query(
        transcript=payload.transcript,
        lang_code=lang_code,
        awaiting_confirmation=payload.awaiting_confirmation,
    )

    if parsed.intent in ("CONFIRM_YES", "CONFIRM_NO"):
        return {
            "intent": parsed.intent,
            "confidence": parsed.confidence,
            "raw_transcript": parsed.raw_transcript,
            "spoken_message": "",
            "card": None,
        }

    if parsed.intent == "UNKNOWN":
        repeat_msg = format_repeat_speech(lang_code)
        return {
            "intent": "UNKNOWN",
            "confidence": parsed.confidence,
            "raw_transcript": parsed.raw_transcript,
            "spoken_message": repeat_msg,
            "card": {
                "type": "INFO",
                "title": "Please Repeat",
                "body": f"{repeat_msg}\nHeard: \"{payload.transcript}\"",
                "is_warning": True,
            },
        }

    if parsed.intent == "SEA_SAFETY":
        harbour_id = parsed.harbour_id or default_harbour_for_language(lang_code).id
        harbour = find_harbour(harbour_id)
        harbour_name = harbour.name if harbour else "Selected Harbour"
        weather = get_weather(harbour_id)
        spoken = format_safety_speech(lang_code, weather, harbour_name)
        return {
            "intent": "SEA_SAFETY",
            "confidence": parsed.confidence,
            "raw_transcript": parsed.raw_transcript,
            "spoken_message": spoken,
            "card": {
                "type": "SAFETY",
                "harbour_name": harbour_name,
                "weather": weather,
                "safety_level": weather["safety_level"] if weather else "UNAVAILABLE",
                "spoken_message": spoken,
            },
        }

    if parsed.intent == "FISH_PRICE":
        fish_id = parsed.fish_id or default_fish_for_language(lang_code).id
        harbour_id = parsed.harbour_id or default_harbour_for_language(lang_code).id
        comparison = compare_prices(fish_id, harbour_id)
        spoken = format_price_speech(lang_code, comparison)
        return {
            "intent": "FISH_PRICE",
            "confidence": parsed.confidence,
            "raw_transcript": parsed.raw_transcript,
            "spoken_message": spoken,
            "card": {
                "type": "PRICE",
                "comparison": comparison,
                "spoken_message": spoken,
            },
        }

    # LOG_CATCH
    if parsed.quantity_kg is None or parsed.price_per_kg is None or parsed.confidence == "LOW":
        repeat_msg = format_repeat_speech(lang_code)
        return {
            "intent": "LOG_CATCH",
            "confidence": "LOW",
            "raw_transcript": parsed.raw_transcript,
            "spoken_message": repeat_msg,
            "card": {
                "type": "INFO",
                "title": "Confirm Catch Details",
                "body": f"{repeat_msg}\nExample: \"I caught 20 kg of Hilsa and sold it for ₹600 per kg\"",
                "is_warning": True,
            },
        }

    fish = find_fish(parsed.fish_id) or default_fish_for_language(lang_code)
    harbour = find_harbour(parsed.harbour_id) or default_harbour_for_language(lang_code)
    total_inr = round(parsed.quantity_kg * parsed.price_per_kg)
    spoken = format_catch_confirm_speech(
        lang_code, fish.display_name, parsed.quantity_kg, parsed.price_per_kg, total_inr
    )

    return {
        "intent": "LOG_CATCH",
        "confidence": parsed.confidence,
        "raw_transcript": parsed.raw_transcript,
        "spoken_message": spoken,
        "card": {
            "type": "CATCH_CONFIRM",
            "draft": {
                "fish_name": fish.display_name,
                "quantity_kg": parsed.quantity_kg,
                "price_per_kg": parsed.price_per_kg,
                "total_inr": total_inr,
                "harbour_name": harbour.name,
                "spoken_transcript": payload.transcript,
            },
            "spoken_message": spoken,
        },
    }


@app.get("/api/entries")
def get_entries():
    entries = list_entries()
    return {
        "entries": entries,
        "total_earnings_inr": sum(e["total_inr"] for e in entries),
        "pending_sync_count": sum(1 for e in entries if not e["is_synced"]),
    }


@app.post("/api/entries")
def create_entry(payload: CatchEntryCreate):
    entry = insert_entry(
        fish_name=payload.fish_name,
        quantity_kg=payload.quantity_kg,
        price_per_kg=payload.price_per_kg,
        total_inr=payload.total_inr,
        harbour_name=payload.harbour_name,
        spoken_transcript=payload.spoken_transcript,
        is_synced=payload.is_synced,
    )
    return {"entry": entry}


@app.post("/api/entries/sync")
def sync_entries():
    updated = mark_all_synced()
    return {"synced_count": updated}


@app.delete("/api/entries/{entry_id}")
def remove_entry(entry_id: int):
    deleted = delete_entry(entry_id)
    if not deleted:
        raise HTTPException(status_code=404, detail="Entry not found")
    return {"deleted": True}
