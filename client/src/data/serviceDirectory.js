export const serviceGroups = [
  {
    category: 'Start Business', title: 'Business registration', icon: 'domain_add',
    description: 'Choose a structure for your new venture and prepare your incorporation documents.',
    preparation: ['List the owners or partners and the roles they will take.', 'Shortlist business names and describe the proposed activity.', 'Identify the address you plan to use for correspondence.'],
    links: [
      ['Private limited company', 'private-limited-company'],
      ['Limited liability partnership', 'llp-registration'],
      ['One person company', 'one-person-company'],
    ],
  },
  {
    category: 'Tax & Compliance', title: 'Tax & compliance', icon: 'receipt_long',
    description: 'Set up GST, organise your returns and keep up with recurring company filings.',
    preparation: ['Identify the entity, filing or change you need help with.', 'Note the period or event date and any reference number you already have.', 'Set aside earlier filings, acknowledgements or notices related to this request.'],
    links: [
      ['GST registration', 'gst-registration'], ['GST return filing', 'gst-return-filing'],
      ['Income tax return', 'income-tax-return'],
    ],
  },
  {
    category: 'IPR & Trademark', title: 'Trademark & IP', icon: 'verified_user',
    description: 'Explore filing options for your brand name, creative work or product design.',
    preparation: ['Describe the brand, work or design you want to protect.', 'Identify its owner and anyone else involved in creating it.', 'Bring details of any earlier application, registration or correspondence.'],
    links: [
      ['Trademark registration', 'trademark-registration'], ['Copyright registration', 'copyright-registration'],
      ['Patent registration', 'patent-registration'],
    ],
  },
  {
    category: 'Registrations & Licenses', title: 'Licences & permits', icon: 'badge',
    description: 'Find registrations for food businesses, small enterprises and international trade.',
    preparation: ['Describe what the business makes, sells or imports.', 'List the locations where the activity takes place.', 'Note existing licences and whether you need a new application or an update.'],
    links: [['MSME / Udyam', 'udyam-registration'], ['FSSAI registration', 'fssai-registration'], ['Import export code', 'import-export-code']],
  },
  {
    category: 'Accounting & Payroll', title: 'Accounts & payroll', icon: 'calculate',
    description: 'Keep your books organised, prepare payroll and get support with financial planning.',
    preparation: ['Choose the reporting period and describe the support you need.', 'Note which accounting or payroll system you currently use.', 'List any unreconciled transactions, payroll changes or investor reporting requests.'],
    links: [['Accounting & payroll', 'accounting-payroll'], ['Virtual CFO services', 'virtual-cfo-pitch-deck']],
  },
  {
    category: 'Legal & Agreements', title: 'Legal agreements', icon: 'gavel',
    description: 'Document how founders work together and set out terms with clients and partners.',
    preparation: ['Identify the parties and describe the purpose of the agreement.', 'List the obligations, payment terms and dates already discussed.', 'Set aside any earlier draft and mark the clauses you want reviewed.'],
    links: [['Founders’ agreements & contracts', 'legal-agreements']],
  },
  {
    category: 'Business Growth', title: 'Business growth', icon: 'trending_up',
    description: 'Explore startup recognition, certification and options for international expansion.',
    preparation: ['Describe the certification, recognition or market you are targeting.', 'Summarise your current business activities and structure.', 'Bring any existing certificates or application references.'],
    links: [['Startup India recognition', 'startup-india-registration'], ['ISO certification', 'iso-certification']],
  },
  {
    category: 'Environmental & Regulatory', title: 'Regulatory filings', icon: 'account_balance',
    description: 'Explore environmental compliance and sector-specific registration support.',
    preparation: ['Describe the regulated activity and where it takes place.', 'List the products, facilities or financial services involved.', 'Set aside existing authorisations and any correspondence from the authority.'],
    links: [['Environmental compliance', 'epr-environmental-compliance'], ['Fintech licensing', 'nbfc-fintech-regulatory']],
  },
];

export function directoryUrl({ category, query } = {}) {
  const params = new URLSearchParams();
  if (category) params.set('category', category);
  if (query?.trim()) params.set('q', query.trim());
  return params.size ? `/services?${params}` : '/services';
}

export function matchesService(service, query) {
  const text = [service.title, service.shortTitle, service.slug, service.category, service.shortDescription].join(' ').toLowerCase();
  return query.trim().toLowerCase().split(/\s+/).every((term) => text.includes(term));
}
