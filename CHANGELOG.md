# Changelog

All notable changes to Biology Dictionary will be documented in this file.

## Release

### Added

- The client now verifies the server's build when joining and warns in chat if the two sides cannot work together
- On Forge, a server now warns players whose client is on an older, incompatible build, instead of letting them join with a half-working mod

### Changed

- Removed the Architectury API dependency: the platform layer is now hand-written, so Fabric and Forge installations only need Cloth Config

### Fixed

- Forge builds no longer crash on startup before reaching the main menu: the mod now registers its mixins with the loader in normal installations, which it previously only did in the development environment

## Previous Versions

For older versions, please check the releases page on:
- [GitHub](https://github.com/xienaoban/minecraft-biology-dictionary/releases)
- [Modrinth](https://modrinth.com/mod/biology-dictionary/changelog)
- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/biology-dictionary/files)
