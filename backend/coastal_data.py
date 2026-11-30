from __future__ import annotations

from dataclasses import dataclass
from typing import Dict, List, Optional


@dataclass(frozen=True)
class LanguageConfig:
    code: str
    locale_tag: str
    native_name: str
    english_name: str
    region_hint: str


LANGUAGES: Dict[str, LanguageConfig] = {
    "bn": LanguageConfig("bn", "bn-IN", "Bengali", "Bengali", "Digha / Sundarbans / Hooghly"),
    "ml": LanguageConfig("ml", "ml-IN", "Malayalam", "Malayalam", "Kochi / Neendakara / Kozhikode"),
    "kn": LanguageConfig("kn", "kn-IN", "Kannada", "Kannada", "Malpe / Mangaluru / Karwar"),
    "ta": LanguageConfig("ta", "ta-IN", "Tamil", "Tamil", "Rameswaram / Nagapattinam / Chennai"),
    "en": LanguageConfig("en", "en-IN", "English", "English", "All Coastal Harbours"),
}

@dataclass(frozen=True)
class Harbour:
    id: str
    name: str
    state: str
    aliases: List[str]
    nearby_ids: List[str]


HARBOURS: List[Harbour] = [
    Harbour("digha", "Digha", "West Bengal", ["digha", "dighay", "digha-y", "dighar", "দিঘা", "দীঘা"], ["shankarpur", "diamond_harbour", "kakdwip"]),
    Harbour("shankarpur", "Shankarpur", "West Bengal", ["shankarpur", "sankarpur", "শঙ্করপুর"], ["digha", "diamond_harbour"]),
    Harbour("kakdwip", "Sundarbans (Kakdwip)", "West Bengal", ["sundarbans", "sundarban", "kakdwip", "namkhana", "সুন্দরবন", "কাকদ্বীপ"], ["diamond_harbour", "digha"]),
    Harbour("diamond_harbour", "Hooghly (Diamond Harbour)", "West Bengal", ["hooghly", "hugli", "diamond harbour", "diamond", "হুগলি", "ডায়মন্ড হারবার"], ["kakdwip", "digha"]),
    Harbour("malpe", "Malpe", "Karnataka", ["malpe", "malpe-te", "malpete", "udupi", "ಮಲ್ಪೆ"], ["mangaluru", "karwar"]),
    Harbour("mangaluru", "Mangaluru", "Karnataka", ["mangaluru", "mangalore", "ಮಂಗಳೂರು"], ["malpe", "kochi"]),
    Harbour("karwar", "Karwar", "Karnataka", ["karwar", "ಕಾರವಾರ"], ["malpe", "mangaluru"]),
    Harbour("kochi", "Kochi", "Kerala", ["kochi", "cochin", "munambam", "കൊച്ചി"], ["neendakara", "kozhikode"]),
    Harbour("neendakara", "Neendakara", "Kerala", ["neendakara", "kollam", "നീണ്ടകര"], ["kochi", "rameswaram"]),
    Harbour("kozhikode", "Kozhikode (Beypore)", "Kerala", ["kozhikode", "calicut", "beypore", "കോഴിക്കോട്"], ["kochi", "mangaluru"]),
    Harbour("rameswaram", "Rameswaram", "Tamil Nadu", ["rameswaram", "rameshwaram", "ராமேஸ்வரம்"], ["nagapattinam", "chennai"]),
    Harbour("nagapattinam", "Nagapattinam", "Tamil Nadu", ["nagapattinam", "nagai", "நாகப்பட்டினம்"], ["rameswaram", "chennai"]),
    Harbour("chennai", "Chennai (Kasimedu)", "Tamil Nadu", ["chennai", "kasimedu", "madras", "சென்னை", "காசிமேடு"], ["nagapattinam", "rameswaram"]),
]


@dataclass(frozen=True)
class FishSpecies:
    id: str
    display_name: str
    aliases: List[str]


