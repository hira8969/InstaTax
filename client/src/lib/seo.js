import { useEffect } from 'react';

export const SITE_URL = (import.meta.env.VITE_SITE_URL || 'https://instatax.tsmtx.in').replace(/\/+$/, '');
export const DEFAULT_OG_IMAGE = `${SITE_URL}/images/hero_brand_bg.jpg`;

const DEFAULT_SEO = {
  title: 'InstaTax.ai — Business Registration, GST, Trademark & Tax Compliance India',
  description:
    'Register your Private Limited Company, LLP, OPC, GST, Trademark, FSSAI & ROC filings 100% online with qualified CAs, CSs & legal experts at InstaTax.ai.',
  keywords:
    'company registration India, private limited company, GST registration, trademark filing, LLP registration, ROC annual compliance, InstaTax.ai',
  robots: 'index, follow, max-image-preview:large, max-snippet:-1, max-video-preview:-1',
  ogType: 'website',
};

export const ROUTE_SEO_MAP = {
  '/': {
    ...DEFAULT_SEO,
    jsonLd: {
      '@context': 'https://schema.org',
      '@type': 'FAQPage',
      mainEntity: [
        {
          '@type': 'Question',
          name: 'How do I choose between a private limited company and an LLP?',
          acceptedAnswer: {
            '@type': 'Answer',
            text: 'Start with your ownership and funding plans. Private Limited Companies suit equity fundraising and ESOPs, while LLPs suit bootstrapped co-founders wanting limited liability with lighter ROC filings.',
          },
        },
        {
          '@type': 'Question',
          name: 'What will my InstaTax.ai quote include?',
          acceptedAnswer: {
            '@type': 'Answer',
            text: 'Your quote clearly itemizes professional facilitation fees separately from statutory government fees and state stamp duties.',
          },
        },
        {
          '@type': 'Question',
          name: 'Is physical presence required for company or GST registration?',
          acceptedAnswer: {
            '@type': 'Answer',
            text: 'No. InstaTax.ai handles DSC, KYC verification, form drafting, and MCA/GST/IP India portal filings 100% online across India.',
          },
        },
      ],
    },
  },
  '/categories': {
    title: 'Business Registration & Tax Service Categories | InstaTax.ai',
    description:
      'Explore all 8 business compliance categories: Start Business, Tax & Compliance, Trademark & IP, Licences & Permits, Accounts & Payroll, and Legal Agreements.',
    keywords: 'business service categories, startup registration India, trademark services, tax compliance',
  },
  '/services': {
    title: 'Business Services Directory (90+ Online Filings) | InstaTax.ai',
    description:
      'Compare Private Limited, LLP, OPC, GST, Trademark, FSSAI, BIS, ISO, and ROC annual compliance packages with transparent scope and timelines.',
    keywords: 'business services India, online tax filing, company incorporation services, compliance directory',
  },
  '/entity-finder': {
    title: 'Smart Business Structure Finder (Pvt Ltd vs LLP vs OPC) | InstaTax.ai',
    description:
      'Answer 3 quick questions to compare Private Limited Company, OPC, LLP, Partnership, and Sole Proprietorship in India.',
    keywords: 'business structure finder India, Pvt Ltd vs LLP vs OPC, entity comparison India',
  },
  '/how-it-works': {
    title: 'How InstaTax.ai Works — 4-Step Online Filing & FAQs',
    description:
      'See how InstaTax.ai executes company registration, GST, and trademark filings in 4 online steps with itemized quotes and live milestone tracking.',
    keywords: 'how online company registration works, InstaTax process, compliance tracking India',
    jsonLd: {
      '@context': 'https://schema.org',
      '@type': 'HowTo',
      name: 'How to complete business registration and tax filings on InstaTax.ai',
      step: [
        { '@type': 'HowToStep', position: 1, name: 'Choose a Service', text: 'Browse scope, starting fee, and required KYC checklist.' },
        { '@type': 'HowToStep', position: 2, name: 'Get Itemized Quote', text: 'Confirm professional fee and government stamp duty upfront.' },
        { '@type': 'HowToStep', position: 3, name: 'Upload Documents Online', text: 'Submit PAN, Aadhaar, and address proof in your encrypted vault.' },
        { '@type': 'HowToStep', position: 4, name: 'Track Live Milestones', text: 'Follow SRN/ARN stages online until your certificate is delivered.' },
      ],
    },
  },
  '/tools': {
    title: 'Free Indian Business Calculators (GST, Income Tax, TDS, ROC Duty) | InstaTax.ai',
    description:
      'Calculate GST, Income Tax (New vs Old Regime), TDS sections, HSN/SAC codes, and state ROC stamp duty free online.',
    keywords: 'GST calculator India, income tax calculator, ROC stamp duty calculator, HSN code finder, TDS calculator',
  },
  '/planner': {
    title: 'Filing Planner — Compare Two Business Registrations & Checklists | InstaTax.ai',
    description:
      'Compare timelines, compliance scope, and required documents side-by-side before filing your company registration or license.',
    keywords: 'filing planner, compare company registrations India, document checklist India',
  },
  '/compliance-calendar': {
    title: '2026–27 Indian Statutory Compliance & Due Date Calendar | InstaTax.ai',
    description:
      'Track monthly and quarterly GST (GSTR-1, GSTR-3B), TDS, Advance Tax, Income Tax Return, and MCA ROC filing deadlines.',
    keywords: 'compliance calendar India, GST due dates, ROC due dates, TDS return dates',
  },
  '/legal-agreements-library': {
    title: '21 Free Startup Legal Agreements & Contract Templates | InstaTax.ai',
    description:
      'Access 21 essential Indian startup agreement outlines including Founders Agreement, NDA, Employment Contract, SHA, and Vendor Agreements.',
    keywords: 'free legal agreements India, founders agreement template, NDA template India, startup contracts',
  },
  '/guides': {
    title: 'Startup Registration, GST & Trademark Filing Guides | InstaTax.ai',
    description:
      'Practical step-by-step preparation guides for company incorporation, GST return reviews, and trademark brand protection in India.',
    keywords: 'company registration guide, GST return guide, trademark filing guide India',
  },
  '/consultation': {
    title: 'Book Free CA, CS & Legal Expert Consultation | InstaTax.ai',
    description:
      'Schedule a free 15-minute discovery call with qualified Chartered Accountants, Company Secretaries, and IP Attorneys at InstaTax.ai.',
    keywords: 'CA consultation India, CS advisory online, startup tax advisor call',
  },
  '/reviews': {
    title: 'Verified Founder & Client Reviews (4.8/5 Rating) | InstaTax.ai',
    description:
      'Read verified reviews from Indian founders, SMEs, and exporters who completed company incorporation, GST, and trademark filings with InstaTax.ai.',
    keywords: 'InstaTax reviews, Indian startup compliance testimonials',
    jsonLd: {
      '@context': 'https://schema.org',
      '@type': 'Organization',
      name: 'InstaTax.ai',
      url: SITE_URL,
      aggregateRating: {
        '@type': 'AggregateRating',
        ratingValue: '4.8',
        reviewCount: '1250',
        bestRating: '5',
      },
    },
  },
  '/about': {
    title: 'About InstaTax.ai — TSMTX Solutions Private Limited',
    description:
      'Learn how InstaTax.ai (TSMTX Solutions Private Limited) combines legal expertise and automation to simplify Indian business compliance.',
    keywords: 'about InstaTax.ai, TSMTX Solutions Private Limited, Bhubaneswar compliance desk',
  },
  '/careers': {
    title: 'Careers at InstaTax.ai — CA, CS, Legal & Engineering Roles',
    description: 'Join InstaTax.ai and build India’s digital infrastructure for business incorporation, taxation, and compliance.',
    keywords: 'InstaTax careers, CA jobs India, legaltech jobs',
  },
  '/privacy': {
    title: 'Privacy Policy (DPDPA 2023 Compliant) | InstaTax.ai',
    description: 'Read how InstaTax.ai protects client KYC, tax filings, and personal data under the Digital Personal Data Protection Act, 2023.',
  },
  '/terms': {
    title: 'Terms of Service | InstaTax.ai',
    description: 'Terms and conditions governing use of InstaTax.ai business registration, tax filing, and advisory services.',
  },
  '/refund': {
    title: 'Refund & Cancellation Policy | InstaTax.ai',
    description: 'Transparent refund and government-fee policy for InstaTax.ai filings and consultations.',
  },
  '/disclaimer': {
    title: 'Legal & Regulatory Disclaimer | InstaTax.ai',
    description: 'Important regulatory disclosures regarding InstaTax.ai facilitation and independent professional services.',
  },
  '/quote': {
    title: 'Request Custom Filing Quote | InstaTax.ai',
    description: 'Get an itemized professional and government fee quote for your business filing.',
    robots: 'noindex, nofollow',
  },
  '/login': {
    title: 'Client Login (Mobile OTP) | InstaTax.ai',
    description: 'Sign in with your mobile number to track filings and upload KYC documents.',
    robots: 'noindex, nofollow',
  },
  '/register': {
    title: 'Client Registration | InstaTax.ai',
    description: 'Create your InstaTax.ai client portal account.',
    robots: 'noindex, nofollow',
  },
  '/dashboard': {
    title: 'Client Application Tracker | InstaTax.ai',
    description: 'Track live SRN/ARN milestones and upload pending compliance documents.',
    robots: 'noindex, nofollow',
  },
  '/profile': {
    title: 'Client Profile & Purchases | InstaTax.ai',
    description: 'Manage your InstaTax.ai account details and purchased filings.',
    robots: 'noindex, nofollow',
  },
  '/admin': {
    title: 'Admin Console | InstaTax.ai',
    description: 'Internal compliance operations console.',
    robots: 'noindex, nofollow',
  },
};

