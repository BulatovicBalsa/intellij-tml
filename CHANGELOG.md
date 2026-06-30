<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# intellij-tml Changelog

## [Unreleased]

## [0.0.3] - 2026-06-30

### Added

- LSP server version management: download, switch between, and remove installed `tml-lsp` versions from Settings → Tools → TML Language Server
- Automatic check for new `tml-lsp` releases on IDE startup, with a notification offering to download and install (or just download) the update
- Manual "Check for Updates" action in the TML Language Server settings panel
- Both Windows and Linux `tml-lsp` binaries are downloaded together on update, so the installed version works regardless of platform
- Bundled `tml-lsp` binary is auto-discovered and registered as the active version on first run, avoiding a false "update available" notification

### Changed

- LSP server binary resolution now goes through the version manager instead of a single hardcoded path

## [0.0.2]

### Added

- TML file type recognition (.tml extension)
- LSP server integration (bundled tml-lsp binary)
- Syntax highlighting via semantic tokens
- Real-time diagnostics (undefined variables, functions, duplicate declarations)
- Hover information for variables and function calls
- Go to definition with multi-result support for overloaded functions
- Document highlight for matching keyword pairs
- Code folding for functions, if/for/while/macro blocks
- Document formatting and on-type formatting
- Code completion with context-aware snippets
- workspace/semanticTokens/refresh support for newly opened files

[Unreleased]: https://github.com/BulatovicBalsa/intellij-tml/compare/0.0.3...HEAD
[0.0.3]: https://github.com/BulatovicBalsa/intellij-tml/compare/0.0.2...0.0.3
[0.0.2]: https://github.com/BulatovicBalsa/intellij-tml/commits/0.0.2
