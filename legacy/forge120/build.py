import argparse
import collections
import hashlib
import json
import os
import re
import subprocess
import tempfile
import urllib.request
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

HERE = Path(__file__).resolve().parent
PROJECT = HERE.parent.parent
FORGE = "https://maven.minecraftforge.net"
FABRIC = "https://maven.fabricmc.net/net/fabricmc"
MC = "1.20.1"
MC_META = "da2429a8f122eb71e48cf7f70a996536fba55088"
MCP = "1.20.1-20230612.114412"
VERSION = "0.1.2"
PRIMITIVES = {"void": "V", "boolean": "Z", "byte": "B", "char": "C", "short": "S",
              "int": "I", "long": "J", "float": "F", "double": "D"}
OBJECT = re.compile(r"L([^;]+);")


def obtain(path, url, sha1):
    if path.is_file() and hashlib.sha1(path.read_bytes()).hexdigest() == sha1:
        return path
    path.parent.mkdir(parents=True, exist_ok=True)
    with urllib.request.urlopen(url, timeout=60) as response:
        data = response.read()
    if hashlib.sha1(data).hexdigest() != sha1:
        raise ValueError(f"Checksum mismatch: {url}")
    path.write_bytes(data)
    return path


def executable(name):
    name += ".exe" if os.name == "nt" else ""
    return str(Path(home) / "bin" / name) if (home := os.environ.get("JAVA_HOME")) else name


def tiny_maps(mojang, mcp):
    lines = mojang.read_text(encoding="UTF-8").splitlines()
    classes = {name.replace(".", "/"): raw.replace(".", "/") for line in lines if line and not line.startswith((" ", "#"))
               for name, raw in [line[:-1].split(" -> ")]}
    srg = collections.defaultdict(dict)
    with ZipFile(mcp) as archive:
        config = json.loads(archive.read("config.json"))
        for line in archive.read(config["data"]["mappings"]).decode().splitlines():
            if line.startswith(("tsrg2", "\t\t")) or not line:
                continue
            row = line.split()
            if not line.startswith("\t"):
                owner = row[0]
            elif row[1].startswith("("):
                srg[owner]["m", row[0], row[1]] = row[2]
            elif len(row) > 2 and (row[1].startswith(("L","[")) or row[1] in PRIMITIVES.values()):
                srg[owner]["f", row[0], row[1]] = row[2]
            else:
                srg[owner]["f", row[0], ""] = row[1]

    def descriptor(java_type):
        if java_type.endswith("[]"):
            return "[" + descriptor(java_type[:-2])
        return PRIMITIVES.get(java_type, "L" + java_type.replace(".", "/") + ";")

    named = ["tiny\t2\t0\tofficial\tnamed"]
    remapped = ["tiny\t2\t0\tnamed\tsrg"]
    for line in lines:
        if not line or line.startswith("#"):
            continue
        if not line.startswith(" "):
            name = line[:-1].split(" -> ")[0].replace(".", "/")
            owner = classes[name]
            named.append(f"c\t{owner}\t{name}")
            remapped.append(f"c\t{name}\t{name}")
            continue
        declaration, official = line.strip().rsplit(" -> ", 1)
        declaration = re.sub(r"^\d+:\d+:", "", declaration)
        declaration = re.sub(r":\d+(?::\d+)?$", "", declaration)
        value, symbol = declaration.split(" ", 1)
        if "(" in symbol:
            symbol, args = symbol[:-1].split("(", 1)
            signature = "(" + "".join(descriptor(arg) for arg in args.split(",") if arg) + ")" + descriptor(value)
            kind = "m"
        else:
            signature, kind = descriptor(value), "f"
        orig = OBJECT.sub(lambda match: "L" + classes.get(match[1], match[1]) + ";", signature)
        named.append(f"\t{kind}\t{orig}\t{official}\t{symbol}")
        renamed = srg[owner].get((kind, official, orig), srg[owner].get((kind, official, "")))
        if renamed and renamed != symbol:
            remapped.append(f"\t{kind}\t{signature}\t{symbol}\t{renamed}")
    return ("\n".join(named) + "\n"), ("\n".join(remapped) + "\n")


