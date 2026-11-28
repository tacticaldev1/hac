# NOVA Combat Event Log Update

Added a configurable Combat Event Log to the HUD.

- Observes nearby player health decreases and logs the amount lost.
- Logs player deaths/downs observed by the client.
- Adds detected totem-pop events to the same feed.
- Events expire automatically and the feed is capped to six entries.
- Enable **Combat Event Log** in HUD settings.

This is observational client-side logging only. Damage changes are not attributed to the local player; other players, environmental damage, and server-side health corrections can also produce entries. Events are limited to players currently visible in the client world. Build and in-game verification were not available in this environment.
