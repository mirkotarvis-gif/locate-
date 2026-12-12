# Locate+ (Fabric, Minecraft 1.21.11)

## Commands
| Command | What it does |
|---|---|
| `/locate player <name>` | Player's coordinates, dimension, biome, game mode, health, Nether/Overworld equivalent, distance and direction from you |
| `/locate players` | Every online player with their coordinates |
| `/locate biome <biome>` | Vanilla search, but with a detailed result: what the biome is, what you find there, climate, weather, distance and direction |
| `/locate biomeinfo [biome]` | Explains a biome without searching (no argument = the biome you're standing in) |
| `/locate tp <x y z> [dimension]` | Teleport to coordinates without op (clicking coordinates in chat uses this) |
| `/locate here` | Your coordinates, chunk, biome and Nether-portal coordinates |
| `/locate structure ...`, `/locate poi ...` | Vanilla, but now work with cheats off |
| `/lp ...` | Short alias with all of the above (`/lp player`, `/lp biome`, ...) |

Coordinates in chat are clickable: click to teleport there (no op needed), or `[copy]` to copy them.
Results are private: only the person who ran the command sees them.

## Settings
With [Mod Menu](https://modrinth.com/mod/modmenu) installed: Mods > Locate+ > gear icon. Otherwise edit `config/locateplus.properties`:
```
unlock_vanilla_locate=true      # /locate works with cheats off / without op
locate_permission=everyone      # everyone | op
player_locate_permission=everyone   # everyone | op  (for /locate player(s))
ignore_send_command_feedback=true  # results still show when /gamerule sendCommandFeedback is false
teleport_permission=everyone   # everyone | op | off  (for /locate tp)
broadcast_to_ops=false          # true = other ops also see your results (only when the line above is false)
biome_search_radius=6400
```
On a public server, set `player_locate_permission=op` and `teleport_permission=op` so normal players can't track others.

## Build
Needs JDK 21. Run `./gradlew build` (Windows: `gradlew build`). The jar is in `build/libs/locateplus-1.0.0.jar`.
Or push to GitHub: the included workflow builds the jar under Actions > build > Artifacts.

Install: put the jar plus Fabric API (1.21.11) in `.minecraft/mods`. For a server, put it on the server; players don't need it.
