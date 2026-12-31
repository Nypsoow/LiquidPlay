<div align="center">
  <img src="docs/assets/liquidplay-banner.png" alt="LiquidPlay — Récepteur AirPlay" width="720">
  <h1>LiquidPlay</h1>
  <p><strong>Votre musique. Votre télé. Une nouvelle expérience d'écoute.</strong></p>
  <p>Un récepteur AirPlay gratuit et open source pour Fire TV, basé sur CastBay.</p>
  <a href="README.md">English</a> · <a href="README.fr.md">Français</a>
  <br><br>
  <a href="https://github.com/Nypsoow/LiquidPlay/tree/v1.0.0-liquidplay"><img alt="LiquidPlay V1" src="https://img.shields.io/badge/LiquidPlay-v1.0.0-176BD1"></a>
  <a href="LICENSE"><img alt="Licence GPL-3.0" src="https://img.shields.io/badge/licence-GPL--3.0-orange"></a>
  <img alt="Fire TV" src="https://img.shields.io/badge/Fire%20TV-Fire%20TV-152A48">
  <br><br>
  <a href="https://github.com/Nypsoow/LiquidPlay/releases"><strong>Télécharger / Versions</strong></a> · <a href="docs/INSTALL.md#français">Installation</a> · <a href="https://github.com/Nypsoow/LiquidPlay/issues">Retours</a>
</div>

## LiquidPlay V1 · v1.0.0

[Voir les sources V1](https://github.com/Nypsoow/LiquidPlay/tree/v1.0.0-liquidplay) · [Guide d’installation](docs/INSTALL.md#français) · [Versions](https://github.com/Nypsoow/LiquidPlay/releases)

La branche par défaut héberge la documentation. Les sources applicatives LiquidPlay V1 sont disponibles au tag indiqué. Consultez les versions pour tout APK publié et ses informations de vérification.

## Présentation

LiquidPlay transforme votre téléviseur en espace musical. Lancez votre musique sur votre iPhone, sélectionnez LiquidPlay comme destination AirPlay et profitez des pochettes, des informations du morceau et des paroles synchronisées sur grand écran.

LiquidPlay est un fork indépendant de [CastBay](https://github.com/weenas/castbay), basé sur la version [1.16.2](https://github.com/weenas/castbay/releases/tag/v1.16.2). Il privilégie une interface originale Crystal Glass, épurée et adaptée au salon, tout en conservant les fonctions de réception et les réglages hérités de CastBay.

Ce n'est **pas** un client Apple Music autonome. Le téléphone reste la source musicale ; un abonnement peut demeurer nécessaire selon votre service musical.

## Fonctionnalités

| | |
| --- | --- |
| **Réception AirPlay** | Diffusion musicale depuis un émetteur compatible sur votre réseau local. |
| **Lecteur musical** | Affichage des pochettes et des informations transmises par l'émetteur. |
| **Paroles synchronisées** | Affichage des paroles horodatées lorsqu'elles sont disponibles ; la précision varie selon les morceaux. |
| **Mode karaoké** | Vue plein écran centrée sur les paroles, sans suppression de la voix. |
| **Crystal Glass** | Identité visuelle raffinée, pensée pour la télévision. |
| **Navigation TV** | Utilisation à la télécommande et une interface adaptée à Fire TV. |

La synchronisation mot à mot n'est pas garantie. L'application est gratuite à télécharger mais ne donne pas accès gratuitement aux catalogues musicaux payants.

## Compatibilité

| Appareil / environnement | État |
| --- | --- |
| Fire TV Stick 4K Max, Fire OS 8, armeabi-v7a | Version de développement testée sur appareil physique |
| iPhone avec Apple Music via AirPlay | Testé dans l'environnement de développement |
| Autres modèles Fire TV, Android TV et Google TV | Pas encore vérifiés ni certifiés par LiquidPlay |

La version publique doit faire l'objet de tests séparés d'installation et de lecture. Consultez les notes de version pour connaître l'architecture exacte de l'APK et les configurations prises en charge.

## Installation rapide

1. Rendez-vous dans les [Releases GitHub](https://github.com/Nypsoow/LiquidPlay/releases).
2. Dès qu'une version publique est disponible, téléchargez l'APK adapté à votre appareil.
3. Installez-le sur votre Fire TV en suivant le [guide d'installation](docs/INSTALL.md#français).
4. Ouvrez LiquidPlay. Reliez votre téléphone et votre TV au même réseau local.
5. Dans le sélecteur de sortie audio de l'iPhone, choisissez le nom du récepteur affiché par LiquidPlay.
6. Lancez la musique puis ouvrez la vue paroles si elle est disponible.

Si aucun APK n'est publié dans Releases, la version publique n'est pas encore prête.

## Développement

L'application repose sur le projet Android de CastBay (Kotlin / Jetpack Compose et bibliothèques natives de réception). Le tag de version et le workflow de compilation font référence pour les versions d'outils et les dépendances exactes.

Voir [le guide de compilation](docs/BUILD.md#français), [les crédits techniques](docs/UPSTREAM-CREDITS.md) et [le dépôt original](https://github.com/weenas/castbay).

## Retours et contributions

Signalez les dysfonctionnements et proposez vos idées dans [GitHub Issues](https://github.com/Nypsoow/LiquidPlay/issues). Précisez le modèle de TV, la version de Fire OS, la version de LiquidPlay et les étapes pour reproduire le problème. Retirez les informations personnelles des journaux et captures d'écran.

## Crédits et licence

LiquidPlay repose sur **CastBay**, créé par [weenas](https://github.com/weenas) et ses contributeurs. Son architecture de réception et une grande partie de son code proviennent de ce projet. LiquidPlay apporte une interface musicale repensée pour la télévision et les améliorations associées.

Merci également à [UxPlay](https://github.com/FDH2/UxPlay), [RPiPlay](https://github.com/FD-/RPiPlay), [LRCLIB](https://lrclib.net/) et aux autres dépendances et contributeurs d'origine. Les [mentions des composants tiers](THIRD_PARTY_NOTICES.md) conservées détaillent les crédits et conditions applicables.

LiquidPlay est distribué sous **GNU General Public License version 3**, dans la continuité de CastBay. Consultez [LICENSE](LICENSE), [les mentions de modification](docs/LIQUIDPLAY-CHANGES.md) et [la revue des licences](docs/LICENSE-REVIEW.md). Le code source correspondant à chaque APK distribué doit être disponible avec sa version, y compris les dépendances et scripts de compilation applicables.

LiquidPlay est indépendant et n'est ni affilié ni approuvé par Apple, Amazon ou Google. Les marques sont citées uniquement pour décrire la compatibilité. Les musiques, paroles et pochettes restent soumises à leurs propres droits et conditions d'utilisation : elles ne sont pas couvertes par la GPL du logiciel.
