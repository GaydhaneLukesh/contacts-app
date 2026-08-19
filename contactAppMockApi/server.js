// contactAppMockApi/server.js
import { createApp } from 'json-server'
import { Low } from 'lowdb'
import { JSONFile } from 'lowdb/node'

const adapter = new JSONFile('db.json')
const db = new Low(adapter, {})
await db.read()

const app = createApp(db)

app.listen(4000, () => {
    console.log('Mock API running on http://localhost:4000')
})