# Identity and login

Keycloak is the only login source. The RefArch gateway keeps the OpenID Connect login, session cookie, and JWT mapping. Users type a username and password on the Keycloak login page. The CMS and the gateway do not add HTTP Basic Auth or a second password store.

## Local login

Open the admin at `http://localhost:8083/admin`. An unauthenticated request redirects to the themed Keycloak form. After a successful staff login the gateway session returns to the dashboard.

Local users are listed in [local setup](./local-setup.md). Each password matches the username.

Logout uses the Keycloak end-session endpoint. Confirm logout on the Keycloak page. The admin then shows a signed-out screen. Login starts the gateway OpenID Connect flow again. The gateway has no application logout route, so the old gateway session can still be present until that new login replaces it. If the gateway then returns to the public site, open `/admin`.

## Corporate identity providers

A corporate install keeps the same gateway login. Add the identity provider in Keycloak, then keep a local admin account for break-glass access.

1. Open the Keycloak admin console for `local_realm`
2. For LDAP or Active Directory, add a User Federation provider and map the CMS client roles
3. For Entra ID or another OIDC or SAML provider, add an Identity Provider and map the CMS client roles
4. Leave username and password login enabled for the local admin account

See [ADR 0004](../adr/0004-identity-and-roles.md) and [ADR 0005](../adr/0005-internal-and-external-use.md).
