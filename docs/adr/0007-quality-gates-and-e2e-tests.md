# ADR 0007 — Quality gates and end-to-end tests

- State: accepted
- Date: 2026-12-28

## Context

The CMS has no GitHub Actions yet. RefArch templates already define linting, formatting, unit tests, and CI workflows. End-to-end API and UI coverage is a separate concern. it@M’s [Agile Test Automation Framework](https://github.com/it-at-m/agile-test-automation-framework) is used by [zmsautomation](https://github.com/it-at-m/eappointment/tree/next/zmsautomation) for Cucumber API and UI tests, including standalone runs against local Keycloak.

## Decision

Use three test layers.

### 1. Module checks, on every pull request

- Backend: Spotless, PMD, SpotBugs, FindSecBugs, JUnit, `mvn verify`
- Admin and public site: ESLint, Prettier, vue-tsc or Nuxt typecheck, Vitest
- Workflows follow RefArch: build, actionlint, CodeQL, Trivy, dependency review, Compose healthcheck
- Commit subjects are checked locally by Husky and on pull requests
- CodeRabbit posts an automated review on every pull request
- Docs lint and GitHub Pages deploy run when `docs/` changes
- Renovate keeps Maven, npm, Docker, and GitHub Action versions current, using the RefArch Renovate preset where it fits this repository

### 2. ATAF end-to-end module `cmsautomation/`

Add a Maven module modeled on zmsautomation:

- `ataf-api`: REST Assured scenarios for the CMS API
- `ataf-ui`: Selenium scenarios for setup, admin, and the public site
- Feature files live in Git
- Jira and Xray stay optional and unused at the start
- UI login uses local Keycloak, as in the ATAF standalone guide

ATAF currently targets Java 21. The automation module may use Java 21 even while the backend uses Java 25.

### 3. Timing

- Module lint, format, and unit tests land with the RefArch import
- `cmsautomation` starts after the local stack, gateway login, and first public page exist
- Pull requests run module checks immediately
- ATAF smoke scenarios run on `main` and nightly once the module exists; the full UI suite can stay off the fast pull-request path until it is stable

## Consequences

- Developers get the same quality tools as other RefArch projects
- End-to-end tests cover the gateway, Keycloak, admin, and public site together
- Browser tests use Selenium through ATAF
- CI for this personal repository uses the public `it-at-m/lhm_actions`, with image publishing adapted to `ThomasAFink/cms`
