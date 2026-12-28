# Documentation site

The handbook lives in `docs/` and is built with VitePress, the same approach as RefArch templates.

## Local preview

```bash
cd docs
npm install
npm run dev
```

## Checks

```bash
cd docs
npm run lint
npm run fix
```

## GitHub Pages

Pushes to `main` that change `docs/` build the site and deploy it with GitHub Actions.

Repository settings:

1. Settings → Pages
2. Source: GitHub Actions

The project site is `https://thomasafink.github.io/cms/`. VitePress `base` is `/cms/`.

Pull requests that change docs run lint and build, and they do not deploy.