function upsertMeta(attrName, attrValue, content) {
  if (!content) return;
  let el = document.head.querySelector(`meta[${attrName}="${attrValue}"]`);
  if (!el) {
    el = document.createElement('meta');
    el.setAttribute(attrName, attrValue);
    document.head.appendChild(el);
  }
  el.setAttribute('content', content);
}

function upsertCanonical(href) {
  let el = document.head.querySelector('link[rel="canonical"]');
  if (!el) {
    el = document.createElement('link');
    el.setAttribute('rel', 'canonical');
    document.head.appendChild(el);
  }
  el.setAttribute('href', href);
}

export function setRouteJsonLd(schema) {
  const existing = document.head.querySelector('script[data-seo-ld="route"]');
  if (!schema) {
    if (existing) existing.remove();
    return;
  }
  const el = existing || document.createElement('script');
  el.type = 'application/ld+json';
  el.setAttribute('data-seo-ld', 'route');
  el.textContent = JSON.stringify(schema);
  if (!existing) document.head.appendChild(el);
}

export function applyHeadSeo({
  title,
  description,
  keywords,
  canonicalPath = '/',
  robots = DEFAULT_SEO.robots,
  ogType = 'website',
  ogImage = DEFAULT_OG_IMAGE,
  jsonLd = null,
}) {
  const finalTitle = title || DEFAULT_SEO.title;
  const finalDesc = description || DEFAULT_SEO.description;
  const cleanPath = canonicalPath.startsWith('/') ? canonicalPath : `/${canonicalPath}`;
  const canonicalUrl = `${SITE_URL}${cleanPath === '/' ? '/' : cleanPath}`;

  document.title = finalTitle;
  upsertCanonical(canonicalUrl);
  upsertMeta('name', 'description', finalDesc);
  if (keywords) upsertMeta('name', 'keywords', keywords);
  upsertMeta('name', 'robots', robots);

  upsertMeta('property', 'og:type', ogType);
  upsertMeta('property', 'og:title', finalTitle);
  upsertMeta('property', 'og:description', finalDesc);
  upsertMeta('property', 'og:url', canonicalUrl);
  upsertMeta('property', 'og:image', ogImage);

  upsertMeta('name', 'twitter:card', 'summary_large_image');
  upsertMeta('name', 'twitter:title', finalTitle);
  upsertMeta('name', 'twitter:description', finalDesc);
  upsertMeta('name', 'twitter:image', ogImage);

  setRouteJsonLd(jsonLd);
}

export function usePageSeo(config) {
  const serialized = config ? JSON.stringify(config) : '';
  useEffect(() => {
    if (!config) return;
    applyHeadSeo(config);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [serialized]);
}
