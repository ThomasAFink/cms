<script setup lang="ts">
import { completeSetup, getSetupStatus } from "../apis/setup-client"
import type { DeploymentProfile } from "../apis/setup-client"

const status = await getSetupStatus()
const errorMessage = ref("")
const saving = ref(false)

const form = reactive({
  siteTitle: "RefArch CMS",
  locale: "en",
  deploymentProfile: "PUBLIC" as DeploymentProfile,
  adminUsername: "",
  adminEmail: "",
  adminPassword: "",
  themeId: status.themes[0]?.id ?? "starter",
})

async function submit() {
  saving.value = true
  errorMessage.value = ""
  try {
    await completeSetup(form)
    await refreshNuxtData("setup-status")
    await navigateTo("/")
  } catch {
    errorMessage.value =
      "Setup could not be completed. Check the form and try again."
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <section class="setup-wizard">
    <h1>Set up RefArch CMS</h1>
    <p>
      Create the first admin, choose a site profile, and pick a starter theme.
    </p>
    <form @submit.prevent="submit">
      <label>
        Site title
        <input v-model="form.siteTitle" required maxlength="255" />
      </label>
      <label>
        Locale
        <input v-model="form.locale" required maxlength="16" />
      </label>
      <fieldset>
        <legend>Site profile</legend>
        <label>
          <input v-model="form.deploymentProfile" type="radio" value="PUBLIC" />
          Public website
        </label>
        <label>
          <input
            v-model="form.deploymentProfile"
            type="radio"
            value="INTERNAL"
          />
          Internal site
        </label>
      </fieldset>
      <label>
        Admin username
        <input v-model="form.adminUsername" required minlength="3" />
      </label>
      <label>
        Admin email
        <input v-model="form.adminEmail" type="email" required />
      </label>
      <label>
        Admin password
        <input
          v-model="form.adminPassword"
          type="password"
          required
          minlength="8"
        />
      </label>
      <fieldset>
        <legend>Starter theme</legend>
        <label v-for="theme in status.themes" :key="theme.id">
          <input v-model="form.themeId" type="radio" :value="theme.id" />
          {{ theme.name }}: {{ theme.description }}
        </label>
      </fieldset>
      <p v-if="errorMessage" class="setup-error" role="alert">
        {{ errorMessage }}
      </p>
      <button type="submit" :disabled="saving">Finish setup</button>
    </form>
  </section>
</template>
