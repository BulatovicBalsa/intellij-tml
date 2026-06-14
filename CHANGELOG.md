<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# intellij-tml Changelog

## [Unreleased]
### Added
- Initial scaffold created from [IntelliJ Platform Plugin Template](https://github.com/JetBrains/intellij-platform-plugin-template)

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