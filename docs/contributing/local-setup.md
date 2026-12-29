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

Local users from the RefArch stack:

- `reader` / `reader`
- `writer` / `writer`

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
Unauthenticated `/admin` requests redirect to Keycloak.
