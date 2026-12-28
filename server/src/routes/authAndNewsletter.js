import crypto from 'node:crypto';
import express from 'express';
import bcrypt from 'bcryptjs';
import jwt from 'jsonwebtoken';
import { NewsletterSubscriber, OtpSession, User } from '../models/User.js';
import { Application } from '../models/Application.js';
import { QuoteRequest } from '../models/QuoteRequest.js';
import { isFirebaseAdminConfigured, verifyFirebaseIdToken } from '../config/firebaseAdmin.js';

const router = express.Router();

const JWT_SECRET = process.env.JWT_SECRET || 'instatax-dev-secret-change-in-production';

function signToken(user) {
  return jwt.sign(
    { id: user._id, email: user.email, name: user.name, clientId: user.clientId, role: user.role || 'client' },
    JWT_SECRET,
    { expiresIn: '7d' }
  );
}

function serializeUser(user) {
  return {
    name: user.name,
    email: user.email,
    clientId: user.clientId,
    phone: user.phone,
    gender: user.gender || '',
    state: user.state || '',
    avatarUrl: user.avatarUrl || '',
    phoneVerified: !!user.phoneVerified,
    role: user.role || 'client',
  };
}

function sanitizeAvatar(raw) {
  if (!raw || typeof raw !== 'string') return '';
  const trimmed = raw.trim();
  if (!trimmed) return '';
  if (trimmed.length > 1_500_000) return '';
  if (trimmed.startsWith('data:image/') && trimmed.includes(';base64,')) return trimmed;
  if (/^https?:\/\/\S+$/i.test(trimmed)) return trimmed;
  return '';
}

/**
 * Normalizes any Indian or international phone string to a canonical 10+ digit form.
 * E.g. "+91 90906-07089" or "09090607089" -> "9090607089"
 */
function normalizePhone(raw = '') {
  const digits = String(raw).replace(/\D/g, '');
  if (digits.length === 12 && digits.startsWith('91')) {
    return digits.slice(2);
  }
  if (digits.length === 11 && digits.startsWith('0')) {
    return digits.slice(1);
  }
  return digits;
}

async function resolveOtpLoginResult(normalized) {
  const suffixRegex = new RegExp(`${normalized.slice(-10)}$`);
  const existingUser = await User.findOne({
    role: { $ne: 'admin' },
    $or: [{ normalizedPhone: normalized }, { phone: suffixRegex }],
  });

  if (existingUser) {
    if (!existingUser.phoneVerified || !existingUser.normalizedPhone) {
      existingUser.phoneVerified = true;
      existingUser.normalizedPhone = normalized;
      if (!existingUser.phone) existingUser.phone = `+91 ${normalized}`;
      await existingUser.save();
    }
    const token = signToken(existingUser);
    return {
      exists: true,
      token,
      user: serializeUser(existingUser),
    };
  }

  const onboardingToken = jwt.sign(
    { purpose: 'otp-onboarding', phone: normalized },
    JWT_SECRET,
    { expiresIn: '15m' }
  );

  return {
    exists: false,
    requiresProfile: true,
    phone: normalized,
    onboardingToken,
  };
}

function requireAuth(req, res, next) {
  const auth = req.headers.authorization;
  if (!auth?.startsWith('Bearer ')) {
    return res.status(401).json({ error: 'Not authenticated' });
  }
  try {
    req.authPayload = jwt.verify(auth.slice(7), JWT_SECRET);
    next();
  } catch {
    return res.status(401).json({ error: 'Invalid or expired token' });
  }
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

// POST /api/auth/send-otp (Client Mobile OTP Step 1)
router.post('/auth/send-otp', async (req, res, next) => {
  try {
    const { phone = '', countryCode = '+91' } = req.body;
    const normalized = normalizePhone(phone);
    if (!normalized || normalized.length < 10 || normalized.length > 15) {
      return res.status(400).json({ error: 'Please enter a valid 10-digit mobile number.' });
    }

    const isDemoMode = !process.env.SMS_WEBHOOK_URL && process.env.OTP_DEMO_MODE !== 'false';
    const otp = isDemoMode ? '123456' : String(crypto.randomInt(100000, 1000000));
    const otpHash = await bcrypt.hash(otp, 8);
    const expiresAt = new Date(Date.now() + 10 * 60 * 1000);

    await OtpSession.findOneAndUpdate(
      { phone: normalized },
      { phone: normalized, otpHash, attempts: 0, expiresAt },
      { upsert: true, new: true }
    );

    // Optional real SMS webhook dispatch if configured
    if (process.env.SMS_WEBHOOK_URL) {
      fetch(process.env.SMS_WEBHOOK_URL, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ phone: `${countryCode}${normalized}`, otp }),
      }).catch(() => {});
    }

    res.json({
      sent: true,
      phone: normalized,
      displayPhone: `${countryCode} ${normalized}`,
      ...(isDemoMode ? { demoOtp: otp } : {}),
    });
  } catch (err) {
    next(err);
  }
});

