# Silverwave Android releases and updates

Silverwave has its own Android update source at `MrMinerAA/Silverwave` on GitHub. Debug, benchmark, Izzy and unsigned builds do not enable the in-app updater. Signed release builds use the existing Settings > Updates screen, startup checks, download progress and Android package installer. The updater only selects the exact `Silverwave.apk` asset from this repository and retains verification of its GitHub SHA-256 digest, Android package ID and signing certificate. The inherited force-install retry can skip a failed digest check but must still validate the package and signing certificate.

## One-time setup

Generate a permanent release key locally with Java's keytool. Use a strong password and keep an encrypted offline backup. Losing the key prevents normal updates of existing signed installs.

```sh
keytool -genkeypair -v -keystore silverwave-release.jks -storetype JKS -alias silverwave -keyalg RSA -keysize 3072 -validity 10000
```

On Windows PowerShell, copy the Base64 representation to the clipboard:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes((Join-Path $PWD "silverwave-release.jks"))) | Set-Clipboard
```

In the Silverwave repository, go to Settings > Secrets and variables > Actions > New repository secret. Add:

| Secret | Value |
| --- | --- |
| SILVERWAVE_KEYSTORE_BASE64 | Base64-encoded keystore. |
| SILVERWAVE_KEYSTORE_PASSWORD | Keystore password. |
| SILVERWAVE_KEY_ALIAS | Key alias (silverwave if using the command above). |
| SILVERWAVE_KEY_PASSWORD | Key password. |

Do not commit the keystore, paste it into chat or put secrets in workflow files. The base64 string is sensitive. Set the clipboard to an empty string or overwrite it after creating the secret. Optional integrations may use their own existing Last.fm or Lyprio credentials.

## Create a release

1. Merge and test the changes on `main`. For every version after the initial release, increase both `appVersion` in `gradle.properties` and `versionCode` in `androidApp/build.gradle.kts`. The stable app version must be numeric MAJOR.MINOR.PATCH.
2. Run **Silverwave signed Android release** from Actions, on `main`. The job signs the universal APK using the configured key, verifies the signature, package name and version, and creates a draft GitHub release with the APK and checksum. Signing credentials are only available to the build step; the publication job cannot access them.
3. Review the draft, the build's signing-certificate output and the notes. Download and test the APK before publishing. Publish the draft only when satisfied.
4. Install the first signed release on your phone. It has a different ID from the debug APK, so it can install alongside it. Export/import a backup if needed and sign in again if required.
5. After publishing the next signed release using the same key, open Settings > Updates to check and install. Android may request permission to install apps or confirmation for the install.

The workflow refuses to overwrite an existing release or tag. It does not automatically publish a draft release. Do not distribute CI debug artifacts as updates to a signed installation. No app version was changed merely to enable this updater.

## Verify

- Confirm the updater is absent in a debug or unsigned build, and visible in a signed release.
- Install an initial signed version and check for a newer published Silverwave release. Confirm download progress and the installation prompt.
- Verify the installed version, settings, account and playback after the update. A package signed with a different key or a different application ID must fail verification.
- Test cancel, interrupted download, insufficient free space and retry. Test while music is playing, with automatic installation disabled and enabled.
