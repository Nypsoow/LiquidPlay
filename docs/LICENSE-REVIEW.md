# License review · Vérification des licences

## English

The inspected [CastBay v1.16.2](https://github.com/weenas/castbay/releases/tag/v1.16.2) resolves to 7240556e3e1c5a4a6043f6a33a3457326f9bb22f, an ancestor of the inspected LiquidPlay V1 commit b2bb36b. LICENSE and THIRD_PARTY_NOTICES.md match that upstream tree. The license text is GPL version 3. Check applicable file notices for any later-version permission.

GPLv3 sections 4–6 cover preserving notices, marking modified works and dates, licensing the covered work, and providing corresponding source when conveying binaries. Review section 6 for installation information where applicable. See the [license](../LICENSE) and [GNU GPLv3](https://www.gnu.org/licenses/gpl-3.0.html).

The retained third-party notice covers miconnect under MIT. Android also uses pinned UxPlay, ALAC, libplist and OpenSSL submodules, plus Maven libraries including AndroidX, Media3, OkHttp, Gson, ZXing and WebRTC. Inspect each resolved version's license and bundled notices, including transitive native components, before distribution. The desktop FFmpeg/x264 and other desktop submodules require a separate review if distributed. The repository notice alone is not a complete dependency audit.

The documentation review does not modify application files. Verify dated modification notices in changed source files and any applicable interactive legal notices before release. See [release checklist](PUBLIC-RELEASE.md).

## Français

Le tag [CastBay v1.16.2](https://github.com/weenas/castbay/releases/tag/v1.16.2) pointe sur 7240556e3e1c5a4a6043f6a33a3457326f9bb22f, ancêtre du commit LiquidPlay V1 examiné b2bb36b. LICENSE et THIRD_PARTY_NOTICES.md correspondent à cet arbre amont. Le texte est celui de la GPL version 3. Vérifier les mentions des fichiers pour toute autorisation de version ultérieure.

Les sections 4 à 6 de la GPLv3 traitent de la conservation des mentions, des modifications datées, de la licence de l'œuvre couverte et des sources correspondantes lors de la distribution de binaires. Examiner les informations d'installation requises par la section 6 le cas échéant. Voir [LICENSE](../LICENSE) et la [GPLv3](https://www.gnu.org/licenses/gpl-3.0.html).

La notice conservée couvre miconnect sous MIT. Android utilise aussi les sous-modules épinglés UxPlay, ALAC, libplist et OpenSSL et des bibliothèques Maven dont AndroidX, Media3, OkHttp, Gson, ZXing et WebRTC. Vérifier les licences des versions résolues et leurs notices, y compris les composants natifs transitifs. Les sous-modules de bureau dont FFmpeg et x264 nécessitent une vérification distincte en cas de distribution. La notice du dépôt ne constitue pas un audit exhaustif.

La revue documentaire ne modifie aucun fichier applicatif. Vérifier les mentions de modification datées dans les sources modifiées et les mentions légales interactives applicables avant publication. Voir la [checklist de release](PUBLIC-RELEASE.md).
