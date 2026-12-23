# Install Silverwave on Windows (preview)

## Requirements and download

Use 64-bit Windows 10 or later on an x64 PC, including a Surface 3 running 64-bit Windows. Silverwave's preview uses the existing desktop JVM player and includes its Java runtime and FFmpeg. Microsoft Edge WebView2 Runtime is required for YouTube Music login. This is an unsigned portable preview, not an installer, and has not been tested on a Surface 3.

Open the [Silverwave Windows x64 preview workflow](https://github.com/MrMinerAA/Silverwave/actions/workflows/silverwave-windows.yml), choose a successful run for the desired revision and download its `Silverwave-Windows-x64` artifact (GitHub requires sign-in). Extract the artifact wrapper to obtain `Silverwave-Windows-x64.zip` and its SHA-256 checksum. Compare the checksum before extracting the actual portable ZIP:

```powershell
Get-FileHash -Algorithm SHA256 .\Silverwave-Windows-x64.zip
Get-Content .\Silverwave-Windows-x64.zip.sha256
```

## Run and verify

1. Extract the complete portable ZIP to a writable directory, such as a folder called Silverwave under Documents. Keep the runtime and helper files together with the launcher.
2. Create an empty `portable.txt` file next to `Metrolist.exe` before first launch to keep settings, library and caches in a separate `.metrolist` folder beside the launcher. The executable retains its upstream filename for compatibility with the packaged launcher.
3. Launch `Metrolist.exe` and confirm the Silverwave app opens. Sign in and play an audio track, open a playlist, and test a restart with the same account.
4. On a low-memory device, start with audio-only playback and static artwork. Leave animated artwork or visualizations off until playback is stable. Settings > Appearance > Misc > Reduce motion is enabled by default on desktop to reduce decorative animations, image loading effects, page transitions and progress redraws. Disable it to restore animated presentation. If scrolling is still slow, click the logo three times in Settings > About to unlock Developer tools, then check Render backend. Try Direct3D or OpenGL instead of Auto, restarting after each change; restore Auto if a renderer fails. Monitor Task Manager for memory use and sustained CPU load.

If login fails on a Windows installation with removed system components, check that WebView2 Runtime is installed from Microsoft. Do not bypass Windows security warnings without verifying the download and its source.

## Updates and restore

The preview does not install an update over Metrolist or offer Android-only releases as desktop updates. Download a new Windows ZIP and extract it after quitting the running app. Back up the prior `portable.txt` and `.metrolist` data before copying them into the new extraction. Login cookies and OS-protected credentials are not portable; moving the extraction can require signing in again. Keep personal music downloads separately. See [portable mode](../desktop.md#portable-mode) and [desktop logs](../desktop.md#logs-and-profiling).

The preview retains the desktop layout. In Settings > Appearance > Color theme, choose Custom / Material You, Silverwave Retro, XP Blue & Silver, or Silverwave Aero. These presets change the colors and console chrome without replacing the desktop navigation or playback layout. Fixed-color presets skip artwork-based color extraction. The desktop installer and signed Windows release are separate work.
