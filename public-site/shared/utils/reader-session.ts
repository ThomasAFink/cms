async function userinfoOk(
  url: string,
  headers?: Record<string, string>,
): Promise<boolean> {
  try {
    const response = await $fetch.raw(url, {
      redirect: "manual",
      headers,
    })
    return response.status === 200
  } catch {
    return false
  }
}

export interface ReaderSessionHeaders {
  cookie?: string
  authorization?: string
}

/// Confirms a reader session. Browser calls use the gateway cookie.
/// Server calls through the gateway receive a relayed bearer token and no cookie,
/// so the token is checked against Keycloak userinfo.
export async function isReaderSignedIn(
  incoming: ReaderSessionHeaders = {},
): Promise<boolean> {
  if (!import.meta.server) {
    return userinfoOk("/api/sso/userinfo")
  }

  const config = useRuntimeConfig()
  if (incoming.authorization) {
    return userinfoOk(config.ssoUserinfoUrl, {
      authorization: incoming.authorization,
    })
  }
  if (incoming.cookie) {
    return userinfoOk(`${config.apiBase}/api/sso/userinfo`, {
      cookie: incoming.cookie,
    })
  }
  return false
}
