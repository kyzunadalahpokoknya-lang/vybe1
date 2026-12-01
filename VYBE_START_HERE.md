# Vybe - initial rebrand work

This ZIP is a first working rebrand pass on Metrolist's source tree, not a complete UI redesign.

## Applied
- Android app launcher label changed to **Vybe** (debug label: **Vybe Debug**).
- Default Android launcher icon changed to the supplied Vybe logo image.
- Adaptive launcher icon XML now uses the Vybe artwork on a dark background, with a simple monochrome V glyph.
- Android package/application ID is intentionally unchanged (`com.metrolist.music`) in this initial pass to avoid breaking integration and install/update assumptions.

## Next UI work
1. Map Android Compose screens and navigation entry points.
2. Redesign Home, Search, Library and Player in the Vybe visual style.
3. Update app-wide theme, typography, components and motion; keep performance in mind.
4. Review remaining app name/icon references, widgets, notifications and sharing.
5. Build and test Android debug/release variants.

## License and upstream
This project is based on Metrolist. Preserve the upstream LICENSE and comply with its GPL-3.0 obligations when distributing modified binaries. Keep upstream notices and make the corresponding source available as required by the license.
