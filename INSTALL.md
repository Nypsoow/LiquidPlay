# Installation · Installation

[English](#english) · [Français](#français) · [Home](../README.md)

## English

### Requirements

- Fire TV device with a supported APK architecture (the development reference is Fire TV Stick 4K Max / Fire OS 8 / armeabi-v7a).
- iPhone or other compatible AirPlay sender on the same local network.
- A published LiquidPlay APK from the [official project release page](https://github.com/Nypsoow/LiquidPlay/releases).

### Install from a computer (ADB)

1. On the Fire TV, open Settings → My Fire TV → Developer Options and enable ADB debugging. If Developer Options is hidden, open About and press Select on the device name repeatedly until developer options are enabled.
2. Find the Fire TV local IP address in Settings → My Fire TV → About → Network.
3. On your computer, install [Android SDK Platform Tools](https://developer.android.com/tools/releases/platform-tools) if necessary. Open PowerShell in the platform-tools folder.
4. Save the published APK locally as `LiquidPlay.apk`, or substitute its actual filename.

```powershell
.\adb.exe version
.\adb.exe connect FIRE_TV_IP:5555
.\adb.exe devices
.\adb.exe shell getprop ro.product.cpu.abilist
.\adb.exe install -r ".\LiquidPlay.apk"
```

Replace `FIRE_TV_IP` with the device's actual local IP address and accept the debugging prompt on the TV. On Linux/macOS, use `adb` or `./adb` instead of `.\adb.exe`.

Check the optional SHA-256 checksum published with the release before installation:

```powershell
Get-FileHash ".\LiquidPlay.apk" -Algorithm SHA256
```

A checksum confirms file integrity when compared with the trusted published value. Do not ignore signature conflicts; a package signed with a different key cannot update the installed app. Preserve your existing installation and settings until you have read the release's migration instructions.

Disable ADB debugging after installation when not needed. Never expose ADB to the internet.

### On the TV

Open LiquidPlay. Start music on your phone, select the receiver shown on the TV from the AirPlay audio output menu, then open the lyrics view. Do not select screen mirroring if you only want music.

If the receiver does not appear, check that both devices share a local network without guest/client isolation and that the receiver is running. If lyrics are missing, try another track; synchronized lyrics depend on the availability of matching data. Do not enter Apple ID credentials in the receiver.

## Français

### Prérequis

- Fire TV avec architecture compatible avec l'APK (référence testée en développement : Fire TV Stick 4K Max / Fire OS 8 / armeabi-v7a).
- iPhone ou autre émetteur AirPlay compatible sur le même réseau local.
- APK publié sur la [page officielle des versions du projet](https://github.com/Nypsoow/LiquidPlay/releases).

### Installer depuis un ordinateur (ADB)

1. Sur Fire TV, ouvrez Paramètres → Ma Fire TV → Options pour les développeurs, puis activez le débogage ADB. Si le menu est masqué, rendez-vous dans À propos et appuyez plusieurs fois sur le nom de l'appareil pour l'activer.
2. Retrouvez l'adresse IP locale dans Paramètres → Ma Fire TV → À propos → Réseau.
3. Installez si besoin les [Android SDK Platform Tools](https://developer.android.com/tools/releases/platform-tools) sur votre ordinateur. Ouvrez PowerShell dans le dossier platform-tools.
4. Enregistrez l'APK publié sous `LiquidPlay.apk` ou remplacez ce nom dans les commandes par le nom réel.

```powershell
.\adb.exe version
.\adb.exe connect IP_FIRE_TV:5555
.\adb.exe devices
.\adb.exe shell getprop ro.product.cpu.abilist
.\adb.exe install -r ".\LiquidPlay.apk"
```

Remplacez `IP_FIRE_TV` par l'adresse IP locale de votre appareil, puis acceptez la demande de débogage sur la TV. Sous Linux/macOS, utilisez `adb` ou `./adb` au lieu de `.\adb.exe`.

Comparez l'empreinte SHA-256 avec celle éventuellement publiée dans la version :

```powershell
Get-FileHash ".\LiquidPlay.apk" -Algorithm SHA256
```

Une empreinte concordante permet de contrôler l'intégrité par rapport à la valeur de confiance publiée. Une différence de signature empêche de mettre à jour un APK existant : ne désinstallez rien avant d'avoir lu les instructions de migration et sauvegardé ce qui doit l'être.

Désactivez le débogage ADB lorsque vous n'en avez plus besoin. Ne l'exposez jamais à Internet.

### Sur la télévision

Ouvrez LiquidPlay, lancez votre musique sur votre téléphone et sélectionnez le récepteur affiché à l'écran depuis le menu de sortie audio AirPlay. Ouvrez ensuite la vue paroles. N'utilisez pas la recopie vidéo si vous souhaitez uniquement la musique.

Si le récepteur n'apparaît pas, vérifiez que les appareils sont sur le même réseau local, sans isolement des clients Wi-Fi, et que le récepteur est actif. Si les paroles manquent, testez un autre morceau : leur disponibilité dépend des données correspondantes. Ne saisissez pas vos identifiants Apple dans le récepteur.
