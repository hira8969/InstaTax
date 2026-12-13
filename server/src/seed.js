import bcrypt from 'bcryptjs';
import { Service } from './models/Service.js';
import { Application } from './models/Application.js';
import { User } from './models/User.js';
import { EXTRA_SERVICES } from './seedExtraServices.js';

export const SEED_SERVICES = [
  {
    slug: 'private-limited-company',
    title: 'Private Limited Company Registration in India',
    shortTitle: 'Private Limited Company Registration',
    category: 'Start Business',
    icon: 'business_center',
    badge: 'MCA SPICe+ Online Incorporation',
    shortDescription:
      'Most preferred structure for funded startups and scalable businesses with limited liability protection.',
    fullDescription:
      'Governed by the Companies Act, 2013 under the Ministry of Corporate Affairs (MCA), a Private Limited Company is a separate legal entity with limited liability for its shareholders. Incorporate 100% online with DSC, DIN, name approval, MOA & AOA drafting, Certificate of Incorporation, PAN, and TAN — guided by qualified professionals.',
    startingFee: 2899,
    startingFeeDisplay: '₹2,899*',
    feeFootnote: '*Professional fee; govt. charges & stamp duty extra.',
    timelineDisplay: '7–12 Days*',
    timelineNote: 'Subject to MCA approval',
    processType: '100% Online',
    featured: true,
    benefits: [
      {
        title: 'Limited Liability',
        description: 'Personal assets of directors and shareholders remain protected.',
      },
      {
        title: 'Easy Equity Funding',
        description: 'Issue shares, ESOPs, and raise angel or VC capital seamlessly.',
      },
      {
        title: 'Perpetual Succession',
        description: 'Company continues independently regardless of ownership changes.',
      },
      {
        title: 'Higher Credibility',
        description: 'Trusted by enterprise vendors, government tenders, and banks.',
      },
    ],
    eligibility: [
      {
        title: 'Minimum 2 Directors & 2 Shareholders',
        description:
          'Same two individuals can act as both directors and shareholders (up to 15 directors, 200 members).',
        icon: 'group',
      },
      {
        title: '1 Resident Indian Director',
        description:
          'At least one director must have stayed in India for 182+ days in the preceding calendar year.',
        icon: 'person_pin_circle',
      },
      {
        title: 'Indian Registered Office Address',
        description: 'Residential or commercial premises in India with utility bill and owner NOC.',
        icon: 'home_work',
      },
      {
        title: 'Unique Proposed Company Name',
        description: 'Must not conflict with existing MCA company names or registered trademarks.',
        icon: 'badge',
      },
    ],
    packages: [
      {
        id: 'starter',
        tierLabel: 'Essential',
        name: 'Starter Incorporation',
        fee: 2899,
        feeDisplay: '₹2,899*',
        disclaimer: '*Professional fee; stamp duty & ROC fees extra.',
        popular: false,
        features: [
          { label: '2 DSCs & 2 DINs', included: true },
          { label: 'RUN Name Approval', included: true },
          { label: 'MOA & AOA Drafting + SPICe+', included: true },
          { label: 'Certificate of Incorporation, PAN & TAN', included: true },
          { label: 'GST Registration (Excluded)', included: false },
        ],
      },
      {
        id: 'growth',
        tierLabel: 'Most Popular',
        name: 'Startup Growth',
        fee: 9999,
        feeDisplay: '₹9,999*',
        disclaimer: '*Professional fee; stamp duty & ROC fees extra.',
        popular: true,
        features: [
          { label: 'Everything in Starter Incorporation', included: true },
          { label: 'GST Registration', included: true },
          { label: 'MSME / Udyam Registration', included: true },
          { label: 'INC-20A Commencement Filing', included: true },
          { label: 'Share Certificates & Statutory Registers', included: true },
        ],
      },
      {
        id: 'complete',
        tierLabel: 'End-to-End',
        name: 'Complete Compliance',
        fee: 19899,
        feeDisplay: '₹19,899*',
        disclaimer: '*Professional fee; statutory audit & ROC fees extra.',
        popular: false,
        features: [
          { label: 'Everything in Startup Growth', included: true },
          { label: 'ADT-1 Auditor Appointment', included: true },
          { label: 'Annual ROC Filings (AOC-4 & MGT-7)', included: true },
          { label: 'DIR-3 KYC for 2 Directors', included: true },
          { label: 'Dedicated Compliance Coordinator', included: true },
        ],
      },
    ],
    documentGroups: [
      {
        groupTitle: 'For Directors & Shareholders',
        icon: 'badge',
        items: [
          { id: 'pan', label: 'PAN Card copy (Mandatory for Indian nationals)', required: true },
          { id: 'id_proof', label: 'Aadhaar Card / Passport / Voter ID / Driving License', required: true },
          {
            id: 'bank_bill',
            label: 'Latest Bank Statement or Mobile/Electricity Bill (within 2 months)',
            required: true,
          },
          { id: 'photo', label: 'Passport-size photograph (digital copy)', required: true },
        ],
      },
      {
        groupTitle: 'For Registered Office Address',
        icon: 'apartment',
        items: [
          {
            id: 'utility_bill',
            label: 'Electricity / Water / Gas Bill of the premises (not older than 2 months)',
            required: true,
          },
          { id: 'noc', label: 'No Objection Certificate (NOC) signed by property owner', required: true },
          { id: 'rent_deed', label: 'Rent Agreement / Sale Deed (if rented or owned)', required: true },
        ],
      },
    ],
    processSteps: [
      {
        stepLabel: 'STEP 1 • DAY 1–2',
        title: 'DSC & Name Check',
        description:
          'Digital Signature Certificates issued for directors and proposed company names checked on MCA.',
      },
      {
        stepLabel: 'STEP 2 • DAY 3–5',
        title: 'Name Reservation',
        description:
          'SPICe+ Part A filed with the Registrar of Companies (ROC) to reserve your unique company name.',
      },
      {
        stepLabel: 'STEP 3 • DAY 6–8',
        title: 'MOA, AOA & SPICe+ Part B',
        description:
          'Drafting of e-MOA, e-AOA, and AGILE-PRO-S forms for DIN, PAN, TAN, EPFO, and ESIC.',
      },
      {
        stepLabel: 'STEP 4 • DAY 9–12',
        title: 'Certificate & PAN/TAN',
        description:
          'ROC issues the Certificate of Incorporation (COI) with CIN, PAN, and TAN delivered digitally.',
      },
    ],
  },
  {
    slug: 'one-person-company',
    title: 'One Person Company (OPC) Registration',
    shortTitle: 'One Person Company Registration',
    category: 'Start Business',
    icon: 'person_add',
    badge: 'Solo Founder Incorporation',
    shortDescription:
      'Built for solo founders seeking corporate credibility, separate legal identity, and full ownership.',
    fullDescription:
      'An OPC lets a single entrepreneur operate a corporate entity with limited liability protection and a designated nominee under the Companies Act, 2013.',
    startingFee: 2899,
    startingFeeDisplay: '₹2,899*',
    feeFootnote: '*Professional fee; govt. charges & stamp duty extra.',
    timelineDisplay: '7–10 Days*',
    timelineNote: 'Subject to MCA approval',
    processType: '100% Online',
    featured: true,
    benefits: [
      { title: '100% Solo Ownership', description: 'Retain complete decision-making control with corporate status.' },
      { title: 'Limited Liability', description: 'Shield personal wealth from business liabilities.' },
      { title: 'Easy Bank Credit', description: 'Preferred by banks and corporate clients over proprietorships.' },
      { title: 'Seamless Conversion', description: 'Convert into a Private Limited Company when raising capital.' },
    ],
    eligibility: [
      { title: '1 Resident Indian Citizen', description: 'Promoter must be an Indian citizen and resident in India.', icon: 'person_pin_circle' },
      { title: '1 Nominee Director', description: 'Appoint one nominee with consent in Form INC-3.', icon: 'group' },
      { title: 'Indian Office Address', description: 'Utility bill and owner NOC for registered premises.', icon: 'home_work' },
    ],
    packages: [
      {
        id: 'starter',
        tierLabel: 'Essential',
        name: 'OPC Essential',
        fee: 4999,
        feeDisplay: '₹4,999*',
        disclaimer: '*Professional fee; stamp duty & ROC fees extra.',
        popular: false,
        features: [
          { label: '1 DSC & 1 DIN', included: true },
          { label: 'SPICe+ Name & Incorporation', included: true },
          { label: 'Nominee Consent (INC-3)', included: true },
          { label: 'COI, PAN & TAN', included: true },
        ],
      },
      {
        id: 'growth',
        tierLabel: 'Most Popular',
        name: 'OPC Growth',
        fee: 7999,
        feeDisplay: '₹7,999*',
        disclaimer: '*Professional fee; stamp duty & ROC fees extra.',
        popular: true,
        features: [
          { label: 'Everything in OPC Essential', included: true },
          { label: 'GST Registration', included: true },
          { label: 'MSME / Udyam Certificate', included: true },
          { label: 'INC-20A Commencement Filing', included: true },
        ],
      },
    ],
    documentGroups: [
      {
        groupTitle: 'For Founder & Nominee',
        icon: 'badge',
        items: [
          { id: 'pan', label: 'PAN Card of Director & Nominee', required: true },
          { id: 'id_proof', label: 'Aadhaar / Passport / Voter ID', required: true },
          { id: 'bank_bill', label: 'Recent Bank Statement (within 2 months)', required: true },
        ],
      },
      {
        groupTitle: 'For Registered Office',
        icon: 'apartment',
        items: [
          { id: 'utility_bill', label: 'Electricity / Water Bill (recent)', required: true },
          { id: 'noc', label: 'Owner NOC & Rent Agreement', required: true },
        ],
      },
    ],
    processSteps: [
      { stepLabel: 'STEP 1 • DAY 1–2', title: 'DSC & Nominee Docs', description: 'Issue Class-3 DSC and prepare nominee consent.' },
      { stepLabel: 'STEP 2 • DAY 3–4', title: 'Name Approval', description: 'Reserve OPC name via MCA SPICe+ Part A.' },
      { stepLabel: 'STEP 3 • DAY 5–7', title: 'SPICe+ Filing', description: 'Submit e-MOA, e-AOA, and INC-3 with ROC.' },
      { stepLabel: 'STEP 4 • DAY 8–10', title: 'COI, PAN & TAN', description: 'Receive incorporation certificate and tax numbers.' },
    ],
  },
  {
    slug: 'llp-registration',
    title: 'LLP Registration (Limited Liability Partnership)',
    shortTitle: 'LLP Registration',
    category: 'Start Business',
    icon: 'handshake',
    badge: 'FiLLiP MCA Filing',
    shortDescription:
      'Combine partnership flexibility with limited liability and lower annual compliance requirements.',
    fullDescription:
      'Ideal for professional practices, agencies, and service-led teams seeking limited liability without heavy corporate compliance overhead.',
    startingFee: 2899,
    startingFeeDisplay: '₹2,899*',
    feeFootnote: '*Professional fee; govt. charges & stamp duty extra.',
    timelineDisplay: '7–10 Days*',
    timelineNote: 'Subject to MCA approval',
    processType: '100% Online',
    featured: true,
    benefits: [
      { title: 'Low Compliance Burden', description: 'No mandatory audit until ₹40L turnover or ₹25L capital.' },
      { title: 'Flexible Partner Terms', description: 'Governed by a customized LLP Agreement.' },
      { title: 'Limited Liability', description: 'Partners are protected from independent misconduct of others.' },
      { title: 'No Minimum Capital', description: 'Start with any mutually agreed capital contribution.' },
    ],
    eligibility: [
      { title: 'Minimum 2 Designated Partners', description: 'At least one partner must be a resident of India.', icon: 'group' },
      { title: 'Registered Office Address', description: 'Valid address proof and owner NOC in India.', icon: 'home_work' },
    ],
    packages: [
      {
        id: 'starter',
        tierLabel: 'Essential',
        name: 'LLP Basic',
        fee: 3999,
        feeDisplay: '₹3,999*',
        disclaimer: '*Professional fee; stamp duty & ROC fees extra.',
        popular: true,
        features: [
          { label: '2 DSCs & 2 DPINs', included: true },
          { label: 'RUN-LLP Name Approval', included: true },
          { label: 'FiLLiP Incorporation & LLP Agreement (Form 3)', included: true },
          { label: 'PAN & TAN Allotment', included: true },
        ],
      },
    ],
    documentGroups: [
      {
        groupTitle: 'For Designated Partners',
        icon: 'badge',
        items: [
          { id: 'pan', label: 'PAN & Aadhaar of all partners', required: true },
          { id: 'bank_bill', label: 'Recent Bank Statement / Utility Bill', required: true },
        ],
      },
    ],
    processSteps: [
      { stepLabel: 'STEP 1 • DAY 1–2', title: 'DSC & Name Check', description: 'Verify name availability on MCA portal.' },
      { stepLabel: 'STEP 2 • DAY 3–5', title: 'FiLLiP Filing', description: 'File integrated incorporation form with ROC.' },
      { stepLabel: 'STEP 3 • DAY 6–8', title: 'COI Issued', description: 'Receive Certificate of Incorporation & LLPIN.' },
      { stepLabel: 'STEP 4 • DAY 9–10', title: 'LLP Agreement', description: 'Draft and file Form 3 LLP Agreement.' },
    ],
  },
  {
    slug: 'gst-registration',
    title: 'GST Registration & Return Filing',
    shortTitle: 'GST Registration',
    category: 'Tax & Compliance',
    icon: 'receipt_long',
    badge: '15-Digit GSTIN Allotment',
    shortDescription:
      'Obtain your 15-digit GSTIN smoothly for inter-state trade, e-commerce selling, and input tax credit.',
    fullDescription:
      'Fast, error-free GST registration (REG-01), HSN/SAC mapping, Aadhaar authentication guidance, and monthly GSTR-1 & GSTR-3B compliance.',
    startingFee: 1499,
    startingFeeDisplay: '₹1,499*',
    feeFootnote: '*Professional fee; statutory charges if applicable.',
    timelineDisplay: '3–7 Days*',
    timelineNote: 'Subject to GST officer verification',
    processType: '100% Online',
    featured: true,
    benefits: [
      { title: 'Claim Input Tax Credit', description: 'Offset GST paid on business purchases against output tax.' },
      { title: 'Sell on Marketplaces', description: 'Required for Amazon, Flipkart, and inter-state supply.' },
      { title: 'B2B Tax Invoices', description: 'Issue compliant GST invoices to enterprise customers.' },
      { title: 'LUT & Export Support', description: 'Zero-rated export compliance handled smoothly.' },
    ],
    eligibility: [
      { title: 'Business PAN & Entity Proof', description: 'Proprietorship, Partnership, LLP, or Company PAN.', icon: 'badge' },
      { title: 'Principal Place of Business', description: 'Electricity bill + NOC / Rent Agreement.', icon: 'home_work' },
    ],
    packages: [
      {
        id: 'starter',
        tierLabel: 'Registration',
        name: 'New GSTIN Registration',
        fee: 1499,
        feeDisplay: '₹1,499*',
        disclaimer: '*Professional fee.',
        popular: true,
        features: [
          { label: 'GST REG-01 Application Filing', included: true },
          { label: 'HSN / SAC Code Selection', included: true },
          { label: 'Clarification / SCN Reply Support', included: true },
          { label: 'GST Certificate Download', included: true },
        ],
      },
      {
        id: 'growth',
        tierLabel: 'Quarterly Pack',
        name: 'GST Registration + 3 Months Filing',
        fee: 3999,
        feeDisplay: '₹3,999*',
        disclaimer: '*Professional fee.',
        popular: false,
        features: [
          { label: 'New GST Registration', included: true },
          { label: 'GSTR-1 & GSTR-3B for 3 Months', included: true },
          { label: 'GSTR-2B ITC Reconciliation', included: true },
        ],
      },
    ],
    documentGroups: [
      {
        groupTitle: 'Applicant & Business Documents',
        icon: 'badge',
        items: [
          { id: 'pan', label: 'PAN & Aadhaar of Proprietor / Directors', required: true },
          { id: 'address', label: 'Electricity Bill + Rent Agreement / NOC', required: true },
          { id: 'bank', label: 'Cancelled Cheque / Bank Statement', required: true },
        ],
      },
    ],
    processSteps: [
      { stepLabel: 'STEP 1 • DAY 1', title: 'Document Verification', description: 'Check business address & HSN details.' },
      { stepLabel: 'STEP 2 • DAY 2', title: 'ARN Generation', description: 'Submit REG-01 and complete Aadhaar e-KYC.' },
      { stepLabel: 'STEP 3 • DAY 3–6', title: 'Department Review', description: 'Officer verification & query handling.' },
      { stepLabel: 'STEP 4 • DAY 7', title: 'GSTIN Certificate', description: 'Download your official 15-digit GSTIN.' },
    ],
  },
  {
    slug: 'trademark-registration',
    title: 'Trademark Registration & Brand Protection',
    shortTitle: 'Trademark Registration',
    category: 'IPR & Trademark',
    icon: 'verified_user',
    badge: 'TM-A Filing • Use ™ Immediately',
    shortDescription:
      'Secure exclusive legal rights to your brand name, logo, or slogan across India with TM class search.',
    fullDescription:
      'Protect your brand identity across 45 Nice classes with comprehensive public trademark search, TM-A drafting, and MSME/Startup 50% government fee rebate guidance.',
    startingFee: 1899,
    startingFeeDisplay: '₹1,899*',
    feeFootnote: '*Professional fee + GST; govt. TM fee (₹4,500 / ₹9,000) extra.',
    timelineDisplay: '1–2 Days Filing*',
    timelineNote: 'Use ™ symbol immediately upon filing',
    processType: '100% Online',
    featured: true,
    benefits: [
      { title: 'Exclusive Brand Rights', description: 'Prevent copycats from using confusingly similar marks.' },
      { title: 'Use ™ Immediately', description: 'Start displaying ™ right after TM-A application filing.' },
      { title: '50% Govt. Fee Rebate', description: 'Individuals, MSMEs & DPIIT startups pay reduced official fees.' },
      { title: 'Amazon Brand Registry', description: 'Unlock marketplace brand protection tools.' },
    ],
    eligibility: [
      { title: 'Distinctive Brand Name / Logo', description: 'Wordmark or device mark across relevant classes.', icon: 'verified_user' },
      { title: 'MSME / Startup Certificate (Optional)', description: 'For 50% government fee concession.', icon: 'badge' },
    ],
    packages: [
      {
        id: 'starter',
        tierLabel: 'Single Class',
        name: 'Trademark Filing (TM-A)',
        fee: 1999,
        feeDisplay: '₹1,999*',
        disclaimer: '*Professional fee; govt. TM fee (₹4,500 / ₹9,000) extra.',
        popular: true,
        features: [
          { label: 'Comprehensive TM Public Search', included: true },
          { label: 'Nice Class Advisory', included: true },
          { label: 'TM-A Application & Vienna Coding', included: true },
          { label: 'Instant TM Application Number', included: true },
        ],
      },
    ],
    documentGroups: [
      {
        groupTitle: 'Brand & Applicant Proofs',
        icon: 'badge',
        items: [
          { id: 'logo', label: 'Brand Name / Logo JPEG or PNG', required: true },
          { id: 'tm48', label: 'Signed Form TM-48 Authorization', required: true },
          { id: 'udyam', label: 'Udyam / MSME Certificate (for fee rebate)', required: false },
        ],
      },
    ],
    processSteps: [
      { stepLabel: 'STEP 1 • HOUR 1–4', title: 'TM Availability Search', description: 'Verify mark uniqueness across classes.' },
      { stepLabel: 'STEP 2 • DAY 1', title: 'TM-A Drafting', description: 'Draft goods/services description & TM-48.' },
      { stepLabel: 'STEP 3 • DAY 2', title: 'Official Filing', description: 'Submit application and issue ™ receipt.' },
      { stepLabel: 'STEP 4 • ONGOING', title: 'Status Tracking', description: 'Monitor examination & journal publication.' },
    ],
  },
  {
    slug: 'iso-certification',
    title: 'ISO Certification (9001, 27001, 14001)',
    shortTitle: 'ISO Certification',
    category: 'Business Growth',
    icon: 'workspace_premium',
    badge: 'IAF & Non-IAF Options',
    shortDescription:
      'Demonstrate quality management standards for enterprise tenders, exports, and customer trust.',
    fullDescription:
      'Get ISO 9001:2015 Quality Management or ISO 27001 Information Security certification with gap analysis, documentation templates, and audit coordination.',
    startingFee: 4499,
    startingFeeDisplay: '₹4,499*',
    feeFootnote: '*Facilitation fee; certification body charges extra.',
    timelineDisplay: '5–10 Days*',
    timelineNote: 'Depends on IAF / Non-IAF audit body',
    processType: '100% Online',
    featured: true,
    benefits: [
      { title: 'Tender Eligibility', description: 'Qualify for government GeM and PSU procurement tenders.' },
      { title: 'Enterprise Credibility', description: 'Signal standardized quality and security processes.' },
      { title: 'Global Export Readiness', description: 'Internationally recognized standard compliance.' },
    ],
    eligibility: [
      { title: 'Registered Business Entity', description: 'GST, Udyam, or Incorporation certificate.', icon: 'badge' },
    ],
    packages: [
      {
        id: 'starter',
        tierLabel: 'Quality Standard',
        name: 'ISO 9001:2015 Facilitation',
        fee: 4499,
        feeDisplay: '₹4,499*',
        disclaimer: '*Facilitation fee; certification body fees extra.',
        popular: true,
        features: [
          { label: 'Standard Selection & Gap Check', included: true },
          { label: 'Quality Manual & SOP Templates', included: true },
          { label: 'Audit Coordination & Certificate', included: true },
        ],
      },
    ],
    documentGroups: [
      {
        groupTitle: 'Company Proofs',
        icon: 'apartment',
        items: [
          { id: 'coi', label: 'Business Registration / GST Certificate', required: true },
          { id: 'invoices', label: 'Sample Sales / Purchase Invoices', required: true },
        ],
      },
    ],
    processSteps: [
      { stepLabel: 'STEP 1 • DAY 1–2', title: 'Scope & Standard', description: 'Confirm ISO 9001/27001 scope & body.' },
      { stepLabel: 'STEP 2 • DAY 3–5', title: 'Documentation', description: 'Prepare SOPs and quality records.' },
      { stepLabel: 'STEP 3 • DAY 6–8', title: 'Audit Review', description: 'Remote compliance audit verification.' },
      { stepLabel: 'STEP 4 • DAY 9–10', title: 'Certificate Issued', description: 'Receive verifiable ISO certificate.' },
    ],
  },
  {
    slug: 'annual-roc-tax-compliance',
    title: 'Corporate Tax & Annual ROC Compliance',
    shortTitle: 'Annual ROC & Tax Compliance',
    category: 'Tax & Compliance',
    icon: 'account_balance',
    badge: 'AOC-4 • MGT-7 • ITR',
    shortDescription:
      'Annual ROC filings (AOC-4, MGT-7), corporate ITR, and statutory compliance without late penalties.',
    fullDescription:
      'Keep your Private Limited Company or LLP 100% compliant year-round with dedicated CA & CS filing of AOC-4, MGT-7, DIR-3 KYC, and Income Tax Returns.',
    startingFee: 19899,
    startingFeeDisplay: '₹19,899*',
    feeFootnote: '*Annual compliance fee + GST; statutory ROC fees extra.',
    timelineDisplay: 'Annual Retainer',
    timelineNote: 'Scheduled ahead of MCA/IT deadlines',
    processType: '100% Online',
    featured: false,
    benefits: [
      { title: 'Zero Late Penalties', description: 'Avoid ₹100/day MCA additional fees.' },
      { title: 'CA & CS Review', description: 'Verified balance sheet, board resolutions & tax audit.' },
    ],
    eligibility: [
      { title: 'Active Pvt. Ltd. / OPC / LLP', description: 'Registered on MCA portal.', icon: 'group' },
    ],
    packages: [
      {
        id: 'starter',
        tierLabel: 'Annual Pack',
        name: 'ROC & ITR Basic',
        fee: 3999,
        feeDisplay: '₹3,999*',
        disclaimer: '*Professional fee.',
        popular: true,
        features: [
          { label: 'AOC-4 & MGT-7 / Form 8 & 11', included: true },
          { label: 'DIR-3 KYC for 2 Directors', included: true },
          { label: 'Company Income Tax Return', included: true },
        ],
      },
    ],
    documentGroups: [],
    processSteps: [
      { stepLabel: 'STEP 1', title: 'Trial Balance Review', description: 'Reconcile books and bank statements.' },
      { stepLabel: 'STEP 2', title: 'AGM & Resolutions', description: 'Prepare statutory board & AGM minutes.' },
      { stepLabel: 'STEP 3', title: 'MCA & ITR Filing', description: 'Submit forms and generate SRN/acknowledgement.' },
    ],
  },
  {
    slug: 'accounting-payroll',
    title: 'Accounting, Bookkeeping & Payroll',
    shortTitle: 'Accounting & Payroll',
    category: 'Accounting & Payroll',
    icon: 'calculate',
    badge: 'Monthly Virtual CFO',
    shortDescription:
      'Monthly bookkeeping, TDS, PF, ESIC, and automated salary payroll processing for growing teams.',
    fullDescription:
      'Outsource your monthly books, vendor TDS returns (24Q/26Q), employee PF/ESIC compliance, and MIS P&L reporting to a dedicated finance desk.',
    startingFee: 2999,
    startingFeeDisplay: '₹2,999*',
    feeFootnote: '*Monthly retainer fee.',
    timelineDisplay: 'Monthly Cycle',
    timelineNote: 'Dedicated finance coordinator',
    processType: '100% Online',
    featured: false,
    benefits: [
      { title: 'Investor-Ready MIS', description: 'Clean monthly P&L, balance sheet, and cashflow reports.' },
      { title: 'TDS & PF On Time', description: 'Automated statutory challans before monthly due dates.' },
    ],
    eligibility: [
      { title: 'Startups & SMEs', description: 'Businesses with active invoicing or payroll.', icon: 'group' },
    ],
    packages: [
      {
        id: 'starter',
        tierLabel: 'Monthly',
        name: 'Startup Bookkeeping',
        fee: 2999,
        feeDisplay: '₹2,999*',
        disclaimer: '*Monthly fee.',
        popular: true,
        features: [
          { label: 'Monthly Bookkeeping & Bank Recon', included: true },
          { label: 'GST & TDS Return Coordination', included: true },
          { label: 'Monthly MIS Financial Summary', included: true },
        ],
      },
    ],
    documentGroups: [],
    processSteps: [
      { stepLabel: 'STEP 1', title: 'Bank & Invoice Sync', description: 'Share monthly statements and bills.' },
      { stepLabel: 'STEP 2', title: 'Reconciliation', description: 'Categorize expenses and reconcile GST/TDS.' },
      { stepLabel: 'STEP 3', title: 'Monthly MIS Report', description: 'Receive clean financial statements.' },
    ],
  },
  {
    slug: 'legal-agreements',
    title: 'Founders Agreements, NDAs & Business Contracts',
    shortTitle: 'Legal & Agreements',
    category: 'Legal & Agreements',
    icon: 'gavel',
    badge: 'Lawyer-Drafted Templates',
    shortDescription:
      'Expert-drafted Business Contracts, Founders & Legal Agreements, NDAs, and Website Policies.',
    fullDescription:
      'Protect founder equity, IP ownership, vendor terms, and privacy compliance with custom-drafted legal agreements tailored to Indian contract law.',
    startingFee: 2499,
    startingFeeDisplay: '₹2,499*',
    feeFootnote: '*Legal drafting fee.',
    timelineDisplay: '2–4 Days*',
    timelineNote: 'Includes 2 review iterations',
    processType: '100% Online',
    featured: false,
    benefits: [
      { title: 'Custom Tailored', description: 'Drafted to match your equity split and vesting schedule.' },
      { title: 'Fast Turnaround', description: 'First draft delivered within 48 business hours.' },
    ],
    eligibility: [],
    packages: [
      {
        id: 'starter',
        tierLabel: 'Single Contract',
        name: 'Custom Legal Drafting',
        fee: 2499,
        feeDisplay: '₹2,499*',
        disclaimer: '*Legal drafting fee.',
        popular: true,
        features: [
          { label: '1-on-1 Legal Consultation Call', included: true },
          { label: 'Custom Agreement Drafting', included: true },
          { label: '2 Rounds of Revisions', included: true },
        ],
      },
    ],
    documentGroups: [],
    processSteps: [],
  },
];

