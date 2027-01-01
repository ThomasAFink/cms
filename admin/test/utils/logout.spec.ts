import { describe, expect, test } from "vitest";

import { buildLogoutUrl } from "@/utils/logout";

describe("buildLogoutUrl", () => {
  test("givenAdminRedirect_thenPointAtKeycloakLogout", () => {
    const logoutUrl = new URL(
      buildLogoutUrl("http://localhost:8083/admin/signed-out")
    );

    expect(logoutUrl.origin + logoutUrl.pathname).toBe(
      "http://keycloak:8100/auth/realms/local_realm/protocol/openid-connect/logout"
    );
    expect(logoutUrl.searchParams.get("client_id")).toBe("local");
    expect(logoutUrl.searchParams.get("post_logout_redirect_uri")).toBe(
      "http://localhost:8083/admin/signed-out"
    );
  });
});
