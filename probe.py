import json, os, re, subprocess, sys, urllib.request, zipfile, io, xml.etree.ElementTree as ET
OUT = "out"; os.makedirs(OUT, exist_ok=True)
def get(url):
    with urllib.request.urlopen(urllib.request.Request(url, headers={"User-Agent": "probe"}), timeout=120) as r:
        return r.read()
def meta(url):
    try:
        root = ET.fromstring(get(url))
        return [v.text for v in root.iter("version")]
    except Exception as e:
        return ["ERR " + str(e)]
rep = open(f"{OUT}/versions.txt", "w")
def p(*a):
    print(*a); print(*a, file=rep); rep.flush()

man = json.loads(get("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"))
rels = [v for v in man["versions"] if v["type"] == "release"]
start = next(v for v in rels if v["id"] == "1.21")["releaseTime"]
rels = sorted([v for v in rels if v["releaseTime"] >= start], key=lambda v: v["releaseTime"])
p("LATEST", man["latest"])
p("RELEASES", [v["id"] for v in rels])
snaps = [v["id"] for v in man["versions"][:15]]
p("NEWEST_ENTRIES", snaps)

p("LOADER", meta("https://maven.fabricmc.net/net/fabricmc/fabric-loader/maven-metadata.xml")[-8:])
p("LOOM_REMAP", meta("https://maven.fabricmc.net/fabric-loom/fabric-loom.gradle.plugin/maven-metadata.xml")[-12:])
p("LOOM_NOREMAP", meta("https://maven.fabricmc.net/net/fabricmc/fabric-loom/net.fabricmc.fabric-loom.gradle.plugin/maven-metadata.xml")[-12:])
fapi = meta("https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/maven-metadata.xml")
neo = meta("https://maven.neoforged.net/releases/net/neoforged/neoforge/maven-metadata.xml")
p("NEOFORGE_LAST", neo[-40:])
p("MDG", meta("https://maven.neoforged.net/releases/net/neoforged/moddev/net.neoforged.moddev.gradle.plugin/maven-metadata.xml")[-10:])
try: p("GRADLE", json.loads(get("https://services.gradle.org/versions/current"))["version"])
except Exception as e: p("GRADLE ERR", e)

fapi_for, neo_for = {}, {}
for v in rels:
    mc = v["id"]
    fl = [x for x in fapi if x.endswith("+" + mc)]
    fapi_for[mc] = fl[-1] if fl else None
    # neoforge numbering: 1.21.x -> 21.x.* ; 26.x(.y) -> 26.x.y.* ; may have -beta
    if mc.startswith("1."):
        parts = mc.split(".")
        minor = parts[2] if len(parts) > 2 else "0"
        pref = f"21.{minor}."
    else:
        parts = mc.split(".")
        pref = f"{parts[0]}.{parts[1]}." + (parts[2] + "." if len(parts) > 2 else "0.")
    nl = [x for x in neo if x.startswith(pref)]
    stable = [x for x in nl if "beta" not in x and "alpha" not in x]
    neo_for[mc] = (stable or nl or [None])[-1]
    p(f"VER {mc}  fabric-api={fapi_for[mc]}  neoforge={neo_for[mc]} (count {len(nl)}, stable {len(stable)})")

MC_CLASSES = ["RenderLayer","HumanoidModel","Model","EntityModel","PlayerModel","PlayerRenderState","AvatarRenderState",
 "HumanoidRenderState","LivingEntityRenderState","EntityRenderState","RenderType","RenderTypes","SubmitNodeCollector",
 "OrderedSubmitNodeCollector","SubmitNodeCollection","ResourceLocation","Identifier","LayerDefinition","MeshDefinition","CubeDeformation",
 "PlayerRenderer","AvatarRenderer","LivingEntityRenderer","RenderLayerParent","ModelPart","EntityRendererProvider$Context",
 "HumanoidArmorLayer","WitherArmorLayer","EnergySwirlLayer","CommandSourceStack","PartDefinition","CubeListBuilder","PartPose"]
