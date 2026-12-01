from __future__ import annotations

import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

import compose_store_screenshot as compose_module  # noqa: E402
import update_play_screenshots as update_module  # noqa: E402


def write_png(path: Path, width: int = 1079, height: int = 60) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    compose_module.encode_png(
        path,
        compose_module.PngImage(width, height, 3, bytes((1, 2, 3)) * (width * height)),
    )


class MatchReferenceTests(unittest.TestCase):
    def test_finds_the_single_reference_for_a_preview(self) -> None:
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            expected = root / "PlayScreenshotsKt" / "DiscoverLight_849e52f1_0.png"
            write_png(expected)
            self.assertEqual(
                update_module.match_reference(root, "DiscoverLight"),
                expected,
            )

    def test_missing_reference_exits(self) -> None:
        with tempfile.TemporaryDirectory() as directory:
            with self.assertRaises(SystemExit):
                update_module.match_reference(Path(directory), "DiscoverLight")

    def test_ambiguous_references_exit(self) -> None:
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            write_png(root / "DiscoverLight_849e52f1_0.png")
            write_png(root / "DiscoverLight_00000000_0.png")
            with self.assertRaises(SystemExit):
                update_module.match_reference(root, "DiscoverLight")


class UpdateRunTests(unittest.TestCase):
    def test_copies_each_capture_and_composes_from_its_top(self) -> None:
        calls = []

        def fake_compose(
            capture: Path,
            template: Path,
            play_out: Path,
            fastlane_out: Path,
            *,
            capture_top: int,
            capture_bottom: int,
        ) -> dict[str, object]:
            calls.append(
                {
                    "capture": Path(capture),
                    "capture_bytes": Path(capture).read_bytes(),
                    "template": Path(template),
                    "play_out": Path(play_out),
                    "fastlane_out": Path(fastlane_out),
                    "capture_top": capture_top,
                    "capture_bottom": capture_bottom,
                }
            )
            Path(play_out).parent.mkdir(parents=True, exist_ok=True)
            Path(play_out).write_bytes(b"play")
            Path(fastlane_out).parent.mkdir(parents=True, exist_ok=True)
            Path(fastlane_out).write_bytes(b"fastlane")
            return {}

        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            references = root / "reference"
            for capture in update_module.CAPTURES:
                write_png(references / f"{capture.preview}_abc123_0.png")

            update_module.run(root / "reference", root=root, compose=fake_compose)

            self.assertEqual(len(calls), len(update_module.CAPTURES))
            for capture, call in zip(update_module.CAPTURES, calls):
                reference = references / f"{capture.preview}_abc123_0.png"
                tracked = root / capture.tracked
                self.assertTrue(tracked.is_file(), tracked)
                self.assertEqual(tracked.read_bytes(), reference.read_bytes())
                self.assertEqual(Path(call["capture"]).name, Path(capture.tracked).name)
                self.assertEqual(call["capture_bytes"], reference.read_bytes())
                self.assertEqual(call["template"], root / capture.play)
                self.assertEqual(Path(call["play_out"]).name, Path(capture.play).name)
                self.assertEqual(Path(call["fastlane_out"]).name, Path(capture.fastlane).name)
                self.assertEqual((root / capture.play).read_bytes(), b"play")
                self.assertEqual((root / capture.fastlane).read_bytes(), b"fastlane")
                self.assertEqual(call["capture_top"], 0)
                self.assertEqual(call["capture_bottom"], 60)

    def test_orphan_reference_exits(self) -> None:
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            references = root / "reference"
            for capture in update_module.CAPTURES:
                write_png(references / f"{capture.preview}_abc123_0.png")
            write_png(references / "DiscoverHome_abc123_0.png")
            with self.assertRaises(SystemExit):
                update_module.run(root / "reference", root=root, compose=lambda *a, **k: {})

    def test_malformed_reference_leaves_existing_assets_untouched(self) -> None:
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            references = root / "reference"
            first_tracked = root / update_module.CAPTURES[0].tracked
            first_tracked.parent.mkdir(parents=True)
            first_tracked.write_bytes(b"original")
            for capture in update_module.CAPTURES:
                path = references / f"{capture.preview}_abc123_0.png"
                if capture is update_module.CAPTURES[1]:
                    path.parent.mkdir(parents=True, exist_ok=True)
                    path.write_bytes(b"")
                else:
                    write_png(path)
            with self.assertRaises(SystemExit):
                update_module.run(root / "reference", root=root, compose=lambda *a, **k: {})
            self.assertEqual(first_tracked.read_bytes(), b"original")

    def test_unexpected_capture_width_exits(self) -> None:
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            references = root / "reference"
            for capture in update_module.CAPTURES:
                write_png(references / f"{capture.preview}_abc123_0.png", width=1080)
            with self.assertRaises(SystemExit):
                update_module.run(root / "reference", root=root, compose=lambda *a, **k: {})

    def test_the_stores_screenshot_is_never_regenerated(self) -> None:
        excluded = {"docs/play-store/graphics/phone-screenshots/04-stores.png"}
        self.assertEqual(len(update_module.CAPTURES), 7)
        for capture in update_module.CAPTURES:
            self.assertNotIn(capture.play, excluded)


if __name__ == "__main__":
    unittest.main()
