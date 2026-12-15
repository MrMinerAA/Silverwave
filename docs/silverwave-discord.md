# Silverwave Discord application

Silverwave does not use another project's registered Discord application ID. Without a configured ID, Discord Rich Presence is unavailable; music playback and YouTube accounts are unaffected.

To enable it, register a Silverwave application in the Discord Developer Portal and add its public application ID as the repository Actions variable `SILVERWAVE_DISCORD_APP_ID` (Settings > Secrets and variables > Actions > Variables). Both the Android debug and signed release workflows read that variable. Local builds can use the same environment variable or `-PsilverwaveDiscordAppId=<application ID>`.

The existing OAuth integration requires the callback URI `metrolist-auth://discord/callback`, authorization code with PKCE, and the scopes `openid sdk.social_layer_presence`. Register the callback and ensure Discord authorizes those scopes for your application. The callback scheme is retained for platform compatibility; it is not a registered application ID. A new application may need Discord's approval to access the existing presence integration. Do not add a Discord client secret to APKs or to this public repository.

After switching from a previous application identity, sign in again. The integration discards previously stored credentials before connecting under the new identity. Test login, playback presence, pause, and logout on each intended platform before distributing the build.
