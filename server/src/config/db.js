import fs from 'node:fs';
import path from 'node:path';
import mongoose from 'mongoose';

let memoryServer = null;

/**
 * Connect to MongoDB using MONGODB_URI, falling back to mongodb-memory-server
 * in development if no local mongod instance is reachable.
 */
export async function connectDB() {
  const uri = process.env.MONGODB_URI || 'mongodb://127.0.0.1:27017/instatax';
  const allowFallback = process.env.USE_MEMORY_DB_FALLBACK !== 'false';

  try {
    await mongoose.connect(uri, { serverSelectionTimeoutMS: 2500 });
    console.log(`[DB] Connected to MongoDB: ${uri}`);
    return { mode: 'mongodb', uri };
  } catch (err) {
    if (!allowFallback) {
      throw err;
    }
    console.warn(`[DB] Local MongoDB not reachable (${err.message}). Starting embedded MongoMemoryServer...`);
    const { MongoMemoryServer } = await import('mongodb-memory-server');
    const memDbPath = path.resolve(process.cwd(), '.mongo-mem-tmp');
    fs.mkdirSync(memDbPath, { recursive: true });
    memoryServer = await MongoMemoryServer.create({
      instance: {
        dbPath: memDbPath,
        storageEngine: 'ephemeralForTest',
      },
    });
    const memUri = memoryServer.getUri('instatax');
    await mongoose.connect(memUri);
    console.log(`[DB] Connected to MongoMemoryServer: ${memUri}`);
    return { mode: 'memory', uri: memUri };
  }
}

export async function disconnectDB() {
  await mongoose.disconnect();
  if (memoryServer) {
    await memoryServer.stop();
    memoryServer = null;
  }
}

