# Roadmap

The dependency-aware sequence, with issue numbers, is in [implementation order](./implementation-order.md).

## Milestone 0 — Foundation

- Land architecture documents
- MIT license, repo templates, CODEOWNERS, CodeRabbit reviews, rulesets, and project board
- Husky commit hooks and commit message convention
- VitePress docs and GitHub Pages deploy
- Semantic Versioning and release tags
- Import RefArch backend, frontend, stack, and gateway wiring
- OpenAPI contract, Dockerfiles, Helm values, secrets, logging
- Add GitHub Actions for lint, format, unit tests, and Compose health
- Add Renovate, CodeQL, Trivy, dependency review, and actionlint
- Add the Nuxt public-site app
- Run the local stack with Keycloak roles and username/password login
- Health endpoints through the gateway

## Milestone 1 — MVP publish slice

- First-run setup: site title, public or internal profile, initial admin, starter theme
- Staff login with Keycloak username and password
- Admin dashboard
- Settings: general, reading, discussion, media, permalinks
- Pages with draft, preview, revisions, and publish
- Public mobile page render
- Posts and blog index
- Media library and image sizes
- Comments for logged-in readers
- Users admin
- Default theme
- Sitemap and robots.txt

Success: a fresh install is completed in the browser, an editor publishes a page and a post, and a reader opens both on a phone.

After the stack and first public page exist, add `cmsautomation` with ATAF smoke tests for API login and public page render.

## Milestone 2 — Publisher features

- Theme selection and Appearance
- Plugin module contract
- Claude translation with API key and review
- Insights for page views and site views
- Share buttons, enabled per network
- Menus, SEO fields, RSS, search
- Comment notification email
- Privacy settings, backup and restore, accessibility pass

## Later

- Corporate SSO connectors documented for internal installs
- Full ATAF UI suite for admin, comments, themes, and internal-site login
- Runtime extension installer
- Multisite, including intranet plus public website from one install
- Visual page builder
- Extra locales and translation memory
