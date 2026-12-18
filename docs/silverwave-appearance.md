# Silverwave Android appearance

Silverwave Retro is enabled by default. In **Settings > Appearance > Theme > Player theme**, choose Modern, Silverwave Retro or XP Blue & Silver. The saved legacy retro preference is preserved when upgrading. Light, dark, system and pure-black theme modes remain available.

XP Blue & Silver is a separate original theme inspired by early-2000s desktop music players. It uses an indigo and pearlescent silver console, cobalt framing, sculpted highlights, a wave-mark header, compact metallic shelf headers and mood filters, a continuous recessed Home feed, framed Speed Dial captions with a three-dimensional surprise die, three-column recommendation cards, and docked navigation with a green selection indicator. The phone mini-player uses an inset track display with a green activity lamp and progress rail, and ringed cobalt transport buttons, independent of the saved mini-player layout and artwork background preferences. Those preferences return when switching themes. The classic library uses matching catalog tabs and command bars. It keeps the retro library and visualizer options. Floating header and navigation preferences are temporarily overridden and restored when leaving the XP theme; no playback settings or account data are changed. In pure black mode the background and navigation remain black.

The retro theme uses a fixed steel-blue and silver palette, smaller corners, metallic header and mini-player surfaces, and compact song rows with a 56 dp minimum touch height. It adds a subtle gradient to the solid Now Playing background; artwork-based background options remain unchanged. Material You, artwork-driven system colors, custom seed color and palette style are temporarily overridden while the retro theme is active. Existing preferences are retained for when the theme is disabled. The theme is applied only by the Android theme provider.

## Now Playing

On a regular portrait phone displaying compact audio artwork, XP Blue & Silver uses a dedicated silver console with a cobalt toolbar, flexible inset display, Now Playing and Queue tabs, previous/next visualizer buttons and a tappable effect label, combined track and time display, one curved transport deck with shuffle and repeat, a slim volume slider, and docked queue, timer, like, share, lyrics and menu controls. The current visualizer selection persists when paused, and the display shows the album artwork instead of a blank panel. While playing, the effect still uses measured local audio. Video, fullscreen and animated artwork, active lyrics, landscape, narrow-height layouts and Listen Together guests keep their existing specialized layout. The queue has compact square artwork rows, a separate duration column and a docked command bar in the same silver console.

With the retro theme active on Android phones and tablets, the expanded player uses a metallic transport bank with tactile pressed states, a wider blue play/pause control, and a recessed monospaced elapsed/duration display. The standard stock seek slider and playback timing are unchanged. XP Blue & Silver uses a sculpted transport deck with round controls and green indicators on the optional classic seek slider. Album artwork in the regular square view has a shallow bezel, and track information has an inset panel when using the solid background. Full-screen artwork, canvas and video retain their existing display and contrast handling.

The retro transport design works with all three existing player types. Classic keeps its dedicated repeat and like buttons; narrow panes move those two buttons to a second row. The other layout choices, action menus, queue, lyrics, cast and Listen Together restrictions remain in place. Turning the retro theme off restores each player's original styling. Android TV and the separate full-screen video player keep their existing transport controls.

## Android smoke test

- Switch among Modern, Silverwave Retro and XP Blue & Silver, then test light, dark, system and pure black. Restart and confirm the selected theme and navigation settings are retained. In XP Blue & Silver, test labeled navigation and restore previously enabled floating bars by switching back to Modern.
- In XP Blue & Silver, check the Home shelf headers, compact Speed Dial captions and artwork, mix cards, horizontal scrolling, selected mood filters, integrated recognition and shuffle actions, and inset mini-player skip controls. Switch the saved mini-player type and background, confirm XP keeps its own console, and switch back to Modern to verify the saved choices return. Check narrow and wide screens and large fonts.
- Open Home, Search, Library and a playlist; check text and selected rows, long-press song menus and open a song. Check the same screens with the retro theme off.
- Play music, expand and collapse the mini-player, seek, skip and open the queue and lyrics. Confirm continued playback when changing the theme or locking the phone.
- Switch between solid and artwork-based Now Playing backgrounds, and verify that each still works. Test in portrait and landscape.
- Test each player type with the retro theme enabled and disabled. Check skip, play/pause, the loading indicator, repeat and like in Classic, and the time display during seeking and live playback.
- Check the XP portrait console with pause/resume, visualizer previous/next and picker, casting, volume, audio/video switching, track actions and queue rows. Check the expanded player with large font sizes, narrow split-screen widths, expanded lyrics and artwork swipes. Confirm the transport controls remain reachable. Check keyboard navigation and TalkBack labels.
- Confirm that video fullscreen, Android TV, and Listen Together guest controls remain unchanged.

## Visualizers

In the regular square-artwork Now Playing view, tap the equalizer icon at the top-right of the artwork, or tap the effect label below the display in the XP portrait console. Choose Album art, one of the eight XP-style effects, Spectrum bars, Oscilloscope, Frequency waves, Neon orbit, or one of the eleven retro effects described below. The selection is saved and shared between portrait and landscape. The visualizer replaces the album cover rather than the seek bar or transport controls. Fullscreen/canvas artwork, lyrics, video, Android TV and very short portrait views keep their existing display.

