import express from 'express';
import bcrypt from 'bcryptjs';
import jwt from 'jsonwebtoken';
import { NewsletterSubscriber, User } from '../models/User.js';

const router = express.Router();

const JWT_SECRET = process.env.JWT_SECRET || 'instatax-dev-secret-change-in-production';

function signToken(user) {
  return jwt.sign(
    { id: user._id, email: user.email, name: user.name, clientId: user.clientId, role: user.role || 'client' },
    JWT_SECRET,
    { expiresIn: '7d' }
  );
}

// POST /api/newsletter
router.post('/newsletter', async (req, res, next) => {
  try {
    const { email } = req.body;
    if (!email || !email.includes('@')) {
      return res.status(400).json({ error: 'Valid email address is required.' });
    }
    const existing = await NewsletterSubscriber.findOne({ email: email.toLowerCase().trim() });
    if (existing) {
      return res.json({ subscribed: true, alreadySubscribed: true, email: existing.email });
    }
    const sub = await NewsletterSubscriber.create({ email });
    res.status(201).json({ subscribed: true, email: sub.email });
  } catch (err) {
    next(err);
  }
});

// POST /api/auth/register
router.post('/auth/register', async (req, res, next) => {
  try {
    const { name, email, password, phone = '' } = req.body;
    if (!name || !email || !password) {
      return res.status(400).json({ error: 'Name, email, and password are required.' });
    }
    const existing = await User.findOne({ email: email.toLowerCase().trim() });
    if (existing) {
      return res.status(409).json({ error: 'An account with this email already exists.' });
    }
    const passwordHash = await bcrypt.hash(password, 10);
    const clientId = `ITX-2026-${Math.floor(1000 + Math.random() * 8999)}`;
    const user = await User.create({ name, email, phone, passwordHash, clientId });
    const token = signToken(user);
    res.status(201).json({
      token,
      user: { name: user.name, email: user.email, clientId: user.clientId, phone: user.phone, role: user.role },
    });
  } catch (err) {
    next(err);
  }
});

// POST /api/auth/login
router.post('/auth/login', async (req, res, next) => {
  try {
    const { email, password } = req.body;
    if (!email || !password) {
      return res.status(400).json({ error: 'Email and password are required.' });
    }
    const user = await User.findOne({ email: email.toLowerCase().trim() });
    if (!user) {
      return res.status(401).json({ error: 'Invalid email or password.' });
    }
    const ok = await bcrypt.compare(password, user.passwordHash);
    if (!ok) {
      return res.status(401).json({ error: 'Invalid email or password.' });
    }
    const token = signToken(user);
    res.json({
      token,
      user: { name: user.name, email: user.email, clientId: user.clientId, phone: user.phone, role: user.role },
    });
  } catch (err) {
    next(err);
  }
});

// GET /api/auth/me
router.get('/auth/me', async (req, res) => {
  const auth = req.headers.authorization;
  if (!auth?.startsWith('Bearer ')) {
    return res.status(401).json({ error: 'Not authenticated' });
  }
  try {
    const payload = jwt.verify(auth.slice(7), JWT_SECRET);
    const user = await User.findById(payload.id).select('-passwordHash');
    if (!user) return res.status(401).json({ error: 'User not found' });
    res.json({ user });
  } catch {
    res.status(401).json({ error: 'Invalid or expired token' });
  }
});

export default router;

