# Architecture

RefArch CMS is a publisher platform. Editors manage content in an authenticated admin. Readers consume a public, mobile-first website. Both talk to one Spring Boot backend through the RefArch API gateway.

## Goals

- Clean module boundaries, with HTML, API, and admin UI kept apart
- Server-rendered public pages for news, research, and business publishing
- Installable themes for the public site
- Installable plugins for backend and admin behavior
- OpenID Connect login for staff and commenters, with username and password on standalone installs
- First-run setup that creates the initial admin and selects a starter theme
- One product for internal corporate sites and external websites
- Queue-backed Claude translation with editor review
- First-party page-view and site-view insights
- Per-network share buttons that can be switched on or off

## System context

```text
Readers ──────────────┐
                      ▼
                 API Gateway
                 /    |    \
                /     |     \
     Public site   Admin    CMS API
        Nuxt       Vue       Spring Boot
         │          │           │
         └──────────┴───────────┤
                                ├── PostgreSQL
                                ├── Keycloak
                                └── Job workers (translation, later)
```

The gateway is the only public entry. It serves:

- public routes for an external website: reader pages, published content, comment reads, and analytics beacons
- authenticated routes for `/admin` and mutating `/api` calls
- the first-run setup wizard while the CMS is uninstalled

On an internal corporate install, reader routes can require login. ADR 0005 describes the two profiles.

## Components

### API Gateway

Use the RefArch Gateway image. It terminates the browser session, performs the OpenID Connect login, maps the session cookie to a JWT, and routes to the public site, admin, and backend.

Public CMS traffic is configured with public route patterns. Admin and write APIs stay authenticated.

### Public site

The reader site is a Nuxt application. It fetches published content from the backend and returns HTML. Themes control layout, typography, navigation, and article presentation. The default theme is mobile first.

This is a deliberate CMS-specific addition to RefArch. The RefArch frontend template is a Vue SPA with client-side routing, which is the right shape for the admin and the wrong shape for a news homepage.

### Admin

The editorial UI starts from the RefArch frontend template: Vue 3, Vuetify, TypeScript, Vite. It is used by people with staff roles. Route guards hide screens the current role cannot use. Authorization is still enforced in the backend.

Admin sections are Dashboard, Pages, Posts, Media, Comments, Insights, Appearance, Users, and Settings. The dashboard is the home screen after login. Settings are grouped: General, Reading, Discussion, Media, Permalinks, Sharing, Translation, Privacy, and Integrations. ADR 0008 records this.

### CMS backend

One Spring Boot service owns content, media metadata, comments, settings, translation jobs, and insight aggregates. It exposes a REST API. Public read endpoints return only published content. Write endpoints require staff roles.

Persistence is PostgreSQL. Schema changes go through migrations.

### Identity

Keycloak is the identity provider. The CMS stores a local user profile keyed by the Keycloak subject, plus CMS-specific fields such as display name and comment preferences. Passwords live in Keycloak.

Standalone installs use the Keycloak username and password form. The gateway still performs the OpenID Connect login and session handling from RefArch. Local login sessions idle out after 48 hours and cannot last longer than one week. Corporate installs can broker Entra ID, LDAP, or another provider in Keycloak. ADR 0004 records this. The local steps are in [identity and login](contributing/identity.md).

### First-run setup

A new install opens a setup wizard. The operator enters the site title, chooses public or internal use, creates the first admin username and password, and picks a starter theme with one click. The backend creates that admin in Keycloak and then locks the wizard. ADR 0006 records this.

### Extensions

Themes and plugins are first-class, with a smaller first implementation:

- Themes: Nuxt layers / Vue packages that the public site can select
- Plugins: backend modules with a manifest, migrations, admin routes, and public hooks

The first release can register extensions at build or deploy time. Runtime install from an admin screen is a later milestone.

## Content model (first version)

| Entity          | Purpose                                             |
| --------------- | --------------------------------------------------- |
| Page            | Standalone content with a slug and publish state    |
| Post            | Dated article for the blog                          |
| Media           | Uploaded files and image variants                   |
| Comment         | Reader response on a post, moderated                |
| User profile    | Local projection of a Keycloak user                 |
| Setting         | Site title, theme, share buttons, API keys          |
| Translation job | Claude request, source, target locale, review state |
| Page view       | First-party insight event                           |

Pages and posts share: title, slug, body, status (`draft`, `published`, `archived`), locale, SEO fields, and timestamps.

## Public request flow

1. A reader opens `https://example.com/research/climate`.
2. The gateway matches a public route and forwards to the public site.
3. Nuxt loads the published page from the CMS API.
4. The active theme renders mobile-first HTML.
5. Optional share buttons appear according to site settings.
6. A first-party beacon records a page view.

## Editorial request flow

1. An editor opens `/admin`.
2. The gateway redirects to Keycloak if there is no session.
3. The editor signs in with username and password, or with corporate SSO when that provider is configured.
4. The admin loads and calls `/api` with the gateway session.
5. The backend checks the JWT and the staff role.
6. The editor saves a draft or publishes.

## Translation flow

1. An editor stores a Claude API key in settings. The backend encrypts it at rest.
2. The editor requests a translation for a page or post.
3. A worker calls Claude and stores a draft in the target locale.
4. The editor reviews and publishes. Machine output stays unpublished until that review.

## Dashboard, settings, and insights

After login, editors land on the dashboard. It shows site status, recent pages and posts, pending comments, and setup health.

Settings hold site title, locale, reading options, discussion rules, media limits, permalinks, share buttons, the Claude API key, privacy switches, and later plugin integrations.

The public site records first-party events: page views and site visits. The insights section shows counts over time, top content, and a date range. Privacy settings can turn collection off. Third-party analytics can be added later as a plugin.

## Quality gates

Pull requests run RefArch module checks: Java formatting and static analysis, frontend lint and format, unit tests, CodeQL, and Trivy.

End-to-end API and UI tests live in `cmsautomation/`, using ATAF with Cucumber, REST Assured, and Selenium. That module follows the zmsautomation pattern and can run without Jira against local Keycloak. ADR 0007 records this.

## Security notes

- Public pages on an external website require no login
- Internal installs can require login for reader routes
- Commenting requires an authenticated reader account
- Passwords are stored in Keycloak, and the gateway keeps session login
- API keys and secrets stay on the backend
- The backend authorizes every write
- CSRF protection stays on at the gateway
- SBOM actuator endpoints stay off in closed deployments

## What this architecture leaves for later

- Runtime plugin and theme marketplace
- Multisite
- Visual drag-and-drop page builder
- Native mobile apps
- Extra microservices beyond gateway, public site, admin, one backend, and the `cmsautomation` test module
