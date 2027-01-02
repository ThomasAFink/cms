const blockedStorages = new WeakSet<Storage>()
const patchedPrototypes = new WeakSet<object>()

export function isInternalContentCacheKey(key: string) {
  return key.startsWith("content_")
}

export function clearInternalContentCache(storage: Storage) {
  const keys: string[] = []
  for (let index = 0; index < storage.length; index += 1) {
    const key = storage.key(index)
    if (key && isInternalContentCacheKey(key)) {
      keys.push(key)
    }
  }
  for (const key of keys) {
    storage.removeItem(key)
  }
}

function storagePrototype(storage: Storage) {
  const prototype = Object.getPrototypeOf(storage) as {
    setItem?: Storage["setItem"]
  } | null
  if (!prototype || typeof prototype.setItem !== "function") {
    return null
  }
  return prototype
}

/// INTERNAL dumps must not stay in localStorage after the reader leaves.
/// Patch Storage.prototype.setItem so Firefox and Chrome both intercept writes.
export function disableInternalContentCache(storage: Storage) {
  clearInternalContentCache(storage)
  blockedStorages.add(storage)
  const prototype = storagePrototype(storage)
  if (!prototype || patchedPrototypes.has(prototype)) {
    return
  }
  const originalSetItem = prototype.setItem!
  patchedPrototypes.add(prototype)
  prototype.setItem = function setItem(
    this: Storage,
    key: string,
    value: string,
  ) {
    if (blockedStorages.has(this) && isInternalContentCacheKey(key)) {
      return
    }
    originalSetItem.call(this, key, value)
  }
}
