# LiquidPlay brand assets

`liquidplay-brand.png` is the supplied Fire TV artwork. The Windows PowerShell
script `generate.ps1` derives the launcher icons, internal mark and 16:9 banners
from it. Run the script from any directory to regenerate the checked-in assets.

The stable candidate uses `com.weenas.liquidplay` so it can coexist with
CastBay and earlier LiquidPlay test builds. Build with `-PliquidplayStable=true
-PliquidplayUnsigned=true`, then sign locally using `tools/sign-liquidplay.ps1`.
The signing key and Windows DPAPI-protected password are stored outside the
repository. Keep a secure backup of the key and its password. Never commit
either to the repository.
