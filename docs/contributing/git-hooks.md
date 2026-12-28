# Git hooks

This repository uses Husky, the same way [eAppointment](https://it-at-m.github.io/eappointment/setup-and-development/git-hooks.html) does.

## Setup

From the repository root:

```bash
npm install
```

The `prepare` script points Git at `.husky/`.

## Hooks

### `pre-commit`

Empty placeholder. Real checks run in `commit-msg` so the subject is validated first.

### `commit-msg`

Fail-fast order:

1. Commit subject, using [the commit message convention](./commit-messages.md)
2. Docs lint, when files under `docs/` are staged
3. Admin lint, when `admin/` exists and those files are staged
4. Public-site lint, when `public-site/` exists and those files are staged
5. Backend Spotless, when Java or Maven files in `backend/` are staged

Missing `node_modules` skips the related Node check with a warning. Run `npm install` in that module first.

## Bypass

```bash
git commit --no-verify -m "feat(GH-1): urgent fix"
```

Use `--no-verify` only when necessary.
