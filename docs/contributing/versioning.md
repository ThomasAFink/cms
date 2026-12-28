# Versioning and tagging

RefArch already documents versioning. RefArch CMS follows that, with one product version.

## What RefArch already has

- RefArch components such as the gateway use Semantic Versioning: `MAJOR.MINOR.PATCH`
- RefArch templates use `<year>.<counter>.<patch>`
- RefArch Maven and npm release workflows bump the version, tag the image, and create a GitHub release
- Details: [RefArch release strategy](https://refarch.oss.muenchen.de/support/release-strategy.html)

eAppointment uses its own product tags, for example `2.25.00-muc53-patch3`. That scheme stays with ZMS.

## RefArch CMS

Use Semantic Versioning for the product:

- `MAJOR`: breaking change for operators, themes, plugins, or the public API
- `MINOR`: new feature
- `PATCH`: bug fix

Tags:

- Product tag: `v1.2.3`
- Optional module tags when images are released separately: `backend-1.2.3`, `admin-1.2.3`, `public-site-1.2.3`

Until the first release, `main` is unreleased development. The docs site always publishes the current `main` handbook.

## Release process

1. Merge the release work to `main`
2. Tag `vX.Y.Z`
3. Create a GitHub release with generated notes
4. Build and push container images for that version

The first release waits until Dockerfiles and the MVP publish slice exist. The release workflows from RefArch templates can be adapted at that point.

## Docs versions

GitHub Pages serves the latest `main` documentation, as RefArch templates do. Separate versioned doc sites can be added after the first tagged release if operators need to pin an older handbook.
