<script setup lang="ts">
import { getSetupStatus } from "./apis/setup-client"

const route = useRoute()
const { data: setupStatus } = await useAsyncData("setup-status", () =>
  getSetupStatus().catch(() => null),
)

useHead(() => ({
  title: setupStatus.value?.siteTitle || "RefArch CMS",
  htmlAttrs: {
    lang: setupStatus.value?.locale || "en",
    class: setupStatus.value?.themeId
      ? `theme-${setupStatus.value.themeId}`
      : "theme-starter",
  },
}))
</script>

<template>
  <div class="site">
    <NuxtRouteAnnouncer />
    <header class="site-header">
      <NuxtLink class="brand" to="/">
        {{ setupStatus?.siteTitle || "RefArch CMS" }}
      </NuxtLink>
      <nav v-if="route.path !== '/setup'" class="site-nav" aria-label="Primary">
        <NuxtLink to="/">Home</NuxtLink>
        <NuxtLink to="/about">About</NuxtLink>
      </nav>
    </header>
    <main class="site-main">
      <NuxtPage />
    </main>
  </div>
</template>