def pack(archive, name, data):
    entry = ZipInfo(name)
    entry.compress_type = ZIP_DEFLATED
    entry.external_attr = 0o100644 << 16
    archive.writestr(entry, data)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--root", type=Path, default=PROJECT)
    parser.add_argument("--named-client", type=Path)
    parser.add_argument("--classpath")
    parser.add_argument("--out", type=Path)
    args = parser.parse_args()
    cache = args.root / ".cache/forge120"
    output = args.out or args.root / "build/libs" / f"cpm-female-gender-mod-compat-{VERSION}-mc1.20-1.20.1-forge.jar"
    output.parent.mkdir(parents=True, exist_ok=True)
    meta = obtain(cache / "version.json", f"https://piston-meta.mojang.com/v1/packages/{MC_META}/{MC}.json", MC_META)
    game = json.loads(meta.read_text(encoding="UTF-8"))

    def artifact(key, file):
        entry = game["downloads"][key]
        return obtain(cache / file, entry["url"], entry["sha1"])

    tiny = obtain(cache / "tiny-remapper.jar", f"{FABRIC}/tiny-remapper/0.11.2/tiny-remapper-0.11.2-fat.jar",
                  "602cbb9b8e875e10f2600163b2f8bb7db022cdef")
    mcp = obtain(cache / "mcp.zip", f"{FORGE}/de/oceanlabs/mcp/mcp_config/{MCP}/mcp_config-{MCP}.zip",
                 "c7d29380ddb38becad7c0819b5b325e43bca23f0")
    mojang = artifact("client_mappings", "client.txt")
    mixin_path = "org/spongepowered/mixin/0.8.5/mixin-0.8.5.jar"
    mixin = obtain(cache / "mixin.jar", f"{FORGE}/{mixin_path}", "9d1c0c3a304ae6697ecd477218fa61b850bf57fc")
    libs = []
    lib_groups = {"org.joml:joml", "com.google.guava:guava", "com.mojang:authlib", "com.mojang:brigadier"}
    for library in game["libraries"]:
        if library["name"].rsplit(":", 1)[0] in lib_groups:
            a = library["downloads"]["artifact"]
            libs.append(obtain(cache / Path(a["path"]).name, a["url"], a["sha1"]))
    command = [executable("java"), "-XX:ActiveProcessorCount=2", "-Xmx1G", "-jar", str(tiny)]
    with tempfile.TemporaryDirectory() as temp:
        temp = Path(temp)
        mc, classes, mod = [temp / f for f in ("named-client.jar", "classes", "mod.jar")]
        named, srg = tiny_maps(mojang, mcp)
        map_named, map_srg = temp / "named.tiny", temp / "srg.tiny"
        map_named.write_text(named, encoding="UTF-8")
        map_srg.write_text(srg, encoding="UTF-8")
        if args.named_client:
            mc = args.named_client
        else:
            subprocess.run([*command, str(artifact("client", "client.jar")), str(mc), str(map_named), "official", "named"], check=True)
        cp = os.pathsep.join(map(str, [mc, mixin, *libs])) + (os.pathsep + args.classpath if args.classpath else "")
        files = sorted((HERE / "src/main/java").rglob("*.java"))
        subprocess.run([executable("javac"), "--release", "17", "-proc:none", "-encoding", "UTF-8",
                        "-cp", cp, "-d", str(classes), *map(str, files)], check=True)
        icon = "assets/fgm_cpm_compat/icon.png"
        with ZipFile(mod, "w") as archive:
            pack(archive, "META-INF/MANIFEST.MF", b"Manifest-Version: 1.0\r\nMixinConfigs: fgm_cpm_compat.mixins.json\r\n\r\n")
            for base in (classes, HERE / "src/main/resources"):
                for file in sorted(base.rglob("*")):
                    if file.is_file():
                        pack(archive, file.relative_to(base).as_posix(), file.read_bytes())
            pack(archive, icon, (args.root / "src/main/resources" / icon).read_bytes())
            pack(archive, "LICENSE", (args.root / "LICENSE").read_bytes())
        built = temp / "release.jar"
        subprocess.run([*command, str(mod), str(built), str(map_srg), "named", "srg", str(mc), "--mixin"], check=True)
        output.write_bytes(built.read_bytes())
    print(output)


if __name__ == "__main__":
    main()
