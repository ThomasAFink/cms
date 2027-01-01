export interface PublishedPage {
  id: string
  slug: string
  title: string
}

/// Documented public read: GET /api/public/pages through the gateway.
export async function getPublishedPages(): Promise<PublishedPage[]> {
  const url = import.meta.server
    ? `${useRuntimeConfig().apiBase}/api/public/pages`
    : "/api/public/pages"

  try {
    return await $fetch<PublishedPage[]>(url)
  } catch {
    return []
  }
}
