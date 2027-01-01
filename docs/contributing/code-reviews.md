# Code reviews

Pull requests on this repository use [CodeRabbit](https://www.coderabbit.ai/) for an automated first review. The settings live in [`.coderabbit.yaml`](https://github.com/ThomasAFink/cms/blob/main/.coderabbit.yaml), the same approach as RefArch templates.

## What CodeRabbit does

- Reviews every pull request when it opens
- Reviews again when the pull request changes
- Uses the assertive profile, so comments stay specific
- Requests changes while blocking findings remain, then approves once those findings are resolved and the latest commit has been reviewed
- Leaves PMD and ESLint to the repository lint and CI jobs

`main` requires a pull request, one approving review, and the status checks listed in [repository hygiene](./repository-hygiene.md). A CodeRabbit approval counts toward the review requirement. Comment `@coderabbitai review` on a pull request to request another review. Comment `@coderabbitai configuration` to see the resolved settings. Comment `@coderabbitai approve` to approve after the review threads are resolved.

## GitHub App

CodeRabbit reviews only after the [coderabbitai GitHub App](https://github.com/apps/coderabbitai) has access to `ThomasAFink/cms`.

1. Open the app page and choose Configure or Install
2. Select the `ThomasAFink` account
3. Grant access to `cms`, or to all repositories on the account
4. Open a pull request to confirm that CodeRabbit posts a review

The public repository can use CodeRabbit without a paid plan. A private fork needs its own CodeRabbit access.
