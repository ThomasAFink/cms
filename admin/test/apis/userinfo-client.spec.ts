import { afterEach, describe, expect, test, vi } from "vitest";

import {
  getUserInfo,
  UserInfoAuthError,
  UserInfoLoadError,
} from "@/apis/userinfo-client";

describe("getUserInfo", () => {
  afterEach(() => {
    vi.unstubAllGlobals();
  });

  test("givenUnauthorizedResponse_thenThrowAuthError", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue(new Response(null, { status: 401 }))
    );

    await expect(getUserInfo()).rejects.toBeInstanceOf(UserInfoAuthError);
  });

  test("givenServerError_thenThrowLoadError", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue(new Response(null, { status: 500 }))
    );

    await expect(getUserInfo()).rejects.toBeInstanceOf(UserInfoLoadError);
  });
});
