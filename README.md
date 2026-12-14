# Still Life Backport

NeoForge 1.21.1 mod that lets [Still Life](https://modrinth.com/datapack/still-life) releases made for Minecraft 1.21.5 and newer load on 1.21.1, without changing the Still Life jar.

## How it works

Still Life is a data pack wrapped as a mod. On 1.21.1 its pack loads, but some registry JSON uses a layout that only newer versions read. `RegistryDataLoaderMixin` passes every registry JSON file through `DataDowngrade` right after it is parsed:

| Registry | 1.21.5 layout | 1.21.1 layout |
|---|---|---|
| biome | `carvers` is a list | `carvers.air` is the list |
| biome | `effects.music` is a weighted list | `effects.music` is one track (heaviest kept) |
| wolf variant | `assets` + `spawn_conditions` | `wild_texture`, `tame_texture`, `angry_texture`, `biomes` |

Files already in the 1.21.1 layout pass through untouched. The newer vanilla blocks and worldgen types Still Life refers to (`minecraft:leaf_litter`, `minecraft:fallen_tree`, ...) come from VanillaBackport, which registers them under the `minecraft` namespace.

## Requirements

Still Life 0.3+, VanillaBackport, Lithosphere, More Density Functions. See [docs/MODRINTH.md](docs/MODRINTH.md) for the player-facing page, including the `fml.toml` override for Dynamic Trees - Still Life.

## Development

Toolchain comes from the nix flake.

```
nix develop -c ./gradlew build              # compile, unit tests, jar
nix develop -c ./gradlew runProbe           # headless server: generates chunks in every Still Life biome, then stops
nix develop -c ./gradlew runProbe -PwithTrees        # same, with Dynamic Trees and its Still Life add-on
nix develop -c ./gradlew runProbe -PprobeBiomes=20   # only the first 20 biomes
nix develop -c ./gradlew runProbe -PextraMods=/path/a.jar,/path/b.jar   # load further mod jars next to Still Life
```

`runProbe` downloads Still Life and the other mods from Modrinth for the test run only; none of them end up in the jar. It writes `build/run/probe/probe-result.txt` and ends with `status=ok` when every biome registered and generated.
