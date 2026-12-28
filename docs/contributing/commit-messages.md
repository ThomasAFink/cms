# Commit message convention

RefArch CMS uses the same commit subject shape as [eAppointment](https://it-at-m.github.io/eappointment/setup-and-development/development-rules/commit-message-convention.html), with `GH` and `CMS` as project scopes.

## Format

```text
type(PROJECT-123): short summary
type(PROJECT): short summary
type(PROJECT-1 PROJECT-2): short summary
type(PROJECT-1): fix(PROJECT-2): short summary
```

Examples:

- `feat(GH-1): land architecture docs`
- `fix(GH-8): hide draft pages from the public site`
- `docs(CMS): document GitHub Pages deploy`
- `chore(GH): update GitHub Actions`
- `feat(GH-36 GH-37): add dashboard and settings`
- `feat(CMS-1): fix(GH-2): shared setup change`

## Types

- `feat`: new feature
- `fix`: bug fix
- `clean`: refactor without behavior change
- `docs`: documentation only
- `chore`: maintenance, dependencies, tooling
- `test`: automated tests only

## Projects

- `GH`: GitHub issue in this repository, for example `GH-1`
- `CMS`: product-level RefArch CMS work that is not tied to one GitHub issue

The ticket number is optional. `chore(GH): update lockfile` is valid.

## Hook

The `commit-msg` hook checks only the subject line. Merge subjects that start with `Merge` are accepted.

Bypass only in an emergency:

```bash
git commit --no-verify -m "feat(GH-1): urgent fix"
```
