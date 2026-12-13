import mongoose from 'mongoose';

const PackageSchema = new mongoose.Schema(
  {
    id: { type: String, required: true },
    tierLabel: { type: String, required: true },
    name: { type: String, required: true },
    fee: { type: Number, required: true },
    feeDisplay: { type: String, required: true },
    disclaimer: { type: String, required: true },
    popular: { type: Boolean, default: false },
    features: [{ label: String, included: { type: Boolean, default: true } }],
  },
  { _id: false }
);

const ServiceSchema = new mongoose.Schema(
  {
    slug: { type: String, required: true, unique: true, index: true },
    title: { type: String, required: true },
    shortTitle: { type: String, required: true },
    category: {
      type: String,
      required: true,
      enum: [
        'Start Business',
        'Registrations & Licenses',
        'Tax & Compliance',
        'IPR & Trademark',
        'Accounting & Payroll',
        'Business Growth',
        'Legal & Agreements',
        'Environmental & Regulatory',
      ],
    },
    icon: { type: String, default: 'business_center' },
    badge: { type: String, default: '100% Online' },
    shortDescription: { type: String, required: true },
    fullDescription: { type: String, required: true },
    startingFee: { type: Number, required: true },
    startingFeeDisplay: { type: String, required: true },
    feeFootnote: { type: String, required: true },
    timelineDisplay: { type: String, default: '7–12 Days*' },
    timelineNote: { type: String, default: 'Subject to regulatory review' },
    processType: { type: String, default: '100% Online' },
    featured: { type: Boolean, default: false },
    benefits: [{ title: String, description: String }],
    eligibility: [{ title: String, description: String, icon: String }],
    packages: [PackageSchema],
    documentGroups: [
      {
        groupTitle: String,
        icon: String,
        items: [{ id: String, label: String, required: { type: Boolean, default: true } }],
      },
    ],
    processSteps: [
      {
        stepLabel: String,
        title: String,
        description: String,
      },
    ],
  },
  { timestamps: true }
);

export const Service = mongoose.model('Service', ServiceSchema);

