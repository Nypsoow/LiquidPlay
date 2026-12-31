# Build from source · Compiler depuis les sources

[English](#english) · [Français](#français) · [Home](../README.md)

## English

The V1 Android project uses Gradle, Kotlin, Jetpack Compose and a native C/C++ receiver. The reference CI uses Linux and Temurin JDK 21. Project files specify Java 17 bytecode, Android SDK platform 37, build-tools 36.1.0, NDK 27.0.12077973 and CMake 3.22.1. Native OpenSSL scripts also require Bash, Perl and make. Check the tagged files for any changes.

```bash
git clone https://github.com/Nypsoow/LiquidPlay.git
cd LiquidPlay
# Replace RELEASE_TAG with the chosen release tag.
git checkout RELEASE_TAG
git submodule update --init -- third_party/UxPlay third_party/alac third_party/libplist third_party/openssl
```

Install the listed SDK tools and set up the Android SDK and JDK before building. For a local development build from this checkout, the V1 workflow uses

```bash
./gradlew :app:assembleStandardRelease -PliquidplayStable=true -PliquidplayUnsigned=true
```

This produces an unsigned APK for local development. A public release requires the intended signing key and verification of the package ID, version, ABIs and certificate. Without a configured release keystore, the Gradle release configuration can fall back to the debug key. Never distribute that fallback as the public release. The upstream release workflow requires review for LiquidPlay before any tag is pushed. See [release preparation](PUBLIC-RELEASE.md).

## Français

Le projet Android V1 utilise Gradle, Kotlin, Jetpack Compose et un récepteur natif C/C++. La référence CI utilise Linux et Temurin JDK 21. Les fichiers du projet indiquent du bytecode Java 17, Android SDK 37, build-tools 36.1.0, NDK 27.0.12077973 et CMake 3.22.1. Les scripts OpenSSL nécessitent aussi Bash, Perl et make. Vérifiez les fichiers du tag choisi.

Clonez le dépôt et initialisez les quatre sous-modules Android avec les commandes ci-dessus, en remplaçant RELEASE_TAG par le tag retenu. Installez les outils SDK et le JDK avant de compiler. La commande de développement ci-dessus produit un APK non signé. Pour une diffusion publique, vérifiez l'identifiant, la version, les ABI et le certificat de signature prévu. Sans keystore de release configuré, Gradle peut utiliser la clé debug. Le workflow de publication amont doit être revu pour LiquidPlay avant tout envoi de tag. Voir [préparation de la release](PUBLIC-RELEASE.md).
