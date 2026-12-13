#!/bin/sh
# Runs in Termux (Android, no root), driven by ../run.bat. POSIX sh.
# Serves the static landing page with darkhttpd on 127.0.0.1:8084. The Cloudflare tunnel belongs to the
# Environment repository (~/ambiente); contract in ../../../Environment/docs/apis.md. No database.
#
#   remote-termux.sh deploy   swaps the page (if app.novo arrived) and (re)starts
#   remote-termux.sh start    starts the server unless it is running (the Termux:Boot hook uses this)
#   remote-termux.sh stop
#   remote-termux.sh status
set -eu

base=$HOME/redsparrow
port=8084
cd "$base"

require() {
  for c in darkhttpd curl; do
    command -v "$c" >/dev/null 2>&1 || {
      echo "ERROR: missing in Termux: $c. Install it with: pkg install -y $c" >&2
      exit 1
    }
  done
}

# True if the recorded PID is still this task's loop: after a reboot it may belong to another process.
task_running() {
  pid=$(cat run/app.pid 2>/dev/null) || return 1
  [ -n "$pid" ] && kill -0 "$pid" 2>/dev/null && tr '\0' ' ' <"/proc/$pid/cmdline" 2>/dev/null | grep -qF "$base/"
}

start() {
  require
  mkdir -p run log
  # Without the wake lock, Android suspends the CPU with the screen off.
  command -v termux-wake-lock >/dev/null 2>&1 && termux-wake-lock || true
  if task_running; then
    return 0
  fi
  # Keeps only the last 1 MB of the log.
  [ -f log/app.log ] && tail -c 1048576 log/app.log > log/app.log.tmp && mv log/app.log.tmp log/app.log
  setsid nohup sh -c 'while :; do "$@"; sleep 3; done' sh \
    darkhttpd "$base/app" --addr 127.0.0.1 --port "$port" --no-listing --no-server-id \
    --mimetypes "$base/deploy/mimetypes" >>log/app.log 2>&1 </dev/null &
  echo $! > run/app.pid
}

stop() {
  if task_running; then
    kill "$(cat run/app.pid)" 2>/dev/null || true
  fi
  rm -f run/app.pid
  pkill -f "darkhttpd $base/app" 2>/dev/null || true
}

deploy() {
  require
  stop
  # run.bat sends the new page as app.novo; the previous one stays in app.antigo for rollback.
  if [ -d app.novo ]; then
    rm -rf app.antigo
    [ -d app ] && mv app app.antigo
    mv app.novo app
  fi
  start
  mkdir -p "$HOME/.termux/boot"
  printf '#!/data/data/com.termux/files/usr/bin/sh\nexec sh %s start\n' "$base/deploy/remote-termux.sh" > "$HOME/.termux/boot/20-redsparrow.sh"
  chmod 700 "$HOME/.termux/boot/20-redsparrow.sh"
  sleep 1
  status
}

status() {
  if task_running; then echo "server: running"; else echo "server: stopped"; fi
  curl -fsS --max-time 5 "http://127.0.0.1:$port/health"
}

case ${1:-} in
  deploy) deploy ;;
  start) start ;;
  stop) stop ;;
  status) status ;;
  *) echo "Usage: remote-termux.sh deploy|start|stop|status" >&2; exit 2 ;;
esac
