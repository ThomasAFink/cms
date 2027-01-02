import { execFileSync } from "node:child_process"
import { describe, expect, it } from "vitest"

const GATEWAY = "http://localhost:8083"
const SETTINGS_ID = "aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee"

class CookieJar {
  private readonly cookies = new Map<string, string>()

  store(response: Response) {
    const setCookies =
      typeof response.headers.getSetCookie === "function"
        ? response.headers.getSetCookie()
        : []
    for (const cookie of setCookies) {
      const pair = cookie.split(";", 1)[0] ?? ""
      const separator = pair.indexOf("=")
      if (separator > 0) {
        this.cookies.set(pair.slice(0, separator), pair.slice(separator + 1))
      }
    }
  }

  header() {
    return [...this.cookies.entries()]
      .map(([name, value]) => `${name}=${value}`)
      .join("; ")
  }
}

async function stackAvailable() {
  let response: Response
  try {
    response = await fetch(`${GATEWAY}/api/public/setup`, {
      signal: AbortSignal.timeout(2000),
    })
  } catch {
    return false
  }
  if (!response.ok) {
    throw new Error(`Setup probe failed with ${response.status}`)
  }
  return true
}

async function request(
  jar: CookieJar,
  url: string,
  init: RequestInit = {},
): Promise<Response> {
  const headers = new Headers(init.headers)
  headers.set("Accept", "text/html")
  if (jar.header()) {
    headers.set("Cookie", jar.header())
  }
  const response = await fetch(url, {
    ...init,
    headers,
    redirect: "manual",
  })
  jar.store(response)
  return response
}

async function loginAsReader() {
  const jar = new CookieJar()
  const start = await request(jar, `${GATEWAY}/oauth2/authorization/sso`)
  const loginUrl = start.headers.get("location")
  if (!loginUrl) {
    throw new Error("Gateway did not start Keycloak login")
  }

  const loginPage = await request(jar, loginUrl)
  const html = await loginPage.text()
  const action = html.match(/<form[^>]*action="([^"]+)"/)?.[1]
  if (!action) {
    throw new Error("Keycloak login form was not found")
  }

  const body = new URLSearchParams({
    username: "reader",
    password: "reader",
    credentialId: "",
  })
  const submitted = await request(jar, action.replaceAll("&amp;", "&"), {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body,
  })
  const callback = submitted.headers.get("location")
  if (!callback) {
    throw new Error("Keycloak did not return to the gateway")
  }
  await request(jar, callback)
  return jar
}

function currentDeploymentProfile(): "PUBLIC" | "INTERNAL" {
  const profile = execFileSync(
    "docker",
    [
      "exec",
      "refarch-stack-postgres-1",
      "psql",
      "-U",
      "admin",
      "-d",
      "postgres",
      "-tAc",
      `select deployment_profile from site_settings where id = '${SETTINGS_ID}'`,
    ],
    { encoding: "utf8", stdio: "pipe" },
  ).trim()
  if (profile !== "PUBLIC" && profile !== "INTERNAL") {
    throw new Error(`Unexpected deployment profile ${profile}`)
  }
  return profile
}

function setDeploymentProfile(profile: "PUBLIC" | "INTERNAL") {
  execFileSync(
    "docker",
    [
      "exec",
      "refarch-stack-postgres-1",
      "psql",
      "-U",
      "admin",
      "-d",
      "postgres",
      "-c",
      `update site_settings set deployment_profile = '${profile}' where id = '${SETTINGS_ID}'`,
    ],
    { stdio: "pipe" },
  )
}

const live = await stackAvailable()

describe.skipIf(!live)("INTERNAL gateway login", () => {
  it("givenSignedInReader_thenLoadInternalPages", async () => {
    const jar = await loginAsReader()
    const profile = await fetch(`${GATEWAY}/api/profile`, {
      headers: { Cookie: jar.header() },
      signal: AbortSignal.timeout(4000),
    })
    expect(profile.status).toBe(200)

    const originalProfile = currentDeploymentProfile()
    setDeploymentProfile("INTERNAL")
    try {
      const anonymous = await fetch(`${GATEWAY}/`, {
        headers: { Accept: "text/html" },
        redirect: "manual",
        signal: AbortSignal.timeout(4000),
      })
      expect(anonymous.status).toBe(302)

      const home = await fetch(`${GATEWAY}/`, {
        headers: { Accept: "text/html", Cookie: jar.header() },
        redirect: "manual",
        signal: AbortSignal.timeout(4000),
      })
      expect(home.status).toBe(200)

      const about = await fetch(`${GATEWAY}/about`, {
        headers: { Accept: "text/html", Cookie: jar.header() },
        redirect: "manual",
        signal: AbortSignal.timeout(4000),
      })
      expect(about.status).toBe(200)
    } finally {
      setDeploymentProfile(originalProfile)
    }
  }, 20_000)
})
