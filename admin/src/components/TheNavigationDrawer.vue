<template>
  <v-navigation-drawer v-model="showDrawer">
    <v-list>
      <v-list-item
        v-for="section in visibleSections"
        :key="section.path"
        :to="section.path"
      >
        <v-list-item-title>
          {{ section.title }}
        </v-list-item-title>
      </v-list-item>
    </v-list>
  </v-navigation-drawer>
</template>

<script setup lang="ts">
import { computed } from "vue";
import { useI18n } from "vue-i18n";

import useHasAnyRole from "@/composables/useHasAnyRole";
import { STAFF_ROLES } from "@/types/Role";

const showDrawer = defineModel<boolean>({ required: true });
const hasStaffRole = useHasAnyRole([...STAFF_ROLES]);
const { t } = useI18n();

const visibleSections = computed(() => {
  if (!hasStaffRole.value) {
    return [];
  }

  return [
    { path: "/", title: t("views.dashboard.navText") },
    { path: "/pages", title: t("views.pages.navText") },
    { path: "/posts", title: t("views.posts.navText") },
    { path: "/media", title: t("views.media.navText") },
    { path: "/comments", title: t("views.comments.navText") },
    { path: "/insights", title: t("views.insights.navText") },
    { path: "/appearance", title: t("views.appearance.navText") },
    { path: "/users", title: t("views.users.navText") },
    { path: "/settings", title: t("views.settings.navText") },
  ];
});
</script>