export const SEED_APPLICATIONS = [
  {
    referenceId: 'ITX-2026-8492',
    serviceSlug: 'private-limited-company',
    serviceTitle: 'Private Limited Company Registration',
    companyProposedName: 'TechNova Cloud Solutions Pvt. Ltd.',
    packageName: 'Startup Growth',
    status: 'In Progress',
    applicantName: 'Aarav Mehta',
    applicantEmail: 'founder@technova.in',
    applicantPhone: '+91 98100 00000',
    state: 'Karnataka',
    directorsCount: '2 Directors',
    estimatedFeeDisplay: '₹9,999*',
    nextComplianceDue: '20th GSTR-3B',
    coordinator: {
      name: 'Riya Deshmukh',
      role: 'Company Incorporation Specialist',
    },
    milestones: [
      {
        stage: 1,
        title: '1. Documents Verified',
        description: 'Director KYC, PAN, and Aadhaar verified by compliance desk.',
        status: 'completed',
        completedAt: new Date(Date.now() - 5 * 86400000),
      },
      {
        stage: 2,
        title: '2. DSC Issued & Name Approved (SPICe+ Part A)',
        description: 'Class-3 Digital Signatures issued and name reserved on MCA portal.',
        status: 'completed',
        completedAt: new Date(Date.now() - 2 * 86400000),
      },
      {
        stage: 3,
        title: '3. Registered Office NOC Upload',
        description: 'Upload signed owner NOC to proceed with SPICe+ Part B & e-MOA/AOA filing.',
        status: 'action_needed',
      },
      {
        stage: 4,
        title: '4. ROC Review & Filing',
        description: 'Submission of incorporation forms with Registrar of Companies.',
        status: 'pending',
      },
      {
        stage: 5,
        title: '5. Certificate of Incorporation, PAN & TAN',
        description: 'Digital COI and statutory tax certificates delivered to your vault.',
        status: 'pending',
      },
    ],
    documents: [
      {
        docKey: 'director_kyc',
        title: 'Director_PAN_Aadhaar_Bundle.pdf',
        fileName: 'Director_PAN_Aadhaar_Bundle.pdf',
        status: 'verified',
        uploadedAt: new Date(Date.now() - 5 * 86400000),
        notes: 'Verified by Compliance Team',
      },
      {
        docKey: 'office_noc',
        title: 'Registered Office Owner NOC',
        fileName: '',
        status: 'pending_upload',
        notes: 'Pending Upload (PDF / JPG)',
      },
    ],
  },
  {
    referenceId: 'ITX-2026-8510',
    serviceSlug: 'gst-registration',
    serviceTitle: 'GST Registration',
    companyProposedName: 'TechNova Cloud Solutions Pvt. Ltd.',
    packageName: 'New GSTIN Registration',
    status: 'Queued',
    applicantName: 'Aarav Mehta',
    applicantEmail: 'founder@technova.in',
    applicantPhone: '+91 98100 00000',
    state: 'Karnataka',
    directorsCount: '2 Directors',
    estimatedFeeDisplay: '₹1,499*',
    nextComplianceDue: '20th GSTR-3B',
    coordinator: {
      name: 'GST Advisory Desk',
      role: 'Indirect Tax Specialist',
    },
    milestones: [
      {
        stage: 1,
        title: '1. Order Confirmed',
        description: 'GSTIN facilitation queued awaiting COI & PAN allotment.',
        status: 'completed',
      },
      {
        stage: 2,
        title: '2. HSN & Principal Place Verification',
        description: 'Validate electricity bill and rental agreement.',
        status: 'in_progress',
      },
      {
        stage: 3,
        title: '3. REG-01 Submission & Aadhaar Auth',
        description: 'Submit GST application and generate ARN.',
        status: 'pending',
      },
      {
        stage: 4,
        title: '4. GSTIN Allotment',
        description: 'Download 15-digit GST Certificate.',
        status: 'pending',
      },
    ],
    documents: [
      {
        docKey: 'gst_address',
        title: 'Premises Electricity Bill',
        fileName: 'Office_BESCOM_Bill.pdf',
        status: 'verified',
        uploadedAt: new Date(Date.now() - 1 * 86400000),
        notes: 'Verified by Compliance Team',
      },
    ],
  },
  {
    referenceId: 'ITX-2026-8104',
    serviceSlug: 'trademark-registration',
    serviceTitle: 'Trademark Search Report',
    companyProposedName: 'TechNova (Class 42)',
    packageName: 'Trademark Filing (TM-A)',
    status: 'Completed',
    applicantName: 'Aarav Mehta',
    applicantEmail: 'founder@technova.in',
    applicantPhone: '+91 98100 00000',
    state: 'Karnataka',
    directorsCount: '1 Applicant',
    estimatedFeeDisplay: '₹1,999*',
    nextComplianceDue: 'Journal Watch Active',
    coordinator: {
      name: 'IPR Filing Desk',
      role: 'Trademark Attorney',
    },
    milestones: [
      {
        stage: 1,
        title: '1. Public TM Search Completed',
        description: 'Cleared Class 42 wordmark search with zero identical conflicts.',
        status: 'completed',
      },
      {
        stage: 2,
        title: '2. Form TM-48 Signed',
        description: 'Authorization letter executed digitally.',
        status: 'completed',
      },
      {
        stage: 3,
        title: '3. TM-A Application Filed',
        description: 'TM Application No. 6491820 issued — ™ symbol active.',
        status: 'completed',
      },
    ],
    documents: [
      {
        docKey: 'tm_receipt',
        title: 'TM-A_Official_Receipt_6491820.pdf',
        fileName: 'TM-A_Official_Receipt_6491820.pdf',
        status: 'verified',
        uploadedAt: new Date(Date.now() - 14 * 86400000),
        notes: 'Verified Official Receipt',
      },
    ],
  },
];

