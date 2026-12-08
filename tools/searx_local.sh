#!/bin/bash
# Instance SearXNG locale : recherche web large sans dependre d'une instance publique
# (les publiques renvoient une page anti-bot). On heberge la notre, on maitrise le
# debit. `start` demarre dockerd si besoin, lance le conteneur et attend le JSON.
#   tools/searx_local.sh start|stop|status
set -u
dir="$(cd "$(dirname "$0")/.." && pwd)"
port="${SEARX_PORT:-8888}"
url="http://127.0.0.1:$port/search?q=ping&format=json"

up() { curl -sf -m 3 "$url" >/dev/null 2>&1; }

case "${1:-start}" in
  start)
    if ! sudo docker info >/dev/null 2>&1; then
      sudo dockerd >/tmp/dockerd.log 2>&1 &
      for _ in $(seq 1 20); do sleep 1; sudo docker info >/dev/null 2>&1 && break; done
    fi
    sudo docker rm -f searxng >/dev/null 2>&1
    sudo docker run -d --rm --name searxng -p "$port:8080" \
      -v "$dir/tools/searxng/settings.yml:/etc/searxng/settings.yml:ro" \
      searxng/searxng >/dev/null 2>&1 || { echo "lancement impossible" >&2; exit 1; }
    for _ in $(seq 1 30); do up && { echo "searxng pret sur :$port"; exit 0; }; sleep 2; done
    echo "searxng ne repond pas (voir /tmp/dockerd.log)" >&2; exit 1 ;;
  stop)
    sudo docker rm -f searxng >/dev/null 2>&1; echo "searxng arrete" ;;
  status)
    up && echo "searxng up :$port" || echo "searxng down" ;;
  *)
    echo "usage: $0 start|stop|status" >&2; exit 2 ;;
esac
