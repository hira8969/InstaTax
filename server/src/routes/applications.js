import express from 'express';
import { Application } from '../models/Application.js';
import { Service } from '../models/Service.js';

const router = express.Router();

// GET /api/applications
router.get('/', async (_req, res, next) => {
  try {
    const applications = await Application.find().sort({ createdAt: -1 });
    res.json({ applications });
  } catch (err) {
    next(err);
  }
});

// GET /api/applications/track/:referenceId
router.get('/track/:referenceId', async (req, res, next) => {
  try {
    const ref = req.params.referenceId.trim().toUpperCase();
    const application = await Application.findOne({ referenceId: ref });
    if (!application) {
      return res.status(404).json({
        error: `No application found for Reference ID "${ref}". Try ITX-2026-8492.`,
      });
    }
    res.json({ application });
  } catch (err) {
    next(err);
  }
});

// POST /api/applications
router.post('/', async (req, res, next) => {
  try {
    const {
      serviceSlug = 'private-limited-company',
      packageName = 'Startup Growth',
      companyProposedName,
      applicantName,
      applicantEmail,
      applicantPhone,
      state = 'Karnataka',
      directorsCount = '2 Directors',
    } = req.body;

    if (!applicantName || !applicantPhone) {
      return res.status(400).json({ error: 'Applicant name and phone are required.' });
    }

    const service = await Service.findOne({ slug: serviceSlug });
    let refId = `ITX-2026-${Math.floor(1000 + Math.random() * 8999)}`;
    while (await Application.findOne({ referenceId: refId })) {
      refId = `ITX-2026-${Math.floor(1000 + Math.random() * 8999)}`;
    }

    const pkg = service?.packages?.find((p) => p.name === packageName) || service?.packages?.[0];

    const application = await Application.create({
      referenceId: refId,
      serviceSlug: service?.slug || serviceSlug,
      serviceTitle: service?.shortTitle || 'Private Limited Company Registration',
      companyProposedName: companyProposedName || `${applicantName.split(' ')[0]} Innovations Pvt. Ltd.`,
      packageName: pkg?.name || packageName,
      status: 'In Progress',
      applicantName,
      applicantEmail: applicantEmail || 'founder@instatax.example',
      applicantPhone,
      state,
      directorsCount,
      estimatedFeeDisplay: pkg?.feeDisplay || service?.startingFeeDisplay || '₹6,499*',
      milestones: [
        {
          stage: 1,
          title: '1. Application Initialized',
          description: 'Compliance desk assigned and checklist prepared.',
          status: 'completed',
          completedAt: new Date(),
        },
        {
          stage: 2,
          title: '2. Director KYC & Office Document Upload',
          description: 'Upload required documents in the Document Vault below.',
          status: 'action_needed',
        },
        {
          stage: 3,
          title: '3. Portal Filing & Verification',
          description: 'Submission of forms with MCA / GST / IP India.',
          status: 'pending',
        },
        {
          stage: 4,
          title: '4. Final Certificate Delivery',
          description: 'Download verified registration certificates from your vault.',
          status: 'pending',
        },
      ],
      documents: [
        {
          docKey: 'kyc_bundle',
          title: 'PAN & Aadhaar KYC Bundle',
          status: 'pending_upload',
          notes: 'Pending Upload (PDF / JPG)',
        },
        {
          docKey: 'office_noc',
          title: 'Registered Office Bill & Owner NOC',
          status: 'pending_upload',
          notes: 'Pending Upload (PDF / JPG)',
        },
      ],
    });

    res.status(201).json({ application });
  } catch (err) {
    next(err);
  }
});

// PATCH /api/applications/:referenceId/documents/:docId
router.patch('/:referenceId/documents/:docId', async (req, res, next) => {
  try {
    const ref = req.params.referenceId.trim().toUpperCase();
    const { fileName = 'Uploaded_Document.pdf' } = req.body;
    const application = await Application.findOne({ referenceId: ref });
    if (!application) {
      return res.status(404).json({ error: 'Application not found' });
    }

    const doc = application.documents.id(req.params.docId);
    if (!doc) {
      return res.status(404).json({ error: 'Document item not found' });
    }

    doc.fileName = fileName;
    doc.status = 'uploaded';
    doc.uploadedAt = new Date();
    doc.notes = 'Uploaded — Pending Final Compliance Review';

    // Advance milestone if no pending documents remain
    const remainingPending = application.documents.some((d) => d.status === 'pending_upload');
    if (!remainingPending) {
      const actionMilestone = application.milestones.find((m) => m.status === 'action_needed');
      if (actionMilestone) {
        actionMilestone.status = 'completed';
        actionMilestone.completedAt = new Date();
        const nextMilestone = application.milestones.find((m) => m.stage === actionMilestone.stage + 1);
        if (nextMilestone && nextMilestone.status === 'pending') {
          nextMilestone.status = 'in_progress';
        }
      }
      application.status = 'In Progress';
    }

    await application.save();
    res.json({ application });
  } catch (err) {
    next(err);
  }
});

export default router;

