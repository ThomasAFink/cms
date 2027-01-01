interface SetupStatus {
  installed: boolean
  deploymentProfile: "PUBLIC" | "INTERNAL" | null
}

export default defineEventHandler(async (event) => {
  // Build-time prerender has no gateway or session. Runtime still enforces INTERNAL login.
  if (import.meta.prerender) {
    return
  }

  const path = event.path.split("?")[0] ?? event.path
  if (!path.startsWith("/__nuxt_content")) {
    return
  }

  const apiBase = useRuntimeConfig().apiBase
  let status: SetupStatus
  try {
    status = await $fetch<SetupStatus>(`${apiBase}/api/public/setup`)
  } catch {
    throw createError({
      statusCode: 503,
      statusMessage: "Setup status unavailable",
    })
  }

  if (!status.installed || status.deploymentProfile !== "INTERNAL") {
    return
  }

  const cookie = getHeader(event, "cookie")
  try {
    const response = await $fetch.raw(`${apiBase}/api/sso/userinfo`, {
      redirect: "manual",
      headers: cookie ? { cookie } : undefined,
    })
    if (response.status === 200) {
      return
    }
  } catch {
    // Treat a failed userinfo lookup as a signed-out reader.
  }

  throw createError({
    statusCode: 401,
    statusMessage: "Authentication required",
  })
})
