"""Run native SC recruitment checks in a disposable build directory, without a game window."""

import argparse
import os
from pathlib import Path
import shutil
import subprocess


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--sc-distribution", type=Path, required=True)
    args = parser.parse_args()
    root = Path(__file__).resolve().parents[1]
    distribution = args.sc_distribution.resolve()
    engine = root / "lod-game-snapshot-2.jar"
    mods = sorted((root / "build/libs").glob("irongoon-*-all.jar"), key=lambda path: path.stat().st_mtime)
    if not mods or not engine.is_file():
        parser.error("Build assemble shadowJar first and supply the matching lod-game-snapshot-2.jar dependency")
    if not (distribution / "libs").is_dir() or not (distribution / "gfx/fonts").is_dir():
        parser.error("SC distribution must contain libs and gfx/fonts")

    workspace = root / "build/recruitment-validation"
    (workspace / "mods").mkdir(parents=True, exist_ok=True)
    shutil.copytree(distribution / "gfx/fonts", workspace / "gfx/fonts", dirs_exist_ok=True)
    shutil.copy2(mods[-1], workspace / "mods/irongoon.jar")
    classpath = os.pathsep.join(str(path) for path in (mods[-1], engine, distribution / "libs/*"))
    subprocess.run(["java", "--class-path", classpath, str(root / "tools/PartyRecruitmentSmoke.java")], cwd=workspace, check=True)


if __name__ == "__main__":
    main()
