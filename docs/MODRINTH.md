<p align="center"><img src="https://raw.githubusercontent.com/jens-hj/still-life-backport/main/docs/icon.gif" width="160" alt="A small floating piece of landscape with a swaying poplar, a pale oak, a fallen log and wildflowers"></p>

# Still Life Backport

[Still Life](https://modrinth.com/datapack/still-life) stopped supporting Minecraft 1.21.1 after version 0.1.1. This mod lets the current Still Life releases, made for 1.21.5 and newer, load on **NeoForge 1.21.1**.

Still Life itself is not included and not changed. Install the normal Still Life mod file next to this one.

## What you need

- [Still Life](https://modrinth.com/datapack/still-life) 0.3 or newer: the file for 1.21.5 to 1.21.8, mod version (`+mod`). The Modrinth app will say it is for another Minecraft version; add it anyway.
- [VanillaBackport](https://modrinth.com/mod/vanillabackport): brings the newer vanilla blocks and tree features Still Life uses (leaf litter, wildflowers, bushes, dry grass, pale oak, fallen trees) to 1.21.1.
- [Lithosphere](https://modrinth.com/datapack/lithosphere) and [More Density Functions](https://modrinth.com/mod/more-density-functions): required by Still Life.

Install on the server and on every client.

## What it does

Minecraft changed how a few data files are written between 1.21.1 and 1.21.5. While the game loads, this mod reads the newer layout and hands 1.21.1 the layout it expects:

- biome carvers
- biome music
- wolf variants

It works on the data as it loads, so a new Still Life release needs no new version of this mod unless Minecraft's formats changed again.

## Dynamic Trees

[Dynamic Trees - Still Life](https://modrinth.com/mod/dynamic-trees-still-life) asks for Still Life "1 or newer", a version that was never published. With Still Life 0.3 installed, tell NeoForge to skip that check by adding this to `config/fml.toml`:

```toml
[dependencyOverrides]
dtstilllife = ["-mr_still_life"]
```
