# LiquidPlay V1.0.1

Development starts from the validated `v1.0.0-liquidplay` tag
(`d780fb9d5609136492a82b14b1eff614884cf085`). The stable branch, tag and
published release remain unchanged.

## Ambient lighting

The music screen blurs a small copy of the received artwork on a background
dispatcher. It caches up to four blurred images and draws them edge-to-edge
with slow movement. Original colour relationships are retained instead of
boosting individual quantized colours. Invalid or absent artwork uses the
static Crystal backdrop. Automatic, Chill and Party control movement. Motion
stops on pause, when the screen saver takes over, when the menu opens, or when
Android requests reduced motion. Colour changes fade between tracks.

The effect is visual only. Physical lighting, audio beat detection and animated
Apple Music artwork are outside this iteration.

## Karaoke

The existing LRCLIB timestamps drive the active line. Simultaneous lines are
grouped for display. Wrapped text is measured and fitted into the available
space. Extremely long lines may still be truncated at the minimum readable
size. Remote navigation reveals the controls after they hide. Missing synced
lyrics retain the return-to-player action.

## Verification pending

- Run the Android unit tests, including `BackdropTest`.
- Try all four sample covers, missing or corrupt artwork and rapid track changes.
- Check pause, reduced motion, each lighting intensity and screen saver.
- Check long, simultaneous and multilingual lyrics, remote focus and return.
- Validate audio, navigation and performance on Fire TV before any release.

The supplied cover images are test references. The private room image must stay
outside the repository and no pack image is used as a production background.
No release or deployment is part of this development step.

## Inherited update checker

The existing update checker queries the upstream `weenas/castbay` GitHub releases.
Its installer may offer an APK with a different package or signature, which
Android can reject. This behaviour was left unchanged in this visual iteration.
Review update handling separately before distributing another version.
