#!/usr/bin/env python3
"""Synthetic users for BQ20 (profileLoadEvents).

Dry run by default; --apply writes. Only touches test_user_bq20_* documents, so
it is safe to run again (the same values are written each time).

  pip install firebase-admin
  python3 scripts/seed_bq20.py --project <project-id>          # show the plan
  python3 scripts/seed_bq20.py --project <project-id> --apply  # write it

Credentials: Google application default credentials. With FIRESTORE_EMULATOR_HOST
set, everything goes to the local emulator instead.
"""
import argparse
import datetime
import random
import re

import firebase_admin
from firebase_admin import firestore

PREFIX = "test_user_bq20_"
USERS = 8
OPENINGS = 10   # friend profile openings per user
FIRST_FROM_DISK = 3  # the rest come from memory, opened again within 5 minutes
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
    rng = random.Random(20)  # same values on every run
    for i in range(1, USERS + 1):
        user = f"users/{PREFIX}{i:02d}"
        yield user, {"displayName": f"Test User BQ20 {i:02d}", **markers}
        for n in range(OPENINGS):
            # Like the app: the first source shown, then the Firestore answer
            if n < FIRST_FROM_DISK:
                first = ("disk", round(rng.uniform(20, 80), 2))
            else:
                first = ("memory", round(rng.uniform(0.02, 0.3), 3))
            network = round(rng.uniform(250, 900) if rng.random() > 0.1 else rng.uniform(1500, 3000), 2)
            at = now - datetime.timedelta(hours=i, minutes=n * 7)
            for source, ms in (first, ("network", network)):
                yield (f"{user}/profileLoadEvents/load_{n:02d}_{source}",
                       {"source": source, "loadMs": ms, "timestamp": at, **markers})


def main():
    parser = argparse.ArgumentParser(description="Seed synthetic BQ20 users")
    parser.add_argument("--project", required=True)
    parser.add_argument("--apply", action="store_true", help="write to Firestore")
    args = parser.parse_args()

    firebase_admin.initialize_app(options={"projectId": args.project})
    db = firestore.client()

    markers, found = existing_markers(db)
    print(f"Existing test_user_* users: {found}; marker fields copied: {markers or 'none (id prefix only)'}")

    docs = list(documents(markers, datetime.datetime.now(datetime.timezone.utc)))
    print(f"{USERS} users, {USERS * OPENINGS} openings, {len(docs)} documents")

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
