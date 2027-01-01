<template>
  <v-container class="fill-height">
    <v-row class="text-center">
      <v-col>
        <h1 class="text-headline-medium mb-4">
          {{ t("views.noAccess.header") }}
        </h1>
        <p>
          {{ t("views.noAccess.body") }}
        </p>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup lang="ts">
import { useI18n } from "vue-i18n";

const { t } = useI18n();
</script>
