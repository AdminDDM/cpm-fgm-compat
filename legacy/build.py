import argparse
import json
import os
import re
import subprocess
import sys
import tempfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

HERE = Path(__file__).resolve().parent
PROJECT = HERE.parent
sys.path.insert(0, str(PROJECT))
from build import FABRIC, LIBRARIES, METADATA, fetch

VERSION = "0.1.2"
REPO = "https://github.com/AdminDDM/cpm-fgm-compat"
VERSIONS = {
    "1.20-fabric": ("da2429a8f122eb71e48cf7f70a996536fba55088", "20ba9399cb5a23aa06ea901eff0a84e648d866db", "fabric120", "1.20-3.0.1", "0.6.28a"),
    "1.21-fabric": ("54a701286f1497d9781f97095f3b5ad0bf027c4d", "0a7998a56cead9f3f43bb3bdded792427f3e2a4e", "immediate121", "3.2.1", "0.6.28a"),
    "1.21-neoforge": ("54a701286f1497d9781f97095f3b5ad0bf027c4d", "0a7998a56cead9f3f43bb3bdded792427f3e2a4e", "neoforge", "3.2.2", "0.6.28a"),
    "1.21.4": ("f667453e874c99bf190dc5c4233def1e66cc1aa0", "644745e4e54d7277cb9e89319d4c5a041ba1acf8", "immediate", "4.3.3", "0.6.28a"),
    "1.21.7": ("226edc49a34d153ba85aa08abbe117b9bbcbe796", "1d164c1a9d57a89ad7ab26e110f6ea3c39ffb9c4", "immediate", "4.3.4", "0.6.27a"),
    "1.21.11": ("0cf08675e8ca56593f47d784776cb6cd39d1fde6", "016a84fabebbbfaf4950abe072f6d3653090430a", "queued", "5.0.0-Beta.3", "0.6.28a"),
}
TOOLS = {
    "tiny-remapper/0.14.1/tiny-remapper-0.14.1-fat.jar": "0cae38cf0446be5f17f8cb58df8fdfac56aabcbd",
    "fabric-loader/0.19.3/fabric-loader-0.19.3.jar": "354dfaa02d0552e11867f85dff7cdbfaf813ba3e",
    "sponge-mixin/0.17.3+mixin.0.8.7/sponge-mixin-0.17.3+mixin.0.8.7.jar": "41c4a3984a80f4679e759fb9f495587acc5cdac7",
}
PRIMITIVES = {"void": "V", "boolean": "Z", "byte": "B", "char": "C", "short": "S",
              "int": "I", "long": "J", "float": "F", "double": "D"}


def executable(name):
    name += ".exe" if os.name == "nt" else ""
    return str(Path(home) / "bin" / name) if (home := os.environ.get("JAVA_HOME")) else name


def make_mappings(mojang, intermediary):
    lines = mojang.read_text(encoding="UTF-8").splitlines()
    classes = dict(line[:-1].split(" -> ") for line in lines if line and not line.startswith((" ", "#")))
    names = {official.replace(".", "/"): named.replace(".", "/") for named, official in classes.items()}
    members = {}
    owner = ""

    def descriptor(java_type):
        if java_type.endswith("[]"):
            return "[" + descriptor(java_type[:-2])
        return PRIMITIVES.get(java_type, "L" + classes.get(java_type, java_type).replace(".", "/") + ";")

    for line in lines:
        if not line or line.startswith("#"):
            continue
        if not line.startswith(" "):
            owner = classes[line[:-1].split(" -> ")[0]].replace(".", "/")
            members[owner] = {}
            continue
        declaration, official = line.strip().rsplit(" -> ", 1)
        declaration = re.sub(r"^\d+:\d+:", "", declaration)
        declaration = re.sub(r":\d+(?::\d+)?$", "", declaration)
        value, name = declaration.split(" ", 1)
        if "(" in name:
            name, args = name[:-1].split("(", 1)
            signature = "(" + "".join(descriptor(arg) for arg in args.split(",") if arg) + ")" + descriptor(value)
            kind = "m"
        else:
            signature, kind = descriptor(value), "f"
        members[owner][kind, signature, official] = name

    with ZipFile(intermediary) as archive:
        tiny = archive.read("mappings/mappings.tiny").decode().splitlines()
    rows = [tiny[0] + "\tnamed"]
    seen = set()
    for line in tiny[1:]:
        cols = line.split("\t")
        if cols[0] == "c":
            owner = cols[1]
            seen.add(owner)
            rows.append(line + "\t" + names.get(owner, owner))
        elif len(cols) == 5 and cols[1] in ("m", "f"):
            kind, signature, official = cols[1:4]
            rows.append(line + "\t" + members.get(owner, {}).get((kind, signature, official), official))
    rows.extend(f"c\t{k}\t{k}\t{names[k]}" for k in sorted(set(names) - seen))
    return "\n".join(rows) + "\n"


def metadata(game, fgm, cpm):
    game_list = {"1.20.1": ["1.20", "1.20.1"], "1.21": ["1.21", "1.21.1"]}
    old = game == "1.20.1"
    return {
        "schemaVersion": 1, "id": "fgm_cpm_compat", "version": VERSION,
        "name": "CPM Female Gender Mod Compat",
        "description": "Keeps Female Gender Mod texture coordinates in pixel space on CPM skins.",
        "authors": ["rolano"], "environment": "client", "mixins": ["fgm_cpm_compat.mixins.json"],
        "depends": {"fabricloader": ">=0.14.21" if old else ">=0.15.0", "minecraft": game_list.get(game, game),
                    "java": ">=17" if old else ">=21", "wildfire_gender": fgm, "cpm": cpm},
        "icon": "assets/fgm_cpm_compat/icon.png", "contact": {"sources": REPO}, "license": "MIT",
    }


