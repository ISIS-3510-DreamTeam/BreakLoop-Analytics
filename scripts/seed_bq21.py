#!/usr/bin/env python3
"""Synthetic users for BQ21 (users/{uid}/achievements).

Dry run by default; --apply writes. Only touches test_user_bq21_* documents, so
it is safe to run again (the same values are written each time).

  pip install firebase-admin
  python3 scripts/seed_bq21.py --project <project-id>          # show the plan
  python3 scripts/seed_bq21.py --project <project-id> --apply  # write it

Credentials: Google application default credentials. With FIRESTORE_EMULATOR_HOST
set, everything goes to the local emulator instead.
"""
import argparse
import datetime
import random
import re

import firebase_admin
from firebase_admin import firestore

PREFIX = "test_user_bq21_"
USERS = 12
ACHIEVEMENTS = ["first_day_in_control", "streak_7", "streak_30", "focus_constant", "week_under_80"]
# Chance that a synthetic user has unlocked each achievement
CHANCE = {
    "first_day_in_control": 0.9,
    "streak_7": 0.6,
    "streak_30": 0.2,
    "focus_constant": 0.4,
    "week_under_80": 0.3,
}
MARKER_NAME = re.compile(r"synth|test|fake|seed", re.IGNORECASE)


def existing_markers(db):
    """Marker fields already used by test_user_* documents, so new ones match."""
    markers, found = {}, 0
    for ref in db.collection("users").list_documents():
        if not ref.id.startswith("test_user_") or ref.id.startswith(PREFIX):
            continue
        found += 1
        data = ref.get().to_dict() or {}
        markers.update({k: v for k, v in data.items() if v is True and MARKER_NAME.search(k)})
    return markers, found


def documents(markers, now):
    rng = random.Random(21)  # same values on every run
    for i in range(1, USERS + 1):
        user = f"users/{PREFIX}{i:02d}"
        yield user, {"displayName": f"Test User BQ21 {i:02d}", **markers}
        for achievement in ACHIEVEMENTS:
            if rng.random() < CHANCE[achievement]:
                # Unlocked in the last 30 days, as epoch milliseconds like the app sends
                at = now - datetime.timedelta(days=rng.uniform(0, 30))
                yield (f"{user}/achievements/{achievement}",
                       {"unlockedAt": int(at.timestamp() * 1000), **markers})


def main():
    parser = argparse.ArgumentParser(description="Seed synthetic BQ21 users")
    parser.add_argument("--project", required=True)
    parser.add_argument("--apply", action="store_true", help="write to Firestore")
    args = parser.parse_args()

    firebase_admin.initialize_app(options={"projectId": args.project})
    db = firestore.client()

    markers, found = existing_markers(db)
    print(f"Existing test_user_* users: {found}; marker fields copied: {markers or 'none (id prefix only)'}")

    docs = list(documents(markers, datetime.datetime.now(datetime.timezone.utc)))
    print(f"{USERS} users, {len(docs)} documents")

    if not args.apply:
        print("Dry run: nothing written. Add --apply to write.")
        return

    batch = db.batch()  # under the 500-operation limit of one batch
    for path, data in docs:
        batch.set(db.document(path), data, merge=True)
    batch.commit()
    print("Written.")


if __name__ == "__main__":
    main()