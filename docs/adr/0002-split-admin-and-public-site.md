# ADR 0002 — Split admin SPA and public site

- State: accepted
- Date: 2026-12-28

## Context

RefArch frontends are Vue single-page applications with HTML5 history routing. That works for an editorial admin behind login.

A news, research, or business site has different requirements:

- Readers arrive from search, newsletters, and social shares
- Crawlers and link unfurlers need HTML with title, description, and body
- The first screen has to work on a phone
- Themes must change the public look without rewriting the admin

A client-rendered admin SPA does not satisfy those public-site requirements.

## Decision

Run two frontends:

- `admin/`: RefArch Vue SPA for editors, mounted at `/admin`
- `public-site/`: Nuxt application for readers, mounted at `/`

The public site server-renders published pages. The default theme is mobile first. Theme packages plug into the public site only.

The gateway routes:

- `/admin/**` to the admin
- `/api/**` to the backend
- `/` and content URLs to the public site

## Consequences

- The repository has two Node applications with different jobs
- SEO, Open Graph tags, and share previews are implemented in the public site
- Editors keep a RefArch-style admin
- Theme work stays on the public site
- Local development runs gateway, admin, public site, backend, PostgreSQL, and Keycloak
