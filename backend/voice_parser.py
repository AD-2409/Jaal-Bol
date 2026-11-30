from __future__ import annotations

import re
from dataclasses import dataclass
from typing import Optional, Tuple

from backend.coastal_data import (
    FISH_SPECIES,
    HARBOURS,
    default_fish_for_language,
    default_harbour_for_language,
)

SAFETY_KEYWORDS = {
    "sea", "weather", "samudra", "samudro", "samundar", "sagar", "storm",
    "wind", "wave", "waves", "rain", "cyclone", "sail", "boat", "warning", "alert",
    "mausam", "abhawa", "abohawa", "kadal", "kalavastha", "havamaana",
    "vanilai", "kemon", "safe", "safety",
    "সমুদ্র", "আবহাওয়া", "ঝড়", "ঢেউ", "বাতাস",
    "കടൽ", "കാലാവസ്ഥ", "കാറ്റ്", "തിര",
    "ಸಮುದ್ರ", "ಹವಾಮಾನ", "ಗಾಳಿ", "ಅಲೆ",
    "கடல்", "வானிலை", "காற்று", "அலை",
}

PRICE_KEYWORDS = {
    "price", "rate", "dam", "daam", "damer", "market", "bazar", "bazaar",
    "koto", "mandi", "vila", "bele", "vilai", "compare", "harbour", "harbor",
    "দাম", "বাজার", "দর", "কত",
    "വില", "മാർക്കറ്റ്", "എത്ര",
    "ಬೆಲೆ", "ಮಾರುಕಟ್ಟೆ", "ಎಷ್ಟು",
    "விலை", "சந்தை", "எவ்வளவு",
}

CATCH_KEYWORDS = {
    "caught", "catch", "sold", "sell", "sale", "bechlam", "becha", "bikri",
    "dhorechi", "dhorlam", "log", "record", "earn", "earnings", "hisab",
    "hishab", "kg", "kilo", "kilogram", "taka", "rupee", "rupees", "rs",
    "কেজি", "কিলো", "বিক্রি", "ধরেছি", "হিসাব",
    "കിലോ", "വിറ്റു", "പിടിച്ചു",
    "ಕೆಜಿ", "ಮಾರಿದೆ", "ಹಿಡಿದೆ",
    "கிலோ", "விற்றேன்", "பிடித்தேன்",
}

YES_KEYWORDS = {
    "yes", "yeah", "yep", "save", "confirm", "ok", "okay", "sure",
    "haan", "ha", "hyan", "han", "theek", "thik",
    "হ্যাঁ", "হাঁ", "সেভ", "ঠিক",
    "അതെ", "ശരി",
    "ಹೌದು", "ಸರಿ",
    "ஆம்", "சரி",
}

NO_KEYWORDS = {
    "no", "nope", "cancel", "stop", "dont", "don't", "na", "nahi", "nahin",
    "না", "বাতিল",
    "വേണ്ട", "അല്ല",
    "ಬೇಡ", "ಇಲ್ಲ",
    "வேண்டாம்", "இல்லை",
}


def normalize_digits(text: str) -> str:
    trans = {}
    for offset in range(10):
        ascii_d = str(offset)
        trans[chr(ord("০") + offset)] = ascii_d  # Bengali
        trans[chr(ord("൦") + offset)] = ascii_d  # Malayalam
        trans[chr(ord("೦") + offset)] = ascii_d  # Kannada
        trans[chr(ord("௦") + offset)] = ascii_d  # Tamil
    return "".join(trans.get(ch, ch) for ch in text)


def _tokenize(lower_text: str) -> list[str]:
    cleaned = lower_text.replace("₹", " ₹ ")
    return [t for t in re.split(r"[\s,?!.;:\"'()]+", cleaned) if t]


def _match_harbour_id(lower_text: str, tokens: list[str]) -> Optional[str]:
    for harbour in HARBOURS:
        for alias in harbour.aliases:
            if " " in alias:
                if alias in lower_text:
                    return harbour.id
            else:
                if any(t == alias or (t.startswith(alias) and len(t) <= len(alias) + 3) for t in tokens):
                    return harbour.id
    return None


