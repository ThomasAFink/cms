# Implementation order

This is the working sequence after the initial repository setup. Issue numbers are GitHub issues in this repository.

## Setup status

Initial setup from [#55](https://github.com/ThomasAFink/cms/issues/55) is complete:

- Architecture handbook, ADRs, and contributing guides are on `main`
- Husky hooks enforce `feat(GH-1):` style commit subjects
- Docs lint and GitHub Pages deploy: [https://thomasafink.github.io/cms/](https://thomasafink.github.io/cms/)
- RefArch backend, admin, and local stack start locally
- Nuxt public-site shell starts on port 3000
- Module CI runs backend verify, admin lint/test/build, and public-site lint/build
- Local login sessions idle out after 48 hours and last at most one week ([#56](https://github.com/ThomasAFink/cms/issues/56))
- The MIT license is on the repository ([#24](https://github.com/ThomasAFink/cms/issues/24))
- CodeRabbit is configured for pull request reviews ([#58](https://github.com/ThomasAFink/cms/issues/58))

Setup is not the finished product. These gaps remain before feature work can feel like a CMS:

- The gateway still sends `/` to the admin, not the public site ([#3](https://github.com/ThomasAFink/cms/issues/3))
- Keycloak still has RefArch `reader` / `writer` roles, not CMS roles ([#5](https://github.com/ThomasAFink/cms/issues/5))
- Opening the admin on port 8081 can flicker, because login belongs on the gateway at port 8083
- `cmsautomation`, CodeQL, Trivy, Renovate, rulesets, and the project board are not in place yet

## Order

Work top to bottom. Later items depend on earlier ones.

### 1. Finish the foundation

1. Wire gateway routes: `/` public site, `/admin` admin, `/api` backend, public read routes unauthenticated ([#3](https://github.com/ThomasAFink/cms/issues/3))
2. Expose health through the gateway without breaking login ([#6](https://github.com/ThomasAFink/cms/issues/6))
3. Create CMS Keycloak roles and local user profiles ([#5](https://github.com/ThomasAFink/cms/issues/5))
4. Keep Keycloak username and password login, and turn the admin into the CMS staff shell ([#18](https://github.com/ThomasAFink/cms/issues/18), [#7](https://github.com/ThomasAFink/cms/issues/7))
5. Add remaining security and repo hygiene: Renovate, CodeQL, Trivy, dependency review, actionlint, rulesets ([#23](https://github.com/ThomasAFink/cms/issues/23), [#26](https://github.com/ThomasAFink/cms/issues/26))
6. Publish the CMS OpenAPI contract ([#29](https://github.com/ThomasAFink/cms/issues/29))

Do not start pages, posts, or the setup wizard before gateway routes and CMS roles exist. Those features need `/admin`, public `/`, and real roles.

### 2. First-run and staff home

1. First-run wizard: site title, public or internal profile, initial admin, starter theme ([#19](https://github.com/ThomasAFink/cms/issues/19), [#20](https://github.com/ThomasAFink/cms/issues/20))
2. Admin dashboard as the screen after login ([#36](https://github.com/ThomasAFink/cms/issues/36))
3. Settings: general, reading, discussion, media, permalinks ([#37](https://github.com/ThomasAFink/cms/issues/37))
4. Users admin for CMS profiles and roles ([#38](https://github.com/ThomasAFink/cms/issues/38))

The wizard needs settings storage, an admin role, and a starter theme. A minimal default theme can land with the wizard and then be finished in the next slice.

### 3. MVP publish slice

Success: a fresh install is completed in the browser, an editor publishes a page and a post, and a reader opens both on a phone.

1. Default mobile-first theme ([#12](https://github.com/ThomasAFink/cms/issues/12))
2. Pages: draft, publish, and public render ([#8](https://github.com/ThomasAFink/cms/issues/8))
3. Draft preview ([#39](https://github.com/ThomasAFink/cms/issues/39))
4. Revisions ([#40](https://github.com/ThomasAFink/cms/issues/40))
5. Posts and blog index ([#9](https://github.com/ThomasAFink/cms/issues/9))
6. Media library ([#10](https://github.com/ThomasAFink/cms/issues/10))
7. Media image sizes and variants ([#41](https://github.com/ThomasAFink/cms/issues/41))
8. Comments for logged-in readers ([#11](https://github.com/ThomasAFink/cms/issues/11))
9. Sitemap and robots.txt ([#42](https://github.com/ThomasAFink/cms/issues/42))
10. ATAF smoke tests for API login and public page render ([#22](https://github.com/ThomasAFink/cms/issues/22))

Pages come before posts. Media can start in parallel with pages if uploads are needed for page images. Comments wait until posts exist and reader login works.

### 4. Publisher features

1. Theme selection contract and Appearance screen ([#13](https://github.com/ThomasAFink/cms/issues/13), [#51](https://github.com/ThomasAFink/cms/issues/51))
2. Plugin module contract ([#14](https://github.com/ThomasAFink/cms/issues/14))
3. Menus and navigation ([#43](https://github.com/ThomasAFink/cms/issues/43))
4. SEO fields ([#45](https://github.com/ThomasAFink/cms/issues/45))
5. RSS feed ([#46](https://github.com/ThomasAFink/cms/issues/46))
6. Site search ([#44](https://github.com/ThomasAFink/cms/issues/44))
7. Share buttons with per-network toggles ([#17](https://github.com/ThomasAFink/cms/issues/17))
8. Insights: page views, site views, and top content ([#16](https://github.com/ThomasAFink/cms/issues/16))
9. Privacy settings for insights and comments ([#48](https://github.com/ThomasAFink/cms/issues/48))
10. Claude translation with API key and editor review ([#15](https://github.com/ThomasAFink/cms/issues/15))
11. Comment notification email ([#47](https://github.com/ThomasAFink/cms/issues/47))

Insights should wait until public pages exist. Translation should wait until pages and posts have a stable content model. Privacy settings should land with or immediately after insights.

### 5. Operate and harden

1. Dockerfiles and gateway wiring for backend, admin, and public site ([#30](https://github.com/ThomasAFink/cms/issues/30))
2. Secrets for database, Keycloak, and API keys ([#32](https://github.com/ThomasAFink/cms/issues/32))
3. Structured logging, metrics, and health ([#33](https://github.com/ThomasAFink/cms/issues/33))
4. Production media storage decision ([#34](https://github.com/ThomasAFink/cms/issues/34))
5. First deploy target: Compose, Kubernetes, or both ([#35](https://github.com/ThomasAFink/cms/issues/35))
6. Helm values, after the deploy target is chosen ([#31](https://github.com/ThomasAFink/cms/issues/31))
7. Backup and restore ([#49](https://github.com/ThomasAFink/cms/issues/49))
8. Accessibility pass ([#50](https://github.com/ThomasAFink/cms/issues/50))
9. Semantic Versioning tags and releases ([#54](https://github.com/ThomasAFink/cms/issues/54))
10. GitHub Project board, once `gh` has project scope ([#27](https://github.com/ThomasAFink/cms/issues/27))

Accessibility can start earlier on the default theme, but the full pass waits until admin and public screens exist.

## Already delivered by setup

These issues are done even if they are still open:

- [#1](https://github.com/ThomasAFink/cms/issues/1) architecture README and ADRs
- [#2](https://github.com/ThomasAFink/cms/issues/2) RefArch backend, admin, and stack import
- [#4](https://github.com/ThomasAFink/cms/issues/4) Nuxt public-site shell
- [#21](https://github.com/ThomasAFink/cms/issues/21) lint, format, and unit test Actions
- [#25](https://github.com/ThomasAFink/cms/issues/25) CODEOWNERS, templates, and labeler
- [#28](https://github.com/ThomasAFink/cms/issues/28) Java 25 and Keycloak hosts documentation
- [#52](https://github.com/ThomasAFink/cms/issues/52) Husky hooks and commit convention
- [#53](https://github.com/ThomasAFink/cms/issues/53) GitHub Pages deploy
- [#55](https://github.com/ThomasAFink/cms/issues/55) initial project setup
- [#56](https://github.com/ThomasAFink/cms/issues/56) session timeouts
- [#57](https://github.com/ThomasAFink/cms/issues/57) implementation order
- [#24](https://github.com/ThomasAFink/cms/issues/24) MIT license
- [#58](https://github.com/ThomasAFink/cms/issues/58) CodeRabbit pull request reviews

## Next issue to implement

Start with [#3](https://github.com/ThomasAFink/cms/issues/3): gateway routes for the public site, admin, and API. That unblocks first-run setup and the first published page.
