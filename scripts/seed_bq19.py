#!/usr/bin/env python3
"""Synthetic users for BQ19 (friends, profileViews, streak).

Dry run by default; --apply writes. Only touches test_user_bq19_* documents, so
it is safe to run again (do so to move the visits back into the 7-day window).

  pip install firebase-admin
  python3 scripts/seed_bq19.py --project <project-id>          # show the plan
  python3 scripts/seed_bq19.py --project <project-id> --apply  # write it

Credentials: Google application default credentials. With FIRESTORE_EMULATOR_HOST
set, everything goes to the local emulator instead.
"""
import argparse
import re
import time

import firebase_admin
from firebase_admin import firestore

PREFIX = "test_user_bq19_"
DAY_MS = 24 * 60 * 60 * 1000
MARKER_NAME = re.compile(r"synth|test|fake|seed", re.IGNORECASE)

# (visits in the last 7 days, older visits, streak)
USERS = [
    # 3 or more recent visits
    (3, 1, 6), (3, 0, 11), (4, 2, 9), (4, 0, 4), (5, 1, 14), (6, 0, 8), (7, 3, 12),
    # fewer than 3 recent visits (older ones must not count)
    (0, 0, 2), (0, 4, 5), (1, 0, 3), (1, 5, 10), (2, 0, 1), (2, 3, 7), (0, 0, 0), (1, 1, 4),
]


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


def documents(markers, now_ms):
    ids = [f"{PREFIX}{n:02d}" for n in range(1, len(USERS) + 1)]
    for i, (uid, (recent, older, streak)) in enumerate(zip(ids, USERS)):
        user = f"users/{uid}"
        yield user, {"displayName": f"Test User BQ19 {i + 1:02d}", **markers}
        yield f"{user}/progress/current", {"streak": streak, **markers}
        # Friends are only other synthetic users: a ring, in both directions
        for friend in (ids[i - 1], ids[(i + 1) % len(ids)]):
            yield f"{user}/friends/{friend}", dict(markers)
        # Recent visits are 12h, 24h, ... old; older ones start 10 days back
        for v in range(recent):
            yield f"{user}/profileViews/recent_{v}", {"viewedAt": now_ms - (v + 1) * DAY_MS // 2, **markers}
        for v in range(older):
            yield f"{user}/profileViews/older_{v}", {"viewedAt": now_ms - (10 + v) * DAY_MS, **markers}


def main():
    parser = argparse.ArgumentParser(description="Seed synthetic BQ19 users")
    parser.add_argument("--project", required=True)
    parser.add_argument("--apply", action="store_true", help="write to Firestore")
    args = parser.parse_args()

    firebase_admin.initialize_app(options={"projectId": args.project})
    db = firestore.client()

    markers, found = existing_markers(db)
    print(f"Existing test_user_* users: {found}; marker fields copied: {markers or 'none (id prefix only)'}")

    docs = list(documents(markers, int(time.time() * 1000)))
    frequent = sum(1 for recent, _, _ in USERS if recent >= 3)
    print(f"{len(USERS)} users ({frequent} with 3+ visits, {len(USERS) - frequent} with fewer), {len(docs)} documents")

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
