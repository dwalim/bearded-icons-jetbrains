# JetBrains plugin

This repository includes a JetBrains IDE plugin alongside the existing VS Code and Zed builds.

## Build and install

Use JDK 21 or later:

```shell
./gradlew test buildPlugin
```

The plugin ZIP is created in `build/distributions/`. Install it from **Settings | Plugins | ⚙ | Install Plugin from Disk...**. To launch a development IDE, run `./gradlew runIde`.

## Icon mappings

The Kotlin provider uses the shared SVG files in `src/shared/icons` and generated mappings in `src/main/resources/bearded-icons-mappings.json`. Regenerate the mappings after editing the original TypeScript definitions or SVG assets:

```shell
npm ci
npm run build:jetbrains-mappings
```

File names, extensions, and file types are mapped only when their referenced SVG exists. Directory names use the matching technology SVG when one is available; other directories use the generic folder icon. The source checkout does not contain dedicated folder artwork for every folder mapping. IntelliJ's file-icon API also does not expose a folder's expanded/collapsed state.

Icon artwork and the mapping source are from [Bearded Icons](https://github.com/BeardedBear/bearded-icons), distributed under the repository's GPL-3.0 license.
