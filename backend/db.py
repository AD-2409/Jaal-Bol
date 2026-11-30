from __future__ import annotations

import os
import sqlite3
import time
from pathlib import Path
from typing import List


def get_db_path() -> Path:
    default_path = Path(__file__).resolve().parent.parent / "data" / "jaal_bol.db"
    raw = os.getenv("DB_PATH", str(default_path))
    path = Path(raw)
    path.parent.mkdir(parents=True, exist_ok=True)
    return path


def _connect() -> sqlite3.Connection:
    conn = sqlite3.connect(get_db_path())
    conn.row_factory = sqlite3.Row
    return conn


def init_db() -> None:
    with _connect() as conn:
        conn.execute(
            """
            CREATE TABLE IF NOT EXISTS catch_entries (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                fish_name TEXT NOT NULL,
                quantity_kg REAL NOT NULL,
                price_per_kg INTEGER NOT NULL,
                total_inr INTEGER NOT NULL,
                harbour_name TEXT NOT NULL,
                spoken_transcript TEXT NOT NULL,
                created_at_ms INTEGER NOT NULL,
                is_synced INTEGER NOT NULL DEFAULT 1
            )
            """
        )
        conn.commit()


def list_entries() -> List[dict]:
    with _connect() as conn:
        rows = conn.execute(
            "SELECT * FROM catch_entries ORDER BY created_at_ms DESC"
        ).fetchall()
    return [
        {
            "id": r["id"],
            "fish_name": r["fish_name"],
            "quantity_kg": r["quantity_kg"],
            "price_per_kg": r["price_per_kg"],
            "total_inr": r["total_inr"],
            "harbour_name": r["harbour_name"],
            "spoken_transcript": r["spoken_transcript"],
            "created_at_ms": r["created_at_ms"],
            "is_synced": bool(r["is_synced"]),
        }
        for r in rows
    ]


def insert_entry(
    fish_name: str,
    quantity_kg: float,
    price_per_kg: int,
    total_inr: int,
    harbour_name: str,
    spoken_transcript: str,
    is_synced: bool = True,
) -> dict:
    created_at_ms = int(time.time() * 1000)
    with _connect() as conn:
        cur = conn.execute(
            """
            INSERT INTO catch_entries
            (fish_name, quantity_kg, price_per_kg, total_inr, harbour_name, spoken_transcript, created_at_ms, is_synced)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """,
            (
                fish_name,
                quantity_kg,
                price_per_kg,
                total_inr,
                harbour_name,
                spoken_transcript,
                created_at_ms,
                1 if is_synced else 0,
            ),
        )
        conn.commit()
        new_id = cur.lastrowid
    return {
        "id": new_id,
        "fish_name": fish_name,
        "quantity_kg": quantity_kg,
        "price_per_kg": price_per_kg,
        "total_inr": total_inr,
        "harbour_name": harbour_name,
        "spoken_transcript": spoken_transcript,
        "created_at_ms": created_at_ms,
        "is_synced": is_synced,
    }


def mark_all_synced() -> int:
    with _connect() as conn:
        cur = conn.execute("UPDATE catch_entries SET is_synced = 1 WHERE is_synced = 0")
        conn.commit()
        return cur.rowcount


def delete_entry(entry_id: int) -> bool:
    with _connect() as conn:
        cur = conn.execute("DELETE FROM catch_entries WHERE id = ?", (entry_id,))
        conn.commit()
        return cur.rowcount > 0
