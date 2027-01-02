import { describe, expect, it } from "vitest"
import {
  clearInternalContentCache,
  disableInternalContentCache,
} from "../shared/utils/internal-content-cache"

class MemoryStorage implements Storage {
  private readonly values = new Map<string, string>()

  constructor(initial: Record<string, string> = {}) {
    for (const [key, value] of Object.entries(initial)) {
      this.values.set(key, value)
    }
  }

  get length() {
    return this.values.size
  }

  clear() {
    this.values.clear()
  }

  getItem(key: string) {
    return this.values.get(key) ?? null
  }

  key(index: number) {
    return [...this.values.keys()][index] ?? null
  }

  removeItem(key: string) {
    this.values.delete(key)
  }

  setItem(key: string, value: string) {
    this.values.set(key, value)
  }
}

describe("internal content cache", () => {
  it("givenStoredDump_thenRemoveOnlyContentKeys", () => {
    const storage = new MemoryStorage({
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
    const storage = new MemoryStorage()
    disableInternalContentCache(storage)

    expect(Object.getOwnPropertyDescriptor(storage, "setItem")).toBeUndefined()

    storage.setItem("content_collection_content", "dump")
    storage.setItem("theme", "starter")

    expect(storage.getItem("content_collection_content")).toBeNull()
    expect(storage.getItem("theme")).toBe("starter")
  })

  it("givenOtherStorageOnSamePrototype_thenKeepContentWrites", () => {
    const blocked = new MemoryStorage()
    const other = new MemoryStorage()
    disableInternalContentCache(blocked)

    other.setItem("content_collection_content", "dump")

    expect(other.getItem("content_collection_content")).toBe("dump")
  })
})
