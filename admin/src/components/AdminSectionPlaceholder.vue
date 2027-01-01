<template>
  <v-container>
    <h1 class="text-headline-medium mb-4">
      {{ title }}
    </h1>
    <p>
      {{ t("views.section.placeholder") }}
    </p>
  </v-container>
</template>

<script setup lang="ts">
import { useI18n } from "vue-i18n";

defineProps<{
  title: string;
}>();

const { t } = useI18n();
</script>
