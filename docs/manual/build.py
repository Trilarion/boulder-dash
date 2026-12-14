"""Builds the user manual and puts it into the resources of the game, where the help window finds it.

Usage: python docs/manual/build.py

Needs Python with the packages sphinx and myst-parser. Uses the interpreter it is started with and installs nothing.
"""

import importlib.util
import re
import shutil
import subprocess
import sys
from pathlib import Path

SOURCE = Path(__file__).resolve().parent
ROOT = SOURCE.parent.parent
BUILD = ROOT / "build" / "manual"
TARGET = ROOT / "src" / "main" / "resources" / "manual"

REQUIRED = {"sphinx": "sphinx", "myst_parser": "myst-parser"}

# everything else Sphinx creates is for searching, scripts or other tools
KEPT_SUFFIXES = {".html", ".css", ".gif"}
UNUSED_PAGES = {"search.html", "genindex.html"}

# the help window runs no scripts
SCRIPT = re.compile(r"[ \t]*<script\b.*?</script>[ \t]*\n?", re.DOTALL)
UNUSED_LINK = re.compile(r'[ \t]*<link rel="(?:index|search)"[^>]*>[ \t]*\n?')
# a file in a jar is not found with this suffix
CHECKSUM = re.compile(r'(?<=\.css)\?v=[0-9a-f]+(?=")')


def check_requirements():
    missing = [package for module, package in REQUIRED.items() if importlib.util.find_spec(module) is None]
    if missing:
        sys.exit(f"{sys.executable} does not have: {', '.join(missing)}")


def run_sphinx(output):
    if BUILD.exists():
        shutil.rmtree(BUILD)
    command = [sys.executable, "-m", "sphinx", "--fail-on-warning", "--keep-going", "--builder", "html",
               "--doctree-dir", str(BUILD / "doctrees"), str(SOURCE), str(output)]
    if subprocess.run(command, cwd=ROOT).returncode != 0:
        sys.exit("The manual could not be built, the one in the game was not changed")


def clean(output):
    """Keeps only what the help window needs."""
    for file in [path for path in output.rglob("*") if path.is_file()]:
        if file.suffix not in KEPT_SUFFIXES or file.name in UNUSED_PAGES:
            file.unlink()
        elif file.suffix == ".html":
            text = file.read_text(encoding="utf-8")
            for unwanted in (SCRIPT, UNUSED_LINK, CHECKSUM):
                text = unwanted.sub("", text)
            file.write_text(text, encoding="utf-8", newline="\n")


def main():
    check_requirements()
    output = BUILD / "html"
    run_sphinx(output)
    clean(output)
    if TARGET.exists():
        shutil.rmtree(TARGET)
    shutil.copytree(output, TARGET)
    print(f"The manual is in {TARGET}")


if __name__ == "__main__":
    main()
