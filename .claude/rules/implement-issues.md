# Implement issues

Follow this loop for issue work. Human detail lives in `docs/contributing/` and `docs/implementation-order.md`.

1. Read `docs/implementation-order.md` and the linked GitHub issue. Work the next listed issue unless the user names another.
2. Update `main`, then create a branch from `main`.
3. Implement only that issue's scope and done-when checks.
4. Verify locally:
   - Backend: `mvn verify` with Java 25 from `docs/contributing/local-setup.md`
   - Admin and public site: lint, test, and build when those modules change
   - Stack, gateway, or login: the README health checklist
5. Commit with the subject format in `docs/contributing/commit-messages.md`, for example `feat(GH-18): …`.
6. Open a pull request to `main` with `.github/pull_request_template.md` and `Closes #N`.
7. Handle CodeRabbit comments: apply a finding that still matches the code; otherwise reply with the reason. Resolve the thread after the reply.
8. Request the next review with `@coderabbitai full review`. If the included review is rate limited, wait until the posted reset, then request the full review again.
9. Merge only when the user asks and the pull request is approved with green CI.
