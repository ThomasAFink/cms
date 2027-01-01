import { mdiShieldLock } from "@mdi/js";
import { createRouter, createWebHistory } from "vue-router";
import {
  routes as fileBasedRoutes,
  handleHotUpdate,
} from "vue-router/auto-routes";

import { hasAnyRole } from "@/composables/useHasAnyRole";
import { STATUS_INDICATORS } from "@/constants";
import { useSnackbarStore } from "@/stores/snackbar";
import { useUserInfoStore } from "@/stores/userinfo";

const routes = [
  ...fileBasedRoutes,
  { path: "/:catchAll(.*)*", redirect: "/" }, // CatchAll route
];

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
});

router.beforeEach(async (to, from) => {
  const userInfoStore = useUserInfoStore();
  const snackbarStore = useSnackbarStore();
  if (to.path === "/signed-out" || to.path === "/load-error") {
    return true;
  }

  if (!userInfoStore.userInfo) {
    await userInfoStore.fetchUserInfo();
  }

  if (userInfoStore.loadState === "failed") {
    return { path: "/load-error" };
  }

  if (!userInfoStore.userInfo) {
    return { path: "/signed-out" };
  }

  if (
    !to.meta.hasAnyRole ||
    hasAnyRole(to.meta.hasAnyRole, userInfoStore.currentRoles)
  ) {
    return true;
  }

  snackbarStore.push({
    color: STATUS_INDICATORS.ERROR,
    text: "Du hast nicht die erforderlichen Berechtigungen, um diese Seite anzuzeigen.",
    icon: mdiShieldLock,
  });

  if (to.path !== "/no-access") {
    return { path: "/no-access" };
  }

  if (from.name) {
    return false;
  }

  return { path: "/no-access" };
});

if (import.meta.hot) {
  handleHotUpdate(router);
}

export default router;
