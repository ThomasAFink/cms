# First-run setup

A new install opens a setup wizard at `/setup`. The operator enters the site title and locale, chooses a public or internal profile, creates the first admin, and picks a starter theme. The backend creates that admin in Keycloak, stores the local profile and site settings, and then locks the wizard.

See [ADR 0006](../adr/0006-first-run-setup.md) and [ADR 0005](../adr/0005-internal-and-external-use.md).

## Wizard

Until setup is complete, public-site routes redirect to `/setup`. The wizard is available without login.

The form collects:

1. Site title and default locale
2. Public website or internal site
3. First admin username, email, and password
4. A bundled starter theme: `starter` or `journal`

On submit, `POST /api/public/setup` creates the Keycloak user, sets the password, assigns the CMS `admin` role, and saves the settings. Setup stores the username as the Keycloak first and last name so the first login is not stopped by Verify Profile. A second submit returns `409`. After setup, `/admin` uses the normal gateway login. Sign in with the username and password just created.

The installer uses the local Keycloak bootstrap admin only while setup is open. Those credentials stay in backend configuration under `cms.setup.keycloak`. Before creating the first admin, setup declares the admin-only Keycloak user attribute `cmsSetupNonce` so a retry can recover a user if the create response is lost.

After setup, the dashboard checks whether a CMS admin still exists with a separate read-only service account under `cms.dashboard.keycloak`. That client can read client and user membership and cannot create users or reset passwords. If the lookup fails, the dashboard still loads and reports the admin status as unknown.

An upgrade from an existing CMS database keeps setup locked, including a V001 schema that has Flyway history and no `user_profile` table, and including when `user_profile` has no rows. The upgrade lock is recorded before Flyway runs, so a restart still keeps setup locked. A new empty database still opens the wizard, including if the first startup stops before `site_settings` exists.

## Public and internal profiles

A public install serves reader pages without login.

An internal install asks for login before showing site pages, including Nuxt Content data routes such as `/__nuxt_content/**`. Browser requests validate the gateway session cookie. Server requests through the gateway validate the relayed bearer token against Keycloak userinfo. INTERNAL installs do not keep Nuxt Content dumps in browser `localStorage`. Staff admin login works in both profiles. Corporate SSO is added later in Keycloak. See [identity and login](./identity.md).

With the local stack running, `cd public-site && npm test` signs in as `reader` and opens INTERNAL `/` and `/about`. That live check is skipped when the gateway is not reachable.

## Local stack

Local testdata marks the CMS as installed so the existing `admin` / `admin` users keep working. `GET /api/public/setup` then reports `installed: true`.

To try the wizard on a running local stack, mark the singleton settings row as uninstalled and restart is not required:

```sql
update site_settings
set installed = false,
    site_title = null,
    locale = null,
    deployment_profile = null,
    theme_id = null,
    installed_at = null
where id = 'aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee';
```

Open `http://localhost:8083/setup`. Use a new admin username. The local `admin` user already exists in Keycloak.

Restarting the local backend does not rerun `R__Testdata.sql` unless that script changed. Restore the installed local settings with:

```sql
update site_settings
set installed = true,
    site_title = 'RefArch CMS',
    locale = 'en',
    deployment_profile = 'PUBLIC',
    theme_id = 'starter',
    installed_at = current_timestamp
where id = 'aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee';
```
