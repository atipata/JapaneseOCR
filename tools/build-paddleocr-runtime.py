import argparse
import importlib.metadata as metadata
import os
import shutil
import sys
from collections import deque
from pathlib import Path

from packaging.requirements import Requirement


ROOT_DISTS = [
    "paddleocr",
    "paddlepaddle",
    "paddlex",
    "imagesize",
    "opencv-python",
    "opencv-contrib-python",
    "pyclipper",
    "pypdfium2",
    "python-bidi",
    "shapely",
]

EXTRA_DISTS = [
    "certifi",
    "charset-normalizer",
    "idna",
    "packaging",
    "pillow",
    "protobuf",
    "pyyaml",
    "requests",
    "setuptools",
    "urllib3",
    "wheel",
]

EXTRA_MODULE_DIRS = [
    "cv2",
    "numpy",
    "numpy.libs",
    "paddle",
    "paddleocr",
    "paddlex",
    "PIL",
    "yaml",
]


def copy_tree(source: Path, destination: Path) -> None:
    if not source.exists():
        return
    if source.is_dir():
        shutil.copytree(
            source,
            destination,
            dirs_exist_ok=True,
            ignore=shutil.ignore_patterns("__pycache__", "*.pyc", "*.pyo", "tests", "test"),
        )
    else:
        destination.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(source, destination)


def copy_python_runtime(source_root: Path, destination: Path) -> None:
    destination.mkdir(parents=True, exist_ok=True)
    for pattern in ["*.dll", "python*.exe", "python*.zip", "vcruntime*.dll", "msvcp*.dll"]:
        for item in source_root.glob(pattern):
            if item.is_file():
                copy_tree(item, destination / item.name)

    for directory_name in ["DLLs", "Library"]:
        copy_tree(source_root / directory_name, destination / directory_name)

    lib_source = source_root / "Lib"
    lib_destination = destination / "Lib"
    lib_destination.mkdir(parents=True, exist_ok=True)
    for item in lib_source.iterdir():
        if item.name == "site-packages":
            continue
        copy_tree(item, lib_destination / item.name)


def requirement_applies(requirement: Requirement, extras: list[str]) -> bool:
    if requirement.marker is None:
        return True
    environments = [None] + extras
    for extra in environments:
        try:
            environment = {"extra": "" if extra is None else extra}
            if requirement.marker.evaluate(environment):
                return True
        except Exception:
            pass
    return False


def dependency_dists(root_names: list[str]) -> list[metadata.Distribution]:
    names: set[str] = set()
    queue: deque[str] = deque(root_names)
    extras_by_name = {"paddlex": ["ocr-core"]}
    while queue:
        name = queue.popleft().lower()
        if name in names:
            continue
        try:
            dist = metadata.distribution(name)
        except metadata.PackageNotFoundError:
            continue
        names.add(name)
        for requirement_text in dist.requires or []:
            try:
                requirement = Requirement(requirement_text)
            except Exception:
                continue
            if not requirement_applies(requirement, extras_by_name.get(name, [])):
                continue
            queue.append(requirement.name.lower())

    distributions = []
    for name in sorted(names.union({name.lower() for name in EXTRA_DISTS})):
        try:
            distributions.append(metadata.distribution(name))
        except metadata.PackageNotFoundError:
            pass
    return distributions


def copy_distribution(dist: metadata.Distribution, source_site: Path, destination_site: Path) -> None:
    files = dist.files
    if not files:
        return
    for file_path in files:
        relative = Path(str(file_path))
        source = source_site / relative
        if source.exists() and source.is_file():
            copy_tree(source, destination_site / relative)


def copy_site_packages(source_root: Path, destination: Path) -> None:
    source_site = source_root / "Lib" / "site-packages"
    destination_site = destination / "Lib" / "site-packages"
    destination_site.mkdir(parents=True, exist_ok=True)

    for dist in dependency_dists(ROOT_DISTS):
        copy_distribution(dist, source_site, destination_site)

    for module_name in EXTRA_MODULE_DIRS:
        copy_tree(source_site / module_name, destination_site / module_name)

    sitecustomize = destination_site / "sitecustomize.py"
    sitecustomize.write_text(
        """import os\n"""
        """from pathlib import Path\n\n"""
        """ROOT = Path(__file__).resolve().parents[2]\n"""
        """DLL_DIRS = [ROOT, ROOT / 'DLLs', ROOT / 'Library' / 'bin', ROOT / 'Lib' / 'site-packages' / 'paddle' / 'libs']\n"""
        """for directory in DLL_DIRS:\n"""
        """    if directory.is_dir():\n"""
        """        os.environ['PATH'] = str(directory) + os.pathsep + os.environ.get('PATH', '')\n"""
        """        if hasattr(os, 'add_dll_directory'):\n"""
        """            try:\n"""
        """                os.add_dll_directory(str(directory))\n"""
        """            except OSError:\n"""
        """                pass\n""",
        encoding="utf-8",
    )


def copy_model_caches(destination: Path) -> None:
    home = Path.home()
    cache_destination = destination / "cache"
    copy_tree(home / ".paddlex", cache_destination / "paddlex")
    copy_tree(home / ".paddleocr", cache_destination / "paddleocr")


def write_launcher(destination: Path) -> None:
    (destination / "paddleocr_cli.py").write_text(
        "from paddleocr._cli import main\n\n"
        "if __name__ == '__main__':\n"
        "    main()\n",
        encoding="utf-8",
    )


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--source", required=True, help="Python environment root that contains PaddleOCR")
    parser.add_argument("--dest", required=True, help="Destination runtime directory")
    args = parser.parse_args()

    source_root = Path(args.source).resolve()
    destination = Path(args.dest).resolve()
    if destination.exists():
        shutil.rmtree(destination)

    copy_python_runtime(source_root, destination)
    copy_site_packages(source_root, destination)
    copy_model_caches(destination)
    write_launcher(destination)
    print(f"Built embedded PaddleOCR runtime: {destination}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
