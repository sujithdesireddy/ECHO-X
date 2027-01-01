# Music Provider Integration Policy

EchoX treats each online service as an independent provider with explicit capabilities. A service appearing in search results does not mean its audio can be played inside EchoX.

## Capability model

Each provider adapter must document which of these capabilities it actually supports:

| Capability | Meaning |
|---|---|
| Account linking | User can connect an account through an approved flow |
| Catalogue search | Search provider metadata/catalogue |
| Track metadata | Read permitted titles, artists, artwork, and identifiers |
| Playlist read | Read playlists when permitted |
| Playlist write | Create or edit playlists when permitted |
| External playback | Control or open playback in the provider's own app |
| In-app playback | Play audio inside EchoX using an officially permitted SDK/API |

Capabilities must be represented separately in code and UI. Never infer in-app playback from catalogue search or playlist access.

## Rules

1. Use official, documented APIs and SDKs.
2. Follow current developer terms, subscription requirements, territory restrictions, rate limits, branding rules, and attribution requirements.
3. Do not scrape private endpoints or reverse-engineer protected interfaces.
4. Do not extract protected audio streams, bypass DRM, or circumvent access controls.
5. Do not proxy, cache, download, or redistribute provider audio unless the provider explicitly permits it.
6. Use approved OAuth flows and minimum required scopes.
7. Store credentials using platform-secure storage; never commit or log secrets.
8. Provide clear disconnect and sign-out behavior.
9. Handle expired credentials, revoked access, rate limits, and unavailable regions gracefully.
10. Re-check provider documentation before implementation and before release because policies can change.

## Provider evaluation record

Before adding a provider, record:

- Official developer documentation URL and review date
- Allowed authentication flow and required scopes
- Available capabilities from the table above
- Subscription, region, and platform restrictions
- Branding, attribution, and review requirements
- Data retention and privacy implications
- Test strategy and fallback behavior

If the provider does not officially permit in-app playback, EchoX may offer only the permitted metadata, playlist, account, or external-playback features—and must describe them accurately.
