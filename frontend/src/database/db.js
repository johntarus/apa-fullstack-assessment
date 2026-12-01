import Dexie from 'dexie'

// IndexedDB via Dexie. Add stores for the system once it's known.
// Outbox pattern: writes made offline are queued here and synced later.
export const db = new Dexie('AppDB')

db.version(1).stores({
  outbox: '++id, status, createdAt, idempotencyKey',
})
