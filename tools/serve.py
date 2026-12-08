"""Serveur de recette avec anti-cache et requetes Range.

Python `http.server` n'envoie que `Last-Modified`. Sans `Cache-Control`, Chrome
applique un cache HEURISTIQUE (environ 10 % de l'age du fichier) et ressert
l'ancienne page sans revalider : on croit que rien n'a change alors que le
fichier est a jour. Ce serveur envoie `no-store` sur tout.

Il gere aussi `Range` : `SimpleHTTPRequestHandler` l'ignore et renvoie toujours
200. Un `<audio>` a alors une barre de progression non deplacable, et certains
navigateurs refusent de calculer la duree d'un MP3 sans en-tete Xing (ils
téléchargent par morceaux). On repond 206 avec `Content-Range`.

Usage : python3 tools/serve.py [port]   (defaut 12000, sert /workspace/dl/pub)
"""
import http.server
import os
import re
import socketserver
import sys

RANGE_RE = re.compile(r"bytes=(\d*)-(\d*)")

# Types que Python ne connait pas (-> application/octet-stream, donc telechargement
# force au lieu d'affichage). On les sert en texte pour qu'ils s'AFFICHENT ; le lien
# `?download` les telecharge quand meme.
TEXT_EXTS = {
    ".jsx": "text/plain", ".tsx": "text/plain", ".js": "text/plain",
    ".ts": "text/plain", ".kt": "text/plain", ".kts": "text/plain",
    ".cpp": "text/plain", ".h": "text/plain", ".hpp": "text/plain",
    ".py": "text/plain", ".sh": "text/plain", ".md": "text/markdown",
    ".json": "application/json", ".xml": "text/xml", ".yml": "text/plain",
    ".yaml": "text/plain", ".toml": "text/plain", ".gradle": "text/plain",
}


def with_charset(ctype: str) -> str:
    """Ajoute charset=utf-8 aux types texte.

    Sans charset, le navigateur devine latin-1 pour `text/markdown` et affiche
    les accents en mojibake (Â, Ã©). Les binaires (image/*, audio/*) ne sont pas
    touches.
    """
    if ctype.startswith("text/") and "charset" not in ctype:
        return ctype + "; charset=utf-8"
    if ctype in ("application/json", "application/javascript"):
        return ctype + "; charset=utf-8"
    return ctype


class NoCache(http.server.SimpleHTTPRequestHandler):
    def guess_type(self, path):
        ext = os.path.splitext(path)[1].lower()
        if ext in TEXT_EXTS:
            return with_charset(TEXT_EXTS[ext])
        return with_charset(super().guess_type(path))

    def end_headers(self):
        self.send_header("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0")
        self.send_header("Pragma", "no-cache")
        self.send_header("Expires", "0")
        self.send_header("Accept-Ranges", "bytes")
        # ?download -> propose le fichier en telechargement (Content-Disposition).
        if "download" in self.path:
            base = os.path.basename(self.path.split("?", 1)[0].split("#", 1)[0])
            if base:
                self.send_header("Content-Disposition", f'attachment; filename="{base}"')
        super().end_headers()

    def log_message(self, *args):
        pass

    def send_head(self):
        rng = self.headers.get("Range")
        if not rng:
            return super().send_head()
        m = RANGE_RE.fullmatch(rng.strip())
        path = self.translate_path(self.path)
        if not m or not os.path.isfile(path):
            return super().send_head()
        size = os.path.getsize(path)
        start_s, end_s = m.group(1), m.group(2)
        start = int(start_s) if start_s else 0
        end = int(end_s) if end_s else size - 1
        if start >= size:
            self.send_error(416, "Requested Range Not Satisfiable")
            return None
        end = min(end, size - 1)
        f = open(path, "rb")
        f.seek(start)
        self.send_response(206)
        ctype = self.guess_type(path)
        self.send_header("Content-Type", ctype)
        self.send_header("Content-Range", f"bytes {start}-{end}/{size}")
        self.send_header("Content-Length", str(end - start + 1))
        self.end_headers()
        return f


if __name__ == "__main__":
    port = int(sys.argv[1]) if len(sys.argv) > 1 else 12000
    root = "/workspace/dl/pub"
    os.chdir(root if os.path.isdir(root) else os.getcwd())
    socketserver.TCPServer.allow_reuse_address = True
    socketserver.ThreadingTCPServer.allow_reuse_address = True
    with socketserver.ThreadingTCPServer(("0.0.0.0", port), NoCache) as httpd:
        httpd.daemon_threads = True
        print(f"serve {os.getcwd()} on {port} (no-store)")
        httpd.serve_forever()
