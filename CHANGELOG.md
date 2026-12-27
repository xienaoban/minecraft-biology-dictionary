# Changelog

All notable changes to Biology Dictionary will be documented in this file.

## Release

### Added

- The config screen now has a button to open the local config folder with the config file selected

### Changed

- Skill costs in the server config are now keyed by stable skill ids instead of hand-written short names; existing 1.5.2 entries are migrated automatically
- The skill plugin API now describes skills through a `Meta` interface (skill class, id, default cost and creator), and built-in skills share the new `BuiltInMeta` implementation

### Fixed

- Skills that override their cost calculation no longer drop the banned or creative-only flags
- Banned-skill tooltips no longer end with a stray `%s` placeholder
- Banned and creative-only warnings in skill tooltips now keep their red or yellow color instead of being tinted gold
- The depth test is restored after the silhouette blit, so GUI elements drawn later in the same frame keep their depth ordering
