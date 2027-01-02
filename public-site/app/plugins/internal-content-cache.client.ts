import { getSetupStatus } from "../apis/setup-client"
import { disableInternalContentCache } from "../../shared/utils/internal-content-cache"

export default defineNuxtPlugin({
  name: "internal-content-cache",
  enforce: "pre",
  async setup() {
    const status = await getSetupStatus().catch(() => null)
    if (status?.deploymentProfile !== "PUBLIC") {
      let storage: Storage
      try {
        storage = window.localStorage
      } catch {
        return
      }
      disableInternalContentCache(storage)
    }
  },
})
