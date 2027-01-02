import { describe, expect, it } from "vitest"
import {
  clearInternalContentCache,
  disableInternalContentCache,
} from "../shared/utils/internal-content-cache"

function memoryStorage(initial: Record<string, string> = {}): Storage {
  const values = new Map(Object.entries(initial))
  return {
    get length() {
      return values.size
    },
    clear() {
      values.clear()
    },
    getItem(key: string) {
      return values.get(key) ?? null
    },
    key(index: number) {
      return [...values.keys()][index] ?? null
    },
    removeItem(key: string) {
      values.delete(key)
    },
    setItem(key: string, value: string) {
      values.set(key, value)
    },
  }
}

describe("internal content cache", () => {
  it("givenStoredDump_thenRemoveOnlyContentKeys", () => {
    const storage = memoryStorage({
      content_collection_content: "dump",
      content_checksum_content: "v1",
      theme: "starter",
    })

    clearInternalContentCache(storage)

    expect(storage.getItem("content_collection_content")).toBeNull()
    expect(storage.getItem("content_checksum_content")).toBeNull()
    expect(storage.getItem("theme")).toBe("starter")
  })

  it("givenInternalInstall_thenRefuseContentCacheWrites", () => {
    const storage = memoryStorage()
    disableInternalContentCache(storage)

    storage.setItem("content_collection_content", "dump")
    storage.setItem("theme", "starter")

    expect(storage.getItem("content_collection_content")).toBeNull()
    expect(storage.getItem("theme")).toBe("starter")
  })
})
