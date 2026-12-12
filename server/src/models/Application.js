import mongoose from 'mongoose';

const MilestoneSchema = new mongoose.Schema(
  {
    stage: { type: Number, required: true },
    title: { type: String, required: true },
    description: { type: String, required: true },
    status: {
      type: String,
      enum: ['completed', 'action_needed', 'in_progress', 'pending'],
      default: 'pending',
    },
    completedAt: { type: Date },
  },
  { _id: false }
);

const VaultDocumentSchema = new mongoose.Schema({
  docKey: { type: String, required: true },
  title: { type: String, required: true },
  fileName: { type: String, default: '' },
  status: {
    type: String,
    enum: ['verified', 'pending_upload', 'uploaded'],
    default: 'pending_upload',
  },
  uploadedAt: { type: Date },
  notes: { type: String, default: '' },
});

const ApplicationSchema = new mongoose.Schema(
  {
    referenceId: { type: String, required: true, unique: true, index: true },
    serviceSlug: { type: String, required: true },
    serviceTitle: { type: String, required: true },
    companyProposedName: { type: String, default: 'New Venture Solutions Pvt. Ltd.' },
    packageName: { type: String, default: 'Startup Growth' },
    status: {
      type: String,
      enum: ['In Progress', 'Action Needed', 'Queued', 'Completed'],
      default: 'In Progress',
    },
    applicantName: { type: String, required: true },
    applicantEmail: { type: String, required: true, index: true },
    applicantPhone: { type: String, required: true },
    state: { type: String, default: 'Karnataka' },
    directorsCount: { type: String, default: '2 Directors' },
    estimatedFeeDisplay: { type: String, default: '₹6,499*' },
    nextComplianceDue: { type: String, default: '20th GSTR-3B' },
    coordinator: {
      name: { type: String, default: 'Advisor Desk (Demo)' },
      role: { type: String, default: 'Company Incorporation Specialist' },
    },
    milestones: [MilestoneSchema],
    documents: [VaultDocumentSchema],
  },
  { timestamps: true }
);

export const Application = mongoose.model('Application', ApplicationSchema);

