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

  if (
    await isReaderSignedIn({
      cookie: getHeader(event, "cookie"),
      authorization: getHeader(event, "authorization"),
    })
  ) {
    return
  }

  throw createError({
    statusCode: 401,
    statusMessage: "Authentication required",
  })
})