FISH_SPECIES: List[FishSpecies] = [
    FishSpecies("hilsa", "Hilsa (Ilish)", ["hilsa", "ilish", "elish", "ilisher", "ilish-er", "ইলিশ"]),
    FishSpecies("pomfret", "Pomfret", ["pomfret", "pamfret", "paplet", "rupchanda", "avoli", "রূপচাঁদা", "ആവോലി", "வாவல்"]),
    FishSpecies("mackerel", "Mackerel (Bangda/Ayala)", ["mackerel", "bangda", "ayala", "ayila", "aila", "bangude", "അയല", "ಬಂಗುಡೆ", "அயலை"]),
    FishSpecies("sardine", "Sardine (Mathi)", ["sardine", "mathi", "tarli", "bhutai", "മത്തി", "ಬೂತಾಯಿ", "மத்தி"]),
    FishSpecies("prawn", "Prawn (Chingri)", ["prawn", "prawns", "shrimp", "chingri", "chemmeen", "seegadi", "eral", "চিংড়ি", "ചെമ്മീൻ", "ಸೀಗಡಿ", "இறால்"]),
    FishSpecies("seer", "Seer Fish (Kingfish)", ["seer", "kingfish", "surmai", "neymeen", "vanjaram", "നെയ്മീൻ", "வஞ்சிரம்"]),
]


