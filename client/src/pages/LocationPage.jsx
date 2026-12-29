import React, { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import {
  Building2,
  CheckCircle2,
  ChevronRight,
  Landmark,
  Loader2,
  MapPin,
  ShieldCheck,
  Star,
} from 'lucide-react';
import { api } from '../lib/api';
import { SITE_URL, usePageSeo } from '../lib/seo';
import {
  CITY_DIRECTORY,
  COUNTRY_CODES,
  FOUNDER_REVIEWS,
  INDIAN_STATES,
  WHY_INSTATAX_PILLARS,
} from '../data/fullServiceCatalog';

function parseLocationSlug(rawSlug = '') {
  const slug = rawSlug.toLowerCase();
  let mode = 'company';
  let cityKey = slug;

  if (slug.startsWith('virtual-office-')) {
    mode = 'virtual-office';
    cityKey = slug.replace('virtual-office-', '');
  } else if (slug.startsWith('ca-services-')) {
    mode = 'ca-services';
    cityKey = slug.replace('ca-services-', '');
  } else if (slug.startsWith('company-registration-')) {
    mode = 'company';
    cityKey = slug.replace('company-registration-', '');
  }

  const city = CITY_DIRECTORY[cityKey] || {
    name: cityKey.charAt(0).toUpperCase() + cityKey.slice(1) || 'India',
    state: 'Maharashtra',
    roc: 'Jurisdictional Registrar of Companies (MCA V3)',
    stampDutyNote: 'Statutory state stamp duty calculated dynamically on authorized capital.',
    localHighlights: [
      '100% online MCA SPICe+, GST & Trademark filings handled digitally',
      'Local state Shop & Establishment, PT & municipal license coordination',
      'Dedicated CA, Company Secretary & Legal compliance desk',
    ],
  };

  return { mode, cityKey, city };
}

export default function LocationPage() {
  const { citySlug = 'company-registration-delhi' } = useParams();
  const { mode, city } = parseLocationSlug(citySlug);

  const [form, setForm] = useState({
    fullName: '',
    countryCode: '+91',
    phone: '',
    email: '',
    state: city.state || 'Maharashtra',
  });
  const [submitting, setSubmitting] = useState(false);
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');

  const headlineMap = {
    company: `Online Company Registration in ${city.name}`,
    'virtual-office': `Virtual Office for GST & ROC in ${city.name}`,
    'ca-services': `Chartered Accountant & Tax Desk in ${city.name}`,
  };

  const subtitleMap = {
    company: `Register your Private Limited Company, LLP, or OPC in ${city.name} (${city.state}) 100% online under ${city.roc}. End-to-end DIN, DSC, MoA/AoA drafting, PAN, and TAN with transparent fee breakdown.`,
    'virtual-office': `Establish a compliant commercial address in ${city.name} with landlord NOC, signed lease agreement, and recent utility proof accepted for GSTIN and MCA company registration.`,
    'ca-services': `Access dedicated Chartered Accountants and Company Secretaries for ${city.name} startups & SMEs — GST returns, statutory audits, ITR, TDS, and annual ROC compliance handled digitally.`,
  };

  const targetServiceSlug =
    mode === 'virtual-office'
      ? 'virtual-office'
      : mode === 'ca-services'
      ? 'annual-roc-tax-compliance'
      : 'private-limited-company';

  usePageSeo({
    title: `${headlineMap[mode]} (${city.state}) | InstaTax.ai`,
    description: subtitleMap[mode].slice(0, 158),
    keywords: `${headlineMap[mode]}, ${city.name} CA services, ${city.name} GST registration, InstaTax.ai`,
    canonicalPath: `/locations/${citySlug}`,
    jsonLd: {
      '@context': 'https://schema.org',
      '@graph': [
        {
          '@type': 'ProfessionalService',
          name: `InstaTax.ai — ${city.name}`,
          description: subtitleMap[mode],
          url: `${SITE_URL}/locations/${citySlug}`,
          areaServed: {
            '@type': 'City',
            name: city.name,
            containedInPlace: { '@type': 'State', name: city.state },
          },
        },
        {
          '@type': 'BreadcrumbList',
          itemListElement: [
            { '@type': 'ListItem', position: 1, name: 'Home', item: `${SITE_URL}/` },
            { '@type': 'ListItem', position: 2, name: headlineMap[mode], item: `${SITE_URL}/locations/${citySlug}` },
          ],
        },
      ],
    },
  });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const res = await api.submitQuote({
        serviceSlug: targetServiceSlug,
        serviceTitle: headlineMap[mode],
        estimatedFeeDisplay: 'Custom Quote',
        fullName: form.fullName,
        phone: `${form.countryCode} ${form.phone}`.trim(),
        email: form.email,
        cityState: `${city.name}, ${form.state}`,
        preferredChannel: 'whatsapp',
        createTrackableApp: true,
      });
      setResult(res.quote);
      setForm((f) => ({ ...f, fullName: '', phone: '', email: '' }));
    } catch (err) {
      setError(err.message || 'Could not submit inquiry.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="bg-white">
      {/* Hero */}
      <section className="border-b border-[#EAE6F3] py-8 md:py-16 bg-gradient-to-b from-[#FAF9FF] to-white">
        <div className="max-w-[1440px] mx-auto px-4 md:px-8">
          <nav aria-label="Breadcrumb" className="flex flex-wrap items-center gap-1.5 text-xs sm:text-sm text-[#5A566E] mb-5 sm:mb-6">
            <Link to="/" className="hover:text-[#171525]">Home</Link>
            <ChevronRight className="w-3.5 h-3.5 shrink-0" />
            <Link to="/services" className="hover:text-[#171525]">India Locations</Link>
            <ChevronRight className="w-3.5 h-3.5 shrink-0" />
            <span className="font-semibold text-[#171525]">{city.name}</span>
          </nav>

          <div className="grid grid-cols-1 lg:grid-cols-12 gap-7 lg:gap-10 items-start">
            <div className="lg:col-span-7 space-y-4 sm:space-y-5">
              <div className="inline-flex items-center gap-2 px-3.5 py-1.5 rounded-full bg-[#EEE9FF] text-[#4F2BC0] text-xs font-bold">
                <MapPin className="w-3.5 h-3.5" />
                <span>{city.name}, {city.state} Desk</span>
              </div>

              <h1 className="text-2xl sm:text-4xl lg:text-5xl font-extrabold text-[#171525] tracking-tight leading-tight">
                {headlineMap[mode]}
              </h1>

              <p className="text-base text-[#5A566E] leading-relaxed max-w-2xl">
                {subtitleMap[mode]}
              </p>

              <div className="flex flex-wrap items-center gap-3 text-xs font-semibold text-[#171525]">
                <span className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-[#F7F5FF] border border-[#EAE6F3]">
                  <Star className="w-3.5 h-3.5 text-amber-500 fill-amber-500" />
                  <span>4.8 / 5 Founder Rating</span>
                </span>
                <span className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-[#F7F5FF] border border-[#EAE6F3]">
                  <Landmark className="w-3.5 h-3.5 text-[#673EE4]" />
                  <span>{city.roc}</span>
                </span>
              </div>

              <div className="bg-white rounded-2xl border border-[#EAE6F3] p-6 space-y-3 shadow-sm">
                <h2 className="text-base font-bold text-[#171525] flex items-center gap-2">
                  <Building2 className="w-4 h-4 text-[#673EE4]" />
                  <span>Regional Advantages in {city.name}</span>
                </h2>
                <ul className="space-y-2.5 text-sm text-[#5A566E]">
                  {city.localHighlights.map((item) => (
                    <li key={item} className="flex items-start gap-2.5">
                      <CheckCircle2 className="w-4 h-4 text-[#16A36A] shrink-0 mt-0.5" />
                      <span>{item}</span>
                    </li>
                  ))}
                </ul>
                <p className="text-xs text-[#5A566E] pt-2 border-t border-[#EAE6F3]">
                  <strong>Stamp Duty Note:</strong> {city.stampDutyNote}
                </p>
              </div>
            </div>

            {/* Right Quote Card */}
            <div className="lg:col-span-5 bg-[#F7F5FF] rounded-2xl border border-[#EAE6F3] p-6 md:p-8 shadow-sm">
              <h2 className="text-xl font-bold text-[#171525]">Get {city.name} Estimate &amp; Checklist</h2>
              <p className="text-xs text-[#5A566E] mt-1 mb-5">
                Receive an itemized fee &amp; stamp duty quote for {city.state} with a complimentary advisor call.
              </p>

              <form onSubmit={handleSubmit} className="space-y-4">
                <div>
                  <label className="block text-xs font-semibold text-[#171525] mb-1">Full Name *</label>
                  <input
                    type="text"
                    required
                    value={form.fullName}
                    onChange={(e) => setForm((f) => ({ ...f, fullName: e.target.value }))}
                    placeholder="Your full name"
                    className="w-full rounded-lg border border-[#D4CCE8] bg-white px-3.5 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold text-[#171525] mb-1">Email Address</label>
                  <input
                    type="email"
                    value={form.email}
                    onChange={(e) => setForm((f) => ({ ...f, email: e.target.value }))}
                    placeholder="you@company.in"
                    className="w-full rounded-lg border border-[#D4CCE8] bg-white px-3.5 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold text-[#171525] mb-1">Mobile / WhatsApp *</label>
                  <div className="flex gap-2">
                    <select
                      aria-label="Country code"
                      value={form.countryCode}
                      onChange={(e) => setForm((f) => ({ ...f, countryCode: e.target.value }))}
                      className="w-24 rounded-lg border border-[#D4CCE8] bg-white px-2 py-2.5 text-xs text-[#171525]"
                    >
                      {COUNTRY_CODES.map((c) => (
                        <option key={c.code} value={c.code}>{c.code}</option>
                      ))}
                    </select>
                    <input
                      type="tel"
                      required
                      value={form.phone}
                      onChange={(e) => setForm((f) => ({ ...f, phone: e.target.value }))}
                      placeholder="98XXX XXXXX"
                      className="flex-1 min-w-0 rounded-lg border border-[#D4CCE8] bg-white px-3.5 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                    />
                  </div>
                </div>
                <div>
                  <label className="block text-xs font-semibold text-[#171525] mb-1">Select State</label>
                  <select
                    value={form.state}
                    onChange={(e) => setForm((f) => ({ ...f, state: e.target.value }))}
                    className="w-full rounded-lg border border-[#D4CCE8] bg-white px-3.5 py-2.5 text-sm text-[#171525]"
                  >
                    {INDIAN_STATES.map((st) => (
                      <option key={st} value={st}>{st}</option>
                    ))}
                  </select>
                </div>

                {error && <p role="alert" className="text-xs text-red-700 font-semibold">{error}</p>}

                <button
                  type="submit"
                  disabled={submitting}
                  className="btn-tactile w-full py-3 rounded-lg bg-[#673EE4] hover:bg-[#4F2BC0] text-white font-semibold text-sm flex items-center justify-center gap-2 cursor-pointer"
                >
                  {submitting ? <Loader2 className="w-4 h-4 animate-spin" /> : null}
                  <span>Request {city.name} Detailed Quotation</span>
                </button>

                {result && (
                  <div className="p-3.5 rounded-lg bg-[#DCFCE7] border border-[#16A36A] text-xs font-semibold text-[#171525]">
                    Request confirmed! Reference: {result.referenceId}.{' '}
                    {result.linkedApplicationRef && (
                      <Link to={`/dashboard?ref=${encodeURIComponent(result.linkedApplicationRef)}`} className="text-[#4F2BC0] underline">
                        Track Application
                      </Link>
                    )}
                  </div>
                )}
              </form>
            </div>
          </div>
        </div>
      </section>

      {/* City Switcher Strip */}
      <section className="py-10 bg-[#FAF9FF] border-b border-[#EAE6F3]">
        <div className="max-w-[1440px] mx-auto px-4 md:px-8">
          <h2 className="text-lg font-bold text-[#171525] mb-4">Explore Other Major Indian Cities</h2>
          <div className="flex flex-wrap gap-2">
            {Object.entries(CITY_DIRECTORY).map(([key, c]) => (
              <Link
                key={key}
                to={`/locations/${mode === 'virtual-office' ? 'virtual-office' : mode === 'ca-services' ? 'ca-services' : 'company-registration'}-${key}`}
                className="px-3.5 py-2 rounded-lg bg-white border border-[#EAE6F3] hover:border-[#673EE4] hover:text-[#673EE4] text-xs font-semibold text-[#171525] transition-colors"
              >
                {c.name}
              </Link>
            ))}
          </div>
        </div>
      </section>

      {/* Why InstaTax + Reviews */}
      <section className="py-14 max-w-[1440px] mx-auto px-4 md:px-8">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-5 mb-12">
          {WHY_INSTATAX_PILLARS.map((pillar) => (
            <div key={pillar.title} className="p-5 rounded-xl bg-[#F7F5FF] border border-[#EAE6F3]">
              <p className="text-xs font-bold uppercase text-[#673EE4]">{pillar.metric}</p>
              <h3 className="text-base font-bold text-[#171525] mt-1">{pillar.title}</h3>
              <p className="text-xs text-[#5A566E] mt-1.5 leading-relaxed">{pillar.description}</p>
            </div>
          ))}
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-5">
          {FOUNDER_REVIEWS.slice(0, 3).map((rev) => (
            <article key={rev.name} className="p-6 rounded-2xl border border-[#EAE6F3] bg-white shadow-sm">
              <div className="flex items-center gap-1 text-amber-500 mb-2">
                <ShieldCheck className="w-4 h-4 text-[#16A36A]" />
                <span className="text-[11px] font-semibold text-[#5A566E]">Verified Client · {rev.city}</span>
              </div>
              <p className="text-sm text-[#171525] leading-relaxed mb-4">&ldquo;{rev.quote}&rdquo;</p>
              <p className="text-xs font-bold text-[#171525]">{rev.name}</p>
              <p className="text-[11px] text-[#5A566E]">{rev.company}</p>
            </article>
          ))}
        </div>
      </section>
    </div>
  );
}

