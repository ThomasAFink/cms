import { createPinia, setActivePinia } from "pinia";
import { beforeEach, describe, expect, test, vi } from "vitest";

import {
  getUserInfo,
  UserInfoAuthError,
  UserInfoLoadError,
} from "@/apis/userinfo-client";
import { useUserInfoStore } from "@/stores/userinfo";
import { USERINFO_EMPTY } from "@/types/UserInfo";

vi.mock("@/apis/userinfo-client", async () => {
  const actual = await vi.importActual<typeof import("@/apis/userinfo-client")>(
    "@/apis/userinfo-client"
  );
  return {
    ...actual,
    getUserInfo: vi.fn(),
  };
});

describe("userInfo store", () => {
  beforeEach(() => {
    setActivePinia(createPinia());
    vi.mocked(getUserInfo).mockReset();
  });

  test("givenUserInfo_thenMarkAuthenticated", async () => {
    vi.mocked(getUserInfo).mockResolvedValue({
      ...USERINFO_EMPTY,
      preferred_username: "editor",
    });
    const store = useUserInfoStore();

    await store.fetchUserInfo();

    expect(store.loadState).toBe("authenticated");
    expect(store.userInfo?.preferred_username).toBe("editor");
  });

  test("givenEndedAuthentication_thenMarkUnauthenticated", async () => {
    vi.mocked(getUserInfo).mockRejectedValue(new UserInfoAuthError());
    const store = useUserInfoStore();

    await store.fetchUserInfo();

    expect(store.loadState).toBe("unauthenticated");
    expect(store.userInfo).toBeNull();
  });

  test("givenLoadFailure_thenMarkFailed", async () => {
    vi.mocked(getUserInfo).mockRejectedValue(new UserInfoLoadError());
    const store = useUserInfoStore();

    await store.fetchUserInfo();

    expect(store.loadState).toBe("failed");
    expect(store.userInfo).toBeNull();
  });

  test("givenLateFailure_thenKeepNewerSuccess", async () => {
    let rejectFirst: (error: Error) => void = () => undefined;
    const firstRequest = new Promise<never>((_resolve, reject) => {
      rejectFirst = reject;
    });
    vi.mocked(getUserInfo)
      .mockReturnValueOnce(firstRequest)
      .mockResolvedValueOnce({
        ...USERINFO_EMPTY,
        preferred_username: "editor",
      });
    const store = useUserInfoStore();

    const firstFetch = store.fetchUserInfo();
    await store.fetchUserInfo();
    rejectFirst(new UserInfoLoadError());
    await firstFetch;

    expect(store.loadState).toBe("authenticated");
    expect(store.userInfo?.preferred_username).toBe("editor");
  });
});
