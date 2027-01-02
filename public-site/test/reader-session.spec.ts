import { describe, expect, it } from "vitest"
import {
  checkReaderSession,
  type ReaderSessionFetch,
} from "../shared/utils/reader-session"

function fetchStatus(statusByUrl: Record<string, number>): ReaderSessionFetch {
  return async (url, options) => {
    const authorization = options.headers?.authorization
    if (authorization === "Bearer forged") {
      return { status: 401 }
    }
    return { status: statusByUrl[url] ?? 404 }
  }
}

describe("checkReaderSession", () => {
  it("givenGatewayBearer_thenAcceptValidatedInternalReader", async () => {
    await expect(
      checkReaderSession({
        server: true,
        incoming: { authorization: "Bearer reader-token" },
        fetchRaw: fetchStatus({
          "http://keycloak/userinfo": 200,
        }),
        apiBase: "http://localhost:8083",
        ssoUserinfoUrl: "http://keycloak/userinfo",
      }),
    ).resolves.toBe(true)
  })

  it("givenForgedBearer_thenRejectInternalReader", async () => {
    await expect(
      checkReaderSession({
        server: true,
        incoming: { authorization: "Bearer forged" },
        fetchRaw: fetchStatus({
          "http://keycloak/userinfo": 200,
        }),
        apiBase: "http://localhost:8083",
        ssoUserinfoUrl: "http://keycloak/userinfo",
      }),
    ).resolves.toBe(false)
  })

  it("givenGatewayCookie_thenAcceptServerReader", async () => {
    await expect(
      checkReaderSession({
        server: true,
        incoming: { cookie: "SESSION=abc" },
        fetchRaw: async (url, options) => {
          if (
            url === "http://localhost:8083/api/sso/userinfo" &&
            options.headers?.cookie === "SESSION=abc"
          ) {
            return { status: 200 }
          }
          return { status: 401 }
        },
        apiBase: "http://localhost:8083",
        ssoUserinfoUrl: "http://keycloak/userinfo",
      }),
    ).resolves.toBe(true)
  })

  it("givenBrowserSession_thenAcceptGatewayUserinfo", async () => {
    await expect(
      checkReaderSession({
        server: false,
        fetchRaw: fetchStatus({
          "/api/sso/userinfo": 200,
        }),
        apiBase: "http://localhost:8083",
        ssoUserinfoUrl: "http://keycloak/userinfo",
      }),
    ).resolves.toBe(true)
  })

  it("givenAnonymousRequest_thenRejectInternalReader", async () => {
    await expect(
      checkReaderSession({
        server: true,
        incoming: {},
        fetchRaw: fetchStatus({}),
        apiBase: "http://localhost:8083",
        ssoUserinfoUrl: "http://keycloak/userinfo",
      }),
    ).resolves.toBe(false)
  })

  it("givenUserinfoRedirect_thenRejectInternalReader", async () => {
    await expect(
      checkReaderSession({
        server: false,
        fetchRaw: fetchStatus({
          "/api/sso/userinfo": 302,
        }),
        apiBase: "http://localhost:8083",
        ssoUserinfoUrl: "http://keycloak/userinfo",
      }),
    ).resolves.toBe(false)
  })

  it("givenUserinfoRequestFailure_thenRejectInternalReader", async () => {
    await expect(
      checkReaderSession({
        server: false,
        fetchRaw: async () => {
          throw new Error("userinfo unavailable")
        },
        apiBase: "http://localhost:8083",
        ssoUserinfoUrl: "http://keycloak/userinfo",
      }),
    ).resolves.toBe(false)
  })
})
