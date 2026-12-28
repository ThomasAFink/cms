# ADR 0005 — Internal corporate use and external websites

- State: accepted
- Date: 2026-12-28

## Context

The CMS is meant for the corporate environment it is built for, and for public websites. Those two uses share content, roles, themes, and the admin. They differ in who can see the site and how people log in.

## Decision

Ship one product with two deployment profiles.

### External website

- Public pages, posts, and media are readable without login
- Staff log in with Keycloak username and password, unless the operator adds another provider
- Readers who comment register or log in with a local Keycloak account
- Search engines and social previews can fetch the public HTML

### Internal corporate site

- The public-site routes can require login, so only signed-in staff see intranet pages
- Staff log in through the corporate identity provider brokered by Keycloak
- A local admin account remains available for setup and recovery
- The same admin, themes, and content model are used

A single install uses one profile. Serving an intranet and a public website from one install is a later multisite feature.

## Consequences

- Gateway public-route configuration depends on the profile
- The first-run installer asks whether the site is public or internal
- Corporate SSO is Keycloak configuration, added after the installer creates the first admin
- Themes still render the reader-facing site in both profiles
