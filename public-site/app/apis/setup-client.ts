export type DeploymentProfile = "PUBLIC" | "INTERNAL"

export interface StarterTheme {
  id: string
  name: string
  description: string
}

export interface SetupStatus {
  installed: boolean
  siteTitle: string | null
  locale: string | null
  deploymentProfile: DeploymentProfile | null
  themeId: string | null
  themes: StarterTheme[]
}

export interface SetupRequest {
  siteTitle: string
  locale: string
  deploymentProfile: DeploymentProfile
  adminUsername: string
  adminEmail: string
  adminPassword: string
  themeId: string
}

function apiUrl(path: string): string {
  return import.meta.server ? `${useRuntimeConfig().apiBase}${path}` : path
}

function csrfHeaders(): Record<string, string> {
  if (import.meta.server) {
    return {}
  }
  const match = document.cookie.match("(^|;)\\s*XSRF-TOKEN\\s*=\\s*([^;]+)")
  return match ? { "X-XSRF-TOKEN": decodeURIComponent(match[2]) } : {}
}

/// Documented public read: GET /api/public/setup through the gateway.
export async function getSetupStatus(): Promise<SetupStatus> {
  return await $fetch<SetupStatus>(apiUrl("/api/public/setup"))
}

/// Documented public write: POST /api/public/setup through the gateway.
export async function completeSetup(
  request: SetupRequest,
): Promise<SetupStatus> {
  await $fetch(apiUrl("/api/public/setup"), { method: "GET" }).catch(
    () => undefined,
  )
  return await $fetch<SetupStatus>(apiUrl("/api/public/setup"), {
    method: "POST",
    body: request,
    headers: csrfHeaders(),
  })
}
