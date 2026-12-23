#!/usr/bin/env python3
"""Fails if a published POM or Gradle module file has a dependency without a version.

Usage: check-published-versions.py <dir> [<dir> ...]
Each <dir> is a version directory in a Maven repository, e.g.
~/.m2/repository/dev/rahulghag/buildlogic/sample/feature-greeting/0.1.0-SNAPSHOT
"""
import glob
import json
import os
import sys
import xml.etree.ElementTree as ET

NS = {"m": "http://maven.apache.org/POM/4.0.0"}


def pom_problems(path):
    root = ET.parse(path).getroot()
    for dep in root.findall("m:dependencies/m:dependency", NS):
        if dep.find("m:version", NS) is None:
            coords = f"{dep.findtext('m:groupId', namespaces=NS)}:{dep.findtext('m:artifactId', namespaces=NS)}"
            yield f"{os.path.basename(path)}: {coords} has no version"


def module_problems(path):
    with open(path) as f:
        module = json.load(f)
    for variant in module.get("variants", []):
        for dep in variant.get("dependencies", []):
            if not dep.get("version"):
                yield f"{os.path.basename(path)} [{variant['name']}]: {dep['group']}:{dep['module']} has no version"


def main(dirs):
    if not dirs:
        sys.exit(__doc__)
    problems = []
    for d in dirs:
        poms = glob.glob(os.path.join(d, "*.pom"))
        modules = glob.glob(os.path.join(d, "*.module"))
        if not poms or not modules:
            problems.append(f"{d}: expected a .pom and a .module file")
        for p in poms:
            problems.extend(pom_problems(p))
        for m in modules:
            problems.extend(module_problems(m))
    for p in problems:
        print(p, file=sys.stderr)
    sys.exit(1 if problems else 0)


if __name__ == "__main__":
    main(sys.argv[1:])
