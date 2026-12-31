#!/usr/bin/env python3
"""Exercise Crystal Glass screens on an isolated Android TV-sized CI emulator."""

import re
import contextlib
import os
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path


def adb(*args, **kwargs):
    return subprocess.run(["adb", *args], check=True, **kwargs)


def sim(*args):
    subprocess.run(["bash", "tools/sim", *args], check=True)


def ui():
    adb("shell", "uiautomator", "dump", "/sdcard/liquidplay-window.xml",
        stdout=subprocess.DEVNULL)
    xml = subprocess.check_output(["adb", "exec-out", "cat", "/sdcard/liquidplay-window.xml"])
    return list(ET.fromstring(xml).iter("node"))


def wait_for(label, present=True, attempts=8):
    for _ in range(attempts):
        try:
            matches = [node for node in ui() if node.get("text") == label or node.get("content-desc") == label]
        except (ET.ParseError, subprocess.CalledProcessError):
            time.sleep(2)
            continue
        if bool(matches) == present:
            return matches[0] if matches else None
        time.sleep(1)
    raise RuntimeError(f"Expected {label!r} to be {'visible' if present else 'hidden'}")


def tap(label):
    node = wait_for(label)
    x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds")))
    adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))


def capture(directory, name):
    with (directory / f"{name}.png").open("wb") as target:
        adb("exec-out", "screencap", "-p", stdout=target)


def main():
    apk = sys.argv[1]
    screenshots = Path(sys.argv[2])
    screenshots.mkdir(parents=True, exist_ok=True)
    package = os.environ.get("LIQUIDPLAY_DEBUG_PACKAGE", "com.weenas.castbay.debug")
    adb("shell", "wm", "size", "1920x1080")
    # Keep the smallest width above the app's 600 dp TV/tablet gate at 1080p.
    adb("shell", "wm", "density", "240")
    adb("install", "-r", apk)
    # Configure the test install only, without enabling telemetry or storing playback credentials.
    adb("shell", "run-as", package, "mkdir", "-p", "shared_prefs")
    prefs = b'<map><string name="language">fr</string></map>'
    adb("shell", f"run-as {package} sh -c 'cat > shared_prefs/receiver_settings.xml'",
        input=prefs)
    adb("logcat", "-c")
    adb("shell", "input", "keyevent", "KEYCODE_WAKEUP")
    adb("shell", "am", "start", "-W", "-n", f"{package}/com.weenas.castbay.MainActivity")
    try:
        tap("Terminé")
    except RuntimeError:
        pass
    wait_for("Prêt à recevoir")
    capture(screenshots, "01-accueil")

    tap("Réglages")
    wait_for("Connexion")
    wait_for("Récepteur audio MiPlay (compatible Xiaomi MiPlay)")
    capture(screenshots, "05-reglages")
    tap("Lecture")
    wait_for("Faire tourner la pochette")
    # Back first returns focus to the settings rail on some TV layouts.
    for _ in range(5):
        sim("key", "back")
        time.sleep(1)
        try:
            wait_for("Prêt à recevoir", attempts=1)
            break
        except RuntimeError:
            pass
    else:
        raise RuntimeError("Could not return from settings to the receiver")

    # Use CastBay's existing simulated sender. This test track has no timed lyrics.
    sim("music", "140", "LiquidPlay UI test", "Local simulator", "Debug")
    wait_for("LiquidPlay UI test")
    wait_for("Pause")
    capture(screenshots, "02-lecteur")
    tap("Paroles")
    wait_for("Revenir au lecteur")
    capture(screenshots, "03-paroles-sans-donnees")
    tap("Karaoké")
    wait_for("Revenir au lecteur")
    capture(screenshots, "04-karaoke-sans-donnees")
    sim("key", "back")
    wait_for("Revenir au lecteur", present=False)
    sim("key", "menu")
    time.sleep(1)
    sim("key", "back")
    wait_for("LiquidPlay UI test")
    if "FATAL EXCEPTION" in subprocess.check_output(["adb", "logcat", "-d"], text=True):
        raise RuntimeError("The Android log reported a fatal exception")


if __name__ == "__main__":
    try:
        main()
    except Exception:
        screenshots = Path(sys.argv[2])
        screenshots.mkdir(parents=True, exist_ok=True)
        with contextlib.suppress(subprocess.CalledProcessError):
            capture(screenshots, "diagnostic")
        subprocess.run(["adb", "logcat", "-d", "-s", "AndroidRuntime:E", "CastBayStartup:I"], check=False)
        raise
