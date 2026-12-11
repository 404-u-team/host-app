"""Tiny FigCraft MCP helper (headless) for Pearlside mockups."""
import itertools, json, os, re, shutil, subprocess

FIGCRAFT = os.environ.get("FIGCRAFT_CLI") or shutil.which("figcraft-cli") or "/home/box/.local/bin/figcraft-cli"

class FC:
    def __init__(self, root):
        self.p = subprocess.Popen(
            [FIGCRAFT, "mcp", "--automation-write-root", root, "--automation-read-root", root],
            stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True, bufsize=1)
        self.n = itertools.count(1)
        self.rpc("initialize", {"protocolVersion": "2024-11-05", "capabilities": {}, "clientInfo": {"name": "pearlside", "version": "1"}})
        self.p.stdin.write(json.dumps({"jsonrpc": "2.0", "method": "notifications/initialized"}) + "\n"); self.p.stdin.flush()
    def rpc(self, method, params):
        i = next(self.n)
        self.p.stdin.write(json.dumps({"jsonrpc": "2.0", "id": i, "method": method, "params": params}) + "\n"); self.p.stdin.flush()
        while True:
            line = self.p.stdout.readline()
            if not line:
                raise RuntimeError("mcp closed: " + self.p.stderr.read()[-2000:])
            m = json.loads(line)
            if m.get("id") == i:
                if "error" in m: raise RuntimeError(json.dumps(m["error"])[:1000])
                return m["result"]
    def cmd(self, command, params=None):
        r = self.rpc("tools/call", {"name": "run_command", "arguments": {"command": command, "params": params or {}}})
        txt = "".join(c.get("text", "") for c in r.get("content", []) if c.get("type") == "text")
        if r.get("isError"): raise RuntimeError(f"{command} {json.dumps(params)[:300]} -> {txt[:600]}")
        try: return json.loads(txt)
        except Exception: return txt
    def close(self):
        try: self.p.stdin.close(); self.p.terminate()
        except Exception: pass

def nid(r):
    if isinstance(r, dict) and "id" in r: return r["id"]
    raise RuntimeError("no id: " + str(r)[:300])

def scale_path(d, k, ox=0.0, oy=0.0):
    """Scale absolute SVG path (M L C Q H V Z, no arcs) from 24-box by k."""
    out = []; toks = re.findall(r"[MLCQHVZmlcqhvz]|-?\d*\.?\d+", d)
    cmd = None; idx = 0
    for t in toks:
        if t.isalpha():
            cmd = t; idx = 0; out.append(t); continue
        v = float(t)
        if cmd in "Hh": v = v * k + ox
        elif cmd in "Vv": v = v * k + oy
        else: v = v * k + (ox if idx % 2 == 0 else oy)
        idx += 1
        out.append(f"{v:.2f}")
    return " ".join(out)
