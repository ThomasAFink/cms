# ADR 0008 — Admin dashboard, settings, and insights

- State: accepted
- Date: 2026-12-28

## Context

RefArch CMS needs an editorial admin with the sections people expect from a WordPress-style CMS. Earlier notes mentioned settings and insights in passing. The admin home, the settings groups, and the insights screens were not specified.

## Decision

The admin navigation contains these sections:

| Section    | Purpose                                                                       |
| ---------- | ----------------------------------------------------------------------------- |
| Dashboard  | Home after login: site status, recent content, pending comments, setup health |
| Pages      | Create, edit, preview, publish                                                |
| Posts      | Blog articles                                                                 |
| Media      | Uploads and image variants                                                    |
| Comments   | Moderation queue                                                              |
| Insights   | Page views, site views, top content, time range                               |
| Appearance | Active theme and starter themes                                               |
| Users      | CMS profiles and roles, backed by Keycloak                                    |
| Settings   | Site configuration                                                            |

Settings groups:

- General: title, tagline, locale, timezone, public or internal profile
- Reading: homepage, posts per page, search engine visibility
- Discussion: comments on or off, moderation, reader login
- Media: upload limits and image sizes
- Permalinks: page and post URL patterns
- Sharing: per-network share buttons
- Translation: Claude API key and default locales
- Privacy: insight collection and comment data
- Integrations: future plugin settings

Insights shows first-party metrics only:

- Site views and page views over time
- Top pages and posts
- A simple date range
- Collection can be switched off in Privacy settings

The dashboard is the default `/admin` route. Insights is its own section and also feeds summary cards on the dashboard.

## Consequences

- Editors land on a useful home screen, not an empty shell
- Settings stay grouped instead of one long form
- Insights, sharing, translation, and privacy each have a settings home
- Plugin settings can later appear under Integrations