The retro collection consists of original procedural effects inspired by classic desktop music players. No third-party skins, shaders or artwork are bundled.

| Effect | What reacts to the music |
| --- | --- |
| Prism bloom | Rotating, mirrored glass-like polygons change radius and color intensity with the spectrum. |
| Aurora ribbons | Translucent colored curtains rise and twist with the frequency bands. |
| Star tunnel | A perspective starfield travels outward, with bass strengthening the trails. |
| Plasma currents | Flowing, overlapping colored contours expand and distort with different frequency ranges. |
| Spectrum terrain | A perspective mesh shows the most recent 24 measured spectra. |
| Chromatic vortex | Six colorful curling arms expand and twist with their spectral bands. |
| Chrome wireframe | A rotating 3D torus expands on bass and ripples across its surface with the other bands. |
| Firefly drift | Glowing particles drift along curved paths; their size and trails react to the music. |
| Luminous loom | Interwoven Lissajous loops stretch and change intensity with the spectrum. |
| Pixel mosaic | Mirrored tiles expand and shift color according to the bands. |
| Solar flare | Curved solar prominences rise from a pulsing warm core. |

The XP-style choices are listed first after Album art. They are original interpretations of the visualization families from the Windows XP era, not ports of the original Microsoft plugins.

| XP-style effect | What reacts to the music |
| --- | --- |
| Ambience | Translucent colored pools and liquid ripples. |
| Bars and waves | Segmented frequency bars with a PCM scope. |
| Battery | Concentric electric traces shaped by the PCM waveform. |
| Particle | Rotating perspective dot lattice with frequency-driven height. |
| Plenoptic | Soft, curling colored smoke trails. |
| Spikes | Radial crown with spectrum-driven points. |
| Musical colors | Rotating fan of colored beams with frequency-driven length. |
| Alchemy | Layered, morphing iridescent lobes. |

The nineteen retro and XP-style effects fill the square artwork area. Rotation and travel targets advance with audio energy on fresh samples. A display-frame loop interpolates the spectrum, waveform and phase between measured targets for smoother motion, including scrolling the terrain between rows. The terrain retains at most 24 frequency frames (about 1.2 seconds at the maximum sampling rate). Pause, track changes, switching effects, hiding the player or an unavailable audio route clear the effect state.

The visualizers consume the app's existing post-equalizer PCM spectrum data. The oscilloscope, XP-style Bars and waves, and XP-style Battery use a signed trace from the first PCM channel; the other animated modes use the 18 frequency bands. Capture requires no microphone permission and remains in memory. The existing meter consumer path temporarily disables audio offload while a visualizer is visible; hiding it, collapsing the player, opening the queue or turning off the retro theme releases the consumer. The analysis runs off the UI and audio threads at no more than 20 updates per second. Drawing follows the display frame clock, skipping intermediate ticks to target at most about 60 frames per second; the draw loop suspends while waiting for local PCM. Pausing clears the display and stops analysis and drawing. System animation scale zero suppresses capture, and casting or unavailable PCM shows a status instead of simulated audio.

### Visualizer smoke test

- Play a track, open the effect picker, and switch through all twenty-three visualizers and back to Album art. Check that motion follows the song rather than a timer. Test quiet and loud passages, pause/resume, seek, track changes, repeat and crossfade.
- Check the selected visualization after app restart and orientation changes. Swipe artwork to skip, then open queue and lyrics or collapse the player. Confirm playback continues and visualization stops while hidden.
- Check playback with EQ, normalization, offload-compatible audio, Bluetooth and casting. The visualizer must not require recording permissions. Verify that the MetroEQ meter still functions and that audio offload remains eligible after the last meter consumer is released.
- Disable the retro theme; the picker disappears and the original artwork returns. Enable system reduced-motion settings and verify capture stops.

## Classic library

The retro theme enables a classic library on Android phones and tablets by default. **Settings > Appearance > Theme > Classic library** switches between the catalog and the existing layout without disabling the rest of the theme. Classic starts in list view for each category; its per-category list/grid preferences are stored separately from the original layout.

The catalog buttons let you go directly to All, Tracks, Artists, Albums, Playlists, Liked, Downloaded and Podcasts (when visible). The album and podcast subfilters still work, and the toolbar provides sorting, sort direction, search and a list/grid toggle. List rows have compact artwork, alternating silver or dark surfaces, and a highlight for the current song. Tracks show album and duration when available; albums show year and track count when known. The results bar counts the currently displayed items, not the total remote library. Grid sizing by pinch, queue actions, context menus, hidden items and manual ordering retain their original behavior. No account or library data migration is required.

### Classic library smoke test

- Switch directly between every category, including both album subfilters and the podcast tabs. Hide podcasts and confirm the category disappears.
- Toggle list/grid in Tracks and Albums independently; restart, disable Classic library and confirm the original view preferences are intact, then enable it again.
- Search, sort in both directions, play a track, open a collection and its item menu, swipe to queue and reorder a manual list. Check current-track highlighting and missing metadata.
- Check light/dark appearance, narrow screens, orientation changes, large text and TalkBack. The original library remains in use on TV, desktop and iOS.
