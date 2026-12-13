# Silverwave Android appearance

The Silverwave retro theme is enabled by default. Turn it off in **Settings > Appearance > Theme** to restore the existing Metrolist styling. Light, dark, system and pure-black theme modes remain available.

The retro theme uses a fixed steel-blue and silver palette, smaller corners, metallic header and mini-player surfaces, and compact song rows with a 56 dp minimum touch height. It adds a subtle gradient to the solid Now Playing background; artwork-based background options remain unchanged. Material You, artwork-driven system colors, custom seed color and palette style are temporarily overridden while the retro theme is active. Existing preferences are retained for when the theme is disabled. The theme is applied only by the Android theme provider.

## Now Playing

With the retro theme active on Android phones and tablets, the expanded player uses a metallic transport bank with tactile pressed states, a wider blue play/pause control, and a recessed monospaced elapsed/duration display. The stock seek slider and playback timing are unchanged. Album artwork in the regular square view has a shallow bezel, and track information has an inset panel when using the solid background. Full-screen artwork, canvas and video retain their existing display and contrast handling.

The retro transport design works with all three existing player types. Classic keeps its dedicated repeat and like buttons; narrow panes move those two buttons to a second row. The other layout choices, action menus, queue, lyrics, cast and Listen Together restrictions remain in place. Turning the retro theme off restores each player's original styling. Android TV and the separate full-screen video player keep their existing transport controls.

## Android smoke test

- Switch between light, dark and pure black, and disable/re-enable the retro theme while signed in. Check that the selected theme is retained after restarting the app.
- Open Home, Search, Library and a playlist; check text and selected rows, long-press song menus and open a song. Check the same screens with the retro theme off.
- Play music, expand and collapse the mini-player, seek, skip and open the queue and lyrics. Confirm continued playback when changing the theme or locking the phone.
- Switch between solid and artwork-based Now Playing backgrounds, and verify that each still works. Test in portrait and landscape.
- Test each player type with the retro theme enabled and disabled. Check skip, play/pause, the loading indicator, repeat and like in Classic, and the time display during seeking and live playback.
- Check the expanded player with large font sizes, narrow split-screen widths, expanded lyrics and artwork swipes. Confirm the transport controls remain reachable. Check keyboard navigation and TalkBack labels.
- Confirm that video fullscreen, Android TV, and Listen Together guest controls remain unchanged.

The visualizer picker and audio-reactive drawing are a separate follow-up change; the regular artwork viewport is available for that work.
