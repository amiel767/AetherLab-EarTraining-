#!/usr/bin/env python3
"""Recherche profonde, sans API payante, sans rien renvoyer dans la conversation.

Decouverte multi-sources (StackExchange, GitHub, arXiv, Wikipedia) + crawl de
liens et de sitemaps, puis notation des pages contre la requete, extraits cibles,
et tout ecrit sur disque. La sortie terminal est bornee a 10 lignes : le texte
des pages ne doit jamais entrer dans le contexte de l'agent.

    python3 tools/research.py "android audio low latency"
    python3 tools/research.py "drone loop modulation" --seeds https://x/doc --depth 2
    python3 tools/research.py "hooks openhands" --sitemap https://docs.openhands.dev/sitemap.xml
    python3 tools/research.py --show              # carte du dernier run
    python3 tools/research.py --grep "denormal"   # extraits contenant le motif

Fichiers produits dans .cache/research/<slug>/ :
    index.md      une ligne par page notee (c'est la carte a lire)
    snippets.md   extraits cibles (~300 car.) pour la requete
    pages.jsonl   texte complet, une page par ligne (ne pas l'afficher)
    meta.json     sources, comptes, duree
"""
import argparse
import gzip
import hashlib
import json
import os
import re
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from html.parser import HTMLParser

# UA descriptif : Wikimedia renvoie 429 sur un UA de navigateur usurpe et 200 sur
# un UA qui identifie l'outil. Les autres sources acceptent les deux.
UA = ("EarTrainingResearch/1.0 (https://github.com/amiel767/AetherLab-EarTraining-; "
      "research tool; contact: repo issues)")
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CACHE = os.path.join(ROOT, ".cache", "research")
SKIP_TAGS = {"script", "style", "nav", "header", "footer", "aside", "svg", "noscript", "form", "iframe"}
BLOCK = {"p", "div", "section", "article", "li", "tr", "h1", "h2", "h3", "h4", "h5", "h6",
         "pre", "blockquote", "td", "br", "dd", "dt"}
SKIP_EXT = (".png", ".jpg", ".jpeg", ".gif", ".webp", ".svg", ".zip", ".apk", ".mp3", ".mp4",
            ".pdf", ".css", ".js", ".ico", ".woff", ".woff2", ".gz", ".tgz")
STOP = set("""the a an and or of to in for on with without from by is are be this that these those it
its as at into your you we our they them use used using when where what which who how why do does not
no can may must should will would could than then there here all any each more most other some such
only own same so too very just also but if because while about after before again le la les un une des
du de et ou en dans pour par sur avec sans sous est sont etre ce cette ces qui que quoi dont comment
pourquoi pas ne plus moins tres tout tous meme aussi mais si car donc alors apres avant encore deja""".split())


# ---------------------------------------------------------------- reseau
def cache_file(url):
    return os.path.join(CACHE, "_pages", hashlib.sha1(url.encode()).hexdigest() + ".bin")


def get(url, delay=0.0, headers=None, cache=True):
    p = cache_file(url)
    if cache and os.path.exists(p):
        return open(p, "rb").read()
    if delay:
        time.sleep(delay)
    h = {"User-Agent": UA, "Accept-Encoding": "gzip"}
    h.update(headers or {})
    req = urllib.request.Request(url, headers=h)
    with urllib.request.urlopen(req, timeout=35) as r:
        data = r.read()
        if r.headers.get("Content-Encoding") == "gzip":
            data = gzip.decompress(data)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    open(p, "wb").write(data)
    return data


def get_json(url, headers=None):
    return json.loads(get(url, headers=headers).decode("utf-8", "ignore"))


# ---------------------------------------------------------------- extraction
class TextExtractor(HTMLParser):
    def __init__(self):
        super().__init__(convert_charrefs=True)
        self.skip = 0
        self.title = ""
        self.in_title = False
        self.parts = []
        self.links = []

    def handle_starttag(self, tag, attrs):
        a = dict(attrs)
        if tag == "title":
            self.in_title = True
        if tag in SKIP_TAGS:
            self.skip += 1
        if tag == "a" and a.get("href"):
            self.links.append(a["href"])
        if tag in BLOCK:
            self.parts.append("\n")

    def handle_endtag(self, tag):
        if tag == "title":
            self.in_title = False
        if tag in SKIP_TAGS and self.skip:
            self.skip -= 1
        if tag in BLOCK:
            self.parts.append("\n")

    def handle_data(self, data):
        if self.in_title:
            self.title += data
        if self.skip:
            return
        s = data.strip()
        if s:
            self.parts.append(s + " ")


