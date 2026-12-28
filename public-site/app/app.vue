<template>
  <div class="site">
    <NuxtRouteAnnouncer />
    <header class="site-header">
      <NuxtLink class="brand" to="/"> RefArch CMS </NuxtLink>
      <nav class="site-nav" aria-label="Primary">
        <NuxtLink to="/">Home</NuxtLink>
        <NuxtLink to="/about">About</NuxtLink>
      </nav>
    </header>
    <main class="site-main">
      <NuxtPage />
    </main>
  </div>
</template>
