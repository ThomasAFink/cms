# ADR 0004 — Identity and roles

- State: accepted
- Date: 2026-12-28
- Updated: 2026-12-28

## Context

The CMS needs staff logins and reader accounts for comments. RefArch authenticates with OpenID Connect and keeps authorization in the backend. The gateway already runs that login. Keycloak can present a username and password form, and it can also federate a corporate identity provider.

Public reading stays anonymous.

## Decision

- Keycloak is the only login source
- The gateway keeps the RefArch OpenID Connect login, session cookie, and JWT mapping
- Local login sessions idle out after 48 hours and cannot last longer than one week. The gateway session timeout matches the 48 hour idle timeout
- Password login is enabled in Keycloak. Users type a username and password on the Keycloak login page. The CMS and the gateway do not add HTTP Basic Auth or a second password store
- Corporate installs can add LDAP, Active Directory, Entra ID, or another OIDC/SAML provider in Keycloak
- The CMS stores a local profile for each Keycloak subject
- The backend maps Keycloak client roles to Spring authorities

Roles:

| Role          | Access                                        |
| ------------- | --------------------------------------------- |
| `admin`       | Settings, users, themes, plugins, all content |
| `editor`      | All pages, posts, comments, media             |
| `author`      | Own posts, media uploads                      |
| `contributor` | Own drafts, no publish                        |
| `reader`      | Comment on published posts                    |

Public `GET` routes for published pages, posts, media, and approved comments require no role.

## Consequences

- A standalone website install can feel like WordPress login: username, password, then `/admin`
- An internal install can send staff through corporate SSO, with a local admin account kept for break-glass access
- Password reset, MFA, and brute-force protection stay in Keycloak
- The Keycloak login page can be themed to match the CMS
- Comment forms send anonymous readers through the same login
- Role checks in the admin UI are convenience only
