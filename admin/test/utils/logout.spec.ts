import { describe, expect, test } from "vitest";

import { buildLogoutUrl } from "@/utils/logout";

describe("buildLogoutUrl", () => {
  test("givenAdminRedirect_thenPointAtConfiguredKeycloakLogout", () => {
    const logoutUrl = new URL(
      buildLogoutUrl("http://localhost:8083/admin/signed-out")
    );
    const configuredLogoutUrl = new URL(
      import.meta.env.VITE_KEYCLOAK_LOGOUT_URL
    );

    expect(logoutUrl.origin + logoutUrl.pathname).toBe(
      configuredLogoutUrl.origin + configuredLogoutUrl.pathname
    );
    expect(logoutUrl.searchParams.get("client_id")).toBe(
      import.meta.env.VITE_KEYCLOAK_CLIENT_ID
    );
    expect(logoutUrl.searchParams.get("post_logout_redirect_uri")).toBe(
      "http://localhost:8083/admin/signed-out"
    );
  });
});
