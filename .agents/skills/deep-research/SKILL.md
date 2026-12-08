---
name: deep-research
description: >
  Deep, broad, multi-source research that never floods the conversation. Discovers
  pages from StackExchange, GitHub, arXiv and Wikipedia, crawls links and sitemaps,
  ranks pages against the query, and writes everything to disk so the agent reads a
  500-token map instead of 17,000 tokens of pages. Use for any open question needing
  external references (APIs, DSP, Android internals, papers, prior art), for
  "cherche sur le web", "recherche avancee", "compare", "documente-toi", or when a
  claim needs a source. Independent of Tavily and of any paid API.
triggers: research, recherche, crawl, documentation, sources, papers, benchmark, veille
---

# Deep research without burning the context

## The rule that matters

**A page never enters the conversation.** The tool writes pages to disk and prints a
bounded summary. The agent reads the map, then greps.

Measured on a real run (14 pages, 4 sources):

| Artifact | Size | Tokens | Read it? |
|---|---|---|---|
| `pages.jsonl` | 67,7 Ko | ~17 000 | **never** |
| `index.md` | 2,0 Ko | ~500 | yes, it is the map |
| `snippets.md` | 5,5 Ko | ~1 370 | yes, targeted excerpts |

Same research, 34x cheaper. Reading pages "to be sure" is what makes a session
expensive.

## Commands

```bash
# 1. broad discovery, one query, four sources
python3 tools/research.py "android audio low latency AudioTrack buffer size"

# 2. deep crawl inside a documentation site
python3 tools/research.py "hooks lifecycle" \
        --sitemap https://docs.openhands.dev/sitemap.xml --depth 2 --max 60

# 3. known pages only (no API call)
python3 tools/research.py "piano loop modulation" --seeds https://x/doc --depth 2

# 4. re-read a run without any network
python3 tools/research.py --show
python3 tools/research.py --grep "denormal"
```

Options that matter: `--sources so,gh,arxiv,wiki` (default all four), `--depth`
(link following, 0..2), `--max` (pages kept, 40 by default), `--budget` (excerpts
written), `--per-page-chars` (12 000 by default, truncates long pages).

## What it actually searches

| Source | Method | Good for |
|---|---|---|
| StackExchange | `api.stackexchange.com/2.3/search/advanced` | practical problems, exact error messages |
| GitHub | `api.github.com/search/repositories` | real implementations, prior art |
| arXiv | `export.arxiv.org/api/query` | DSP, audio, numerics papers |
| Wikipedia | `wikipedia.org/w/api.php` | background, definitions |
| SearXNG local | `tools/searx_local.sh start` | **web-wide, our own instance** (20 results measured) |
| SearXNG public | `--searx URL` | mostly anti-bot pages, kept as fallback |
| Crossref / OpenAlex / Zenodo / HAL | APIs | papers, DOIs, French academic archive |
| Maven / npm | registries | library versions and docs |
| Brave | `BRAVE_API_KEY` | the only route that does not depend on our IP |
| Hacker News | `hn.algolia.com` | practitioner discussions |
| OpenAlex | `api.openalex.org` | papers with landing pages |
| dev.to | `api.dev.to` | Android/Kotlin articles |
| Wayback CDX | `--wayback domain.tld` | dead or unlisted pages of a domain |
| sitemap | `sitemap.xml` + sitemap index | exhaustive crawl of one doc site |
| links | BFS on the first seed's domain | depth inside a site |

**Honest limits, measured — do not promise what does not exist:**

- There is **no free web-wide search** available here, measured four ways:
  DuckDuckGo HTML returns HTTP 202 with zero results; Bing RSS keeps only the
  **first term**; public SearXNG instances (`baresearch.org`, `search.inetol.net`)
  answer **HTTP 200 with an anti-bot HTML page**, so the JSON parser rejects them;
  Reddit returns 403 and Semantic Scholar 429. Wikipedia now rate-limits too (429).
  `--searx URL` exists so a self-hosted instance that really serves JSON works.

## Read anything: pages, PDFs, videos, forums

```bash
python3 tools/research.py --read https://developer.android.com/ndk/guides/audio
python3 tools/research.py --read https://arxiv.org/pdf/2301.00001
python3 tools/research.py --transcript "https://www.youtube.com/watch?v=..."
python3 tools/research.py "gradle daemon" --sources forum
```

Measured: an Android NDK page gives 2 557 characters, an arXiv PDF 39 934, a YouTube
video 773 characters of transcript (json3 and VTT both parsed). Forums: Discourse
`/search.json` is public and keyless (`discuss.kotlinlang.org`, `discuss.gradle.org`,
`discuss.python.org`). Text lands in `.cache/research/read/`, so `grep` works after.

## Web-wide search: run our own instance

Public instances are behind anti-bot pages. Hosting one is the conventional route and
needs no key:

```bash
tools/searx_local.sh start      # dockerd + container, waits for JSON
python3 tools/research.py "..."  # searx(127.0.0.1:8888) in the source line
tools/searx_local.sh stop
```

`research.py` tries `127.0.0.1:8888` first, so nothing else changes when it is up.
Measured: 15-20 results per query (Wikipedia, Reddit, ACM, blogs).

**What this tool does not do**: no proxy rotation, no residential IPs, no fingerprint
spoofing, no CAPTCHA solving, no `robots.txt` violation. Those bypass access controls
on systems we do not own. The legitimate levers are enough: own instance, public APIs,
Wayback (`--wayback domain.tld`) for dead or blocked pages, and a paid key when the
budget allows it.
- So discovery comes from the four APIs above, plus **seeds** and **sitemaps** you
  provide. For a topic none of them indexes, pass `--seeds` explicitly.
- Rate limits are real: StackExchange ~300/day without a key, GitHub 30/min with
  the token, arXiv asks for 3 s between calls. `--delay` (default 0.6 s) is not
  decoration.
- `robots.txt` is not consulted for API sources; check it before crawling a site
  you do not own.

## How to use the output

1. `index.md` -> pick 2-4 pages by score. Do not read all of them.
2. `snippets.md` -> the excerpts already target the query terms; often enough to
   answer without opening a page.
3. `--grep MOTIF` -> the only way to search inside the full text. It prints at most
   12 short windows, never a page.
4. Cite `title` + `url` from `index.md`. A claim without a source is an assumption.

## Cache and cost

Pages are cached in `.cache/research/_pages/` (gitignored). Re-running the same
query is nearly free (27 s -> 10 s measured; the remainder is failed pages that are
retried). `--show` and `--grep` touch **no network at all**.

## Anti-patterns

- `cat .cache/research/*/pages.jsonl` — that is exactly the 17 000 tokens the tool
  exists to avoid.
- Running the tool again to "get more" when `index.md` already holds 14 scored
  pages: read them first.
- Trusting the score alone: a page can score high on one frequent term. Check the
  title, and prefer two sources agreeing over one page insisting.
- Presenting an excerpt as a citation: an excerpt is a lead, the `url` is the
  source.
