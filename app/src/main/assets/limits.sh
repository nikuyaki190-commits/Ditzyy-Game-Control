#!/system/bin/sh
# Dedicated groups only; never change Android's existing group limits.
action="$1"; pkg="$2"; quota="$3"; ram="$4"
case "$pkg" in com.roblox.client|com.roblox.repair) ;; *) exit 2;; esac
base=/data/local/tmp/ditzyy-control
mkdir -p "$base" || exit 1
chmod 700 "$base"
if [ "$action" = stop ]; then
  for f in "$base/$pkg"/*.restore; do
    [ -f "$f" ] || continue
    while read -r pid cpu mem start; do
      [ -r /proc/$pid/stat ] || continue
      now=$(awk '{print $22}' /proc/$pid/stat)
      [ "$now" = "$start" ] || continue
      [ -w "$cpu/cgroup.procs" ] && echo "$pid" > "$cpu/cgroup.procs"
      [ -w "$mem/cgroup.procs" ] && echo "$pid" > "$mem/cgroup.procs"
    done < "$f"
    rm -f "$f"
  done
  exit 0
fi
[ "$action" = apply ] || exit 2
case "$quota:$ram" in *[!0-9:]*|:*) exit 2;; esac
pids=$(pidof "$pkg") || exit 3
[ -n "$pids" ] || exit 3
c=/dev/cpuctl/ditzyy_$pkg
m=/dev/memcg/ditzyy_$pkg
mkdir -p "$c" "$m" "$base/$pkg" || exit 1
echo 100000 > "$c/cpu.cfs_period_us" || exit 1
echo "$quota" > "$c/cpu.cfs_quota_us" || exit 1
echo "$ram" > "$m/memory.limit_in_bytes" || exit 1
for pid in $pids; do
  [ -r /proc/$pid/cgroup ] || continue
  cpu=$(awk -F: '$2=="cpu,cpuacct"{print $3}' /proc/$pid/cgroup)
  mem=$(awk -F: '$2=="memory"{print $3}' /proc/$pid/cgroup)
  [ -n "$cpu" ] && [ -n "$mem" ] || exit 1
  start=$(awk '{print $22}' /proc/$pid/stat)
  [ -n "$start" ] || continue
  case "$cpu:$mem" in *ditzyy_*) continue;; esac
  echo "$pid /dev/cpuctl$cpu /dev/memcg$mem $start" > "$base/$pkg/$pid.restore"
  echo "$pid" > "$c/cgroup.procs" || exit 1
  echo "$pid" > "$m/cgroup.procs" || exit 1
done