export async function ensureSeedData() {
  const allServices = [...SEED_SERVICES, ...EXTRA_SERVICES];
  for (const svc of allServices) {
    await Service.findOneAndUpdate({ slug: svc.slug }, svc, { upsert: true, new: true });
  }
  console.log(`[SEED] Synced ${allServices.length} services.`);

  const appCount = await Application.countDocuments();
  if (appCount === 0) {
    await Application.insertMany(SEED_APPLICATIONS);
    console.log(`[SEED] Inserted ${SEED_APPLICATIONS.length} demo applications.`);
  }

  const demoUser = await User.findOne({ email: 'founder@technova.in' });
  if (!demoUser) {
    const passwordHash = await bcrypt.hash('InstaTax@2026', 10);
    await User.create({
      name: 'Aarav Mehta',
      email: 'founder@technova.in',
      phone: '+91 98100 00000',
      normalizedPhone: '9810000000',
      gender: 'Male',
      state: 'Karnataka',
      phoneVerified: true,
      passwordHash,
      clientId: 'ITX-2026-8492',
      role: 'client',
    });
    console.log('[SEED] Inserted demo client user (founder@technova.in).');
  } else if (!demoUser.normalizedPhone) {
    demoUser.normalizedPhone = '9810000000';
    demoUser.gender = demoUser.gender || 'Male';
    demoUser.state = demoUser.state || 'Karnataka';
    demoUser.phoneVerified = true;
    await demoUser.save();
  }

  const adminEmail = (process.env.ADMIN_EMAIL || 'admin@instatax.ai').toLowerCase().trim();
  const adminUser = await User.findOne({ email: adminEmail });
  if (!adminUser) {
    const adminPassword = process.env.ADMIN_PASSWORD || 'Admin@2026';
    const passwordHash = await bcrypt.hash(adminPassword, 10);
    await User.create({
      name: 'InstaTax Admin',
      email: adminEmail,
      phone: '+91 90906 07089',
      passwordHash,
      clientId: 'ITX-ADMIN-0001',
      role: 'admin',
    });
    console.log(`[SEED] Inserted admin user (${adminEmail}).`);
  }
}