def package(archive, name, data):
    entry = ZipInfo(name)
    entry.compress_type = ZIP_DEFLATED
    entry.external_attr = 0o100644 << 16
    archive.writestr(entry, data)


def main(target):
    sha, inter_sha, flavor, fgm, cpm = VERSIONS[target]
    game = "1.20.1" if flavor == "fabric120" else target.split("-")[0]
    release = "17" if flavor == "fabric120" else "21"
    info = json.loads(fetch(f"{game}/version.json", f"{METADATA}/{sha}/{game}.json", sha).read_bytes())
    artifacts = [(f"{game}/{key}.jar" if key == "client" else f"{game}/{key}", item["url"], item["sha1"])
                 for key, item in info["downloads"].items() if key in {"client", "client_mappings"}]
    artifacts += [(a["path"], a["url"], a["sha1"]) for library in info["libraries"]
                  if library["name"].rsplit(":", 1)[0] in LIBRARIES
                  for a in [library["downloads"]["artifact"]]]
    inter = f"intermediary/{game}/intermediary-{game}-v2.jar"
    artifacts += [(inter, f"{FABRIC}/{inter}", inter_sha)]
    artifacts += [(name, f"{FABRIC}/{name}", digest) for name, digest in TOOLS.items()]
    with ThreadPoolExecutor(max_workers=8) as executor:
        paths = dict(zip((a[0] for a in artifacts), executor.map(lambda a: fetch(*a), artifacts)))
    remapper, fabric_loader, mixin = (paths[name] for name in TOOLS)
    java, javac = executable("java"), executable("javac")
    loader = "neoforge" if flavor == "neoforge" else "fabric"
    versions = {"1.20.1": "1.20-1.20.1", "1.21": "1.21-1.21.1"}.get(game, game)
    target = f"{versions}-{loader}"
    out = PROJECT / "build" / "libs" / f"cpm-female-gender-mod-compat-{VERSION}-mc{target}.jar"
    out.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory() as temp:
        temp = Path(temp)
        tiny, mc, classes, mod = [temp / f for f in ("mappings.tiny", "minecraft.jar", "classes", "mod.jar")]
        tiny.write_text(make_mappings(paths[f"{game}/client_mappings"], paths[inter]), encoding="UTF-8")
        command = [java, "-XX:ActiveProcessorCount=2", "-Xmx1G", "-jar", str(remapper)]
        subprocess.run([*command, str(paths[f"{game}/client.jar"]), str(mc), str(tiny), "official", "named"], check=True)
        sections = (flavor,) if flavor == "fabric120" else ("main", flavor)
        files = [source for section in sections for source in sorted((HERE / "src" / section).rglob("*.java"))]
        helpers = HERE / "src/immediate/java/rolano/fgmcpm/legacy"
        if flavor in {"neoforge", "immediate121"}:
            files.append(helpers / "ImmediatePixelConsumer.java")
        if flavor == "immediate121":
            files.append(helpers / "RenderTexture.java")
        classpath = os.pathsep.join(map(str, [mc, fabric_loader, mixin, *[paths[a[0]] for a in artifacts if a[0].endswith(".jar") and a[0] not in TOOLS and a[0] not in {inter, f"{game}/client.jar"}]]))
        subprocess.run([javac, "--release", release, "-proc:none", "-encoding", "UTF-8",
                        "-cp", classpath, "-d", str(classes), *map(str, files)], check=True)
        icon = "assets/fgm_cpm_compat/icon.png"
        mixins = ["GenderLayerMixin"] + (["RenderTypeAccess", "RenderSetupAccess", "TextureBindingAccess"] if flavor == "queued" else [])
        config = {"required": True, "package": "rolano.fgmcpm.legacy.mixin",
                  "compatibilityLevel": "JAVA_" + release, "client": mixins, "injectors": {"defaultRequire": 1}}
        with ZipFile(mod, "w") as archive:
            package(archive, "META-INF/MANIFEST.MF", b"Manifest-Version: 1.0\r\n\r\n")
            for file in sorted(classes.rglob("*.class")):
                package(archive, file.relative_to(classes).as_posix(), file.read_bytes())
            if flavor == "neoforge":
                resources = HERE / "src/neoforge/resources"
                for resource in sorted(resources.rglob("*")):
                    if resource.is_file():
                        package(archive, resource.relative_to(resources).as_posix(), resource.read_bytes())
            else:
                package(archive, "fabric.mod.json", (json.dumps(metadata(game, fgm, cpm), indent=2) + "\n").encode())
                package(archive, "fgm_cpm_compat.mixins.json", (json.dumps(config, indent=2) + "\n").encode())
            package(archive, icon, (PROJECT / "src" / "main" / "resources" / icon).read_bytes())
            package(archive, "LICENSE", (PROJECT / "LICENSE").read_bytes())
        built = mod
        if flavor != "neoforge":
            built = temp / "release.jar"
            subprocess.run([*command, str(mod), str(built), str(tiny), "named", "intermediary", str(mc), "--mixin"], check=True)
        out.write_bytes(built.read_bytes())
    print(out.relative_to(PROJECT))


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("minecraft", choices=VERSIONS)
    main(parser.parse_args().minecraft)
