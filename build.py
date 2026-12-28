import hashlib
import json
import os
import subprocess
import sys
import urllib.request
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

ROOT = Path(__file__).resolve().parent
CACHE = ROOT / ".cache"
OUTPUT = ROOT / "build"
METADATA = "https://piston-meta.mojang.com/v1/packages"
FABRIC = "https://maven.fabricmc.net/net/fabricmc"
LIBRARIES = {"org.joml:joml", "org.jspecify:jspecify", "com.google.guava:guava"}
VERSIONS = {
    "26.1.2": "e8f220e0a86281990a85efb5691d99418186ebfb",
    "26.4.1": "9e644161ef390571bf01f72f722d6a428aedbbfd",
}


def fetch(path, url, sha1):
    destination = CACHE / path
    if destination.exists() and hashlib.sha1(destination.read_bytes()).hexdigest() == sha1:
        return destination
    with urllib.request.urlopen(url, timeout=60) as response:
        data = response.read()
    if hashlib.sha1(data).hexdigest() != sha1:
        raise ValueError(f"Checksum mismatch: {url}")
    destination.parent.mkdir(parents=True, exist_ok=True)
    temporary = destination.with_suffix(destination.suffix + ".tmp")
    temporary.write_bytes(data)
    temporary.replace(destination)
    return destination


def client_classpath(version):
    sha = VERSIONS[version]
    info = json.loads(fetch(f"{version}/version.json", f"{METADATA}/{sha}/{version}.json", sha).read_bytes())
    client = info["downloads"]["client"]
    artifacts = [(f"{version}/client.jar", client["url"], client["sha1"])]
    for library in info["libraries"]:
        if library["name"].rsplit(":", 1)[0] in LIBRARIES:
            artifact = library["downloads"]["artifact"]
            artifacts.append((f'{version}/{artifact["path"]}', artifact["url"], artifact["sha1"]))
    with ThreadPoolExecutor(max_workers=5) as executor:
        return list(executor.map(lambda arguments: fetch(*arguments), artifacts))


def compile_java(source, classes, paths):
    javac = "javac.exe" if os.name == "nt" else "javac"
    if java_home := os.environ.get("JAVA_HOME"):
        javac = str(Path(java_home) / "bin" / javac)
    files = sorted(source.rglob("*.java"))
    subprocess.run(
        [
            javac, "--release", "25", "-encoding", "UTF-8", "-proc:none",
            "-cp", os.pathsep.join(map(str, paths)), "-d", str(classes),
            *map(str, files),
        ],
        check=True,
    )


def main():
    loader_version = "0.19.5"
    mixin_version = "0.17.3+mixin.0.8.7"
    loader = fetch(
        f"fabric-loader-{loader_version}.jar",
        f"{FABRIC}/fabric-loader/{loader_version}/fabric-loader-{loader_version}.jar",
        "ff9e65cffca4a67f31523e1807fe0855940fcbfa",
    )
    mixin = fetch(
        f"sponge-mixin-{mixin_version}.jar",
        f"{FABRIC}/sponge-mixin/{mixin_version}/sponge-mixin-{mixin_version}.jar",
        "41c4a3984a80f4679e759fb9f495587acc5cdac7",
    )
    gender = fetch(
        "female-gender-mod-5.1.0-mc26.1-fabric.jar",
        "https://cdn.modrinth.com/data/bcOsQHnC/versions/jnoXV94n/Female-Gender-Mod-5.1.0%2Bmc26.1-fabric.jar",
        "6192fcb2f0510e098cfaa2b135613a64ca0df1e1",
    )
    extras = CACHE / "mixinextras-fabric-0.5.5.jar"
    with ZipFile(loader) as archive:
        extras.write_bytes(archive.read("META-INF/jars/mixinextras-fabric-0.5.5.jar"))

    classes = OUTPUT / "classes"
    if classes.exists():
        for file in classes.rglob("*.class"):
            file.unlink()
    classes.mkdir(parents=True, exist_ok=True)
    with ThreadPoolExecutor(max_workers=2) as executor:
        old_job = executor.submit(client_classpath, "26.1.2")
        modern_job = executor.submit(client_classpath, "26.4.1")
        modern = modern_job.result()
        old = old_job.result()
    compile_java(ROOT / "src/mc26_4/java", classes, modern)
    compile_java(ROOT / "src/main/java", classes, [*old, loader, mixin, extras, gender, classes])

    resources = ROOT / "src/main/resources"
    metadata = json.loads((resources / "fabric.mod.json").read_bytes())
    neo_resources = ROOT / "src/neoforge/resources"
    neo_metadata = neo_resources / "META-INF/neoforge.mods.toml"
    if f'version="{metadata["version"]}"' not in neo_metadata.read_text(encoding="UTF-8"):
        raise ValueError("Fabric and NeoForge versions must match")
    output = OUTPUT / "libs"
    output.mkdir(parents=True, exist_ok=True)

    def put(archive, name, data):
        info = ZipInfo(name)
        info.compress_type = ZIP_DEFLATED
        info.external_attr = 0o100644 << 16
        archive.writestr(info, data)

    for loader, versions in (("fabric", "26.1-26.4.1"), ("neoforge", "26.1.2-26.4.1")):
        jar = output / f'cpm-female-gender-mod-compat-{metadata["version"]}-mc{versions}-{loader}.jar'
        with ZipFile(jar, "w") as archive:
            put(archive, "META-INF/MANIFEST.MF", b"Manifest-Version: 1.0\r\n\r\n")
            for directory in (classes, resources):
                for file in sorted(directory.rglob("*")):
                    name = file.relative_to(directory).as_posix()
                    if file.is_file() and (loader == "fabric" or name != "fabric.mod.json"):
                        put(archive, name, file.read_bytes())
            if loader == "neoforge":
                put(archive, "META-INF/neoforge.mods.toml", neo_metadata.read_bytes())
            put(archive, "LICENSE", (ROOT / "LICENSE").read_bytes())
        print(jar.relative_to(ROOT))


if __name__ == "__main__":
    try:
        main()
    except (OSError, ValueError, subprocess.CalledProcessError) as error:
        sys.exit(str(error))
