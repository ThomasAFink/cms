const DEFAULT_KEYCLOAK_LOGOUT_URL =
  "http://keycloak:8100/auth/realms/local_realm/protocol/openid-connect/logout";
const DEFAULT_KEYCLOAK_CLIENT_ID = "local";

export function buildLogoutUrl(redirectUri: string): string {
  const logoutUrl = new URL(
    import.meta.env.VITE_KEYCLOAK_LOGOUT_URL || DEFAULT_KEYCLOAK_LOGOUT_URL
  );
  logoutUrl.searchParams.set(
    "client_id",
    import.meta.env.VITE_KEYCLOAK_CLIENT_ID || DEFAULT_KEYCLOAK_CLIENT_ID
  );
  logoutUrl.searchParams.set("post_logout_redirect_uri", redirectUri);
  return logoutUrl.toString();
}