// POST /api/auth/verify-otp (Client Mobile OTP Step 2)
router.post('/auth/verify-otp', async (req, res, next) => {
  try {
    const { phone = '', otp = '' } = req.body;
    const normalized = normalizePhone(phone);
    const cleanedOtp = String(otp).replace(/\D/g, '');

    if (!normalized || cleanedOtp.length !== 6) {
      return res.status(400).json({ error: 'Enter the 6-digit OTP sent to your mobile number.' });
    }

    const isDemoMode = !process.env.SMS_WEBHOOK_URL && process.env.OTP_DEMO_MODE !== 'false';
    const session = await OtpSession.findOne({ phone: normalized });

    if (isDemoMode && cleanedOtp === '123456') {
      if (session) await OtpSession.deleteOne({ _id: session._id });
    } else {
      if (!session || session.expiresAt.getTime() < Date.now()) {
        return res.status(401).json({ error: 'OTP expired or not found. Please request a new OTP.' });
      }
      if (session.attempts >= 5) {
        return res.status(429).json({ error: 'Too many invalid OTP attempts. Please request a fresh OTP.' });
      }
      const valid = await bcrypt.compare(cleanedOtp, session.otpHash);
      if (!valid) {
        session.attempts += 1;
        await session.save();
        return res.status(401).json({ error: 'Incorrect OTP. Use 123456 in Demo Mode.' });
      }
      await OtpSession.deleteOne({ _id: session._id });
    }

    const result = await resolveOtpLoginResult(normalized);
    res.json(result);
  } catch (err) {
    next(err);
  }
});

// POST /api/auth/firebase-phone (Verify Firebase Phone Auth ID token from Web/Mobile)
router.post('/auth/firebase-phone', async (req, res, next) => {
  try {
    const { idToken = '' } = req.body;
    if (!idToken || typeof idToken !== 'string') {
      return res.status(400).json({ error: 'Firebase ID token is required.' });
    }
    if (!isFirebaseAdminConfigured()) {
      return res.status(503).json({
        error: 'Firebase Admin is not configured on the server yet. Set FIREBASE_SERVICE_ACCOUNT_JSON.',
      });
    }

    let decoded;
    try {
      decoded = await verifyFirebaseIdToken(idToken);
    } catch {
      return res.status(401).json({ error: 'Invalid or expired Firebase phone verification token.' });
    }

    const normalized = normalizePhone(decoded.phone_number || '');
    if (!normalized || normalized.length < 10) {
      return res.status(400).json({ error: 'Verified Firebase token does not contain a valid phone number.' });
    }

    const result = await resolveOtpLoginResult(normalized);
    res.json(result);
  } catch (err) {
    next(err);
  }
});

// POST /api/auth/complete-otp-profile (First-time client onboarding)
router.post('/auth/complete-otp-profile', async (req, res, next) => {
  try {
    const { onboardingToken, name = '', email = '', gender = '', state = '', avatarUrl = '' } = req.body;
    if (!onboardingToken) {
      return res.status(401).json({ error: 'OTP verification session missing. Please verify your number again.' });
    }

    let decoded;
    try {
      decoded = jwt.verify(onboardingToken, JWT_SECRET);
    } catch {
      return res.status(401).json({ error: 'Verification session expired. Please verify your mobile number again.' });
    }

    if (decoded.purpose !== 'otp-onboarding' || !decoded.phone) {
      return res.status(401).json({ error: 'Invalid onboarding token.' });
    }

    const cleanName = String(name).trim();
    const cleanEmail = String(email).trim().toLowerCase();
    const cleanGender = ['Male', 'Female', 'Other'].includes(gender) ? gender : 'Other';
    const cleanState = String(state).trim();
    const cleanAvatar = sanitizeAvatar(avatarUrl);

    if (!cleanName || !cleanEmail.includes('@') || !cleanState) {
      return res.status(400).json({ error: 'Full name, valid email address, gender, and state are required.' });
    }

    const normalized = decoded.phone;
    const displayPhone = normalized.length === 10 ? `+91 ${normalized}` : `+${normalized}`;

    // Check if an account with this email already exists
    let user = await User.findOne({ email: cleanEmail });
    if (user) {
      // Link phone & profile fields to the existing client account if same person or not admin
      if (user.role === 'admin') {
        return res.status(409).json({ error: 'This email is reserved. Please use your personal email address.' });
      }
      user.name = cleanName;
      user.phone = displayPhone;
      user.normalizedPhone = normalized;
      user.gender = cleanGender;
      user.state = cleanState;
      if (cleanAvatar) user.avatarUrl = cleanAvatar;
      user.phoneVerified = true;
      await user.save();
    } else {
      const clientId = `ITX-2026-${Math.floor(1000 + Math.random() * 8999)}`;
      user = await User.create({
        name: cleanName,
        email: cleanEmail,
        phone: displayPhone,
        normalizedPhone: normalized,
        gender: cleanGender,
        state: cleanState,
        avatarUrl: cleanAvatar,
        phoneVerified: true,
        passwordHash: '',
        clientId,
        role: 'client',
      });
    }

    const token = signToken(user);
    res.status(201).json({
      token,
      user: serializeUser(user),
    });
  } catch (err) {
    next(err);
  }
});