def extract(raw, url):
    ex = TextExtractor()
    try:
        ex.feed(raw.decode("utf-8", "ignore"))
    except Exception:
        pass
    text = re.sub(r"[ \t]+", " ", "".join(ex.parts))
    text = re.sub(r"\n\s*\n\s*\n+", "\n\n", text).strip()
    links = []
    for h in ex.links:
        if h.startswith(("mailto:", "javascript:", "#")):
            continue
        u = urllib.parse.urljoin(url, h).split("#")[0]
        if urllib.parse.urlparse(u).scheme in ("http", "https") and not u.lower().endswith(SKIP_EXT):
            links.append(u)
    return (ex.title.strip() or url), text, links


# ------------------------------------------------- lire n'importe ou
FORUMS = ["discuss.kotlinlang.org", "discuss.gradle.org", "discuss.python.org"]


def src_forum(q, limit=8):
    """Forums Discourse : /search.json est public et sans cle."""
    urls = []
    for host in FORUMS:
        try:
            d = get_json(f"https://{host}/search.json?q={urllib.parse.quote(q)}")
        except Exception:
            continue
        for tp in d.get("topics", [])[:3]:
            if tp.get("slug") and tp.get("id"):
                urls.append(f"https://{host}/t/{tp['slug']}/{tp['id']}")
    return urls[:limit], f"forum {len(urls[:limit])}"


def read_url(url, limit=8000):
    """Lit une page ou un PDF et ecrit le texte sur disque."""
    data = get(url)
    if data[:4] == b"%PDF":
        import io
        from pypdf import PdfReader
        text = "\n".join((p.extract_text() or "") for p in PdfReader(io.BytesIO(data)).pages)
        title = url
    else:
        title, text, _ = extract(data, url)
    out = os.path.join(CACHE, "read", slug(url) + ".txt")
    os.makedirs(os.path.dirname(out), exist_ok=True)
    open(out, "w", encoding="utf-8").write(text)
    print(f"{title[:90]} ({len(text)} caracteres) -> {out}")
    print(text[:limit])
    return 0


def clean_vtt(vtt):
    """YouTube sert du VTT ou du json3 selon la piste : on accepte les deux."""
    if vtt.lstrip().startswith("{") and "wireMagic" in vtt:
        try:
            d = json.loads(vtt)
            out, seen = [], set()
            for ev in d.get("events", []):
                for seg in ev.get("segs", []) or []:
                    s = (seg.get("utf8") or "").strip()
                    if s and s not in seen:
                        seen.add(s)
                        out.append(s)
            return " ".join(out)
        except Exception:
            pass
    lines, seen = [], set()
    for line in vtt.splitlines():
        if "-->" in line or line.startswith(("WEBVTT", "Kind:", "Language:")) or not line.strip():
            continue
        line = re.sub(r"<[^>]+>", "", line).strip()
        if line and line not in seen:
            seen.add(line)
            lines.append(line)
    return " ".join(lines)


def transcript(url, limit=6000):
    """Sous-titres YouTube : la video devient un document lisible et greppable."""
    import yt_dlp
    try:
        with yt_dlp.YoutubeDL({"quiet": True, "skip_download": True, "no_warnings": True}) as y:
            info = y.extract_info(url, download=False)
    except Exception as e:
        print(f"video illisible : {str(e)[:120]}", file=sys.stderr)
        return 1
    for lang in ("en", "fr", "en-US"):
        for src in (info.get("subtitles") or {}, info.get("automatic_captions") or {}):
            if lang in src and src[lang]:
                vtt = get(src[lang][0]["url"]).decode("utf-8", "ignore")
                text = clean_vtt(vtt)
                out = os.path.join(CACHE, "read", slug(url) + ".txt")
                os.makedirs(os.path.dirname(out), exist_ok=True)
                open(out, "w", encoding="utf-8").write(text)
                print(f"{info.get('title', url)[:90]} ({len(text)} caracteres) -> {out}")
                print(text[:limit])
                return 0
    print("aucun sous-titre disponible", file=sys.stderr)
    return 1


# ---------------------------------------------------------------- sources
def terms(text):
    out = set()
    for w in re.findall(r"[a-z0-9+#]{2,}", text.lower()):
        if len(w) >= 3 and w not in STOP:
            out.add(w[:-1] if w.endswith("s") and len(w) > 4 else w)
    return out


