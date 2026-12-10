"""Inventory and verify the embedded JARs of the actual A-04 build against Maven Central."""
import concurrent.futures
import hashlib
import json
from pathlib import Path
import sys
import urllib.request
import zipfile


def sha256(content):
    return hashlib.sha256(content).hexdigest()


def verify(member):
    coordinate, name, packaged = member
    group, artifact, version = coordinate.split(":")
    url = f"https://repo.maven.apache.org/maven2/{group.replace('.', '/')}/{artifact}/{version}/{name}"
    try:
        with urllib.request.urlopen(url, timeout=20) as response:
            reference = sha256(response.read())
        state = "MATCH" if reference == packaged else "MISMATCH"
        return dict(coordinate=coordinate, url=url, packaged_sha256=packaged, central_sha256=reference, status=state)
    except OSError as error:
        return dict(coordinate=coordinate, url=url, packaged_sha256=packaged, status="UNVERIFIED", error=str(error))


def main():
    jar, licenses, output = map(Path, sys.argv[1:])
    records = json.loads(licenses.read_text(encoding="utf-8"))
    # The Boot repackage plugin embeds its own layertools JAR, outside project dependency:tree.
    records.append({"coordinate": "org.springframework.boot:spring-boot-jarmode-layertools:3.2.5",
                    "runtime": True, "licenses": [{"name": "Apache License, Version 2.0",
                                                  "url": "https://www.apache.org/licenses/LICENSE-2.0"}]})
    by_name = {}
    for row in records:
        if row["runtime"]:
            _, artifact, version = row["coordinate"].split(":")
            by_name[f"{artifact}-{version}.jar"] = row
    members = []
    components = []
    with zipfile.ZipFile(jar) as archive:
        for item in sorted(archive.namelist()):
            if not (item.startswith("BOOT-INF/lib/") and item.endswith(".jar")):
                continue
            name = Path(item).name
            row = by_name[name]
            group, artifact, version = row["coordinate"].split(":")
            digest = sha256(archive.read(item))
            members.append((row["coordinate"], name, digest))
            component = {"type": "library", "group": group, "name": artifact, "version": version,
                         "purl": f"pkg:maven/{group}/{artifact}@{version}",
                         "hashes": [{"alg": "SHA-256", "content": digest}]}
            if row["licenses"]:
                component["licenses"] = [{"license": license} for license in row["licenses"]]
            components.append(component)
    with concurrent.futures.ThreadPoolExecutor(max_workers=6) as pool:
        provenance = list(pool.map(verify, members))
    sbom = {"bomFormat": "CycloneDX", "specVersion": "1.5", "version": 1,
            "metadata": {"component": {"type": "application", "name": "lab-backend",
                                       "group": "com.oaknowledgelab", "version": "0.1.0",
                                       "hashes": [{"alg": "SHA-256", "content": sha256(jar.read_bytes())}]}},
            "components": components}
    (output / "backend-packaged-sbom.cdx.json").write_text(json.dumps(sbom, indent=2) + "\n", encoding="utf-8")
    (output / "runtime-jar-provenance.json").write_text(json.dumps(provenance, indent=2) + "\n", encoding="utf-8")
    match_count = sum(row["status"] == "MATCH" for row in provenance)
    print(f"Packaged jars: {len(members)}. SHA-256 matched Maven Central: {match_count}.")
    if match_count != len(members):
        for row in provenance:
            if row["status"] != "MATCH":
                print(row["coordinate"], row["status"], row.get("error", ""))
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
