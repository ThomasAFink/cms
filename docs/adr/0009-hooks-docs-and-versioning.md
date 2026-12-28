# ADR 0009 — Git hooks, documentation site, and versioning

- State: accepted
- Date: 2026-12-28

## Context

eAppointment uses Husky and commit subjects such as `feat(GH-1): …`. RefArch templates build VitePress docs and deploy them to GitHub Pages. RefArch already documents Semantic Versioning and release workflows. RefArch CMS needs the same repository practices.

## Decision

- Use Husky with a `commit-msg` hook modeled on eAppointment
- Accept subjects such as `feat(GH-1): …`, `fix(GH-2): …`, and `docs(CMS): …`
- Allow `GH` and `CMS` scopes, with optional ticket numbers
- Build the handbook with VitePress and deploy it to GitHub Pages from `main`
- Version the product with Semantic Versioning and tags `vMAJOR.MINOR.PATCH`
- Keep docs on `main` until a later need for versioned handbooks

## Consequences

- Local commits fail when the subject or staged lint checks fail
- Contributors install hooks with `npm install` at the repository root
- GitHub Pages must use GitHub Actions as the source
- The first product tag waits until images and the MVP publish slice exist
