---
description: Inventory the available MCP servers, show what was used, and pick the tool that proves the next fact
disable-model-invocation: true
---

1. Inventory (what exists in this runtime, and what each server is for):

```bash
cat tools/mcp_catalog.txt
python3 tools/tool_usage.py --summary --all
```

2. Ask the routing question for the task at hand — never answer "I have no way to check":

| Need | Tool |
|---|---|
| A fact on the web | `firecrawl_search`, then `firecrawl_scrape` on the page |
| A GitHub repo's design or API | `deepwiki_ask_wiki_question` |
| Repos, plugins, skills on GitHub | `curl` + `$GITHUB_TOKEN` on `/search/repositories` |
| A page's rendered content | `cloudflare-browser-rendering_get_url_markdown` / `_get_url_screenshot` |
| A UI interaction | `playwright_browser_*` (a11y snapshot) or `browser_mcp_browser` |
| The APK on a real device | `revyl_start_device_session` → `revyl_install_app` → `revyl_screenshot` → `revyl_stop_device_session` (Revyl, plus Ramus) |
| A durable fact, decision, entity | `memory_create_entities` / `memory_add_observations` |
| A hard reasoning chain | `sequential_thinking_sequentialthinking` |

3. Use at least one, record it (the hook does it automatically for MCP tools), and state
which tool produced which fact. A claim with no tool behind it is `[HYPOTHÈSE]`.

Never describe the catalog as a guarantee: a server listed here can still fail, and a
failed call is reported as a failure, not smoothed over.
