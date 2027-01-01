<template>
  <v-container class="fill-height">
    <v-row class="text-center">
      <v-col cols="12">
        <h1 class="text-display-medium font-weight-bold mb-3">
          {{ t("views.dashboard.header") }}
        </h1>
        <p>
          {{ t("views.dashboard.intro") }}
        </p>
      </v-col>

      <v-col class="mb-4">
        <p>
          {{ t("views.dashboard.apiGatewayStatus") }}
          <span :class="statusColor(apiGwStatus)">{{ apiGwStatus }}</span>
        </p>
        <p>
          {{ t("views.dashboard.backendStatus") }}
          <span :class="statusColor(backendStatus)">{{ backendStatus }}</span>
        </p>
        <p v-if="staffDisplayName">
          {{ t("views.dashboard.signedInAs") }}
          {{ staffDisplayName }}
        </p>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup lang="ts">
import type { HealthState } from "@/types/HealthState";

import { onMounted, ref } from "vue";
import { useI18n } from "vue-i18n";

import { ApiFactory } from "@/apis/ApiFactory";
import {
  ActuatorApi,
  UserProfileControllerApi,
} from "@/apis/generated/refarch-cms-backend";
import { checkHealth } from "@/apis/healthstate-client";
import { STATUS_INDICATORS } from "@/constants";
import { useSnackbarStore } from "@/stores/snackbar";
import { STAFF_ROLES } from "@/types/Role";

const { t } = useI18n();

definePage({
  meta: {
    hasAnyRole: [...STAFF_ROLES],
  },
});

const snackbarStore = useSnackbarStore();
const apiGwStatus = ref("DOWN");
const backendStatus = ref("DOWN");
const staffDisplayName = ref("");

onMounted(async () => {
  try {
    const content = await checkHealth();
    apiGwStatus.value = content.status;
  } catch (error) {
    const err = error as Error;
    snackbarStore.push({
      text: err.message,
      color: STATUS_INDICATORS.ERROR,
    });
  }

  try {
    const content = await ApiFactory.getInstance(ActuatorApi).health();
    backendStatus.value = (content as HealthState).status;
  } catch (error) {
    const err = error as Error;
    snackbarStore.push({
      text: err.message,
      color: STATUS_INDICATORS.ERROR,
    });
  }

  try {
    const profile = await ApiFactory.getInstance(
      UserProfileControllerApi
    ).getCurrentStaffProfile();
    staffDisplayName.value = profile.displayName || profile.username || "";
  } catch (error) {
    const err = error as Error;
    snackbarStore.push({
      text: err.message,
      color: STATUS_INDICATORS.ERROR,
    });
  }
});

function statusColor(status: string) {
  return status === "UP" ? "text-success" : "text-error";
}
</script>
