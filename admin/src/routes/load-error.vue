<template>
  <v-container class="fill-height">
    <v-row class="text-center">
      <v-col>
        <h1 class="text-headline-medium mb-4">
          {{ t("views.loadError.header") }}
        </h1>
        <p class="mb-6">
          {{ t("views.loadError.body") }}
        </p>
        <v-btn
          color="primary"
          data-test="load-error-retry"
          @click="retry"
        >
          {{ t("views.loadError.retry") }}
        </v-btn>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup lang="ts">
import { useI18n } from "vue-i18n";
import { useRouter } from "vue-router";

import { useUserInfoStore } from "@/stores/userinfo";

const { t } = useI18n();
const router = useRouter();
const userInfoStore = useUserInfoStore();

async function retry() {
  await userInfoStore.fetchUserInfo();
  if (userInfoStore.userInfo) {
    await router.replace("/");
    return;
  }
  if (userInfoStore.loadState === "unauthenticated") {
    await router.replace("/signed-out");
  }
}
</script>
