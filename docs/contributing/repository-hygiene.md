# Repository hygiene

Pull requests run RefArch-style security and dependency checks. Findings appear on the pull request or in the GitHub Security tab.

## Renovate

[`renovate.json5`](https://github.com/ThomasAFink/cms/blob/main/renovate.json5) extends the RefArch preset and limits updates to `backend`, `admin`, `public-site`, `docs`, `stack`, `cmsautomation`, GitHub Actions, and the root `package.json` and `package-lock.json`.

Renovate commit subjects use `chore(GH):` so they pass the repository commit-message check.

Renovate opens update pull requests only after the [Renovate GitHub App](https://github.com/apps/renovate) has access to `ThomasAFink/cms`:

1. Open the app page and choose Configure or Install
2. Select the `ThomasAFink` account
3. Grant access to `cms`, or to all repositories on the account
4. Wait for the Renovate onboarding or dependency pull request

The repository uses Renovate instead of Dependabot version updates. Dependabot security alerts stay enabled so Renovate can open vulnerability fixes.

## CodeQL

[`.github/workflows/codeql.yml`](https://github.com/ThomasAFink/cms/blob/main/.github/workflows/codeql.yml) is the CodeQL advanced setup. It scans Java in `backend`, JavaScript/TypeScript/Vue, and GitHub Actions. Add `cmsautomation` to the Java build path when that module exists.

Leave GitHub default CodeQL setup off. Advanced setup and default setup cannot run together.

Enabled languages always run, including when a pull request did not touch that language, so each required CodeQL check reports a result. A job skipped by its `if` condition reports success and does not block a merge. A workflow that never starts leaves a required check pending.

## Trivy

[`.github/workflows/trivy.yml`](https://github.com/ThomasAFink/cms/blob/main/.github/workflows/trivy.yml) scans the repository on every pull request and every day at 03:00 UTC. Known exceptions live in [`.trivyignore`](https://github.com/ThomasAFink/cms/blob/main/.trivyignore).

The workflow scans the whole repository instead of RefArch per-module jobs. A required Trivy check needs one job that always starts.

## Dependency review and actionlint

[`.github/workflows/dependency-review.yml`](https://github.com/ThomasAFink/cms/blob/main/.github/workflows/dependency-review.yml) checks dependency licenses on pull requests.

[`.github/workflows/actionlint.yml`](https://github.com/ThomasAFink/cms/blob/main/.github/workflows/actionlint.yml) lints workflow files. [`.github/problem-matcher.json`](https://github.com/ThomasAFink/cms/blob/main/.github/problem-matcher.json) is the RefArch matcher for actionlint annotations.

## `main` ruleset

`main` uses a ruleset that:

- requires a pull request
- requires one approving review
- blocks force pushes
- requires these checks: `backend`, `admin`, `public-site`, `commit-message`, `actionlint`, `dependency-review`, `trivy`, `codeql-java (./backend)`, `codeql-javascript-typescript-vue`, and `codeql-actions`

A failing required check cannot merge. Direct pushes to `main` are blocked.
