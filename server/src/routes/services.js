import express from 'express';
import { Service } from '../models/Service.js';

const router = express.Router();

// GET /api/services?category=&q=
router.get('/', async (req, res, next) => {
  try {
    const { category, q } = req.query;
    const filter = {};
    if (category && category !== 'All') {
      filter.category = category;
    }
    if (q && q.trim()) {
      const regex = new RegExp(q.trim(), 'i');
      filter.$or = [
        { title: regex },
        { shortTitle: regex },
        { category: regex },
        { shortDescription: regex },
      ];
    }
    const services = await Service.find(filter).sort({ featured: -1, createdAt: 1 });
    res.json({ services });
  } catch (err) {
    next(err);
  }
});

// GET /api/services/:slug
router.get('/:slug', async (req, res, next) => {
  try {
    const service = await Service.findOne({ slug: req.params.slug });
    if (!service) {
      return res.status(404).json({ error: 'Service not found' });
    }
    res.json({ service });
  } catch (err) {
    next(err);
  }
});

export default router;

