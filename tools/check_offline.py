"""Check the source and packaged manifests of the Android demo. Requires Python 3.8+."""
import os
import platform
from pathlib import Path
import re
import shutil
import subprocess
import sys
from xml.etree import ElementTree

ROOT = Path(__file__).resolve().parents[1]
MAIN = ROOT / "app/src/main"
ANDROID = "{http://schemas.android.com/apk/res/android}"


def require(value, message):
    if not value:
        sys.exit(message)


def check_source():
    xml = ElementTree.parse(MAIN / "AndroidManifest.xml")
    require(not any(node.tag.startswith("uses-permission") for node in xml.iter()), "Permission declared")
    app = xml.find("application")
    for key in ("allowBackup", "usesCleartextTraffic"):
        require(app.get(ANDROID + key) == "false", key + " needs to be disabled")
    require([node.tag for node in app] == ["activity"], "Unexpected component")
    require(app[0].get(ANDROID + "name") == ".MainActivity", "Unexpected launcher")
    for name in ("google-services.json", "service-account.json"):
        require(not any((ROOT / "app").rglob(name)), "Local service configuration present")
    for source in MAIN.rglob("*.java"):
        require(not re.search(r"com\.google\.firebase|android\.webkit|java\.net\.|android\.util\.Log\b",
                              source.read_text(encoding="utf-8")), "Review imports in " + source.name)
    print("Source checks passed")


def check_apk(apk):
    explicit = os.environ.get("AAPT2") or shutil.which("aapt2")
    sdk = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    candidates = []
    if explicit:
        candidates.append(Path(explicit))
    else:
        if sdk:
            filename = "aapt2.exe" if os.name == "nt" else "aapt2"
            candidates.extend(sorted((Path(sdk) / "build-tools").glob("*/" + filename), reverse=True))
        # Older SDK packages on Apple Silicon may only include Intel executables.
        # The pinned Android Gradle Plugin uses a universal binary on macOS.
        if sys.platform == "darwin" and platform.machine() == "arm64":
            cache = Path(os.environ.get("GRADLE_USER_HOME", Path.home() / ".gradle"))
            candidates.extend(cache.glob(
                "caches/transforms-3/*/transformed/aapt2-8.0.0-9289358-osx/aapt2"))
    require(apk.is_file(), "Build the debug APK first")
    for tool in candidates:
        try:
            result = subprocess.check_output([str(tool), "dump", "permissions", str(apk)], text=True)
            break
        except OSError:
            continue
    else:
        sys.exit("Set AAPT2 to a compatible Android SDK aapt2 executable")
    require(result.strip() == "package: uk.demo.foodie", "Check the APK package and requested permissions")
    print("APK verified: uk.demo.foodie requests no permissions")


if __name__ == "__main__":
    check_source()
    check_apk(ROOT / "app/build/outputs/apk/debug/app-debug.apk")
