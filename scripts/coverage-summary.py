#!/usr/bin/env python3
"""Turn Kover's XML report into a short Markdown table for a PR comment.

Usage: coverage-summary.py <kover-report.xml> <min-line-percent>
"""
import sys
import xml.etree.ElementTree as ET


def percent(counter):
    covered = int(counter.get("covered"))
    total = covered + int(counter.get("missed"))
    return (100.0 * covered / total if total else 100.0), covered, total


def main(report_path, min_lines):
    root = ET.parse(report_path).getroot()
    totals = {c.get("type"): percent(c) for c in root.findall("counter")}
    line_pct = totals["LINE"][0]
    status = "✅" if line_pct >= min_lines else "❌"

    rows = []
    for package in sorted(root.findall("package"), key=lambda p: p.get("name")):
        line = next((c for c in package.findall("counter") if c.get("type") == "LINE"), None)
        if line is None:
            continue
        pct, covered, total = percent(line)
        rows.append(f"| `{package.get('name').replace('/', '.')}` | {pct:.1f}% | {covered}/{total} |")

    print(f"### {status} Unit test coverage: {line_pct:.1f}% lines (minimum {min_lines}%)")
    print()
    print(f"Branches: {totals['BRANCH'][0]:.1f}% · Methods: {totals['METHOD'][0]:.1f}%")
    print()
    print("| Package | Lines | Covered |")
    print("|---|---:|---:|")
    print("\n".join(rows))
    print()
    print("<sub>Composables, previews and Activities are excluded — they're covered by UI/screenshot tests.</sub>")


if __name__ == "__main__":
    main(sys.argv[1], int(sys.argv[2]))
