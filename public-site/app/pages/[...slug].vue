<script setup lang="ts">
import { getPublishedPages } from "../apis/public-content-client"

const route = useRoute()
const isHome = route.path === "/"

const { data: page } = await useAsyncData("page-" + route.path, () => {
  return queryCollection("content").path(route.path).first()
})

const { data: publishedPages } = await useAsyncData(
  "published-pages",
  () => (isHome ? getPublishedPages() : Promise.resolve([])),
  { default: () => [] },
)

if (!page.value) {
  throw createError({
    statusCode: 404,
    statusMessage: "Page not found",
    fatal: true,
  })
}
</script>

<template>
  <div>
    <ContentRenderer v-if="page" :value="page" />
    <section v-if="isHome" class="published-pages">
      <h2>Published pages</h2>
      <p v-if="publishedPages.length === 0">No published pages yet.</p>
      <ul v-else>
        <li v-for="publishedPage in publishedPages" :key="publishedPage.id">
          <NuxtLink :to="`/${publishedPage.slug}`">{{
            publishedPage.title
          }}</NuxtLink>
        </li>
      </ul>
    </section>
  </div>
</template>
