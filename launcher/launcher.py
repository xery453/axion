"""
Project launcher: installs Minecraft + Fabric + Fabric API, updates the client jar, and launches the game.

Run:      pip install -r requirements.txt && python launcher.py
Build exe: pip install pyinstaller && pyinstaller --onefile --noconsole launcher.py
"""
import hashlib
import json
import os
import shutil
import subprocess
import sys
import threading
import urllib.parse
import urllib.request
import uuid
import tkinter as tk
from tkinter import messagebox, ttk

import minecraft_launcher_lib as mll

# ---------------- settings you will want to change ----------------
NAME = "Axion"                 # must match ClientMod.NAME
MC_VERSION = "26.3"
# JSON like {"version": "1.0.0", "url": "https://.../client.jar", "sha256": "..."}
# Leave empty to use a local client.jar lying next to the launcher instead.
CLIENT_MANIFEST_URL = ""
CLIENT_JAR_NAME = "axion-client.jar"
# -------------------------------------------------------------------

BASE = os.getenv("APPDATA") or os.path.expanduser("~/.local/share")
ROOT = os.path.join(BASE, "." + NAME.lower())
MODS = os.path.join(ROOT, "mods")
CFG_FILE = os.path.join(ROOT, "launcher.json")
HERE = os.path.dirname(os.path.abspath(sys.argv[0]))
UA = {"User-Agent": f"{NAME}-Launcher/1.0"}


def load_cfg():
    try:
        with open(CFG_FILE, encoding="utf-8") as f:
            return json.load(f)
    except (OSError, ValueError):
        return {"nick": "Player", "ram": 4}


def save_cfg(cfg):
    os.makedirs(ROOT, exist_ok=True)
    with open(CFG_FILE, "w", encoding="utf-8") as f:
        json.dump(cfg, f, indent=2)


def http_json(url):
    with urllib.request.urlopen(urllib.request.Request(url, headers=UA), timeout=30) as r:
        return json.load(r)


def download(url, dest):
    req = urllib.request.Request(url, headers=UA)
    with urllib.request.urlopen(req, timeout=60) as r, open(dest, "wb") as f:
        shutil.copyfileobj(r, f)


def sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def fabric_version_id():
    for v in mll.utils.get_installed_versions(ROOT):
        if v["id"].startswith("fabric-loader") and v["id"].endswith(MC_VERSION):
            return v["id"]
    return None


def ensure_fabric_api(status):
    """Downloads Fabric API for MC_VERSION from Modrinth (the client needs it)."""
    os.makedirs(MODS, exist_ok=True)
    if any(n.startswith("fabric-api") for n in os.listdir(MODS)):
        return
    status("Downloading Fabric API...")
    q = urllib.parse.urlencode({"game_versions": json.dumps([MC_VERSION]), "loaders": json.dumps(["fabric"])})
    versions = http_json(f"https://api.modrinth.com/v2/project/fabric-api/version?{q}")
    if not versions:
        raise RuntimeError(f"Fabric API for {MC_VERSION} not found on Modrinth")
    f = next((x for x in versions[0]["files"] if x.get("primary")), versions[0]["files"][0])
    download(f["url"], os.path.join(MODS, f["filename"]))


def update_client(status):
    os.makedirs(MODS, exist_ok=True)
    dest = os.path.join(MODS, CLIENT_JAR_NAME)
    if CLIENT_MANIFEST_URL:
        status("Checking client update...")
        m = http_json(CLIENT_MANIFEST_URL)
        if os.path.exists(dest) and sha256(dest) == m["sha256"].lower():
            return
        status("Downloading client...")
        download(m["url"], dest)
        if sha256(dest) != m["sha256"].lower():
            os.remove(dest)
            raise RuntimeError("Client jar hash mismatch")
    else:
        local = os.path.join(HERE, "client.jar")
        if not os.path.exists(local):
            raise RuntimeError("Set CLIENT_MANIFEST_URL or put client.jar next to the launcher")
        shutil.copyfile(local, dest)


def offline_uuid(nick):
    return str(uuid.UUID(bytes=hashlib.md5(("OfflinePlayer:" + nick).encode()).digest(), version=3))