// PATCH /api/auth/profile (Update logged-in client details)
router.patch('/auth/profile', requireAuth, async (req, res, next) => {
  try {
    const user = await User.findById(req.authPayload.id);
    if (!user) return res.status(404).json({ error: 'Account not found.' });

    const { name, email, gender, state, avatarUrl } = req.body;
    if (name && String(name).trim()) user.name = String(name).trim();
    if (email && String(email).includes('@')) {
      const nextEmail = String(email).trim().toLowerCase();
      if (nextEmail !== user.email) {
        const clash = await User.findOne({ email: nextEmail, _id: { $ne: user._id } });
        if (clash) return res.status(409).json({ error: 'Another account already uses that email.' });
        user.email = nextEmail;
      }
    }
    if (['Male', 'Female', 'Other'].includes(gender)) user.gender = gender;
    if (state !== undefined) user.state = String(state).trim();
    if (avatarUrl !== undefined) user.avatarUrl = sanitizeAvatar(avatarUrl);

    await user.save();
    const token = signToken(user);
    res.json({ token, user: serializeUser(user) });
  } catch (err) {
    next(err);
  }
});

// GET /api/auth/purchases (Client profile purchased services & quote requests)
router.get('/auth/purchases', requireAuth, async (req, res, next) => {
  try {
    const user = await User.findById(req.authPayload.id).select('-passwordHash');
    if (!user) return res.status(404).json({ error: 'Account not found.' });

    const norm = user.normalizedPhone || normalizePhone(user.phone);
    const appConditions = [];
    const quoteConditions = [];

    if (user.email) {
      appConditions.push({ applicantEmail: user.email });
      quoteConditions.push({ email: user.email });
    }
    if (norm && norm.length >= 10) {
      const tailRegex = new RegExp(`${norm.slice(-10)}$`);
      appConditions.push({ applicantPhone: tailRegex });
      quoteConditions.push({ phone: tailRegex });
    }

    const [applications, quotes] = await Promise.all([
      appConditions.length ? Application.find({ $or: appConditions }).sort({ createdAt: -1 }) : [],
      quoteConditions.length ? QuoteRequest.find({ $or: quoteConditions }).sort({ createdAt: -1 }) : [],
    ]);

    res.json({
      user: serializeUser(user),
      applications,
      quotes,
    });
  } catch (err) {
    next(err);
  }
});

// Legacy/Admin POST /api/auth/login (Used by Admin Panel at /admin)
router.post('/auth/login', async (req, res, next) => {
  try {
    const { email, password } = req.body;
    if (!email || !password) {
      return res.status(400).json({ error: 'Email and password are required.' });
    }
    const user = await User.findOne({ email: email.toLowerCase().trim() });
    if (!user || !user.passwordHash) {
      return res.status(401).json({ error: 'Invalid email or password.' });
    }
    const ok = await bcrypt.compare(password, user.passwordHash);
    if (!ok) {
      return res.status(401).json({ error: 'Invalid email or password.' });
    }
    const token = signToken(user);
    res.json({
      token,
      user: serializeUser(user),
    });
  } catch (err) {
    next(err);
  }
});

// GET /api/auth/me
router.get('/auth/me', requireAuth, async (req, res) => {
  try {
    const user = await User.findById(req.authPayload.id).select('-passwordHash');
    if (!user) return res.status(401).json({ error: 'User not found' });
    res.json({ user: serializeUser(user) });
  } catch {
    res.status(401).json({ error: 'Invalid or expired token' });
  }
});

export default router;
