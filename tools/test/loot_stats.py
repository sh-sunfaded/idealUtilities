"""Measure how often Ideal Utilities items come out of each loot table.

Rolls each target loot table N times with `/loot give <player> loot <table>` over RCON and counts our
items with `/clear <player> <item> 0`. `/loot` goes through the same LootTable#getRandomItems path as
chests (fill), suspicious blocks (BrushableBlockEntity) and vaults, so global loot modifiers apply
exactly as in the world. For archaeology tables it also checks that a roll containing our item
contains nothing else (the vanilla find was replaced).

Needs a running dev server with RCON and the player online, e.g.:
  run/server.properties: online-mode=false, enable-rcon=true, rcon.port=25575, rcon.password=...,
  server-ip=127.0.0.1;  ./gradlew runServer;  ./gradlew runClient (join localhost)

Usage: python3 tools/test/loot_stats.py --password PASS [--player Dev] [--rolls 1000] [--table ID ...]
Prints a markdown table: table, item, expected %, measured %, count / rolls.
"""
import argparse
import os
import re
import socket
import struct
import sys

sys.path.insert(0, os.path.join(os.path.dirname(__file__), "..", "data"))
from gen_loot import LOOT  # noqa: E402  (the same table that generates the data)


class Rcon:
    def __init__(self, host, port, password):
        self.sock = socket.create_connection((host, port), timeout=30)
        self.next_id = 1
        if self._send(3, password)[0] == -1:
            sys.exit("RCON auth failed")

    def _send(self, kind, body):
        self.next_id += 1
        data = body.encode("utf-8") + b"\x00\x00"
        self.sock.sendall(struct.pack("<iii", len(data) + 8, self.next_id, kind) + data)
        length = struct.unpack("<i", self._read(4))[0]
        payload = self._read(length)
        req_id, _ = struct.unpack("<ii", payload[:8])
        return req_id, payload[8:-2].decode("utf-8", "replace")

    def _read(self, n):
        buf = b""
        while len(buf) < n:
            chunk = self.sock.recv(n - len(buf))
            if not chunk:
                raise ConnectionError("RCON closed")
            buf += chunk
        return buf

    def cmd(self, command):
        return self._send(2, command)[1]


COUNT = re.compile(r"(\d+)")


def count(rcon, player, item):
    """Number of `item` in the player's inventory (0 if none), without removing anything."""
    out = rcon.cmd(f"clear {player} {item} 0")
    if out.startswith("No items"):
        return 0
    m = COUNT.search(out)
    return int(m.group(1)) if m else 0


def removed(rcon, player):
    out = rcon.cmd(f"clear {player}")
    if out.startswith("No items"):
        return 0
    m = COUNT.search(out)
    return int(m.group(1)) if m else 0


def targets():
    """loot table -> [(item, expected chance)]"""
    result = {}
    for item, (chance, chests, archaeology) in LOOT.items():
        for t in chests + archaeology:
            result.setdefault(t, []).append((item, chance))
    return result


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--host", default="127.0.0.1")
    ap.add_argument("--port", type=int, default=25575)
    ap.add_argument("--password", required=True)
    ap.add_argument("--player", default="Dev")
    ap.add_argument("--rolls", type=int, default=1000)
    ap.add_argument("--table", nargs="*", help="only these tables (e.g. chests/ancient_city)")
    args = ap.parse_args()

    rcon = Rcon(args.host, args.port, args.password)
    p = args.player
    rcon.cmd(f"clear {p}")
    print("| テーブル | アイテム | 仕様 | 測定 | 回数 |")
    print("|---|---|---|---|---|")
    for table, items in targets().items():
        if args.table and table not in args.table:
            continue
        archaeology = table.startswith("archaeology/")
        hits = {item: 0 for item, _ in items}
        single_ok = single_bad = 0
        for _ in range(args.rolls):
            rcon.cmd(f"loot give {p} loot minecraft:{table}")
            got = {item: count(rcon, p, f"idealutilities:{item}") for item, _ in items}
            for item, n in got.items():
                hits[item] += 1 if n > 0 else 0
            total = removed(rcon, p)
            if archaeology and sum(got.values()) > 0:
                if total == 1:
                    single_ok += 1
                else:
                    single_bad += 1
        for item, chance in items:
            measured = hits[item] / args.rolls
            print(f"| `{table}` | `{item}` | {chance * 100:g}% | {measured * 100:.1f}% | {hits[item]} / {args.rolls} |",
                  flush=True)
        if archaeology:
            print(f"|  | (置き換え時に1個だけ) | — | {single_ok} 回OK / {single_bad} 回NG | |", flush=True)


if __name__ == "__main__":
    main()
