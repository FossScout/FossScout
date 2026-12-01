from __future__ import annotations

import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

import compose_store_screenshot as compose_module  # noqa: E402


def solid_image(
    width: int,
    height: int,
    channels: int,
    color: tuple[int, ...],
) -> compose_module.PngImage:
    return compose_module.PngImage(
        width,
        height,
        channels,
        bytes(color) * (width * height),
    )


class PngTests(unittest.TestCase):
    def test_rgb_round_trip(self) -> None:
        image = compose_module.PngImage(
            2,
            2,
            3,
            bytes(
                [
                    255,
                    0,
                    0,
                    0,
                    255,
                    0,
                    0,
                    0,
                    255,
                    10,
                    20,
                    30,
                ]
            ),
        )
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "rgb.png"
            compose_module.encode_png(path, image)
            self.assertEqual(compose_module.decode_png(path), image)

    def test_rgba_round_trip(self) -> None:
        image = compose_module.PngImage(
            2,
            1,
            4,
            bytes([1, 2, 3, 4, 5, 6, 7, 8]),
        )
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "rgba.png"
            compose_module.encode_png(path, image)
            self.assertEqual(compose_module.decode_png(path), image)


class ResizeTests(unittest.TestCase):
    def test_solid_color_is_preserved(self) -> None:
        image = solid_image(8, 8, 3, (200, 100, 50))
        resized = compose_module.resize_rgb(image, 0, 8, 4, 4)
        self.assertEqual(resized.width, 4)
        self.assertEqual(resized.height, 4)
        self.assertEqual(resized.channels, 3)
        for y in range(resized.height):
            for x in range(resized.width):
                self.assertEqual(resized.pixel(x, y), (200, 100, 50))


class RoundedCoverageTests(unittest.TestCase):
    def test_corners_are_rounded(self) -> None:
        coverage = compose_module.rounded_coverage(20, 20, 5)
        self.assertEqual(coverage[0], 0.0)
        self.assertEqual(coverage[10 * 20 + 10], 1.0)
        self.assertEqual(coverage[0 * 20 + 10], 1.0)
        self.assertEqual(coverage[5 * 20 + 5], 1.0)


class ComposeTests(unittest.TestCase):
    def test_content_is_replaced_and_frame_is_preserved(self) -> None:
        frame = (10, 20, 30)
        template = solid_image(32, 32, 3, frame)

        capture_pixels = bytearray()
        for y in range(30):
            if y < 3:
                color = (255, 0, 0, 255)
            elif y >= 27:
                color = (0, 0, 255, 255)
            else:
                color = (0, 255, 0, 255)
            capture_pixels.extend(bytes(color) * 20)
        capture = compose_module.PngImage(20, 30, 4, bytes(capture_pixels))

        output = compose_module.compose(
            template,
            capture,
            capture_top=3,
            capture_bottom=27,
            target_x=4,
            target_y=4,
            target_width=24,
            target_height=24,
            radius=4,
        )

        self.assertEqual((output.width, output.height, output.channels), (32, 32, 3))
        self.assertEqual(output.pixel(0, 0), frame)
        self.assertEqual(output.pixel(31, 31), frame)
        self.assertEqual(output.pixel(4, 4), frame)
        self.assertEqual(output.pixel(16, 16), (0, 255, 0))
        self.assertEqual(output.pixel(8, 8), (0, 255, 0))
        self.assertEqual(output.pixel(4, 16), (0, 255, 0))


    def test_recomposing_over_the_previous_output_is_identical(self) -> None:
        frame = (10, 20, 30)
        template = solid_image(32, 32, 3, frame)
        capture = solid_image(20, 30, 3, (0, 255, 0))

        def compose_once(source: compose_module.PngImage) -> compose_module.PngImage:
            return compose_module.compose(
                source,
                capture,
                capture_top=0,
                capture_bottom=30,
                target_x=4,
                target_y=4,
                target_width=24,
                target_height=24,
                radius=4,
            )

        first = compose_once(template)
        second = compose_once(first)
        self.assertEqual(first, second)