def _match_fish_id(lower_text: str, tokens: list[str]) -> Optional[str]:
    for fish in FISH_SPECIES:
        for alias in fish.aliases:
            if " " in alias:
                if alias in lower_text:
                    return fish.id
            else:
                if any(t == alias or (len(alias) >= 4 and t.startswith(alias)) for t in tokens):
                    return fish.id
    return None


def extract_quantity_and_price(lower_text: str) -> Tuple[Optional[float], Optional[int]]:
    kg_match = re.search(
        r"(\d+(?:\.\d+)?)\s*(?:kg|kilo|kilogram|kgs|কেজি|কিলো|കിലോ|ಕೆಜಿ|கிலோ)\b",
        lower_text,
    )
    qty_from_kg = float(kg_match.group(1)) if kg_match else None

    price_matches: list[float] = []
    for match in re.finditer(
        r"(?:₹|rs\.?|rupees?|for|at|@)\s*(\d+(?:\.\d+)?)|(\d+(?:\.\d+)?)\s*(?:per\s*kg|/|taka|takay|rupees?|rs|টাকা|টাকায়)",
        lower_text,
    ):
        raw_val = match.group(1) or match.group(2)
        if raw_val:
            price_matches.append(float(raw_val))

    all_nums = [float(m.group(0)) for m in re.finditer(r"\d+(?:\.\d+)?", lower_text)]

    resolved_qty = qty_from_kg
    if resolved_qty is None:
        resolved_qty = next(
            (n for n in all_nums if all(abs(p - n) > 1e-3 for p in price_matches)),
            None,
        )

    resolved_price: Optional[int] = None
    for p in price_matches:
        if resolved_qty is None or abs(p - resolved_qty) > 1e-3:
            resolved_price = round(p)
            break
    if resolved_price is None:
        for n in all_nums:
            if resolved_qty is None or abs(n - resolved_qty) > 1e-3:
                resolved_price = round(n)
                break

    return resolved_qty, resolved_price


@dataclass
class ParseResult:
    intent: str
    confidence: str
    raw_transcript: str
    harbour_id: Optional[str] = None
    fish_id: Optional[str] = None
    quantity_kg: Optional[float] = None
    price_per_kg: Optional[int] = None
    needs_confirmation: bool = False
    clarification_hint: Optional[str] = None


