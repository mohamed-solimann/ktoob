#!/usr/bin/env python3
"""Patch the dashboard HTML module inside the ktoob worker and redeploy it safely.

The worker is a module script with two parts: worker.js and the dashboard HTML.
Only the HTML part is replaced. The metadata carries the KV binding and the
compatibility date; the six secrets are deliberately not sent, and a test on a
throwaway script proved Cloudflare keeps them across such a deploy.
"""
import json, os, re, subprocess, sys, urllib.request, urllib.error

A = "1e0eb047c0a069f279f6535ccd8b5204"
S = "ktoob"
BASE = "https://api.cloudflare.com/client/v4/accounts/%s/workers/scripts/%s" % (A, S)
WORK = "/workspace/ktoob/dashboard/work"
HERE = "/workspace/ktoob/dashboard"
KV_NS = "2274a14e32c94594810ad735bb57e73f"
COMPAT = "2024-11-06"

tok = open("/home/sandbox/.vault/cloudflare-api-token-677521/password").read().strip()

def api(url, data=None, method=None, ctype=None):
    req = urllib.request.Request(url, data=data, method=method or ("GET" if data is None else "PUT"))
    req.add_header("Authorization", "Bearer " + tok)
    if ctype: req.add_header("Content-Type", ctype)
    try:
        with urllib.request.urlopen(req, timeout=180) as r: return r.status, r.headers, r.read()
    except urllib.error.HTTPError as e: return e.code, e.headers, e.read()

def parts_of(body, boundary):
    out = []
    for chunk in body.split(b"--" + boundary):
        chunk = chunk.strip(b"\r\n")
        if not chunk or chunk == b"--": continue
        head, sep, payload = chunk.partition(b"\r\n\r\n")
        if sep: out.append([head, payload])
    return out

st, hdr, body = api(BASE)
print("GET", st, len(body))
if st != 200: raise SystemExit("fetch failed")
m = re.search(r"boundary=([^\s;\"]+)", hdr.get("Content-Type", ""))
boundary = m.group(1).strip('"').encode()
parts = parts_of(body, boundary)
open(os.path.join(WORK, "original.multipart"), "wb").write(body)

html_part = None; js_part = None
for p in parts:
    nm = re.search(rb'name="([^"]*)"', p[0]).group(1).decode()
    print("part", nm, len(p[1]))
    if nm.endswith("-dashboard.html"): html_part = p
    elif nm.endswith("worker.js"): js_part = p
if not html_part or not js_part: raise SystemExit("unexpected parts — stop")

open(os.path.join(WORK, "dashboard.html"), "wb").write(html_part[1])
dst = os.path.join(WORK, "dashboard.patched.html")
r = subprocess.run([sys.executable, os.path.join(HERE, "patch_worker.py"),
                    os.path.join(WORK, "dashboard.html"), dst], capture_output=True, text=True)
print(r.stdout.strip())
if r.returncode: print(r.stderr.strip()); raise SystemExit("patch refused")
patched = open(dst, "rb").read()
print("html %d -> %d bytes" % (len(html_part[1]), len(patched)))
for marker in (b"f-card-btn", b"pickCardImage", "كروت الرئيسية".encode()):
    print("  has", marker.decode(), marker in patched)

meta = {"main_module": "worker.js", "compatibility_date": COMPAT, "compatibility_flags": [],
        "usage_model": "standard",
        "bindings": [{"type": "kv_namespace", "name": "KV", "namespace_id": KV_NS}]}
bnd = b"----ktoob" + os.urandom(8).hex().encode()
out = b"--" + bnd + b'\r\nContent-Disposition: form-data; name="metadata"\r\nContent-Type: application/json\r\n\r\n' + json.dumps(meta).encode() + b"\r\n"
html_name = re.search(rb'name="([^"]*)"', html_part[0]).group(1).decode()
js_name = re.search(rb'name="([^"]*)"', js_part[0]).group(1).decode()

def header(name, ctype=None):
    base = name.rsplit("/", 1)[-1]
    h = 'Content-Disposition: form-data; name="%s"; filename="%s"\r\n' % (name, base)
    if ctype:
        h += 'Content-Type: %s' % ctype
    return h.encode()

out += b"--" + bnd + b"\r\n" + header(html_name, "text/plain") + b"\r\n\r\n" + patched + b"\r\n"
out += b"--" + bnd + b"\r\n" + header(js_name, "application/javascript+module") + b"\r\n\r\n" + js_part[1] + b"\r\n"
out += b"--" + bnd + b"--\r\n"
open(os.path.join(WORK, "new.multipart"), "wb").write(out)

if "--dry-run" in sys.argv:
    print("dry run: not sending"); raise SystemExit(0)

st, hdr, body = api(BASE, data=out, method="PUT",
                    ctype="multipart/form-data; boundary=" + bnd.decode())
print("PUT", st, body[:300].decode("utf-8", "replace"))
if st != 200: raise SystemExit("deploy failed — original.multipart has the old body")

with urllib.request.urlopen("https://ktoob.mohamed-solimann01.workers.dev/", timeout=60) as r:
    page = r.read().decode("utf-8", "replace")
print("dashboard ok:", "f-card-btn" in page, "| new label:", "كروت الرئيسية" in page, "| old label gone:", "ملخص الأسبوع" not in page)
with urllib.request.urlopen("https://ktoob.mohamed-solimann01.workers.dev/api/library", timeout=60) as r:
    lib = json.loads(r.read().decode("utf-8"))
print("library ok: books=%d version=%s" % (len(lib.get("books", [])), lib.get("version")))
