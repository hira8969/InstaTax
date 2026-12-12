import express from 'express';
import { QuoteRequest } from '../models/QuoteRequest.js';
import { Application } from '../models/Application.js';
import { Service } from '../models/Service.js';

const router = express.Router();

function genRef(prefix) {
  const num = Math.floor(100 + Math.random() * 899);
  return `${prefix}-2026-${num}`;
}

// POST /api/quotes
router.post('/', async (req, res, next) => {
  try {
    const {
      serviceSlug = 'private-limited-company',
      serviceTitle,
      estimatedFeeDisplay,
      fullName,
      phone,
      email = '',
      cityState = '',
      directorsCount = '2 Directors',
      preferredChannel = 'phone',
      createTrackableApp = false,
    } = req.body;

    if (!fullName || !phone) {
      return res.status(400).json({ error: 'Full name and phone number are required.' });
    }

    const svc = await Service.findOne({ slug: serviceSlug });
    const resolvedTitle = serviceTitle || svc?.shortTitle || 'Business Compliance Advisory';
    const resolvedFee = estimatedFeeDisplay || svc?.startingFeeDisplay || '₹6,499*';

    let refId = genRef('ITX-Q');
    while (await QuoteRequest.findOne({ referenceId: refId })) {
      refId = genRef('ITX-Q');
    }

    let linkedApplicationRef = '';
    if (createTrackableApp) {
      let appRef = `ITX-2026-${Math.floor(1000 + Math.random() * 8999)}`;
      while (await Application.findOne({ referenceId: appRef })) {
        appRef = `ITX-2026-${Math.floor(1000 + Math.random() * 8999)}`;
      }
      await Application.create({
        referenceId: appRef,
        serviceSlug: svc?.slug || serviceSlug,
        serviceTitle: resolvedTitle,
        companyProposedName: `${fullName.split(' ')[0]} Venture Pvt. Ltd.`,
        packageName: svc?.packages?.[0]?.name || 'Standard Plan',
        status: 'In Progress',
        applicantName: fullName,
        applicantEmail: email || 'client@instatax.example',
        applicantPhone: phone,
        state: cityState || 'Maharashtra',
        directorsCount,
        estimatedFeeDisplay: resolvedFee,
        milestones: [
          {
            stage: 1,
            title: '1. Quote & Consultation Scheduled',
            description: `Advisor assigned via ${preferredChannel} callback.`,
            status: 'completed',
            completedAt: new Date(),
          },
          {
            stage: 2,
            title: '2. KYC & Document Checklist',
            description: 'Upload Director PAN, Aadhaar & address proof in your Document Vault.',
            status: 'action_needed',
          },
          {
            stage: 3,
            title: '3. Portal Drafting & Submission',
            description: 'Drafting and filing forms with MCA / GST / IP India.',
            status: 'pending',
          },
          {
            stage: 4,
            title: '4. Certificate Delivery',
            description: 'Verified registration certificates delivered digitally.',
            status: 'pending',
          },
        ],
        documents: [
          {
            docKey: 'applicant_kyc',
            title: 'Applicant PAN & Aadhaar Bundle',
            status: 'pending_upload',
            notes: 'Pending Upload (PDF / JPG)',
          },
        ],
      });
      linkedApplicationRef = appRef;
    }

    const quote = await QuoteRequest.create({
      referenceId: refId,
      serviceSlug: svc?.slug || serviceSlug,
      serviceTitle: resolvedTitle,
      estimatedFeeDisplay: resolvedFee,
      fullName,
      phone,
      email,
      cityState,
      directorsCount,
      preferredChannel,
      linkedApplicationRef,
    });

    res.status(201).json({ quote });
  } catch (err) {
    next(err);
  }
});

// GET /api/quotes
router.get('/', async (_req, res, next) => {
  try {
    const quotes = await QuoteRequest.find().sort({ createdAt: -1 }).limit(25);
    res.json({ quotes });
  } catch (err) {
    next(err);
  }
});

export default router;