def prepare_and_launch(cfg, status, progress):
    state = {"max": 1}
    cb = {
        "setStatus": lambda s: status(s),
        "setMax": lambda m: state.update(max=max(1, m)),
        "setProgress": lambda p: progress(p * 100 // state["max"]),
    }
    os.makedirs(ROOT, exist_ok=True)

    status(f"Installing Minecraft {MC_VERSION}...")
    mll.install.install_minecraft_version(MC_VERSION, ROOT, callback=cb)

    vid = fabric_version_id()
    if vid is None:
        status("Installing Fabric...")
        mll.fabric.install_fabric(MC_VERSION, ROOT, callback=cb)
        vid = fabric_version_id()
    if vid is None:
        raise RuntimeError("Fabric install failed")

    ensure_fabric_api(status)
    update_client(status)

    options = {
        "username": cfg["nick"],
        "uuid": offline_uuid(cfg["nick"]),
        "token": "0",
        "launcherName": NAME,
        "launcherVersion": "1.0",
        "jvmArguments": [f"-Xmx{cfg['ram']}G", f"-Xms{min(2, cfg['ram'])}G"],
    }
    # Use Mojang's bundled Java when possible (26.x needs a new Java); fall back to system java.
    try:
        info = mll.runtime.get_version_runtime_information(vid, ROOT)
        if info:
            mll.runtime.install_jvm_runtime(info["name"], ROOT, callback=cb)
            exe = mll.runtime.get_executable_path(info["name"], ROOT)
            if exe:
                options["executablePath"] = exe
    except Exception as e:  # noqa: BLE001
        print("Bundled Java not used:", e)

    status("Launching...")
    cmd = mll.command.get_minecraft_command(vid, ROOT, options)
    subprocess.Popen(cmd, cwd=ROOT)


class App(tk.Tk):
    def __init__(self):
        super().__init__()
        self.title(f"{NAME} Launcher")
        self.resizable(False, False)
        self.cfg = load_cfg()

        pad = {"padx": 12, "pady": 6}
        ttk.Label(self, text=f"{NAME}  |  Minecraft {MC_VERSION}", font=("Segoe UI", 14, "bold")).grid(
            row=0, column=0, columnspan=2, **pad)

        ttk.Label(self, text="Nickname").grid(row=1, column=0, sticky="w", **pad)
        self.nick = tk.StringVar(value=self.cfg["nick"])
        ttk.Entry(self, textvariable=self.nick, width=22).grid(row=1, column=1, **pad)

        ttk.Label(self, text="RAM (GB)").grid(row=2, column=0, sticky="w", **pad)
        self.ram = tk.IntVar(value=self.cfg["ram"])
        ttk.Spinbox(self, from_=1, to=32, textvariable=self.ram, width=6).grid(row=2, column=1, sticky="w", **pad)

        self.bar = ttk.Progressbar(self, length=260, maximum=100)
        self.bar.grid(row=3, column=0, columnspan=2, **pad)
        self.info = ttk.Label(self, text="Ready")
        self.info.grid(row=4, column=0, columnspan=2)
        self.play = ttk.Button(self, text="PLAY", command=self.on_play)
        self.play.grid(row=5, column=0, columnspan=2, **pad)

    def set_status(self, s):
        self.after(0, lambda: self.info.config(text=s))

    def set_progress(self, p):
        self.after(0, lambda: self.bar.config(value=p))

    def on_play(self):
        nick = self.nick.get().strip()
        if not (3 <= len(nick) <= 16) or not all(c.isalnum() or c == "_" for c in nick):
            messagebox.showerror(NAME, "Nickname: 3-16 characters, letters/digits/_")
            return
        self.cfg = {"nick": nick, "ram": int(self.ram.get())}
        save_cfg(self.cfg)
        self.play.config(state="disabled")
        threading.Thread(target=self.worker, daemon=True).start()

    def worker(self):
        try:
            prepare_and_launch(self.cfg, self.set_status, self.set_progress)
            self.after(2000, self.destroy)
        except Exception as e:  # noqa: BLE001
            self.after(0, lambda: messagebox.showerror(NAME, str(e)))
            self.after(0, lambda: self.play.config(state="normal"))
            self.set_status("Error")


if __name__ == "__main__":
    App().mainloop()
