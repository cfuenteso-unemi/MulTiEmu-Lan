# -*- coding: utf-8 -*-
# prueba_ytdlp_pot.py - Etapa 5a: yt-dlp + PO Token sobre un video publico (no modifica el proyecto)
import importlib.metadata as md
import json
import os
import pathlib
import shutil
import subprocess
import sys
import tempfile
import time
import urllib.request

BASE = pathlib.Path(__file__).resolve().parent.parent
sys.path.insert(0, str(BASE))

VIDEO = "https://www.youtube.com/watch?v=jNQXAC9IWRw"
PUERTO = 4416
PAQUETES = ("yt-dlp", "bgutil-ytdlp-pot-provider", "yt-dlp-ejs")
COMANDO_PIP = r'.\.venv\Scripts\python.exe -m pip install -U "yt-dlp[default]" bgutil-ytdlp-pot-provider==2.0.2'
PALABRAS = ("pot", "po token", "jsc", "challenge", "player", "format", "403", "error", "warning")


def version(paquete):
    try:
        return md.version(paquete)
    except md.PackageNotFoundError:
        return None


def buscar_node():
    candidatos = [shutil.which("node"), r"C:\Program Files\nodejs\node.exe"]
    for c in candidatos:
        if c and os.path.isfile(c):
            return c
    return None


def ping():
    try:
        with urllib.request.urlopen("http://127.0.0.1:%d/ping" % PUERTO, timeout=4) as r:
            return json.loads(r.read().decode("utf-8"))
    except Exception as exc:
        return {"error": type(exc).__name__}


def analizar(salida, codigo, tam_archivo):
    lineas = salida.splitlines()
    proveedores = [l for l in lineas if "PO Token Providers" in l]
    destacadas = [l for l in lineas if any(p in l.lower() for p in PALABRAS)]
    con_bgutil = any("bgutil" in l for l in proveedores)
    ok = codigo == 0 and tam_archivo > 5000
    return {"ok": ok, "bgutil_detectado": con_bgutil, "proveedores": proveedores,
            "destacadas": destacadas, "ultimas": lineas[-25:]}


def main():
    try:
        sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    except Exception:
        pass
    from app.infra.logging_setup import enmascarar

    print("== Versiones instaladas ==")
    faltan = []
    for p in PAQUETES:
        v = version(p)
        print("  %-28s %s" % (p, v or "NO INSTALADO"))
        if not v:
            faltan.append(p)
    if faltan:
        print("\nFaltan paquetes. Instala (con el venv activo) y vuelve a ejecutar:")
        print("  " + COMANDO_PIP)
        return 2
    node = buscar_node()
    print("  node: %s" % (node or "NO ENCONTRADO"))
    if not node:
        print("No se encontro node.exe; yt-dlp lo necesita para resolver los retos JS.")
        return 2

    from app.streaming import pot_server
    print("\n== Servidor PO Token ==")
    inicio = time.time()
    try:
        ok_srv = pot_server.iniciar_servidor()
    except Exception as exc:
        print("No se pudo iniciar el servidor:", type(exc).__name__, enmascarar(str(exc)))
        return 3
    print("  iniciar_servidor ->", ok_srv, "(%.1f s)" % (time.time() - inicio))
    print("  /ping ->", ping())
    if not ok_srv:
        return 3

    resultado = None
    try:
        with tempfile.TemporaryDirectory(prefix="ytm_prueba_") as tmp:
            cmd = [sys.executable, "-m", "yt_dlp", "-v", "--ignore-config", "--no-playlist",
                   "--js-runtimes", "node:" + node, "-f", "bestaudio/best",
                   "-o", os.path.join(tmp, "%(id)s.%(ext)s"), VIDEO]
            print("\n== Ejecutando yt-dlp (video publico, sin cuenta) ==")
            t0 = time.time()
            entorno = dict(os.environ, NO_COLOR="1", PYTHONIOENCODING="utf-8")
            p = subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8",
                               errors="replace", env=entorno, timeout=240)
            seg = time.time() - t0
            archivos = [f for f in os.listdir(tmp) if not f.endswith(".part")]
            tam = max([os.path.getsize(os.path.join(tmp, f)) for f in archivos] or [0])
            salida = enmascarar((p.stdout or "") + "\n" + (p.stderr or ""))
            resultado = analizar(salida, p.returncode, tam)
            resultado.update(segundos=seg, codigo=p.returncode, bytes=tam, archivos=archivos)
            log = BASE / "data" / "logs" / "prueba_ytdlp_pot.log"
            log.parent.mkdir(parents=True, exist_ok=True)
            log.write_text(salida, encoding="utf-8")
    except subprocess.TimeoutExpired:
        print("yt-dlp supero los 240 s (posible bloqueo).")
        return 4
    finally:
        try:
            pot_server.detener_servidor()
        except Exception as exc:
            print("Aviso al detener el servidor:", type(exc).__name__)

    print("  codigo de salida: %s | tiempo: %.1f s | audio descargado: %s bytes %s" % (
        resultado["codigo"], resultado["segundos"], resultado["bytes"], resultado["archivos"]))
    print("  proveedor bgutil detectado por yt-dlp:", resultado["bgutil_detectado"])
    for l in resultado["proveedores"]:
        print("   ", l)
    print("\n== Lineas relevantes (secretos truncados) ==")
    for l in resultado["destacadas"][:60]:
        print("  ", l[:300])
    if not resultado["ok"]:
        print("\n== Ultimas lineas ==")
        for l in resultado["ultimas"]:
            print("  ", l[:300])
    print("\nRESULTADO:", "OK" if resultado["ok"] else "FALLO")
    print("Registro completo (enmascarado): data\\logs\\prueba_ytdlp_pot.log")
    return 0 if resultado["ok"] else 1


if __name__ == "__main__":
    sys.exit(main())