def parse_voice_query(
    transcript: str,
    lang_code: str = "bn",
    awaiting_confirmation: bool = False,
) -> ParseResult:
    cleaned = normalize_digits(transcript).strip()
    if len(cleaned) < 2:
        return ParseResult("UNKNOWN", "LOW", transcript, clarification_hint="Empty or unclear audio")

    lower = cleaned.lower()
    tokens = _tokenize(lower)

    if awaiting_confirmation:
        if any(t in YES_KEYWORDS for t in tokens):
            return ParseResult("CONFIRM_YES", "HIGH", transcript)
        if any(t in NO_KEYWORDS for t in tokens):
            return ParseResult("CONFIRM_NO", "HIGH", transcript)

    harbour_id = _match_harbour_id(lower, tokens)
    fish_id = _match_fish_id(lower, tokens)

    safety_score = sum(1 for t in tokens if t in SAFETY_KEYWORDS)
    if "how is the sea" in lower or "samudra kemon" in lower:
        safety_score += 2

    price_score = sum(1 for t in tokens if t in PRICE_KEYWORDS)
    if "market price" in lower or "dam koto" in lower:
        price_score += 2

    catch_score = sum(1 for t in tokens if t in CATCH_KEYWORDS)
    if "₹" in lower or "per kg" in lower:
        catch_score += 2

    if catch_score >= 2 or (
        catch_score >= 1 and any(k in lower for k in ("sold", "sell", "caught", "bechlam"))
    ):
        qty, price = extract_quantity_and_price(lower)
        if qty is not None and price is not None:
            resolved_fish = fish_id or default_fish_for_language(lang_code).id
            resolved_harbour = harbour_id or default_harbour_for_language(lang_code).id
            return ParseResult(
                intent="LOG_CATCH",
                confidence="HIGH" if fish_id else "MEDIUM",
                raw_transcript=transcript,
                harbour_id=resolved_harbour,
                fish_id=resolved_fish,
                quantity_kg=qty,
                price_per_kg=price,
                needs_confirmation=True,
                clarification_hint=None if fish_id else "Fish inferred from selected coastal region",
            )
        return ParseResult(
            intent="LOG_CATCH",
            confidence="LOW",
            raw_transcript=transcript,
            harbour_id=harbour_id,
            fish_id=fish_id,
            quantity_kg=qty,
            price_per_kg=price,
            needs_confirmation=True,
            clarification_hint="Missing quantity or price per kg",
        )

    if safety_score > price_score and safety_score > 0:
        resolved_harbour = harbour_id or default_harbour_for_language(lang_code).id
        return ParseResult(
            intent="SEA_SAFETY",
            confidence="HIGH" if harbour_id else "MEDIUM",
            raw_transcript=transcript,
            harbour_id=resolved_harbour,
            needs_confirmation=harbour_id is None,
            clarification_hint=None if harbour_id else "Harbour inferred from selected language",
        )

    if price_score > 0 or fish_id is not None:
        resolved_fish = fish_id or default_fish_for_language(lang_code).id
        resolved_harbour = harbour_id or default_harbour_for_language(lang_code).id
        conf = "HIGH" if (fish_id and harbour_id) else ("MEDIUM" if (fish_id or price_score >= 2) else "LOW")
        return ParseResult(
            intent="FISH_PRICE",
            confidence=conf,
            raw_transcript=transcript,
            harbour_id=resolved_harbour,
            fish_id=resolved_fish,
            needs_confirmation=fish_id is None,
        )

    if harbour_id is not None:
        return ParseResult(
            intent="SEA_SAFETY",
            confidence="MEDIUM",
            raw_transcript=transcript,
            harbour_id=harbour_id,
            needs_confirmation=True,
        )

    return ParseResult(
        intent="UNKNOWN",
        confidence="LOW",
        raw_transcript=transcript,
        clarification_hint="Could not match sea safety, fish prices, or catch entry",
    )


