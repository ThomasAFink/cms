# Code reviews

Pull requests on this repository use [CodeRabbit](https://www.coderabbit.ai/) for an automated first review. The settings live in [`.coderabbit.yaml`](https://github.com/ThomasAFink/cms/blob/main/.coderabbit.yaml), the same approach as RefArch templates.

## What CodeRabbit does

- Reviews every pull request when it opens
- Reviews again when the pull request changes
- Uses the assertive profile, so comments stay specific
- Leaves PMD and ESLint to the repository lint and CI jobs

Comment `@coderabbitai review` on a pull request to request another review. Comment `@coderabbitai configuration` to see the resolved settings.

## GitHub App

CodeRabbit reviews only after the [coderabbitai GitHub App](https://github.com/apps/coderabbitai) has access to `ThomasAFink/cms`.

1. Open the app page and choose Configure or Install
2. Select the `ThomasAFink` account
3. Grant access to `cms`, or to all repositories on the account
4. Open a pull request to confirm that CodeRabbit posts a review

The public repository can use CodeRabbit without a paid plan. A private fork needs its own CodeRabbit access.