def key_query(q, n=3):
    """Les API de recherche ne savent pas trier une phrase : 3 termes suffisent."""
    ks = sorted(terms(q), key=lambda w: (-len(w), w))
    return " ".join(ks[:n]) or q


def distinct_hits(text, qterms):
    low = text.lower()
    return sum(1 for t in qterms if t in low)


def src_stackexchange(q, limit=15):
    u = ("https://api.stackexchange.com/2.3/search/advanced?order=desc&sort=relevance"
         f"&q={urllib.parse.quote(q)}&site=stackoverflow&pagesize={limit}&filter=default")
    try:
        d = get_json(u)
    except Exception as e:
        return [], f"stackexchange: {e}"
    out = [i["link"] for i in d.get("items", []) if i.get("link")]
    return out, f"stackexchange {len(out)}"


def src_github(q, limit=10):
    tok = os.environ.get("GITHUB_TOKEN", "")
    u = f"https://api.github.com/search/repositories?q={urllib.parse.quote(q)}&sort=stars&per_page={limit}"
    try:
        d = get_json(u, headers={"Authorization": "Bearer " + tok} if tok else None)
    except Exception as e:
        return [], f"github: {e}"
    out = []
    for r in d.get("items", []):
        out.append(r["html_url"])
        if r.get("homepage"):
            out.append(r["homepage"])
    return out, f"github {len(d.get('items', []))}"


def src_arxiv(q, limit=8):
    u = ("https://export.arxiv.org/api/query?search_query="
         f"all:{urllib.parse.quote(q)}&max_results={limit}")
    try:
        raw = get(u).decode("utf-8", "ignore")
    except Exception as e:
        return [], f"arxiv: {e}"
    ids = re.findall(r"<id>(http://arxiv\.org/abs/[^<]+)</id>", raw)
    return ids[:limit], f"arxiv {len(ids[:limit])}"


def src_wikipedia(q, limit=5):
    u = ("https://en.wikipedia.org/w/api.php?action=query&list=search&format=json&srlimit="
         f"{limit}&srsearch={urllib.parse.quote(q)}")
    try:
        d = get_json(u)
    except Exception as e:
        return [], f"wikipedia: {e}"
    titles = [x["title"] for x in d.get("query", {}).get("search", [])]
    return ["https://en.wikipedia.org/wiki/" + urllib.parse.quote(t.replace(" ", "_")) for t in titles], f"wikipedia {len(titles)}"


# Instances publiques : la plupart renvoient une page anti-bot (HTTP 200 + HTML),
# donc `get_json` echoue et on passe a la suivante. Pour une recherche web large,
# pointer --searx sur une instance qui expose vraiment JSON (auto-hebergee).
SEARX = os.environ.get("SEARX_URL", "").split(",") if os.environ.get("SEARX_URL") \
    else ["http://127.0.0.1:8888", "https://baresearch.org", "https://search.inetol.net"]


def src_searx(q, limit=15):
    """Recherche web large sans cle : instances SearXNG publiques qui exposent JSON.
    Reference : ihor-sokoliuk/mcp-searxng (meme protocole, sans le transport MCP)."""
    for base in SEARX:
        try:
            d = get_json(f"{base}/search?q={urllib.parse.quote(q)}&format=json")
        except Exception:
            continue
        urls = [r.get("url") for r in d.get("results", []) if r.get("url")]
        if urls:
            return urls[:limit], f"searx({base.split('//')[-1]}) {len(urls[:limit])}"
    return [], "searx: aucune instance disponible"


def src_hn(q, limit=10):
    u = ("https://hn.algolia.com/api/v1/search?tags=story&hitsPerPage="
         f"{limit}&query={urllib.parse.quote(q)}")
    try:
        d = get_json(u)
    except Exception as e:
        return [], f"hn: {e}"
    urls = [h.get("url") or f"https://news.ycombinator.com/item?id={h['objectID']}"
            for h in d.get("hits", [])]
    return urls[:limit], f"hn {len(urls[:limit])}"


def src_openalex(q, limit=8):
    u = f"https://api.openalex.org/works?per-page={limit}&search={urllib.parse.quote(q)}"
    try:
        d = get_json(u)
    except Exception as e:
        return [], f"openalex: {e}"
    urls = []
    for w in d.get("results", []):
        loc = (w.get("primary_location") or {}).get("landing_page_url") or w.get("doi")
        if loc:
            urls.append(loc)
    return urls[:limit], f"openalex {len(urls[:limit])}"


