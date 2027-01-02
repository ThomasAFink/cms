async function userinfoOk(
  url: string,
  headers: Record<string, string> | undefined,
  fetchRaw: ReaderSessionFetch,
): Promise<boolean> {
  try {
    const response = await fetchRaw(url, {
      redirect: "manual",
      headers,
      timeout: 5000,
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

export interface ReaderSessionFetch {
  (
    url: string,
    options: {
      redirect: "manual"
      headers?: Record<string, string>
      timeout: number
    },
  ): Promise<{ status: number }>
}

export interface ReaderSessionCheck {
  server: boolean
  incoming?: ReaderSessionHeaders
  fetchRaw: ReaderSessionFetch
  apiBase: string
  ssoUserinfoUrl: string
}

/// Confirms a reader session. Browser calls use the gateway cookie.
/// Server calls through the gateway receive a relayed bearer token and no cookie,
/// so the token is checked against Keycloak userinfo.
export async function checkReaderSession(
  options: ReaderSessionCheck,
): Promise<boolean> {
  if (!options.server) {
    return userinfoOk("/api/sso/userinfo", undefined, options.fetchRaw)
  }

  const incoming = options.incoming ?? {}
  if (incoming.authorization) {
    return userinfoOk(
      options.ssoUserinfoUrl,
      { authorization: incoming.authorization },
      options.fetchRaw,
    )
  }
  if (incoming.cookie) {
    return userinfoOk(
      `${options.apiBase}/api/sso/userinfo`,
      { cookie: incoming.cookie },
      options.fetchRaw,
    )
  }
  return false
}

export async function isReaderSignedIn(
  incoming: ReaderSessionHeaders = {},
): Promise<boolean> {
  const config = useRuntimeConfig()
  return checkReaderSession({
    server: import.meta.server,
    incoming,
    fetchRaw: (url, options) => $fetch.raw(url, options),
    apiBase: config.apiBase,
    ssoUserinfoUrl: config.ssoUserinfoUrl,
  })
}
