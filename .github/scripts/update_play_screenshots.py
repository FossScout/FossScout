#!/usr/bin/env python3
"""Publish committed Compose captures as Play and fastlane listing screenshots."""

from __future__ import annotations

import argparse
import shutil
import struct
import sys
from dataclasses import dataclass
from pathlib import Path

from compose_store_screenshot import compose_store_screenshot

REPO_ROOT = Path(__file__).resolve().parents[2]


@dataclass(frozen=True)
class Capture:
    preview: str
    tracked: str
    play: str
    fastlane: str


# Stores (04-stores.png) is captured from the device-smoke run, not this harness.
CAPTURES = (
    Capture(
        "DiscoverLight",
        "screenshots/01-discover-light.png",
        "docs/play-store/graphics/phone-screenshots/01-discover.png",
        "fastlane/metadata/android/en-US/images/phoneScreenshots/1.png",
    ),
    Capture(
        "DiscoverSearch",
        "screenshots/02-discover-search.png",
        "docs/play-store/graphics/phone-screenshots/02-search.png",
        "fastlane/metadata/android/en-US/images/phoneScreenshots/2.png",
    ),
    Capture(
        "MatchExact",
        "screenshots/07-match-exact-result.png",
        "docs/play-store/graphics/phone-screenshots/03-foss-match.png",
        "fastlane/metadata/android/en-US/images/phoneScreenshots/3.png",
    ),
    Capture(
        "SavedFavourites",
        "screenshots/13-saved-favourites.png",
        "docs/play-store/graphics/phone-screenshots/05-saved-projects.png",
        "fastlane/metadata/android/en-US/images/phoneScreenshots/5.png",
    ),
    Capture(
        "CollectionsOverview",
        "screenshots/15-collections.png",
        "docs/play-store/graphics/phone-screenshots/06-collections.png",
        "fastlane/metadata/android/en-US/images/phoneScreenshots/6.png",
    ),
    Capture(
        "ContributionPreview",
        "screenshots/21-contribution-preview.png",
        "docs/play-store/graphics/phone-screenshots/07-contribution-preview.png",
        "fastlane/metadata/android/en-US/images/phoneScreenshots/7.png",
    ),
    Capture(
        "SettingsBasic",
        "screenshots/22-settings-basic.png",
        "docs/play-store/graphics/phone-screenshots/08-settings.png",
        "fastlane/metadata/android/en-US/images/phoneScreenshots/8.png",
    ),
)


def match_reference(reference_dir: Path, preview: str) -> Path:
    matches = sorted(reference_dir.rglob(f"{preview}_*.png"))
    if len(matches) != 1:
        found = ", ".join(str(path) for path in matches) or "none"
        raise SystemExit(
            f"expected one reference capture for {preview} under {reference_dir}, found {found}"
        )
    return matches[0]


def png_height(path: Path) -> int:
    header = path.read_bytes()[:24]
    return struct.unpack(">I", header[20:24])[0]


def run(
    reference_dir: Path,
    *,
    root: Path = REPO_ROOT,
    compose=compose_store_screenshot,
) -> None:
    for capture in CAPTURES:
        source = match_reference(reference_dir, capture.preview)
        tracked = root / capture.tracked
        tracked.parent.mkdir(parents=True, exist_ok=True)
        if tracked.resolve() != source.resolve():
            shutil.copyfile(source, tracked)
        compose(
            tracked,
            root / capture.play,
            root / capture.play,
            root / capture.fastlane,
            capture_top=0,
            capture_bottom=png_height(tracked),
        )
        print(f"{capture.preview}: {capture.tracked} + {capture.play}")


def parse_args(argv: list[str] | None = None) -> argparse.Namespace:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--reference-dir",
        type=Path,
        default=REPO_ROOT / "app/src/screenshotTestPlaystoreDebug/reference",
    )
    return parser.parse_args(argv)


def main(argv: list[str] | None = None) -> int:
    args = parse_args(argv)
    run(args.reference_dir)
    return 0


if __name__ == "__main__":
    sys.exit(main())
