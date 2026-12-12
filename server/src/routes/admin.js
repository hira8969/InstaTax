import express from 'express';
import jwt from 'jsonwebtoken';
import { User, NewsletterSubscriber } from '../models/User.js';
import { QuoteRequest } from '../models/QuoteRequest.js';
import { Application } from '../models/Application.js';
import { Service } from '../models/Service.js';

const router = express.Router();
const JWT_SECRET = process.env.JWT_SECRET || 'instatax-dev-secret-change-in-production';

async function requireAdmin(req, res, next) {
  const auth = req.headers.authorization;
  if (!auth?.startsWith('Bearer ')) {
    return res.status(401).json({ error: 'Admin authentication required.' });
  }
  try {
    const payload = jwt.verify(auth.slice(7), JWT_SECRET);
    const user = await User.findById(payload.id).select('-passwordHash');
    if (!user || user.role !== 'admin') {
      return res.status(403).json({ error: 'Admin access denied.' });
    }
    req.adminUser = user;
    next();
  } catch {
    return res.status(401).json({ error: 'Invalid or expired admin token.' });
  }
}

router.use(requireAdmin);

// GET /api/admin/overview
router.get('/overview', async (_req, res, next) => {
  try {
    const [quotesCount, newQuotesCount, applicationsCount, servicesCount, usersCount, subscribersCount] =
      await Promise.all([
        QuoteRequest.countDocuments(),
        QuoteRequest.countDocuments({ status: 'New' }),
        Application.countDocuments(),
        Service.countDocuments(),
        User.countDocuments({ role: 'client' }),
        NewsletterSubscriber.countDocuments(),
      ]);

    res.json({
      stats: {
        quotesCount,
        newQuotesCount,
        applicationsCount,
        servicesCount,
        usersCount,
        subscribersCount,
      },
    });
  } catch (err) {
    next(err);
  }
});

// GET /api/admin/quotes
router.get('/quotes', async (_req, res, next) => {
  try {
    const quotes = await QuoteRequest.find().sort({ createdAt: -1 }).limit(200);
    res.json({ quotes });
  } catch (err) {
    next(err);
  }
});

// PATCH /api/admin/quotes/:id
router.patch('/quotes/:id', async (req, res, next) => {
  try {
    const { status } = req.body;
    const allowed = ['New', 'Advisor Assigned', 'Quoted', 'Converted', 'Closed'];
    if (!allowed.includes(status)) {
      return res.status(400).json({ error: 'Invalid quote status.' });
    }
    const quote = await QuoteRequest.findByIdAndUpdate(
      req.params.id,
      { status },
      { new: true }
    );
    if (!quote) return res.status(404).json({ error: 'Quote request not found.' });
    res.json({ quote });
  } catch (err) {
    next(err);
  }
});

// GET /api/admin/applications
router.get('/applications', async (_req, res, next) => {
  try {
    const applications = await Application.find().sort({ updatedAt: -1 }).limit(200);
    res.json({ applications });
  } catch (err) {
    next(err);
  }
});

// PATCH /api/admin/applications/:referenceId
router.patch('/applications/:referenceId', async (req, res, next) => {
  try {
    const { status, nextComplianceDue, coordinatorName } = req.body;
    const update = {};
    if (status) update.status = status;
    if (typeof nextComplianceDue === 'string') update.nextComplianceDue = nextComplianceDue;
    if (typeof coordinatorName === 'string' && coordinatorName.trim()) {
      update['coordinator.name'] = coordinatorName.trim();
    }

    const application = await Application.findOneAndUpdate(
      { referenceId: req.params.referenceId },
      { $set: update },
      { new: true }
    );
    if (!application) return res.status(404).json({ error: 'Application not found.' });
    res.json({ application });
  } catch (err) {
    next(err);
  }
});

// GET /api/admin/services
router.get('/services', async (_req, res, next) => {
  try {
    const services = await Service.find().sort({ category: 1, shortTitle: 1 });
    res.json({ services });
  } catch (err) {
    next(err);
  }
});

// PATCH /api/admin/services/:slug
router.patch('/services/:slug', async (req, res, next) => {
  try {
    const { shortTitle, startingFee, startingFeeDisplay, timelineDisplay, shortDescription } = req.body;
    const update = {};
    if (typeof shortTitle === 'string' && shortTitle.trim()) update.shortTitle = shortTitle.trim();
    if (startingFee !== undefined && !Number.isNaN(Number(startingFee))) {
      update.startingFee = Number(startingFee);
    }
    if (typeof startingFeeDisplay === 'string' && startingFeeDisplay.trim()) {
      update.startingFeeDisplay = startingFeeDisplay.trim();
    }
    if (typeof timelineDisplay === 'string' && timelineDisplay.trim()) {
      update.timelineDisplay = timelineDisplay.trim();
    }
    if (typeof shortDescription === 'string' && shortDescription.trim()) {
      update.shortDescription = shortDescription.trim();
    }

    const service = await Service.findOneAndUpdate(
      { slug: req.params.slug },
      { $set: update },
      { new: true }
    );
    if (!service) return res.status(404).json({ error: 'Service not found.' });
    res.json({ service });
  } catch (err) {
    next(err);
  }
});

// GET /api/admin/users
router.get('/users', async (_req, res, next) => {
  try {
    const [users, subscribers] = await Promise.all([
      User.find().select('-passwordHash').sort({ createdAt: -1 }).limit(200),
      NewsletterSubscriber.find().sort({ createdAt: -1 }).limit(200),
    ]);
    res.json({ users, subscribers });
  } catch (err) {
    next(err);
  }
});

export default router;

