# TML Language Support for IntelliJ IDEA

![Build](https://github.com/BulatovicBalsa/intellij-tml/workflows/Build/badge.svg)

<!-- Plugin description -->
IntelliJ IDEA plugin that provides language support for **TML (Typhoon Modeling Language)** — a DSL used for defining simulation components in the [Typhoon HIL](https://www.typhoon-hil.com/) toolchain.

Language features are powered by a bundled LSP server (`tml-lsp`) written in Rust.

## Features

- **Syntax highlighting** — semantic token-based coloring for keywords, variables, functions, types, namespaces and constants
- **Diagnostics** — real-time error reporting for undefined variables, undefined functions, duplicate declarations, empty bodies, and namespace violations
- **Hover** — type and scope information on hover over variables and function calls
- **Go to definition** — navigate to variable declarations and function definitions; supports multiple results for overloaded functions
- **Document highlight** — highlights matching keyword pairs (`fn`/`end`, `if`/`end`, `for`/`end`, etc.)
- **Code folding** — fold functions, if/elseif/else blocks, for/while loops, and macro constructs
- **Formatting** — full document formatting and on-type formatting
- **Code completion** — context-aware snippets for TML constructs
<!-- Plugin description end -->

## Requirements

- IntelliJ IDEA 2025.2 or later

## Installation

- Manually:

  Download the [latest release](https://github.com/BulatovicBalsa/intellij-tml/releases/latest) and install it manually using
  <kbd>Settings</kbd> > <kbd>Plugins</kbd> > <kbd>⚙️</kbd> > <kbd>Install plugin from disk...</kbd>

The LSP server binary is bundled inside the plugin — no separate installation is required.

## TML Language

TML is the modeling language used to define the behavior of simulation components in Typhoon HIL hardware-in-the-loop simulators. For language documentation, see the [official TML documentation](https://www.typhoon-hil.com/documentation/tml-documentation/).
