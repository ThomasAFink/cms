# RefArch CMS public site

Nuxt server-rendered reader site.

## Setup

```bash
npm install
```

## Development

```bash
npm run dev
```

Nuxt listens on port 3000, but the reader site and setup API go through the gateway. Open [http://localhost:8083](http://localhost:8083). Direct port 3000 requests cannot load `/api/public/setup`.

## Checks

```bash
npm run lint
npm run build
```