WEATHER_BULLETINS: Dict[str, dict] = {
    "malpe": {
        "harbour_id": "malpe",
        "harbour_name": "Malpe",
        "state": "Karnataka",
        "wind_speed_kmh": 42,
        "wave_height_m": 2.9,
        "rainfall_mm": 28,
        "safety_level": "DO_NOT_SAIL",
        "warning_note": "IMD coastal squall alert active for Udupi & Dakshina Kannada.",
        "updated_at": "Today, 6:00 AM",
    },
    "mangaluru": {
        "harbour_id": "mangaluru",
        "harbour_name": "Mangaluru",
        "state": "Karnataka",
        "wind_speed_kmh": 36,
        "wave_height_m": 2.4,
        "rainfall_mm": 22,
        "safety_level": "DO_NOT_SAIL",
        "warning_note": "High swells expected beyond 5 km offshore.",
        "updated_at": "Today, 6:00 AM",
    },
    "karwar": {
        "harbour_id": "karwar",
        "harbour_name": "Karwar",
        "state": "Karnataka",
        "wind_speed_kmh": 24,
        "wave_height_m": 1.6,
        "rainfall_mm": 8,
        "safety_level": "CAUTION",
        "warning_note": "Moderate gusty wind after noon; stay near shore.",
        "updated_at": "Today, 6:00 AM",
    },
    "digha": {
        "harbour_id": "digha",
        "harbour_name": "Digha",
        "state": "West Bengal",
        "wind_speed_kmh": 26,
        "wave_height_m": 1.7,
        "rainfall_mm": 12,
        "safety_level": "CAUTION",
        "warning_note": "Choppy Bay of Bengal waters; small boats use caution.",
        "updated_at": "Today, 6:15 AM",
    },
    "shankarpur": {
        "harbour_id": "shankarpur",
        "harbour_name": "Shankarpur",
        "state": "West Bengal",
        "wind_speed_kmh": 24,
        "wave_height_m": 1.5,
        "rainfall_mm": 10,
        "safety_level": "CAUTION",
        "warning_note": "Moderate afternoon breeze expected.",
        "updated_at": "Today, 6:15 AM",
    },
    "kakdwip": {
        "harbour_id": "kakdwip",
        "harbour_name": "Sundarbans (Kakdwip)",
        "state": "West Bengal",
        "wind_speed_kmh": 31,
        "wave_height_m": 2.1,
        "rainfall_mm": 18,
        "safety_level": "CAUTION",
        "warning_note": "Strong estuary currents near Sagar & Namkhana.",
        "updated_at": "Today, 6:15 AM",
    },
    "diamond_harbour": {
        "harbour_id": "diamond_harbour",
        "harbour_name": "Hooghly (Diamond Harbour)",
        "state": "West Bengal",
        "wind_speed_kmh": 18,
        "wave_height_m": 0.9,
        "rainfall_mm": 4,
        "safety_level": "SAFE",
        "warning_note": "Calm river and mouth conditions.",
        "updated_at": "Today, 6:15 AM",
    },
    "kochi": {
        "harbour_id": "kochi",
        "harbour_name": "Kochi",
        "state": "Kerala",
        "wind_speed_kmh": 16,
        "wave_height_m": 1.1,
        "rainfall_mm": 2,
        "safety_level": "SAFE",
        "warning_note": "Clear sea conditions for small boats.",
        "updated_at": "Today, 6:30 AM",
    },
    "neendakara": {
        "harbour_id": "neendakara",
        "harbour_name": "Neendakara",
        "state": "Kerala",
        "wind_speed_kmh": 19,
        "wave_height_m": 1.3,
        "rainfall_mm": 5,
        "safety_level": "SAFE",
        "warning_note": "Normal fishing conditions.",
        "updated_at": "Today, 6:30 AM",
    },
    "kozhikode": {
        "harbour_id": "kozhikode",
        "harbour_name": "Kozhikode (Beypore)",
        "state": "Kerala",
        "wind_speed_kmh": 27,
        "wave_height_m": 1.8,
        "rainfall_mm": 14,
        "safety_level": "CAUTION",
        "warning_note": "Fresh winds near Beypore bar mouth.",
        "updated_at": "Today, 6:30 AM",
    },
    "rameswaram": {
        "harbour_id": "rameswaram",
        "harbour_name": "Rameswaram",
        "state": "Tamil Nadu",
        "wind_speed_kmh": 29,
        "wave_height_m": 1.9,
        "rainfall_mm": 6,
        "safety_level": "CAUTION",
        "warning_note": "Gusty Gulf of Mannar winds up to 35 km/h.",
        "updated_at": "Today, 6:20 AM",
    },
    "chennai": {
        "harbour_id": "chennai",
        "harbour_name": "Chennai (Kasimedu)",
        "state": "Tamil Nadu",
        "wind_speed_kmh": 15,
        "wave_height_m": 1.0,
        "rainfall_mm": 0,
        "safety_level": "SAFE",
        "warning_note": "Calm sea and good visibility.",
        "updated_at": "Today, 6:20 AM",
    },
    # Nagapattinam intentionally omitted to prove we never fabricate SAFE when data is missing
}