WANT = set(MC_CLASSES)

def simple(name):
    return name.rsplit(".", 1)[-1]

for v in rels:
    mc = v["id"]
    vj = json.loads(get(v["url"]))
    f = open(f"{OUT}/mc-{mc}.txt", "w")
    dl = vj["downloads"]
    f.write(f"java={vj.get('javaVersion')}\n")
    if "client_mappings" not in dl: continue
    if "client_mappings" in dl:
        txt = get(dl["client_mappings"]["url"]).decode()
        keep = False
        for line in txt.splitlines():
            if line.startswith("#"): continue
            if line and not line[0].isspace():
                keep = simple(line.split(" -> ")[0]) in WANT
            if keep: f.write(line + "\n")
    else:
        jar = get(dl["client"]["url"])
        open("client.jar", "wb").write(jar)
        z = zipfile.ZipFile(io.BytesIO(jar))
        names = [n[:-6] for n in z.namelist() if n.endswith(".class") and n.startswith("net/minecraft/")]
        sel = [n for n in names if simple(n.replace("/", ".")) in WANT]
        if sel:
            out = subprocess.run(["javap", "-p", "-cp", "client.jar"] + [n.replace("/", ".") for n in sel], capture_output=True, text=True)
            f.write(out.stdout + out.stderr)
    f.close()

def jar_classes(jarbytes, pattern):
    z = zipfile.ZipFile(io.BytesIO(jarbytes))
    return z, [n for n in z.namelist() if re.search(pattern, n)]

import sys; sys.exit(0)
seen = set()
for v in rels:
    mc = v["id"]
    fv = fapi_for[mc]
    f = open(f"{OUT}/fabricapi-{mc}.txt", "w")
    if fv and fv not in seen:
        seen.add(fv)
        jar = get(f"https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/{fv}/fabric-api-{fv}.jar")
        z = zipfile.ZipFile(io.BytesIO(jar))
        nested = [n for n in z.namelist() if n.startswith("META-INF/jars/") and ("rendering-v1" in n or "command-api-v2" in n)]
        for n in nested:
            nb = z.read(n); open("m.jar", "wb").write(nb)
            nz = zipfile.ZipFile(io.BytesIO(nb))
            cls = [c[:-6].replace("/", ".") for c in nz.namelist() if c.endswith(".class") and "/api/" in c and re.search(r"(LivingEntity|Command|FeatureRenderer|RenderLayer)", c)]
            f.write(f"### {n}\n")
            if cls:
                out = subprocess.run(["javap", "-cp", "m.jar"] + cls, capture_output=True, text=True)
                f.write(out.stdout + out.stderr)
            fmj = [c for c in nz.namelist() if c == "fabric.mod.json"]
            if fmj: f.write(nz.read("fabric.mod.json").decode()[:1500] + "\n")
    f.close()

seen = set()
for v in rels:
    mc = v["id"]; nv = neo_for[mc]
    f = open(f"{OUT}/neoforge-{mc}.txt", "w")
    if nv and nv not in seen:
        seen.add(nv)
        try:
            jar = get(f"https://maven.neoforged.net/releases/net/neoforged/neoforge/{nv}/neoforge-{nv}-universal.jar")
            open("n.jar", "wb").write(jar)
            z = zipfile.ZipFile(io.BytesIO(jar))
            cls = [c[:-6].replace("/", ".") for c in z.namelist() if re.search(r"(EntityRenderersEvent|RegisterClientCommandsEvent|ClientCommandSourceStack)[^/]*\.class$", c)]
            out = subprocess.run(["javap", "-cp", "n.jar"] + cls, capture_output=True, text=True)
            f.write(out.stdout + out.stderr)
            for c in z.namelist():
                if c.endswith("mods.toml"):
                    f.write(f"### {c}\n" + z.read(c).decode()[:2500] + "\n")
        except Exception as e:
            f.write("ERR " + str(e))
    f.close()
