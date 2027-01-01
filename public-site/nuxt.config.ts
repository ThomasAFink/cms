// https://nuxt.com/docs/api/configuration/nuxt-config
export default defineNuxtConfig({
  modules: ["@nuxt/content", "@nuxt/eslint"],
  devtools: { enabled: true },
  compatibilityDate: "2024-04-03",
  app: {
    head: {
      title: "RefArch CMS",
      htmlAttrs: { lang: "en" },
      meta: [
        {
          name: "description",
          content: "RefArch CMS public site",
        },
        {
          name: "viewport",
          content: "width=device-width, initial-scale=1",
        },
      ],
    },
  },
  css: ["~/assets/css/main.css"],
  runtimeConfig: {
    apiBase: "http://localhost:8083",
  },
  devServer: {
    host: "0.0.0.0",
    port: 3000,
  },
  vite: {
    server: {
      allowedHosts: ["host.docker.internal", "localhost"],
    },
  },
})
