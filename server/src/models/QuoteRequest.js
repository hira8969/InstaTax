import mongoose from 'mongoose';

const QuoteRequestSchema = new mongoose.Schema(
  {
    referenceId: { type: String, required: true, unique: true },
    serviceSlug: { type: String, default: 'private-limited-company' },
    serviceTitle: { type: String, required: true },
    estimatedFeeDisplay: { type: String, default: '₹6,499*' },
    fullName: { type: String, required: true },
    phone: { type: String, required: true },
    email: { type: String, default: '' },
    cityState: { type: String, default: '' },
    directorsCount: { type: String, default: '2 Directors' },
    preferredChannel: {
      type: String,
      enum: ['phone', 'whatsapp', 'video', 'email'],
      default: 'phone',
    },
    status: {
      type: String,
      enum: ['New', 'Advisor Assigned', 'Quoted', 'Converted', 'Closed'],
      default: 'New',
    },
    linkedApplicationRef: { type: String, default: '' },
  },
  { timestamps: true }
);

export const QuoteRequest = mongoose.model('QuoteRequest', QuoteRequestSchema);

