<template>
  <v-container class="fill-height">
    <v-row class="text-center">
      <v-col>
        <h1 class="text-headline-medium mb-4">
          {{ t("views.signedOut.header") }}
        </h1>
        <p class="mb-6">
          {{ t("views.signedOut.body") }}
        </p>
        <v-btn
          color="primary"
          data-test="signed-out-login"
          @click="login"
        >
          {{ t("views.signedOut.login") }}
        </v-btn>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup lang="ts">
import { useI18n } from "vue-i18n";

const { t } = useI18n();

function login() {
  window.location.assign("/oauth2/authorization/sso");
}
</script>
