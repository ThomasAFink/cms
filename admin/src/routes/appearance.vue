<template>
  <admin-section-placeholder :title="t('views.appearance.header')" />
</template>

<script setup lang="ts">
import { useI18n } from "vue-i18n";

import AdminSectionPlaceholder from "@/components/AdminSectionPlaceholder.vue";
import { STAFF_ROLES } from "@/types/Role";

const { t } = useI18n();

definePage({
  meta: {
    hasAnyRole: [...STAFF_ROLES],
  },
});
</script>