class StoreScreenshotGeometryTests(unittest.TestCase):
    def _compose(
        self,
        capture: compose_module.PngImage,
        *,
        capture_top: int | None = None,
        capture_bottom: int | None = None,
    ) -> compose_module.PngImage:
        template = solid_image(
            compose_module.CANVAS_WIDTH,
            compose_module.CANVAS_HEIGHT,
            3,
            (10, 20, 30),
        )
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            capture_path = root / "capture.png"
            template_path = root / "template.png"
            play_out = root / "play.png"
            fastlane_out = root / "fastlane.png"
            compose_module.encode_png(capture_path, capture)
            compose_module.encode_png(template_path, template)
            kwargs = {}
            if capture_top is not None:
                kwargs["capture_top"] = capture_top
            if capture_bottom is not None:
                kwargs["capture_bottom"] = capture_bottom
            compose_module.compose_store_screenshot(
                capture_path,
                template_path,
                play_out,
                fastlane_out,
                **kwargs,
            )
            return compose_module.decode_png(play_out)

    def test_defaults_crop_the_emulator_capture(self) -> None:
        capture = solid_image(1080, 2400, 3, (0, 255, 0))
        pixels = bytearray(capture.data)
        for y in range(84):
            start = y * 1080 * 3
            pixels[start : start + 1080 * 3] = bytes((255, 0, 0)) * 1080
        output = self._compose(
            compose_module.PngImage(1080, 2400, 3, bytes(pixels)),
        )
        self.assertEqual((output.width, output.height), (1080, 1920))
        self.assertEqual(
            output.pixel(compose_module.CONTENT_X + 400, compose_module.CONTENT_Y + 10),
            (0, 255, 0),
        )

    def test_full_height_capture_keeps_the_top_rows(self) -> None:
        capture = solid_image(1079, 2339, 3, (0, 255, 0))
        pixels = bytearray(capture.data)
        for y in range(84):
            start = y * 1079 * 3
            pixels[start : start + 1079 * 3] = bytes((255, 0, 0)) * 1079
        output = self._compose(
            compose_module.PngImage(1079, 2339, 3, bytes(pixels)),
            capture_top=0,
            capture_bottom=2339,
        )
        self.assertEqual((output.width, output.height), (1080, 1920))
        self.assertEqual(
            output.pixel(compose_module.CONTENT_X + 400, compose_module.CONTENT_Y + 10),
            (255, 0, 0),
        )

    def test_short_capture_composes_to_the_play_canvas(self) -> None:
        output = self._compose(
            solid_image(1079, 60, 3, (0, 255, 0)),
            capture_top=0,
            capture_bottom=60,
        )
        self.assertEqual((output.width, output.height), (1080, 1920))

    def test_crop_outside_the_capture_is_rejected(self) -> None:
        with self.assertRaises(ValueError):
            self._compose(
                solid_image(1079, 100, 3, (0, 255, 0)),
                capture_top=0,
                capture_bottom=101,
            )

    def test_parse_args_defaults_to_the_emulator_crop(self) -> None:
        argv = ["--capture", "c.png", "--template", "t.png", "--play-out", "p.png", "--fastlane-out", "f.png"]
        args = compose_module.parse_args(argv)
        self.assertEqual(args.capture_top, 84)
        self.assertEqual(args.capture_bottom, 2274)

    def test_parse_args_accepts_custom_crop(self) -> None:
        argv = [
            "--capture", "c.png",
            "--template", "t.png",
            "--play-out", "p.png",
            "--fastlane-out", "f.png",
            "--capture-top", "0",
            "--capture-bottom", "2339",
        ]
        args = compose_module.parse_args(argv)
        self.assertEqual(args.capture_top, 0)
        self.assertEqual(args.capture_bottom, 2339)


if __name__ == "__main__":
    unittest.main()
