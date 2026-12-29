# LocalRS World Server

The game server for Single RS 2012. See the [project README](../README.md)
for checkout setup, build commands, and launching with local saves.

### Simulated players

The server includes a configurable population of player-looking NPC bots in
`data/npcs/simulated-players.json`. Explicit bots and generated regional
populations can define names, spawn areas, combat-level ranges, combat styles
(`MELEE`, `RANGE`, or `ICE_BARRAGE`), modes, and wandering behavior.

- `SOCIAL` bots wander and populate towns but cannot attack or be attacked.
- `PK` bots use the existing PK-bot combat engine and span combat levels 20–138
  across southern, western, eastern, and northern Wilderness regions.
- Every bot has a `Trade` option backed by the shared Player Marketplace shop;
  players can buy its stock or sell tradeable items to it.
- Every bot also has a `Recruit` option. Players may recruit up to four
  melee, ranged, and magic companions for bossing and Dungeoneering. Companions
  follow through teleports and instances, assist against the player's current
  NPC target, and can be removed with `Dismiss`. A dedicated group also waits
  around Daemonheim.
- Bot companions count toward Dungeoneering combat difficulty and monster/boss
  scaling (up to an effective party size of five), but they never receive XP,
  rewards, drops, account records, or party chat.
- The bot economy periodically buys and sells against real Grand Exchange
  offers. Fill chance, interval, unit cap, and acceptable guide-price range are
  all configurable under `economy`.
- Configured bots do not drop their equipment unless `dropsEquipment` is set
  to `true`, preventing unlimited high-level gear from entering the economy.
- Set `enabled` to `false` to disable the entire population.

These bots use the NPC update protocol and therefore do not need client
connections, lobby accounts, database records, or extra network sessions.