def src_devto(q, limit=8):
    tag = sorted(terms(q), key=len, reverse=True)[0] if terms(q) else "android"
    u = f"https://dev.to/api/articles?tag={urllib.parse.quote(tag)}&per_page={limit}"
    try:
        d = get_json(u)
    except Exception as e:
        return [], f"devto: {e}"
    urls = [a["url"] for a in d if a.get("url")]
    return urls[:limit], f"devto({tag}) {len(urls[:limit])}"


def src_wayback(domain, limit=200):
    """Enumere les URL archivees d'un domaine : atteint des pages mortes ou non listees."""
    u = ("http://web.archive.org/cdx/search/cdx?output=json&collapse=urlkey&limit="
         f"{limit}&url={urllib.parse.quote(domain)}/*")
    try:
        rows = json.loads(get(u).decode("utf-8", "ignore"))
    except Exception as e:
        return [], f"wayback: {e}"
    urls = []
    for row in rows[1:]:
        try:
            urls.append(f"https://web.archive.org/web/{row[1]}/{row[2]}")
        except (IndexError, TypeError):
            continue
    return urls[:limit], f"wayback {len(urls[:limit])}"


def src_crossref(q, limit=8):
    u = f"https://api.crossref.org/works?rows={limit}&query={urllib.parse.quote(q)}"
    try:
        d = get_json(u)
    except Exception as e:
        return [], f"crossref: {e}"
    urls = [i.get("URL") for i in d.get("message", {}).get("items", []) if i.get("URL")]
    return urls[:limit], f"crossref {len(urls[:limit])}"


def src_zenodo(q, limit=8):
    u = f"https://zenodo.org/api/records?size={limit}&q={urllib.parse.quote(q)}"
    try:
        d = get_json(u)
    except Exception as e:
        return [], f"zenodo: {e}"
    urls = []
    for h in d.get("hits", {}).get("hits", []):
        link = (h.get("links") or {}).get("self_html") or h.get("doi")
        if link:
            urls.append(link)
    return urls[:limit], f"zenodo {len(urls[:limit])}"


def src_hal(q, limit=8):
    u = ("https://api.archives-ouvertes.fr/search/?rows=" + str(limit)
         + "&fl=uri_s,title_s&q=" + urllib.parse.quote(q))
    try:
        d = get_json(u)
    except Exception as e:
        return [], f"hal: {e}"
    urls = [x.get("uri_s") for x in d.get("response", {}).get("docs", []) if x.get("uri_s")]
    return urls[:limit], f"hal {len(urls[:limit])}"


def src_marginalia(q, limit=10):
    """Moteur independant (petit web), sans cle. Reponse HTML : on extrait les liens."""
    u = f"https://search.marginalia.nu/search?query={urllib.parse.quote(q)}"
    try:
        html = get(u).decode("utf-8", "ignore")
    except Exception as e:
        return [], f"marginalia: {e}"
    urls = []
    for m in re.finditer(r'href="(https?://[^"]+)"', html):
        url = m.group(1)
        if "marginalia" in url or url in urls:
            continue
        urls.append(url)
        if len(urls) >= limit:
            break
    return urls[:limit], f"marginalia {len(urls[:limit])}"


def src_maven(q, limit=8):
    u = ("https://search.maven.org/solrsearch/select?rows=" + str(limit)
         + "&wt=json&q=" + urllib.parse.quote(q))
    try:
        d = get_json(u)
    except Exception as e:
        return [], f"maven: {e}"
    urls = [f"https://search.maven.org/artifact/{x['g']}/{x['a']}"
            for x in d.get("response", {}).get("docs", []) if x.get("g") and x.get("a")]
    return urls[:limit], f"maven {len(urls[:limit])}"


def src_npm(q, limit=8):
    u = f"https://registry.npmjs.org/-/v1/search?size={limit}&text={urllib.parse.quote(q)}"
    try:
        d = get_json(u)
    except Exception as e:
        return [], f"npm: {e}"
    urls = [o["package"]["links"].get("npm") for o in d.get("objects", [])
            if o.get("package", {}).get("links", {}).get("npm")]
    return urls[:limit], f"npm {len(urls[:limit])}"


def src_brave(q, limit=10):
    """Active seulement si BRAVE_API_KEY est fourni : la seule voie qui ne depend
    pas de l'IP du sandbox."""
    key = os.environ.get("BRAVE_API_KEY", "")
    if not key:
        return [], "brave: pas de cle"
    u = f"https://api.search.brave.com/res/v1/web/search?count={limit}&q={urllib.parse.quote(q)}"
    try:
        d = get_json(u, headers={"X-Subscription-Token": key, "Accept": "application/json"})
    except Exception as e:
        return [], f"brave: {e}"
    urls = [r.get("url") for r in d.get("web", {}).get("results", []) if r.get("url")]
    return urls[:limit], f"brave {len(urls[:limit])}"


