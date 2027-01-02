# ADR 0006 — First-run setup

- State: accepted
- Date: 2026-12-28

## Context

WordPress can be installed from the browser: site title, first admin user, and a usable theme. This CMS should offer the same first-run path for both public websites and internal installs.

Keycloak holds passwords. The installer therefore creates the first admin in Keycloak and stores only the CMS profile and site settings locally.

## Decision

Until setup is complete, the gateway sends browser traffic to a setup wizard.

The wizard collects:

1. Site title and default locale
2. Deployment profile: public website or internal site
3. First admin username, email, and password
4. A starter theme, chosen with one click from the bundled themes

On submit, the backend:

1. Creates the Keycloak user, sets the password, and assigns the `admin` role
2. Stores the local admin profile
3. Saves site settings and the selected theme
4. Marks setup complete and disables the wizard

After setup, `/admin` uses the normal gateway login. The new admin signs in with the username and password just created.

The wizard runs only while the CMS is uninstalled. A lock prevents a second admin from being created through the same public form.

## Consequences

- A new install is usable without hand-editing Keycloak or theme files
- Bundled themes must include at least one basic theme that works on mobile
- The installer needs a confidential Keycloak admin client or bootstrap credentials available only during setup
- After setup, dashboard admin-health checks use a separate read-only Keycloak service account
- Corporate SSO can be connected after the first admin exists
