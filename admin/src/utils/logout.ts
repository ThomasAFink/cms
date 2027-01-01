const KEYCLOAK_LOGOUT_URL =
  "http://keycloak:8100/auth/realms/local_realm/protocol/openid-connect/logout";

export function buildLogoutUrl(redirectUri: string): string {
  const logoutUrl = new URL(KEYCLOAK_LOGOUT_URL);
  logoutUrl.searchParams.set("client_id", "local");
  logoutUrl.searchParams.set("post_logout_redirect_uri", redirectUri);
  return logoutUrl.toString();
}