FISH_PRICES: List[dict] = [
    {"fish_id": "hilsa", "fish_name": "Hilsa (Ilish)", "harbour_id": "digha", "harbour_name": "Digha", "price_per_kg": 600, "updated_at": "Today, 7:00 AM"},
    {"fish_id": "hilsa", "fish_name": "Hilsa (Ilish)", "harbour_id": "shankarpur", "harbour_name": "Shankarpur", "price_per_kg": 650, "updated_at": "Today, 7:10 AM"},
    {"fish_id": "hilsa", "fish_name": "Hilsa (Ilish)", "harbour_id": "diamond_harbour", "harbour_name": "Hooghly (Diamond Harbour)", "price_per_kg": 680, "updated_at": "Today, 6:45 AM"},
    {"fish_id": "hilsa", "fish_name": "Hilsa (Ilish)", "harbour_id": "kakdwip", "harbour_name": "Sundarbans (Kakdwip)", "price_per_kg": 630, "updated_at": "Today, 6:50 AM"},

    {"fish_id": "pomfret", "fish_name": "Pomfret", "harbour_id": "digha", "harbour_name": "Digha", "price_per_kg": 520, "updated_at": "Today, 7:00 AM"},
    {"fish_id": "pomfret", "fish_name": "Pomfret", "harbour_id": "shankarpur", "harbour_name": "Shankarpur", "price_per_kg": 545, "updated_at": "Today, 7:10 AM"},
    {"fish_id": "pomfret", "fish_name": "Pomfret", "harbour_id": "malpe", "harbour_name": "Malpe", "price_per_kg": 490, "updated_at": "Today, 6:40 AM"},
    {"fish_id": "pomfret", "fish_name": "Pomfret", "harbour_id": "mangaluru", "harbour_name": "Mangaluru", "price_per_kg": 530, "updated_at": "Today, 6:50 AM"},
    {"fish_id": "pomfret", "fish_name": "Pomfret", "harbour_id": "kochi", "harbour_name": "Kochi", "price_per_kg": 560, "updated_at": "Today, 7:05 AM"},

    {"fish_id": "mackerel", "fish_name": "Mackerel (Bangda/Ayala)", "harbour_id": "malpe", "harbour_name": "Malpe", "price_per_kg": 210, "updated_at": "Today, 6:40 AM"},
    {"fish_id": "mackerel", "fish_name": "Mackerel (Bangda/Ayala)", "harbour_id": "mangaluru", "harbour_name": "Mangaluru", "price_per_kg": 240, "updated_at": "Today, 6:50 AM"},
    {"fish_id": "mackerel", "fish_name": "Mackerel (Bangda/Ayala)", "harbour_id": "kochi", "harbour_name": "Kochi", "price_per_kg": 255, "updated_at": "Today, 7:05 AM"},
    {"fish_id": "mackerel", "fish_name": "Mackerel (Bangda/Ayala)", "harbour_id": "neendakara", "harbour_name": "Neendakara", "price_per_kg": 230, "updated_at": "Today, 7:00 AM"},
    {"fish_id": "mackerel", "fish_name": "Mackerel (Bangda/Ayala)", "harbour_id": "rameswaram", "harbour_name": "Rameswaram", "price_per_kg": 220, "updated_at": "Today, 6:55 AM"},

    {"fish_id": "sardine", "fish_name": "Sardine (Mathi)", "harbour_id": "kochi", "harbour_name": "Kochi", "price_per_kg": 160, "updated_at": "Today, 7:05 AM"},
    {"fish_id": "sardine", "fish_name": "Sardine (Mathi)", "harbour_id": "neendakara", "harbour_name": "Neendakara", "price_per_kg": 185, "updated_at": "Today, 7:00 AM"},
    {"fish_id": "sardine", "fish_name": "Sardine (Mathi)", "harbour_id": "kozhikode", "harbour_name": "Kozhikode (Beypore)", "price_per_kg": 175, "updated_at": "Today, 6:55 AM"},
    {"fish_id": "sardine", "fish_name": "Sardine (Mathi)", "harbour_id": "malpe", "harbour_name": "Malpe", "price_per_kg": 150, "updated_at": "Today, 6:40 AM"},
    {"fish_id": "sardine", "fish_name": "Sardine (Mathi)", "harbour_id": "chennai", "harbour_name": "Chennai (Kasimedu)", "price_per_kg": 170, "updated_at": "Today, 6:45 AM"},

    {"fish_id": "prawn", "fish_name": "Prawn (Chingri)", "harbour_id": "digha", "harbour_name": "Digha", "price_per_kg": 480, "updated_at": "Today, 7:00 AM"},
    {"fish_id": "prawn", "fish_name": "Prawn (Chingri)", "harbour_id": "kakdwip", "harbour_name": "Sundarbans (Kakdwip)", "price_per_kg": 510, "updated_at": "Today, 6:50 AM"},
    {"fish_id": "prawn", "fish_name": "Prawn (Chingri)", "harbour_id": "kochi", "harbour_name": "Kochi", "price_per_kg": 540, "updated_at": "Today, 7:05 AM"},
    {"fish_id": "prawn", "fish_name": "Prawn (Chingri)", "harbour_id": "rameswaram", "harbour_name": "Rameswaram", "price_per_kg": 525, "updated_at": "Today, 6:55 AM"},
    {"fish_id": "prawn", "fish_name": "Prawn (Chingri)", "harbour_id": "nagapattinam", "harbour_name": "Nagapattinam", "price_per_kg": 560, "updated_at": "Today, 7:15 AM"},

    {"fish_id": "seer", "fish_name": "Seer Fish (Kingfish)", "harbour_id": "rameswaram", "harbour_name": "Rameswaram", "price_per_kg": 780, "updated_at": "Today, 6:55 AM"},
    {"fish_id": "seer", "fish_name": "Seer Fish (Kingfish)", "harbour_id": "chennai", "harbour_name": "Chennai (Kasimedu)", "price_per_kg": 840, "updated_at": "Today, 6:45 AM"},
    {"fish_id": "seer", "fish_name": "Seer Fish (Kingfish)", "harbour_id": "kochi", "harbour_name": "Kochi", "price_per_kg": 810, "updated_at": "Today, 7:05 AM"},
    {"fish_id": "seer", "fish_name": "Seer Fish (Kingfish)", "harbour_id": "mangaluru", "harbour_name": "Mangaluru", "price_per_kg": 790, "updated_at": "Today, 6:50 AM"},
]


