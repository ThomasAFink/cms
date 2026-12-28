# ADR 0003 — Modular monolith and extension model

- State: accepted
- Date: 2026-12-28

## Context

WordPress is popular because themes and plugins can be installed. A CMS that copies that product also needs a clear extension model.

RefArch allows several backend services. Starting with many services would slow down the first page-publish slice. Starting with a single unstructured backend would make plugins painful later.

## Decision

Keep one CMS backend service, split internally by module:

- content
- media
- comments
- identity profile
- settings
- translation
- insights
- extensions

Themes and plugins use explicit contracts:

- A theme provides public layouts, templates, and assets
- A plugin provides a manifest, optional migrations, optional admin screens, and backend hooks

The first implementation loads extensions that are present in the deployment. An admin installer and remote marketplace come after the core publish flow works.

## Consequences

- Local development stays understandable
- Module boundaries exist before plugin APIs are public
- Runtime install is deferred, and that deferral is documented
- Extra services are added only when a module needs independent scale, for example translation workers
