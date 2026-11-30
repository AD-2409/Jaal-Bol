from pathlib import Path
from fastapi.testclient import TestClient

from backend import db
from backend.app import app
from backend.voice_parser import parse_voice_query


def test_parse_multilingual_sea_safety():
    res = parse_voice_query("Aaj Malpe-te samudra kemon?", lang_code="bn")
    assert res.intent == "SEA_SAFETY"
    assert res.harbour_id == "malpe"
    assert res.confidence == "HIGH"


def test_parse_code_switched_fish_price():
    res = parse_voice_query("Aaj Hilsa ka market price koto?", lang_code="bn")
    assert res.intent == "FISH_PRICE"
    assert res.fish_id == "hilsa"

    res_digha = parse_voice_query("Aaj Digha-y ilish-er dam koto?", lang_code="bn")
    assert res_digha.intent == "FISH_PRICE"
    assert res_digha.fish_id == "hilsa"
    assert res_digha.harbour_id == "digha"


def test_parse_catch_english_and_bengali_digits():
    res = parse_voice_query("I caught 20 kg of Hilsa and sold it for ₹600 per kg", lang_code="en")
    assert res.intent == "LOG_CATCH"
    assert res.quantity_kg == 20.0
    assert res.price_per_kg == 600
    assert res.needs_confirmation is True

    res_bn = parse_voice_query("২০ কেজি ইলিশ ৬০০ টাকা বিক্রি", lang_code="bn")
    assert res_bn.intent == "LOG_CATCH"
    assert res_bn.quantity_kg == 20.0
    assert res_bn.price_per_kg == 600


def test_noise_or_empty_returns_unknown_low_confidence():
    assert parse_voice_query(" ", lang_code="ta").intent == "UNKNOWN"
    noise = parse_voice_query("hmm uhh noise", lang_code="kn")
    assert noise.intent == "UNKNOWN"
    assert noise.confidence == "LOW"


def test_api_works_without_env_keys_and_never_fakes_safe(tmp_path, monkeypatch):
    monkeypatch.setenv("DB_PATH", str(tmp_path / "test_jaal_bol.db"))
    monkeypatch.delenv("GEMINI_API_KEY", raising=False)
    monkeypatch.delenv("OPENWEATHER_API_KEY", raising=False)

    with TestClient(app) as client:
        # Root main screen loads
        home = client.get("/")
        assert home.status_code == 200
        assert "Jaal Bol" in home.text

        # Health reports missing keys cleanly without crashing
        health = client.get("/api/health")
        assert health.status_code == 200
        assert health.json()["integrations"]["gemini_ai"] == "key not set"

        # Unavailable harbour never returns SAFE
        missing_weather = client.post(
            "/api/voice/query",
            json={"transcript": "Nagapattinam sea weather", "lang": "en"},
        )
        assert missing_weather.status_code == 200
        body = missing_weather.json()
        assert body["card"]["safety_level"] == "UNAVAILABLE"
        assert "Do not assume it is safe" in body["spoken_message"]

        # Digha Hilsa price comparison
        price_res = client.post(
            "/api/voice/query",
            json={"transcript": "Aaj Digha-y ilish-er dam koto?", "lang": "bn"},
        )
        assert price_res.status_code == 200
        comp = price_res.json()["card"]["comparison"]
        assert comp["primary_quote"]["price_per_kg"] == 600
        assert comp["best_nearby_quote"]["price_per_kg"] > 600

        # Catch confirm & persist flow
        catch_q = client.post(
            "/api/voice/query",
            json={"transcript": "I caught 20 kg of Hilsa and sold it for ₹600 per kg", "lang": "en"},
        )
        draft = catch_q.json()["card"]["draft"]
        assert draft["total_inr"] == 12000

        saved = client.post("/api/entries", json={**draft, "is_synced": False})
        assert saved.status_code == 200

        entries = client.get("/api/entries").json()
        assert entries["total_earnings_inr"] == 12000
        assert entries["pending_sync_count"] == 1

        synced = client.post("/api/entries/sync").json()
        assert synced["synced_count"] == 1
