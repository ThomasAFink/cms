import { getSetupStatus } from "../apis/setup-client"

export default defineNuxtRouteMiddleware(async (to) => {
  const status = await getSetupStatus().catch(() => null)
  if (!status) {
    throw createError({
      statusCode: 503,
      statusMessage: "Setup status unavailable",
      fatal: true,
    })
  }

  if (!status.installed && to.path !== "/setup") {
    return navigateTo("/setup")
  }
  if (status.installed && to.path === "/setup") {
    return navigateTo("/")
  }

  if (
    status.installed &&
    status.deploymentProfile === "INTERNAL" &&
    to.path !== "/setup"
  ) {
    const signedIn = await isReaderSignedIn()
    if (!signedIn) {
      return navigateTo("/oauth2/authorization/sso", { external: true })
    }
  }
})

async function isReaderSignedIn(): Promise<boolean> {
  try {
    const url = import.meta.server
      ? `${useRuntimeConfig().apiBase}/api/sso/userinfo`
      : "/api/sso/userinfo"
    const headers = import.meta.server
      ? useRequestHeaders(["cookie"])
      : undefined
    const response = await $fetch.raw(url, {
      redirect: "manual",
      headers,
    })
    return response.status === 200
  } catch {
    return false
  }
}
