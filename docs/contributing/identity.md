# Identity and login

Keycloak is the only login source. The RefArch gateway keeps the OpenID Connect login, session cookie, and JWT mapping. Users type a username and password on the Keycloak login page. The CMS and the gateway do not add HTTP Basic Auth or a second password store.

## Local login

Open the admin at `http://localhost:8083/admin`. An unauthenticated request redirects to the themed Keycloak form. After a successful staff login the gateway session returns to the dashboard.

Local users are listed in [local setup](./local-setup.md). Each password matches the username.

Logout uses the Keycloak end-session endpoint. The admin reads that URL and the Keycloak client ID from the build-time variables `VITE_KEYCLOAK_LOGOUT_URL` and `VITE_KEYCLOAK_CLIENT_ID`. Local defaults point at `local_realm` and client `local`. Confirm logout on the Keycloak page. The signed-out screen is a public page that does not load admin assets. It clears the gateway session cookie in the browser. Login starts the gateway OpenID Connect flow again. If the gateway returns to the public site after that login, open `/admin`.

The RefArch gateway disables application logout and keeps its own session until `SPRING_SESSION_TIMEOUT`. Clearing the browser cookie ends access from that browser. A copied `SESSION` cookie can still call authenticated routes until the gateway session expires.

## Corporate identity providers

A corporate install keeps the same gateway login. Finish first-run setup first so a local admin exists, then add the identity provider in Keycloak and keep that local admin account for break-glass access. See [first-run setup](./first-run.md).

1. Open the Keycloak admin console for `local_realm`
2. For LDAP or Active Directory, add a User Federation provider and map the CMS client roles
3. For Entra ID or another OIDC or SAML provider, add an Identity Provider and map the CMS client roles
4. Leave username and password login enabled for the local admin account

See [ADR 0004](../adr/0004-identity-and-roles.md) and [ADR 0005](../adr/0005-internal-and-external-use.md).