def format_safety_speech(lang: str, weather: Optional[dict], harbour_name: str) -> str:
    if weather is None or weather.get("safety_level") == "UNAVAILABLE":
        return {
            "bn": f"{harbour_name}-র নির্ভরযোগ্য আবহাওয়ার তথ্য এখন পাওয়া যাচ্ছে না। যাচাই না করে সমুদ্রে যাবেন না।",
            "ml": f"{harbour_name} പ്രദേശത്തെ കൃത്യമായ കാലാവസ്ഥാ വിവരം ഇപ്പോൾ ലഭ്യമല്ല. ഉറപ്പില്ലാതെ കടലിൽ പോകരുത്.",
            "kn": f"{harbour_name} ಪ್ರದೇಶದ ನಿಖರ ಹವಾಮಾನ ಮಾಹಿತಿ ಲಭ್ಯವಿಲ್ಲ. ಖಚಿತವಿಲ್ಲದೆ ಸಮುದ್ರಕ್ಕೆ ಹೋಗಬೇಡಿ.",
            "ta": f"{harbour_name} பகுதிக்கான நம்பகமான வானிலை தகவல் இல்லை. உறுதி செய்யாமல் கடலுக்கு செல்ல வேண்டாம்.",
        }.get(lang, f"Reliable weather data is unavailable for {harbour_name}. Do not assume it is safe to sail.")

    level = weather["safety_level"]
    wind = weather["wind_speed_kmh"]
    wave = weather["wave_height_m"]
    name = weather["harbour_name"]

    if lang == "bn":
        if level == "DO_NOT_SAIL":
            return f"{name}-তে আজ ঝোড়ো হাওয়া {wind} কিমি ও ঢেউ {wave} মিটার। সতর্কতা জারি আছে, সমুদ্রে যাবেন না।"
        if level == "CAUTION":
            return f"{name}-তে বাতাস {wind} কিমি ও ঢেউ {wave} মিটার। সাবধানে উপকূলের কাছে থাকুন।"
        return f"{name}-তে সমুদ্র শান্ত আছে। বাতাস {wind} কিমি এবং ঢেউ {wave} মিটার।"

    if lang == "ml":
        if level == "DO_NOT_SAIL":
            return f"{name}-ൽ കാറ്റ് {wind} കി.മീ, തിരമാല {wave} മീറ്റർ. മുന്നറിയിപ്പുണ്ട്, കടലിൽ പോകരുത്."
        if level == "CAUTION":
            return f"{name}-ൽ കാറ്റ് {wind} കി.മീ, തിര {wave} മീറ്റർ. ജാഗ്രത പാലിക്കുക."
        return f"{name}-ൽ കടൽ ശാന്തമാണ്. കാറ്റ് {wind} കി.മീ, തിര {wave} മീറ്റർ."

    if lang == "kn":
        if level == "DO_NOT_SAIL":
            return f"{name} ಬಳಿ ಗಾಳಿ {wind} ಕಿ.ಮೀ, ಅಲೆ {wave} ಮೀಟರ್ ಇದೆ. ಎಚ್ಚರಿಕೆ ಇದೆ, ಸಮುದ್ರಕ್ಕೆ ಹೋಗಬೇಡಿ."
        if level == "CAUTION":
            return f"{name} ಬಳಿ ಗಾಳಿ {wind} ಕಿ.ಮೀ, ಅಲೆ {wave} ಮೀಟರ್ ಇದೆ. ಎಚ್ಚರಿಕೆಯಿಂದಿರಿ."
        return f"{name} ಬಳಿ ಸಮುದ್ರ ಶಾಂತವಾಗಿದೆ. ಗಾಳಿ {wind} ಕಿ.ಮೀ, ಅಲೆ {wave} ಮೀಟರ್."

    if lang == "ta":
        if level == "DO_NOT_SAIL":
            return f"{name} அருகே காற்று {wind} கி.மீ, அலை {wave} மீட்டர். எச்சரிக்கை உள்ளது, கடலுக்கு செல்ல வேண்டாம்."
        if level == "CAUTION":
            return f"{name} அருகே காற்று {wind} கி.மீ, அலை {wave} மீட்டர். கவனமாக இருக்கவும்."
        return f"{name} அருகே கடல் அமைதியாக உள்ளது. காற்று {wind} கி.மீ, அலை {wave} மீட்டர்."

    if level == "DO_NOT_SAIL":
        return f"Strong winds of {wind} km/h and {wave} meter waves near {name}. A fishing warning is active. Please do not sail."
    if level == "CAUTION":
        return f"Moderate wind of {wind} km/h and {wave} meter waves near {name}. Sail with caution."
    return f"Sea is calm near {name}. Wind {wind} km/h, waves {wave} meters. Safe to sail."


