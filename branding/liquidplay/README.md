# LiquidPlay brand assets

`liquidplay-brand.png` is the supplied Fire TV artwork. The Windows PowerShell
script `generate.ps1` derives the launcher icons, internal mark and 16:9 banners
from it. Run the script from any directory to regenerate the checked-in assets.

The optimized candidate uses `com.weenas.castbay.polish` to match the installed
LiquidPlay test build. Updating it requires the original private signing key.
The workflow builds an unsigned candidate when the signing secrets are absent.
Never commit a keystore or its passwords.
