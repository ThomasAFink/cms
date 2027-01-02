import { defineConfig } from "vitepress";

export default defineConfig({
  base: "/cms/",
  title: "RefArch CMS",
  description: "Documentation for RefArch CMS",
  lastUpdated: true,
  themeConfig: {
    nav: [
      { text: "Home", link: "/" },
      { text: "Architecture", link: "/architecture" },
      { text: "Roadmap", link: "/roadmap" },
    ],
    sidebar: [
      {
        text: "Product",
        items: [
          { text: "Architecture", link: "/architecture" },
          { text: "Roadmap", link: "/roadmap" },
          { text: "Implementation order", link: "/implementation-order" },
        ],
      },
      {
        text: "Decisions",
        items: [
          { text: "0001 Adopt RefArch", link: "/adr/0001-adopt-refarch" },
          { text: "0002 Admin and public site", link: "/adr/0002-split-admin-and-public-site" },
          { text: "0003 Modular monolith", link: "/adr/0003-modular-monolith-and-extension-model" },
          { text: "0004 Identity and roles", link: "/adr/0004-identity-and-roles" },
          { text: "0005 Internal and external", link: "/adr/0005-internal-and-external-use" },
          { text: "0006 First-run setup", link: "/adr/0006-first-run-setup" },
          { text: "0007 Quality gates", link: "/adr/0007-quality-gates-and-e2e-tests" },
          { text: "0008 Dashboard, settings, insights", link: "/adr/0008-admin-dashboard-settings-insights" },
          { text: "0009 Hooks, docs, versioning", link: "/adr/0009-hooks-docs-and-versioning" },
        ],
      },
      {
        text: "Contributing",
        items: [
          { text: "Commit messages", link: "/contributing/commit-messages" },
          { text: "Git hooks", link: "/contributing/git-hooks" },
          { text: "Documentation site", link: "/contributing/docs" },
          { text: "Versioning", link: "/contributing/versioning" },
          { text: "Local setup", link: "/contributing/local-setup" },
          { text: "First-run setup", link: "/contributing/first-run" },
          { text: "OpenAPI contract", link: "/contributing/openapi" },
          { text: "Identity and login", link: "/contributing/identity" },
          { text: "Code reviews", link: "/contributing/code-reviews" },
          { text: "Repository hygiene", link: "/contributing/repository-hygiene" },
        ],
      },
    ],
    socialLinks: [{ icon: "github", link: "https://github.com/ThomasAFink/cms" }],
    editLink: {
      pattern: "https://github.com/ThomasAFink/cms/edit/main/docs/:path",
      text: "View this page on GitHub",
    },
    search: {
      provider: "local",
    },
    outline: {
      level: "deep",
    },
  },
});
