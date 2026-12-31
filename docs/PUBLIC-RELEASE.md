# Public release preparation · Préparation de la publication

[English](#english) · [Français](#français) · [Home](../README.md)

## English

This checklist prepares a future release. No tag, APK or release is created by this document.

### Before approval

- [ ] Select the final stable commit and verify the actual feature list and physical-device tests. Record device, OS, ABI, playback, lyrics, remote navigation, clean install and signed upgrade results.
- [ ] Confirm package ID, version name/code, signing certificate fingerprint and ABI list from the actual APK. Keep the signing key private and backed up securely.
- [ ] Review inherited network endpoints, update checks, telemetry and privacy disclosures. At the inspected V1 commit the standard flavor enables self-update and UpdateChecker references weenas/castbay. Resolve this before distribution.
- [ ] Review the release workflow before any v* tag. At the inspected commit it automatically builds and publishes, uses CastBay names and secrets, and does not pass liquidplayStable=true. It requires upstream website changelog files for a full release. It is not ready for an unattended LiquidPlay release.
- [ ] Retain LICENSE, third-party notices and copyright notices. Review licenses for all components actually included, including pinned native submodules and Maven dependencies. Record modifications and dates in the required places. Verify applicable GPLv3 installation-information requirements.
- [ ] Prepare complete corresponding source for the exact APK, including required pinned submodules and build/install scripts. GitHub's automatic source archives omit submodule contents. Check archive completeness and accessibility.
- [ ] Review rights to branding, screenshots, music, artwork and lyrics. Use only authorized screenshots. Confirm public repository and asset visibility.
- [ ] Obtain explicit owner approval before creating or publishing a release.

### Release assets and notes

Suggested title is LiquidPlay v1.0.0, subject to approval. Prepare a signed non-debug APK, its SHA-256 checksum, complete corresponding source archive, and installation instructions. Record certificate SHA-256 and exact source commit. If distributing multiple APKs, label each ABI clearly. Use a draft first and check every asset before publication. See [GitHub release management](https://docs.github.com/en/repositories/releasing-projects-on-github/managing-releases-in-a-repository).

Use [the bilingual release notes template](RELEASE-NOTES-TEMPLATE.md) after replacing every placeholder and confirming the claims.

## Français

Cette checklist prépare une future publication. Ce document ne crée aucun tag, APK ou release.

### Avant validation

- [ ] Choisir le commit stable et vérifier les fonctionnalités et tests sur appareil réel. Consigner appareil, OS, ABI, lecture, paroles, télécommande, installation propre et mise à jour signée.
- [ ] Vérifier sur l'APK réel l'identifiant, la version, les ABI et l'empreinte du certificat. Garder la clé privée et la sauvegarder de manière sûre.
- [ ] Examiner les adresses réseau héritées, mises à jour, statistiques et informations de confidentialité. Au commit V1 examiné, la variante standard active les mises à jour et UpdateChecker référence weenas/castbay. Résoudre ce point avant diffusion.
- [ ] Examiner le workflow avant tout tag v*. Au commit examiné il compile et publie automatiquement, utilise des noms et secrets CastBay et ne passe pas liquidplayStable=true. Une release complète exige les changelogs du site amont. Ce workflow nécessite une adaptation validée pour LiquidPlay.
- [ ] Conserver LICENSE, les notices des tiers et les droits d'auteur. Vérifier les licences des composants réellement distribués, sous-modules natifs et dépendances Maven compris. Consigner les modifications datées aux endroits requis. Examiner les obligations applicables d'information d'installation GPLv3.
- [ ] Préparer les sources correspondantes exactes, avec sous-modules épinglés et scripts de compilation et d'installation. Les archives automatiques GitHub omettent le contenu des sous-modules. Vérifier intégrité et accessibilité.
- [ ] Vérifier les droits sur les visuels, captures, musiques, pochettes et paroles. Utiliser des captures autorisées. Vérifier la visibilité publique des fichiers.
- [ ] Obtenir l'accord explicite du propriétaire avant création ou publication.

### Fichiers et notes

Titre proposé LiquidPlay v1.0.0, sous réserve de validation. Préparer l'APK signé hors debug, son SHA-256, l'archive complète des sources et le guide d'installation. Indiquer l'empreinte du certificat et le commit exact. Préciser les ABI si plusieurs APK sont proposés. Vérifier tous les fichiers dans un brouillon avant publication. Compléter le [modèle bilingue](RELEASE-NOTES-TEMPLATE.md).
