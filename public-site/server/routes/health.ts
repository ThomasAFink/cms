export default defineEventHandler((event) => {
  if (event.method !== "GET" && event.method !== "HEAD") {
    throw createError({
      statusCode: 405,
      statusMessage: "Method Not Allowed",
    })
  }

  setHeader(event, "content-type", "application/json")
  setHeader(event, "cache-control", "no-cache")

  if (event.method === "HEAD") {
    setResponseStatus(event, 200)
    return ""
  }

  return { status: "UP" }
})
