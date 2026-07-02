export function itemBaseName(itemId: string): string {
  return itemId.includes(':') ? itemId.split(':')[1] : itemId
}

export function normalizeItemId(itemId: string): string {
  return itemBaseName(itemId)
}
