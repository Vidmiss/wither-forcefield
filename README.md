**Wither Forcefield** (Fabric, Minecraft 1.21.4 to 1.21.8)

Client-side mod that draws the Wither's armor swirl as a forcefield around each worn piece of enchanted netherite armor.
Needs Fabric Loader and Fabric API. Not needed on servers.

Commands (client-side): `/forcefield`, `/forcefield on|off|toggle`, `/forcefield speed <0-10>`, `/forcefield color <#RRGGBB>`,
`/forcefield reset`, `/forcefield reload`. Settings are saved in `config/witherforcefield.json`.

**Building**

`./gradlew build` (Java 21 or newer). The jar is written to `build/libs/`.

The jar is built against Minecraft 1.21.4 and declares support for 1.21.4, 1.21.5, 1.21.6, 1.21.7, 1.21.8; each of those versions
has been compiled against. The other loaders and Minecraft versions live in the other `mc-*` branches.

**License**

Vidmiss Non-Commercial License: free for personal and other non-commercial use, with credit to Vidmiss. No selling or
monetizing it or anything derived from it, and derivatives must use the same license. See `LICENSE` for the full text.
