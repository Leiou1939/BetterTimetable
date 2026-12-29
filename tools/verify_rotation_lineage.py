#!/usr/bin/env python3
"""Fail closed on an incorrect or over-permissive signing lineage."""
import os
import re
import sys

OLD_SHA = "006324a8f51620ce538ad1adec0a12f6da1f99e54a736e71d321a4ad8e6cc770"
EXPECTED = os.environ.get("TIMETABLE_CERT_SHA256", "").replace(":", "").lower()

def main():
    report = sys.stdin.read()
    signers = list(re.finditer(
        r"^Signer #(\d+) in lineage certificate SHA-256 digest:\s*([0-9a-fA-F]{64})\s*$",
        report, re.M,
    ))
    if (len(signers) != 2 or not re.fullmatch(r"[0-9a-f]{64}", EXPECTED)
            or signers[0].group(1) != "1" or signers[0].group(2).lower() != OLD_SHA
            or signers[1].group(1) != "2" or signers[1].group(2).lower() != EXPECTED
            or EXPECTED == OLD_SHA):
        sys.exit("Invalid signing lineage: expected exposed predecessor and independent release certificate.")
    predecessor = report[signers[0].end():signers[1].start()]
    for cap, expected in {
        "installed data": "true", "shared UID": "false", "permission": "false",
        "rollback": "false", "auth": "false",
    }.items():
        if not re.search(r"^Has " + re.escape(cap) + r" capability\s*:\s*" + expected + r"\s*$",
                         predecessor, re.M):
            sys.exit("Invalid predecessor capability: " + cap)
    print("Verified signing lineage and restricted predecessor capabilities.")

if __name__ == "__main__":
    main()