def format_price_speech(lang: str, comparison: dict) -> str:
    primary = comparison.get("primary_quote")
    nearby = comparison.get("best_nearby_quote")
    fish = comparison["fish_name"]

    if not primary:
        return {
            "bn": f"{fish}-এর আজকের বাজার দর এখন পাওয়া যাচ্ছে না।",
            "ml": f"{fish} വില ഇപ്പോൾ ലഭ്യമല്ല.",
            "kn": f"{fish} ಬೆಲೆ ಮಾಹಿತಿ ಈಗ ಲಭ್ಯವಿಲ್ಲ.",
            "ta": f"{fish} விலை விவரம் தற்போது இல்லை.",
        }.get(lang, f"Market price data for {fish} is currently unavailable.")

    p_h = primary["harbour_name"]
    p_v = primary["price_per_kg"]
    better = nearby and nearby["price_per_kg"] > p_v

    if lang == "bn":
        if better:
            return f"{p_h}-তে {fish} কেজি প্রতি ₹{p_v}, এবং পাশের {nearby['harbour_name']}-তে ₹{nearby['price_per_kg']}। {nearby['harbour_name']}-তে বেশি দাম পাবেন।"
        return f"{p_h}-তে {fish} কেজি প্রতি ₹{p_v} চলছে।"
    if lang == "ml":
        if better:
            return f"{p_h}-ൽ {fish} കിലോയ്ക്ക് ₹{p_v}, അടുത്തുള്ള {nearby['harbour_name']}-ൽ ₹{nearby['price_per_kg']}. {nearby['harbour_name']}-ൽ കൂടുതൽ വില ലഭിക്കും."
        return f"{p_h}-ൽ {fish} കിലോയ്ക്ക് ₹{p_v} ആണ്."
    if lang == "kn":
        if better:
            return f"{p_h} ನಲ್ಲಿ {fish} ಕೆಜಿಗೆ ₹{p_v}, ಪಕ್ಕದ {nearby['harbour_name']} ನಲ್ಲಿ ₹{nearby['price_per_kg']} ಇದೆ. {nearby['harbour_name']} ನಲ್ಲಿ ಹೆಚ್ಚು ಬೆಲೆ ಸಿಗುತ್ತದೆ."
        return f"{p_h} ನಲ್ಲಿ {fish} ಕೆಜಿಗೆ ₹{p_v} ಇದೆ."
    if lang == "ta":
        if better:
            return f"{p_h}-ல் {fish} கிலோ ₹{p_v}, அருகிலுள்ள {nearby['harbour_name']}-ல் ₹{nearby['price_per_kg']}. {nearby['harbour_name']}-ல் நல்ல விலை கிடைக்கும்."
        return f"{p_h}-ல் {fish} கிலோ ₹{p_v} ஆகும்."

    if better:
        return f"{fish} is ₹{p_v} per kg in {p_h} and ₹{nearby['price_per_kg']} per kg in {nearby['harbour_name']}. {nearby['harbour_name']} offers a better price."
    return f"{fish} is selling at ₹{p_v} per kg in {p_h}."


def format_catch_confirm_speech(lang: str, fish_name: str, qty: float, price: int, total: int) -> str:
    qty_str = str(int(qty)) if qty.is_integer() else f"{qty:.1f}"
    return {
        "bn": f"আপনি {qty_str} কেজি {fish_name} ₹{price} কেজিতে বিক্রি করেছেন। মোট ₹{total}। এটা কি সেভ করব?",
        "ml": f"നിങ്ങൾ {qty_str} കിലോ {fish_name} കിലോയ്ക്ക് ₹{price} നിരക്കിൽ വിറ്റു. ആകെ ₹{total}. ഇത് സേവ് ചെയ്യട്ടെ?",
        "kn": f"ನೀವು {qty_str} ಕೆಜಿ {fish_name} ಅನ್ನು ಕೆಜಿಗೆ ₹{price} ರಂತೆ ಮಾರಿದ್ದೀರಿ. ಒಟ್ಟು ₹{total}. ಇದನ್ನು ಸೇವ್ ಮಾಡಲೇ?",
        "ta": f"நீங்கள் {qty_str} கிலோ {fish_name} கிலோ ₹{price}-க்கு விற்றீர்கள். மொத்தம் ₹{total}. இதை சேமிக்கலாமா?",
    }.get(lang, f"You sold {qty_str} kg of {fish_name} at ₹{price} per kg. Total earnings are ₹{total}. Shall I save this entry?")


def format_repeat_speech(lang: str) -> str:
    return {
        "bn": "ঠিকমতো শুনতে পাইনি। দয়া করে আবার পরিষ্কার করে বলুন।",
        "ml": "വ്യക്തമായി കേട്ടില്ല. ദയവായി വീണ്ടും പറയൂ.",
        "kn": "ಸ್ಪಷ್ಟವಾಗಿ ಕೇಳಿಸಲಿಲ್ಲ. ದಯವಿಟ್ಟು ಮತ್ತೊಮ್ಮೆ ಹೇಳಿ.",
        "ta": "தெளிவாக கேட்கவில்லை. தயவுசெய்து மீண்டும் சொல்லவும்.",
    }.get(lang, "I could not hear that clearly over background noise. Please repeat slowly.")
