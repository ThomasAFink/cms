# RefArch CMS

A modular content management system for news, research, and business sites.

RefArch CMS covers the jobs people expect from WordPress — pages, a blog, comments, user accounts, themes, and plugins — plus publisher features such as Claude-assisted translation, first-party insights, and per-network share buttons. The public site is mobile first and server-rendered so articles stay indexable and shareable.

The same product can run as a public website or as an internal corporate site. A first-run wizard creates the initial admin and lets the operator pick a starter theme.

This repository follows the [it@M Reference Architecture](https://refarch.oss.muenchen.de/): Spring Boot for the backend, Vue for the admin UI, an API gateway, PostgreSQL, and Keycloak for identity.

## Status

The RefArch backend, admin, local stack, and Nuxt public-site shell run locally. Product features start after this foundation.

Read in this order:

1. [Architecture overview](docs/architecture.md)
2. [ADR 0001 — Adopt it@M RefArch](docs/adr/0001-adopt-refarch.md)
3. [ADR 0002 — Split admin SPA and public site](docs/adr/0002-split-admin-and-public-site.md)
4. [ADR 0003 — Modular monolith and extension model](docs/adr/0003-modular-monolith-and-extension-model.md)
5. [ADR 0004 — Identity and roles](docs/adr/0004-identity-and-roles.md)
6. [ADR 0005 — Internal corporate use and external websites](docs/adr/0005-internal-and-external-use.md)
7. [ADR 0006 — First-run setup](docs/adr/0006-first-run-setup.md)
8. [ADR 0007 — Quality gates and end-to-end tests](docs/adr/0007-quality-gates-and-e2e-tests.md)
9. [ADR 0008 — Admin dashboard, settings, and insights](docs/adr/0008-admin-dashboard-settings-insights.md)
10. [ADR 0009 — Git hooks, documentation site, and versioning](docs/adr/0009-hooks-docs-and-versioning.md)
11. [Roadmap](docs/roadmap.md)
12. [Implementation order](docs/implementation-order.md)
13. [Local setup](docs/contributing/local-setup.md)
14. [Identity and login](docs/contributing/identity.md)

## Architecture at a glance

```
Browser
  └── API Gateway (RefArch)
        ├── /              public site (Nuxt, server-rendered)
        ├── /admin         editorial admin (Vue + Vuetify)
        └── /api           CMS backend (Spring Boot)
              ├── PostgreSQL
              └── Keycloak (OpenID Connect)
```

| Surface     | Audience             | Stack                                                              |
| ----------- | -------------------- | ------------------------------------------------------------------ |
| Public site | Readers              | Nuxt, Vue, mobile first, SSR                                       |
| Admin       | Editors and admins   | Vue 3, Vuetify, RefArch frontend template                          |
| Backend     | Both surfaces        | Java 25, Spring Boot, REST                                         |
| Gateway     | All traffic          | RefArch Gateway                                                    |
| Identity    | Staff and commenters | Keycloak, OAuth 2.0 / OIDC, username and password or corporate SSO |
| Data        | CMS content          | PostgreSQL                                                         |

Admin sections: Dashboard, Pages, Posts, Media, Comments, Insights, Appearance, Users, Settings.

## Local prerequisites

These match the current RefArch template requirements:

- Java 25
- Maven 3.9+
- Node.js 26 LTS
- npm 11+
- Docker or Podman
- `127.0.0.1 keycloak` in `/etc/hosts`

See [local setup](docs/contributing/local-setup.md) for start commands.

After clone, install Git hooks from the repository root:

```bash
npm install
```

Commit subjects use `feat(GH-1): …`, `fix(GH-2): …`, or `docs(CMS): …`. See [commit messages](docs/contributing/commit-messages.md). Pull requests are reviewed by CodeRabbit. See [code reviews](docs/contributing/code-reviews.md).

The local stack uses the RefArch `stack` folder for PostgreSQL, Keycloak, and the gateway. Open `http://localhost:8083` for the public site and `http://localhost:8083/admin` for the editorial admin.

## Local health checklist

With the stack, backend, admin, and public site running, these checks prove each component is up. Run them from the repository root. Unauthenticated `/admin` still redirects to Keycloak.

```bash
curl -sS -o /dev/null -w "%{http_code}\n" http://localhost:8083/actuator/health
curl -sS -o /dev/null -w "%{http_code}\n" http://localhost:8083/api/actuator/health
curl -sS -o /dev/null -w "%{http_code}\n" http://localhost:8083/admin/actuator/health
curl -sS -o /dev/null -w "%{http_code}\n" http://localhost:8083/health
curl -sS -o /dev/null -w "%{http_code}\n" http://keycloak:8100/auth/realms/local_realm
docker compose -f stack/docker-compose.yml exec postgres pg_isready -d postgres -U admin
curl -sI http://localhost:8083/admin
```

Expected results: the first five commands print `200`, Postgres reports that it is accepting connections, and `/admin` returns `302` to `/oauth2/authorization/sso`.

## Repository layout

```
backend/          Spring Boot CMS API
admin/            Vue editorial UI (from the RefArch frontend template)
public-site/      Nuxt reader site and default theme
cmsautomation/    ATAF API and UI end-to-end tests
stack/            Local PostgreSQL, Keycloak, and gateway
docs/             VitePress handbook, ADRs, and contributing guides
.husky/           Git hooks for commit messages and lint
.github/          Issue templates, PR template, workflows
```

## Delivery order

The detailed sequence is in [implementation order](docs/implementation-order.md).

1. Finish remaining foundation gaps: Renovate, CodeQL, Trivy, and related repository hygiene
2. Complete first-run setup: initial admin, starter theme, public or internal profile
3. Publish a page from the admin and open it on a phone
4. Add posts, media, comments, dashboard, settings, and roles
5. Add themes, plugins, translation, insights, and share controls

WordPress feature parity is a long-term product goal. The first shippable slice is: finish setup, log in with username and password, create a page, publish it, read it on mobile.

## License

MIT. See [LICENSE](LICENSE).
