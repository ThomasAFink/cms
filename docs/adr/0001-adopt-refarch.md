# ADR 0001 — Adopt it@M RefArch

- State: accepted
- Date: 2026-12-28

## Context

The CMS needs a durable application structure: authenticated admin, REST backend, identity, local development stack, and a path to production. WordPress-style mixed PHP templates are out of scope. The project considered Laravel and the it@M Reference Architecture.

RefArch provides Spring Boot, Vue, an API gateway, PostgreSQL, Keycloak, and documented security flows. It is a frame for web applications. It does not include a CMS, so this project adds content, themes, plugins, and a public site on top of that frame.

## Decision

Build the CMS on it@M RefArch:

- Backend: Java 25, Spring Boot, from the RefArch backend template
- Admin: Vue 3, Vuetify, TypeScript, from the RefArch frontend template
- Edge: RefArch Gateway
- Identity: Keycloak, OAuth 2.0 / OpenID Connect
- Database: PostgreSQL
- Local dependencies: RefArch `stack`

The product name is RefArch CMS. Package names use `io.github.thomasa.refarchcms`.

## Consequences

- Developers need Java, Maven, Node, and a container engine
- Browser login stays on the RefArch gateway and Keycloak. Password login is a Keycloak login form, described in ADR 0004
- The admin can reuse RefArch routing, roles, and gateway session handling
- CMS-specific surfaces, especially the public website, first-run setup, and internal versus external deployment, are recorded in later ADRs
- Hosting requires a JVM and Node, plus Keycloak and the gateway
