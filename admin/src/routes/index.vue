<template>
  <v-container>
    <v-row>
      <v-col cols="12">
        <h1 class="text-headline-medium font-weight-bold mb-2">
          {{ t("views.dashboard.header") }}
        </h1>
        <p class="mb-1">
          {{ t("views.dashboard.intro") }}
        </p>
        <p
          v-if="staffDisplayName"
          class="mb-4"
        >
          {{ t("views.dashboard.signedInAs") }}
          {{ staffDisplayName }}
        </p>
      </v-col>
    </v-row>

    <v-row v-if="dashboard">
      <v-col
        cols="12"
        md="6"
      >
        <v-card>
          <v-card-title class="text-wrap">{{
            t("views.dashboard.siteStatus")
          }}</v-card-title>
          <v-card-text>
            <p>
              {{ t("views.dashboard.siteTitle") }}
              {{ dashboard.siteTitle || t("views.dashboard.unset") }}
            </p>
            <p>
              {{ t("views.dashboard.deploymentProfile") }}
              {{ profileLabel }}
            </p>
          </v-card-text>
        </v-card>
      </v-col>

      <v-col
        cols="12"
        md="6"
      >
        <v-card>
          <v-card-title class="text-wrap">{{
            t("views.dashboard.setupHealth")
          }}</v-card-title>
          <v-card-text>
            <p>
              {{ t("views.dashboard.themeSelected") }}
              {{
                dashboard.setupHealth?.themeSelected
                  ? t("common.yes")
                  : t("common.no")
              }}
            </p>
            <p>
              {{ t("views.dashboard.adminExists") }}
              {{ adminExistsLabel }}
            </p>
          </v-card-text>
        </v-card>
      </v-col>

      <v-col
        cols="12"
        sm="4"
      >
        <v-card :to="'/pages'">
          <v-card-title class="text-wrap">{{
            t("views.dashboard.pageCount")
          }}</v-card-title>
          <v-card-text class="text-headline-medium">
            {{ dashboard.counts?.pages }}
          </v-card-text>
        </v-card>
      </v-col>
      <v-col
        cols="12"
        sm="4"
      >
        <v-card :to="'/posts'">
          <v-card-title class="text-wrap">{{
            t("views.dashboard.postCount")
          }}</v-card-title>
          <v-card-text class="text-headline-medium">
            {{ dashboard.counts?.posts }}
          </v-card-text>
        </v-card>
      </v-col>
      <v-col
        cols="12"
        sm="4"
      >
        <v-card :to="'/comments'">
          <v-card-title class="text-wrap">{{
            t("views.dashboard.commentCount")
          }}</v-card-title>
          <v-card-text class="text-headline-medium">
            {{ dashboard.counts?.pendingComments }}
          </v-card-text>
        </v-card>
      </v-col>

      <v-col cols="12">
        <v-card>
          <v-card-title class="text-wrap">{{
            t("views.dashboard.recentContent")
          }}</v-card-title>
          <v-list v-if="(dashboard.recentContent?.length ?? 0) > 0">
            <v-list-item
              v-for="item in dashboard.recentContent"
              :key="item.id"
            >
              <v-list-item-title>{{ item.title }}</v-list-item-title>
              <v-list-item-subtitle>{{ item.type }}</v-list-item-subtitle>
            </v-list-item>
          </v-list>
          <v-card-text v-else>
            {{ t("views.dashboard.recentEmpty") }}
          </v-card-text>
        </v-card>
      </v-col>

      <v-col cols="12">
        <div class="d-flex flex-wrap ga-2">
          <v-btn
            data-test="dashboard-link-pages"
            to="/pages"
            variant="tonal"
          >
            {{ t("views.pages.navText") }}
          </v-btn>
          <v-btn
            data-test="dashboard-link-comments"
            to="/comments"
            variant="tonal"
          >
            {{ t("views.comments.navText") }}
          </v-btn>
          <v-btn
            data-test="dashboard-link-settings"
            to="/settings"
            variant="tonal"
          >
            {{ t("views.settings.navText") }}
          </v-btn>
          <v-btn
            data-test="dashboard-link-insights"
            to="/insights"
            variant="tonal"
          >
            {{ t("views.insights.navText") }}
          </v-btn>
        </div>
      </v-col>
    </v-row>

    <v-row>
      <v-col cols="12">
        <p>
          {{ t("views.dashboard.apiGatewayStatus") }}
          <span :class="statusColor(apiGwStatus)">{{ apiGwStatus }}</span>
        </p>
        <p>
          {{ t("views.dashboard.backendStatus") }}
          <span :class="statusColor(backendStatus)">{{ backendStatus }}</span>
        </p>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup lang="ts">
import type { DashboardResponseDTO } from "@/apis/generated/refarch-cms-backend";
import type { HealthState } from "@/types/HealthState";

import { computed, onMounted, ref } from "vue";
import { useI18n } from "vue-i18n";

import { ApiFactory } from "@/apis/ApiFactory";
import {
  ActuatorApi,
  DashboardControllerApi,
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
const dashboard = ref<DashboardResponseDTO | null>(null);

const profileLabel = computed(() => {
  const profile = dashboard.value?.deploymentProfile;
  if (profile === "PUBLIC") {
    return t("views.dashboard.profilePublic");
  }
  if (profile === "INTERNAL") {
    return t("views.dashboard.profileInternal");
  }
  return t("views.dashboard.unset");
});

const adminExistsLabel = computed(() => {
  const adminExists = dashboard.value?.setupHealth?.adminExists;
  if (adminExists === true) {
    return t("common.yes");
  }
  if (adminExists === false) {
    return t("common.no");
  }
  return t("common.unknown");
});

onMounted(async () => {
  await Promise.all([
    loadGatewayHealth(),
    loadBackendHealth(),
    loadStaffProfile(),
    loadDashboard(),
  ]);
});

async function loadGatewayHealth() {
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
}

async function loadBackendHealth() {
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
}

async function loadStaffProfile() {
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
}

async function loadDashboard() {
  try {
    dashboard.value = await ApiFactory.getInstance(
      DashboardControllerApi
    ).getDashboard();
  } catch (error) {
    const err = error as Error;
    snackbarStore.push({
      text: err.message,
      color: STATUS_INDICATORS.ERROR,
    });
  }
}

function statusColor(status: string) {
  return status === "UP" ? "text-success" : "text-error";
}
</script>
