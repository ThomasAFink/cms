# OpenAPI contract

The CMS backend publishes one OpenAPI document. Admin and the public site call the endpoints in that document.

## Swagger UI

Local profile only. Production keeps Swagger UI and `/v3/api-docs` disabled.

With the backend running on the local profile:

- Backend Swagger UI: `http://localhost:8086/swagger-ui/index.html`
- OpenAPI YAML: `http://localhost:8086/v3/api-docs.yaml`

The live document lists CMS paths such as `/dashboard`, `/profile`, `/profile/staff`, `/public/pages`, and `/public/setup`. Through the gateway, readers call `/api/public/pages` and `/api/public/setup`. Staff call `/api/dashboard`, `/api/profile`, and `/api/profile/staff`.

## Spec in version control

The committed spec is `backend/api-spec/refarch-cms-backend.yaml`.

Regenerate it while the local backend is running:

```bash
cd backend
mvn springdoc-openapi:generate
```

## Typed clients

Admin generates a typescript-fetch client from the committed spec during `npm run pre-build`, `npm run lint`, and `npm run build`. The dashboard calls the generated actuator health, staff profile, and `/dashboard` operations.

The public site uses a hand-written typed client for `GET /api/public/pages` and the first-run endpoints `GET` and `POST /api/public/setup`. The homepage requests the published pages endpoint and shows the returned page list. The setup wizard reads and completes first-run through `/api/public/setup`.
