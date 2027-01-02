# Local setup

## Prerequisites

- Java 25
- Maven 3.9+
- Node.js 26 LTS
- Docker or Podman
- `127.0.0.1 keycloak` in `/etc/hosts`

On macOS with Homebrew:

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@25/libexec/openjdk.jdk/Contents/Home
export PATH="$JAVA_HOME/bin:$PATH"
```

If `docker compose` is missing, use the standalone `docker-compose` command or install the Compose CLI plugin.

## Install hooks

```bash
npm install
```

## Start the stack

```bash
cd stack
docker compose up -d
```

Services:

- Gateway: `http://localhost:8083`
- Keycloak: `http://keycloak:8100/auth`
- pgAdmin: `http://localhost:5050`
- AppSwitcher: `http://localhost:8084`

Local CMS users. Each password matches the username:

- `admin` / `admin`
- `editor` / `editor`
- `author` / `author`
- `contributor` / `contributor`
- `reader` / `reader`

After login, the backend stores a local profile for the Keycloak subject. `GET /api/profile` returns that profile. `GET /api/profile/staff` and `GET /api/dashboard` accept staff roles and reject `reader`. These endpoints use the default role-based Keycloak client roles. The optional `keycloak-permissions` profile is not supported.

The dashboard reads CMS `admin` role membership with the local Keycloak client `cms-backend` and secret `cms_backend_secret`. That client keeps full scope so the assigned read-only admin roles are present in the service-account token. Re-run `init-keycloak` after pulling a changelog that adds that client. Production installs should replace the local secret and keep the service account limited to `view-clients`, `query-clients`, `view-users`, and `query-users`.

Login sessions idle out after 48 hours and cannot last longer than one week.
The gateway session timeout is 48 hours.

## Start the apps

```bash
cd backend
./runLocal.sh
```

```bash
cd admin
npm install
npm run dev
```

```bash
cd public-site
npm install
npm run dev
```

Open the public site at `http://localhost:8083`.
Open the admin through the gateway at `http://localhost:8083/admin`.
Local testdata marks the CMS as installed. To open the first-run wizard, see [first-run setup](./first-run.md).
Unauthenticated `/admin` requests redirect to the Keycloak username and password form.
A successful staff login returns to the admin dashboard. A `reader` login cannot open editorial screens. Use Abmelden in the admin to end the Keycloak session. After logout the admin shows a signed-out screen. A new login starts from that screen.

Corporate installs can later add LDAP, Active Directory, or Entra ID in Keycloak. See [identity and login](./identity.md).

## Verify local health

Return to the repository root first. Earlier start steps leave the shell in `stack`, `backend`, `admin`, or `public-site`. With the stack, backend, admin, and public site running:

```bash
curl -sS -o /dev/null -w "%{http_code}\n" http://localhost:8083/actuator/health
curl -sS -o /dev/null -w "%{http_code}\n" http://localhost:8083/api/actuator/health
curl -sS -o /dev/null -w "%{http_code}\n" http://localhost:8083/admin/actuator/health
curl -sS -o /dev/null -w "%{http_code}\n" http://localhost:8083/health
curl -sS -o /dev/null -w "%{http_code}\n" http://keycloak:8100/auth/realms/local_realm
docker compose -f stack/docker-compose.yml exec postgres pg_isready -d postgres -U admin
curl -sI http://localhost:8083/admin
```

Gateway, backend, admin, public site, and Keycloak should each print `200`. Postgres should report that it is accepting connections. `/admin` should still return `302` to `/oauth2/authorization/sso`.

## OpenAPI and Swagger UI

With the backend running on the local profile, open `http://localhost:8086/swagger-ui/index.html`. The UI should list `/dashboard`, `/profile`, `/profile/staff`, `/public/pages`, and `/public/setup`. See [OpenAPI contract](./openapi.md).

## Verify gateway routes

The RefArch gateway reads `refarch.security.public-patterns` from the `REFARCH_SECURITY_PUBLICPATTERNS_*` variables in `stack/docker-compose.yml`. Paths that are not public stay authenticated, and CSRF stays on for browser writes.

With the stack, backend, admin, and public site running:

```bash
curl -sI http://localhost:8083/
curl -sI http://localhost:8083/about
curl -sI http://localhost:8083/setup
curl -sI http://localhost:8083/api/public/pages
curl -sI http://localhost:8083/api/public/setup
curl -sI http://localhost:8083/admin
curl -sI http://localhost:8083/admin/signed-out
```

Expected results:

- `/`, `/about`, and `/api/public/pages` return `200` without a session
- `/setup` returns `302` to `/` while local testdata marks the CMS installed
- `/api/public/setup` returns `200` without a session
- `/admin` returns `302` to `/oauth2/authorization/sso`
- `/admin/signed-out` returns `200` without a session
- Following that login start URL continues to the Keycloak username and password form
