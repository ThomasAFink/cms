import type { UserInfo } from "@/types/UserInfo";

import { defineStore } from "pinia";
import { computed, readonly, ref } from "vue";

import { getUserInfo, UserInfoAuthError } from "@/apis/userinfo-client";
import { STATUS_INDICATORS } from "@/constants";
import { useSnackbarStore } from "@/stores/snackbar";
import { Role } from "@/types/Role";

export type UserInfoLoadState =
  "unknown" | "authenticated" | "unauthenticated" | "failed";

function isRole(value: string): value is Role {
  return Object.values(Role).includes(value as Role);
}

export const useUserInfoStore = defineStore("userInfo", () => {
  const snackbarStore = useSnackbarStore();
  const internalUserInfo = ref<UserInfo | null>(null);
  const userInfo = readonly(internalUserInfo);
  const loadState = ref<UserInfoLoadState>("unknown");
  let latestRequestId = 0;

  async function fetchUserInfo(): Promise<void> {
    const requestId = ++latestRequestId;
    try {
      const loadedUserInfo = await getUserInfo();
      if (requestId !== latestRequestId) {
        return;
      }
      internalUserInfo.value = loadedUserInfo;
      loadState.value = "authenticated";
    } catch (error) {
      if (requestId !== latestRequestId) {
        return;
      }
      internalUserInfo.value = null;
      if (error instanceof UserInfoAuthError) {
        loadState.value = "unauthenticated";
        return;
      }
      loadState.value = "failed";
      snackbarStore.push({
        color: STATUS_INDICATORS.ERROR,
        text: "Nutzer konnte nicht geladen werden.",
      });
    }
  }

  const currentRoles = computed(() => {
    const allUserInfoRoles =
      Object.values(internalUserInfo.value?.resource_access ?? {})[0]?.roles ??
      [];
    return allUserInfoRoles.filter(isRole);
  });

  return { userInfo, currentRoles, loadState, fetchUserInfo };
});