def default_harbour_for_language(lang_code: str) -> Harbour:
    mapping = {
        "bn": "digha",
        "ml": "kochi",
        "kn": "malpe",
        "ta": "rameswaram",
        "en": "digha",
    }
    target = mapping.get(lang_code, "digha")
    return next(h for h in HARBOURS if h.id == target)


def default_fish_for_language(lang_code: str) -> FishSpecies:
    mapping = {
        "bn": "hilsa",
        "ml": "sardine",
        "kn": "mackerel",
        "ta": "seer",
        "en": "hilsa",
    }
    target = mapping.get(lang_code, "hilsa")
    return next(f for f in FISH_SPECIES if f.id == target)


def find_harbour(harbour_id: Optional[str]) -> Optional[Harbour]:
    if not harbour_id:
        return None
    return next((h for h in HARBOURS if h.id == harbour_id), None)


def find_fish(fish_id: Optional[str]) -> Optional[FishSpecies]:
    if not fish_id:
        return None
    return next((f for f in FISH_SPECIES if f.id == fish_id), None)


def get_weather(harbour_id: str) -> Optional[dict]:
    return WEATHER_BULLETINS.get(harbour_id)


def compare_prices(fish_id: str, harbour_id: Optional[str]) -> dict:
    fish = find_fish(fish_id)
    fish_name = fish.display_name if fish else fish_id.title()
    quotes = sorted(
        [q for q in FISH_PRICES if q["fish_id"] == fish_id],
        key=lambda x: x["price_per_kg"],
        reverse=True,
    )
    primary = next((q for q in quotes if q["harbour_id"] == harbour_id), None) if harbour_id else None
    if primary is None and quotes:
        primary = quotes[0]

    primary_harbour = find_harbour(primary["harbour_id"]) if primary else find_harbour(harbour_id)
    nearby_ids = primary_harbour.nearby_ids if primary_harbour else []
    nearby_quotes = [q for q in quotes if q["harbour_id"] in nearby_ids and (primary is None or q["harbour_id"] != primary["harbour_id"])]
    best_nearby = max(nearby_quotes, key=lambda x: x["price_per_kg"], default=None)
    if best_nearby is None:
        best_nearby = next((q for q in quotes if primary is None or q["harbour_id"] != primary["harbour_id"]), None)

    return {
        "fish_id": fish_id,
        "fish_name": fish_name,
        "primary_quote": primary,
        "best_nearby_quote": best_nearby,
        "all_quotes": quotes,
    }
