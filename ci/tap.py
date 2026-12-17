#!/usr/bin/env python3
"""Tiny adb/uiautomator helper: dump the UI tree, tap a node by text/desc, report IME state."""
import re, subprocess, sys, xml.etree.ElementTree as ET


def sh(*args, **kw):
    return subprocess.run(["adb", *args], capture_output=True, text=True, **kw)


def tree():
    sh("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    out = sh("exec-out", "cat", "/sdcard/ui.xml").stdout
    start = out.find("<?xml")
    if start > 0:
        out = out[start:]
    return ET.fromstring(out)


def center(bounds):
    m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds or "")
    if not m:
        return None
    x1, y1, x2, y2 = map(int, m.groups())
    return (x1 + x2) // 2, (y1 + y2) // 2


def show(root, limit=40):
    for n in root.iter("node"):
        t = (n.get("text") or "").strip()
        d = (n.get("content-desc") or "").strip()
        if not t and not d:
            continue
        c = center(n.get("bounds"))
        print(f"{n.get('class')} {c} text={t[:60]!r} desc={d[:60]!r} clickable={n.get('clickable')} focusable={n.get('focusable')} focused={n.get('focused')}")
        limit -= 1
        if limit <= 0:
            return


def main():
    cmd = sys.argv[1]
    if cmd == "dump":
        show(tree())
        return
    if cmd == "tap":
        needle = sys.argv[2]
        idx = int(sys.argv[3]) if len(sys.argv) > 3 else 0
        root = tree()
        hits = [n for n in root.iter("node")
                if needle in (n.get("text") or "") or needle in (n.get("content-desc") or "")]
        if not hits:
            print(f"NO NODE MATCHING {needle!r}")
            sys.exit(2)
        node = hits[min(idx, len(hits) - 1)]
        c = center(node.get("bounds"))
        print(f"tapping {needle!r} idx={idx}/{len(hits)} at {c} text={(node.get('text') or '')[:40]!r} desc={(node.get('content-desc') or '')[:40]!r}")
        sh("shell", "input", "tap", str(c[0]), str(c[1]))
        return
    if cmd == "tapxy":
        sh("shell", "input", "tap", sys.argv[2], sys.argv[3])
        return
    if cmd == "scroll":
        needle = sys.argv[2]
        tries = int(sys.argv[3]) if len(sys.argv) > 3 else 6
        for i in range(tries):
            root = tree()
            hits = [n for n in root.iter("node")
                    if needle in (n.get("text") or "") or needle in (n.get("content-desc") or "")]
            if hits:
                c = center(hits[0].get("bounds"))
                print(f"found {needle!r} after {i} scrolls at {c}")
                sh("shell", "input", "tap", str(c[0]), str(c[1]))
                return
            print(f"scroll {i}: {needle!r} not visible")
            sh("shell", "input", "swipe", "160", "520", "160", "240", "250")
            import time; time.sleep(1)
        print(f"NOT FOUND {needle!r} after {tries} scrolls")
        sys.exit(3)
    if cmd == "focus":
        root = tree()
        for n in root.iter("node"):
            if n.get("focused") == "true":
                print("FOCUSED NODE", n.get("class"), (n.get("text") or "")[:60], n.get("bounds"))
        return
    raise SystemExit(f"unknown command {cmd}")


if __name__ == "__main__":
    main()
