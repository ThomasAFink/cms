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

/// INTERNAL dumps must not stay in localStorage after the reader leaves.
export function disableInternalContentCache(storage: Storage) {
  clearInternalContentCache(storage)
  const originalSetItem = storage.setItem.bind(storage)
  storage.setItem = (key: string, value: string) => {
    if (isInternalContentCacheKey(key)) {
      return
    }
    originalSetItem(key, value)
  }
}