def src_sitemap(url, limit=200):
    urls, todo = [], [url]
    while todo and len(urls) < limit:
        u = todo.pop(0)
        try:
            raw = get(u).decode("utf-8", "ignore")
        except Exception:
            continue
        for loc in re.findall(r"<loc>\s*([^<\s]+)\s*</loc>", raw):
            if loc.endswith(".xml") or "sitemap" in loc.lower():
                todo.append(loc)
            elif not loc.lower().endswith(SKIP_EXT):
                urls.append(loc)
    return urls[:limit], f"sitemap {len(urls[:limit])}"


# ---------------------------------------------------------------- notation
def score(text, qterms, title=""):
    if not qterms:
        return 0.0
    low = text.lower()
    n = max(len(low.split()), 1)
    s = 0.0
    for t in qterms:
        c = low.count(t)
        if c:
            s += 1.0 + (c / n) * 40.0
        if t in title.lower():
            s += 3.0
    return s


def snippets(text, qterms, n=4, width=320):
    out, low = [], text.lower()
    pos = [low.find(t) for t in qterms]
    pos = sorted({p for p in pos if p >= 0})
    for p in pos[:n]:
        a = max(0, p - width // 3)
        s = re.sub(r"\s+", " ", text[a:a + width]).strip()
        if s and s not in out:
            out.append(s)
    return out


# ---------------------------------------------------------------- run
def slug(q):
    s = re.sub(r"[^a-z0-9]+", "-", q.lower()).strip("-")[:60]
    return s or "run"


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("query", nargs="?", default="")
    ap.add_argument("--seeds", default="")
    ap.add_argument("--sitemap", default="")
    ap.add_argument("--sources", default="so,gh,arxiv,wiki,searx,hn,marginalia")
    ap.add_argument("--wayback", default="", help="domaine dont on enumere les archives")
    ap.add_argument("--searx", default="", help="instance SearXNG exposant format=json")
    ap.add_argument("--read", default="", help="lire une page ou un PDF et ecrire son texte")
    ap.add_argument("--transcript", default="", help="sous-titres d'une video YouTube")
    ap.add_argument("--depth", type=int, default=1)
    ap.add_argument("--max", type=int, default=40)
    ap.add_argument("--per-page-chars", type=int, default=12000)
    ap.add_argument("--budget", type=int, default=12, help="nb d'extraits ecrits dans snippets.md")
    ap.add_argument("--delay", type=float, default=0.6)
    ap.add_argument("--out", default="")
    ap.add_argument("--show", action="store_true")
    ap.add_argument("--grep", default="")
    ap.add_argument("--run", default="", help="repertoire d'un run existant")
    a = ap.parse_args()

    # lecture directe : ni requete ni classement, on veut le texte
    if a.read:
        return read_url(a.read)
    if a.transcript:
        return transcript(a.transcript)

    # relecture d'un run existant : ne retelecharge rien
    if a.show or a.grep:
        d = a.run or latest_run()
        if not d:
            print("aucun run dans .cache/research", file=sys.stderr)
            return 2
        if a.grep:
            return grep_run(d, a.grep)
        print(open(os.path.join(d, "index.md"), encoding="utf-8").read())
        return 0

    if not a.query:
        ap.error("fournir une requete")
    out = a.out or os.path.join(CACHE, slug(a.query))
    os.makedirs(out, exist_ok=True)
    qterms = terms(a.query)
    t0 = time.time()
    seeds, report = [], []

    for name in [s.strip() for s in a.sources.split(",") if s.strip()]:
        fn = {"so": src_stackexchange, "gh": src_github, "arxiv": src_arxiv,
              "wiki": src_wikipedia, "searx": src_searx, "hn": src_hn,
              "openalex": src_openalex, "devto": src_devto, "crossref": src_crossref,
              "zenodo": src_zenodo, "hal": src_hal, "marginalia": src_marginalia,
              "maven": src_maven, "npm": src_npm, "brave": src_brave,
              "forum": src_forum}.get(name)
        if not fn:
            continue
        urls, msg = fn(key_query(a.query) if name != 'wiki' else a.query)
        seeds += urls
        report.append(msg)
    if a.seeds:
        seeds += [u.strip() for u in a.seeds.split(",") if u.strip()]
    if a.searx:
        SEARX.insert(0, a.searx.rstrip("/"))
    if a.wayback:
        urls, msg = src_wayback(a.wayback)
        seeds += urls
        report.append(msg)
    if a.sitemap:
        urls, msg = src_sitemap(a.sitemap)
        seeds += urls
        report.append(msg)

    dom0 = urllib.parse.urlparse(seeds[0]).netloc if seeds else ""
    seen, queue, pages = set(), [(u, 0) for u in dict.fromkeys(seeds)], []
    hashes = set()
    while queue and len(pages) < a.max:
        url, depth = queue.pop(0)
        if url in seen:
            continue
        seen.add(url)
        try:
            raw = get(url, a.delay)
        except Exception:
            continue
        title, text, links = extract(raw, url)
        h = hashlib.sha1(re.sub(r"\W+", "", text[:4000]).encode()).hexdigest()
        need = max(2, int(0.4 * len(qterms)))
        if len(text) > 300 and h not in hashes and distinct_hits(text, qterms) >= need:
            hashes.add(h)
            pages.append({"url": url, "title": title, "text": text[:a.per_page_chars],
                          "score": round(score(text, qterms, title), 1)})
        if depth < a.depth:
            for l in links:
                if urllib.parse.urlparse(l).netloc == dom0 and l not in seen:
                    queue.append((l, depth + 1))

    pages.sort(key=lambda p: -p["score"])
    with open(os.path.join(out, "pages.jsonl"), "w", encoding="utf-8") as f:
        for p in pages:
            f.write(json.dumps(p, ensure_ascii=False) + "\n")

    with open(os.path.join(out, "index.md"), "w", encoding="utf-8") as f:
        f.write(f"# {a.query}\n\n{len(pages)} pages, {len(qterms)} termes de requete\n\n")
        f.write("| # | score | car. | titre | url |\n|---|---|---|---|---|\n")
        for i, p in enumerate(pages, 1):
            f.write(f"| {i} | {p['score']} | {len(p['text'])} | {p['title'][:70]} | {p['url'][:90]} |\n")

    with open(os.path.join(out, "snippets.md"), "w", encoding="utf-8") as f:
        f.write(f"# Extraits — {a.query}\n\n")
        n = 0
        for i, p in enumerate(pages, 1):
            if n >= a.budget:
                break
            for s in snippets(p["text"], qterms):
                if n >= a.budget:
                    break
                f.write(f"**[{i}]** {p['title'][:70]} — {p['url']}\n\n> {s}\n\n")
                n += 1

    meta = {"query": a.query, "pages": len(pages), "sources": report,
            "seconds": round(time.time() - t0, 1), "dir": out}
    json.dump(meta, open(os.path.join(out, "meta.json"), "w"), ensure_ascii=False, indent=1)

    # sortie bornee : jamais le texte des pages
    print(f"{len(pages)} pages notees, {meta['seconds']}s | " + " · ".join(report))
    doms = {}
    for p in pages:
        d = urllib.parse.urlparse(p["url"]).netloc
        doms[d] = doms.get(d, 0) + 1
    print("domaines : " + ", ".join(f"{d}({c})" for d, c in sorted(doms.items(), key=lambda x: -x[1])[:6]))
    for p in pages[:5]:
        print(f"  {p['score']:7.1f}  {p['title'][:58]:58} {p['url'][:60]}")
    print(f"lire : {out}/index.md · extraits : {out}/snippets.md · grep : --grep MOTIF")
    return 0


def latest_run():
    if not os.path.isdir(CACHE):
        return ""
    dirs = [os.path.join(CACHE, d) for d in os.listdir(CACHE)
            if os.path.isdir(os.path.join(CACHE, d)) and os.path.exists(os.path.join(CACHE, d, "meta.json"))]
    return max(dirs, key=os.path.getmtime) if dirs else ""


def grep_run(d, pat):
    hits = 0
    for line in open(os.path.join(d, "pages.jsonl"), encoding="utf-8"):
        p = json.loads(line)
        for m in re.finditer(pat, p["text"], re.I):
            a = max(0, m.start() - 140)
            print(f"{p['url'][:70]}\n  …{re.sub(r'[ ]+', ' ', p['text'][a:m.end() + 140])}…")
            hits += 1
            break
        if hits >= 12:
            break
    print(f"({hits} pages contiennent {pat!r})")
    return 0


if __name__ == "__main__":
    sys.exit(main())
