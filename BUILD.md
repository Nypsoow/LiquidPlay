# Build from source · Compiler depuis les sources

## English

The reference build environment is Linux using GitHub Actions, as used for LiquidPlay development. The precise JDK, SDK, NDK, CMake and native dependency revisions must match the workflow and project files at the release tag. Do not substitute current upstream CastBay build versions.

```bash
git clone https://github.com/Nypsoow/LiquidPlay.git
cd LiquidPlay
# Replace RELEASE_TAG with the tag of the published version.
git checkout RELEASE_TAG
git submodule update --init
./gradlew assembleDebug
```

Initialize any additional submodules required by the tagged workflow. Follow that workflow for the signed release variant and architecture. A debug APK is intended for development, not as the public release.

Corresponding source must include the release's complete relevant source, native dependencies and build/install scripts. See the assets and source instructions attached to the particular release. Signing keys and secrets must never be published.

## Français

L'environnement de référence est Linux avec GitHub Actions, utilisé pour le développement de LiquidPlay. Les versions exactes de JDK, SDK, NDK, CMake et des dépendances natives doivent correspondre au workflow et aux fichiers du tag de publication, et non à ceux d'une version plus récente de CastBay.

```bash
git clone https://github.com/Nypsoow/LiquidPlay.git
cd LiquidPlay
# Remplacer RELEASE_TAG par le tag de la version publiée.
git checkout RELEASE_TAG
git submodule update --init
./gradlew assembleDebug
```

Initialisez les éventuels sous-modules supplémentaires requis par le workflow du tag. Suivez ce workflow pour la variante signée et l'architecture à distribuer. Un APK debug est destiné au développement.

Les sources correspondantes doivent comprendre les sources applicables de la version, les dépendances natives et les scripts requis de construction et d'installation. Consultez les fichiers et les instructions associés à chaque version. Les clés de signature et secrets ne doivent jamais être publiés.
