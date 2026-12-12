import 'dotenv/config';
import express from 'express';
import cors from 'cors';
import morgan from 'morgan';
import { connectDB } from './config/db.js';
import { ensureSeedData } from './seed.js';
import servicesRouter from './routes/services.js';
import quotesRouter from './routes/quotes.js';
import applicationsRouter from './routes/applications.js';
import authAndNewsletterRouter from './routes/authAndNewsletter.js';
import adminRouter from './routes/admin.js';

const app = express();
const PORT = Number(process.env.PORT) || 5000;

const allowedOrigins = process.env.CLIENT_ORIGIN
  ? process.env.CLIENT_ORIGIN.split(',').map((o) => o.trim()).filter(Boolean)
  : ['http://localhost:5173', 'http://127.0.0.1:5173'];

app.use(
  cors({
    origin(origin, callback) {
      if (
        !origin ||
        allowedOrigins.includes('*') ||
        allowedOrigins.includes(origin) ||
        /^https:\/\/[a-z0-9-]+\.vercel\.app$/i.test(origin)
      ) {
        return callback(null, true);
      }
      return callback(new Error(`CORS blocked for origin: ${origin}`));
    },
    credentials: true,
  })
);
app.use(express.json({ limit: '5mb' }));
app.use(morgan('dev'));

let dbMode = 'connecting';

app.get('/', (_req, res) => {
  res.json({ ok: true, service: 'instatax-api', health: '/api/health', dbMode });
});

app.get('/api/health', (_req, res) => {
  res.json({ ok: true, service: 'instatax-api', dbMode, timestamp: new Date().toISOString() });
});

app.use('/api/services', servicesRouter);
app.use('/api/quotes', quotesRouter);
app.use('/api/applications', applicationsRouter);
app.use('/api/admin', adminRouter);
app.use('/api', authAndNewsletterRouter);

app.use((err, _req, res, _next) => {
  console.error('[API ERROR]', err);
  res.status(err.status || 500).json({
    error: err.message || 'Internal Server Error',
  });
});

async function start() {
  const conn = await connectDB();
  dbMode = conn.mode;
  await ensureSeedData();
  app.listen(PORT, () => {
    console.log(`[API] InstaTax MERN server listening on http://localhost:${PORT} (db=${dbMode})`);
  });
}

start().catch((err) => {
  console.error('Failed to start server:', err);
  process.exit(1);
});

