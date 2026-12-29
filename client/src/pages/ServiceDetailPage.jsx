import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import {
  BadgeCheck,
  Check,
  CheckCircle2,
  ChevronDown,
  ChevronRight,
  Headphones,
  Loader2,
  Scale,
  ShieldCheck,
  Star,
  X,
} from 'lucide-react';
import { api } from '../lib/api';
import { useApp } from '../context/AppContext';
import ServiceIcon from '../components/ui/ServiceIcon';
import { serviceGroups } from '../data/serviceDirectory';
import { filingBriefs } from '../data/filingBriefs';
import {
  COUNTRY_CODES,
  FOUNDER_REVIEWS,
  FULL_SERVICE_MAP,
  INDIAN_STATES,
  WHY_INSTATAX_PILLARS,
} from '../data/fullServiceCatalog';
import { useFilingChecklist } from '../lib/useFilingChecklist';
import { SITE_URL, usePageSeo } from '../lib/seo';

export default function ServiceDetailPage() {
  const { slug = 'private-limited-company' } = useParams();
  return <ServiceDetail key={slug} slug={slug} />;
}

function ServiceDetail({ slug }) {
  const navigate = useNavigate();
  const { user } = useApp();

  const [service, setService] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Quick estimate form
  const [estForm, setEstForm] = useState({
    fullName: user?.name || '',
    countryCode: '+91',
    phone: (user?.phone || '').replace(/^\+91\s*/, ''),
    state: user?.state || 'Maharashtra',
    directorsCount: '2 Directors',
  });
  const [estSubmitting, setEstSubmitting] = useState(false);
  const [estResult, setEstResult] = useState(null);

  useEffect(() => {
    if (user) {
      setEstForm((f) => ({
        ...f,
        fullName: f.fullName || user.name || '',
        phone: f.phone || (user.phone || '').replace(/^\+91\s*/, ''),
        state: user.state || f.state,
      }));
    }
  }, [user]);

  // Interactive document checklist state
  const { marked, toggle } = useFilingChecklist(slug);

  // Start package application state
  const [startingPkg, setStartingPkg] = useState('');
  const [selectedPackage, setSelectedPackage] = useState(null);
  const [formError, setFormError] = useState('');
  const [openFaq, setOpenFaq] = useState(0);
  const [mobileTab, setMobileTab] = useState('packages');
  const [showMobileEstimate, setShowMobileEstimate] = useState(false);

  const seoFaqs = service?.faqs?.length
    ? service.faqs
    : service
      ? [
          {
            q: `Is physical presence required for ${service.shortTitle}?`,
            a: 'No. InstaTax.ai executes the entire filing 100% online across India with encrypted KYC uploads and milestone tracking.',
          },
          {
            q: `What is the typical timeline for ${service.shortTitle}?`,
            a: `Most applications are processed within ${service.timelineDisplay || '5–10 working days'}, subject to portal verification timelines.`,
          },
        ]
      : [];

  usePageSeo(
    service
      ? {
          title: `${service.shortTitle} Online in India | InstaTax.ai`,
          description: (service.shortDescription || service.fullDescription || '').slice(0, 158),
          keywords: `${service.shortTitle}, ${service.category}, online ${service.shortTitle} India, InstaTax.ai`,
          canonicalPath: `/services/${service.slug || slug}`,
          jsonLd: {
            '@context': 'https://schema.org',
            '@graph': [
              {
                '@type': 'Service',
                name: service.title || service.shortTitle,
                serviceType: service.category,
                description: service.shortDescription || service.fullDescription,
                provider: {
                  '@type': 'Organization',
                  name: 'InstaTax.ai',
                  url: SITE_URL,
                },
                areaServed: { '@type': 'Country', name: 'India' },
              },
              {
                '@type': 'BreadcrumbList',
                itemListElement: [
                  { '@type': 'ListItem', position: 1, name: 'Home', item: `${SITE_URL}/` },
                  {
                    '@type': 'ListItem',
                    position: 2,
                    name: service.category,
                    item: `${SITE_URL}/services?category=${encodeURIComponent(service.category)}`,
                  },
                  {
                    '@type': 'ListItem',
                    position: 3,
                    name: service.shortTitle,
                    item: `${SITE_URL}/services/${service.slug || slug}`,
                  },
                ],
              },
              ...(seoFaqs.length
                ? [
                    {
                      '@type': 'FAQPage',
                      mainEntity: seoFaqs.map((f) => ({
                        '@type': 'Question',
                        name: f.q,
                        acceptedAnswer: { '@type': 'Answer', text: f.a },
                      })),
                    },
                  ]
                : []),
            ],
          },
        }
      : null
  );

  useEffect(() => {
    setLoading(true);
    setError('');
    setEstResult(null);
    setShowMobileEstimate(false);
    setMobileTab('packages');
    const localRich = FULL_SERVICE_MAP[slug] || null;
    api
      .getServiceBySlug(slug)
      .then((res) => {
        const remote = res?.service || {};
        setService(localRich ? { ...remote, ...localRich, packages: localRich.packages?.length ? localRich.packages : remote.packages } : remote);
      })
      .catch((err) => {
        if (localRich) {
          setService(localRich);
          setError('');
        } else {
          setError(err.message || 'Service not found');
        }
      })
      .finally(() => setLoading(false));
  }, [slug]);

  const handleEstimateSubmit = async (e) => {
    e.preventDefault();
    if (!service) return;
    setFormError('');
    if (selectedPackage) {
      await startApplication(selectedPackage);
      return;
    }
    setEstSubmitting(true);
    try {
      const res = await api.submitQuote({
        serviceSlug: service.slug,
        serviceTitle: service.shortTitle,
        estimatedFeeDisplay: service.startingFeeDisplay || 'Custom Quote',
        fullName: estForm.fullName,
        email: user?.email || '',
        phone: `${estForm.countryCode} ${estForm.phone}`.trim(),
        cityState: estForm.state,
        directorsCount: estForm.directorsCount,
        preferredChannel: 'whatsapp',
        createTrackableApp: true,
      });
      setEstResult(res.quote);
      setEstForm((f) => ({ ...f, fullName: '', phone: '' }));
    } catch (err) {
      setFormError(err.message);
    } finally {
      setEstSubmitting(false);
    }
  };

  const startApplication = async (pkg) => {
    if (!service) return;
    setStartingPkg(pkg.id);
    try {
      const res = await api.createApplication({
        serviceSlug: service.slug,
        packageName: pkg.name,
        applicantName: estForm.fullName.trim(),
        applicantEmail: user?.email || '',
        applicantPhone: `${estForm.countryCode} ${estForm.phone}`.trim(),
        state: estForm.state,
        directorsCount: estForm.directorsCount,
      });
      navigate(`/dashboard?ref=${encodeURIComponent(res.application.referenceId)}`);
    } catch (err) {
      setFormError(err.message || 'Unable to start your application. Please try again.');
    } finally {
      setStartingPkg('');
    }
  };

  if (loading) {
    return (
      <div className="min-h-[60vh] flex items-center justify-center">
        <Loader2 className="w-8 h-8 animate-spin text-[#673EE4]" />
      </div>
    );
  }

  if (error || !service) {
    return (
      <div className="max-w-xl mx-auto px-4 py-20 text-center">
        <h1 className="text-2xl font-bold text-[#171525]">Service Not Found</h1>
        <p className="text-sm text-[#5A566E] mt-2">{error || 'Unable to load service details.'}</p>
        <Link
          to="/"
          className="inline-flex items-center gap-2 mt-6 px-5 py-2.5 rounded-lg bg-[#673EE4] text-white text-sm font-semibold"
        >
          Back to Homepage
        </Link>
      </div>
    );
  }

  const allChecklistItems = (service.documentGroups || []).flatMap((g) => g.items || []);
  const checkedCount = allChecklistItems.filter(item => marked.includes(item.label)).length;
  const preparation = serviceGroups.find((group) => group.category === service.category)?.preparation;

  const hasPackages = Boolean(service.packages?.length);
  const hasOverview = Boolean(service.benefits?.length || service.eligibility?.length);
  const hasChecklist = Boolean(service.documentGroups?.length || preparation);
  const hasProcess = Boolean(service.processSteps?.length);

  const mobileTabs = [
    ...(hasPackages ? [{ id: 'packages', label: 'Packages' }] : []),
    ...(hasOverview ? [{ id: 'overview', label: 'Overview' }] : []),
    ...(hasChecklist ? [{ id: 'checklist', label: 'Checklist' }] : []),
    ...(hasProcess ? [{ id: 'process', label: 'Process' }] : []),
    { id: 'faqs', label: 'FAQs' },
  ];
  const activeMobileTab = mobileTabs.some((t) => t.id === mobileTab)
    ? mobileTab
    : mobileTabs[0]?.id || 'faqs';

  return (
    <div className="filing-detail">
      {/* SERVICE HERO & QUICK QUOTE SIDEBAR */}
      <section className="bg-white border-b border-[#EAE6F3] py-5 sm:py-12 md:py-16">
        <div className="max-w-[1440px] mx-auto px-4 md:px-8">
          {/* Breadcrumb */}
          <nav aria-label="Breadcrumb" className="flex flex-wrap items-center gap-1.5 text-xs sm:text-sm text-[#5A566E] mb-3.5 sm:mb-6">
            <Link to="/" className="hover:text-[#171525]">
              Home
            </Link>
            <ChevronRight className="w-3.5 h-3.5 shrink-0" />
            <Link to={'/services?' + new URLSearchParams({ category: service.category })} className="hover:text-[#171525]">{service.category}</Link>
            <ChevronRight className="w-3.5 h-3.5 shrink-0" />
            <span className="font-semibold text-[#171525]">{service.shortTitle}</span>
          </nav>

          <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 lg:gap-10 items-start">
            {/* Left Copy */}
            <div className="lg:col-span-7 flex flex-col gap-3.5 sm:gap-5">
              <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-[#EEE9FF] text-[#171525] text-xs font-semibold w-fit max-w-full">
                <BadgeCheck className="w-4 h-4 text-[#4F2BC0] shrink-0" />
                <span className="truncate">{service.badge}</span>
              </span>

              <h1 className="text-2xl sm:text-4xl lg:text-5xl font-extrabold text-[#171525] leading-tight tracking-tight">
                {service.title}
              </h1>

              <p className="sm:hidden text-xs text-[#5A566E] leading-relaxed line-clamp-3">
                {service.shortDescription || service.fullDescription}
              </p>
              <p className="hidden sm:block text-sm sm:text-lg text-[#5A566E] max-w-prose leading-relaxed">
                {service.fullDescription}
              </p>

              {service.inclusions?.length > 0 && (
                <ul className="grid grid-cols-1 sm:grid-cols-2 gap-1.5 sm:gap-2 pt-0.5">
                  {service.inclusions.map((inc, idx) => (
                    <li
                      key={inc}
                      className={`${idx >= 3 ? 'hidden sm:flex' : 'flex'} items-start gap-2 text-xs sm:text-sm font-medium text-[#171525]`}
                    >
                      <CheckCircle2 className="w-4 h-4 text-[#16A36A] shrink-0 mt-0.5" />
                      <span>{inc}</span>
                    </li>
                  ))}
                </ul>
              )}

              {/* Rating & Trust Strip */}
              <div className="hidden sm:flex flex-wrap items-center gap-3 text-xs font-semibold text-[#171525]">
                <span className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-[#FFFBEB] border border-amber-200 text-amber-900">
                  <Star className="w-3.5 h-3.5 text-amber-500 fill-amber-500 shrink-0" />
                  <span>4.8 / 5 Founder Rating · Verified CA &amp; CS Review</span>
                </span>
              </div>

              {/* Key Highlights */}
              <div className="grid grid-cols-2 sm:grid-cols-3 gap-2.5 sm:gap-4 pt-0.5">
                <div className="hidden sm:block p-3.5 sm:p-4 rounded-xl bg-[#F7F5FF] border border-[#EAE6F3]">
                  <p className="text-[11px] sm:text-xs font-semibold text-[#5A566E]">Expert Filing Desk</p>
                  <p className="text-base sm:text-xl font-bold text-[#4F2BC0] mt-1">
                    CA / CS Verified
                  </p>
                  <p className="text-[11px] text-[#5A566E] mt-0.5">Itemized custom quote</p>
                </div>
                <div className="p-3 sm:p-4 rounded-xl bg-[#F7F5FF] border border-[#EAE6F3]">
                  <p className="text-[11px] sm:text-xs font-semibold text-[#5A566E]">Timeline</p>
                  <p className="text-sm sm:text-2xl font-bold text-[#171525] tabular-nums mt-0.5 sm:mt-1">
                    {service.timelineDisplay}
                  </p>
                  <p className="hidden sm:block font-mono text-[10px] sm:text-[11px] text-[#5A566E] mt-0.5 leading-snug">{service.timelineNote}</p>
                </div>
                <div className="p-3 sm:p-4 rounded-xl bg-[#F7F5FF] border border-[#EAE6F3]">
                  <p className="text-[11px] sm:text-xs font-semibold text-[#5A566E]">Process Type</p>
                  <p className="text-sm sm:text-2xl font-bold text-[#16A36A] mt-0.5 sm:mt-1">{service.processType}</p>
                  <p className="hidden sm:block font-mono text-[10px] sm:text-[11px] text-[#5A566E] mt-1">Zero office visits</p>
                </div>
              </div>

              {/* Mobile Action Row */}
              <div className="flex lg:hidden items-center gap-2.5 pt-1">
                <button
                  type="button"
                  onClick={() => setShowMobileEstimate((v) => !v)}
                  className="btn-tactile flex-1 inline-flex items-center justify-center gap-1.5 px-4 py-2.5 rounded-lg bg-[#673EE4] text-white hover:bg-[#4F2BC0] font-semibold text-xs shadow-sm cursor-pointer"
                >
                  <span>{showMobileEstimate || selectedPackage ? 'Hide Quote Form' : 'Quick Quote / Apply'}</span>
                </button>
                <Link
                  to={'/quote?service=' + slug}
                  className="btn-tactile flex-1 inline-flex items-center justify-center gap-1.5 px-4 py-2.5 rounded-lg bg-[#171525] text-white hover:bg-black font-semibold text-xs"
                >
                  <Headphones className="w-3.5 h-3.5" />
                  <span>Full Quote Page</span>
                </Link>
              </div>

              {/* Desktop Action Row */}
              <div className="hidden lg:flex flex-row items-center gap-3.5 pt-1">
                <a
                  href="#packages"
                  className="btn-tactile inline-flex items-center justify-center gap-2 px-6 py-3 rounded-lg bg-[#673EE4] text-white hover:bg-[#4F2BC0] font-semibold text-sm shadow-sm"
                >
                  <span>Compare Tiers &amp; Scope</span>
                </a>
                <Link
                  to={'/quote?service=' + slug}
                  className="btn-tactile inline-flex items-center justify-center gap-2 px-6 py-3 rounded-lg bg-[#171525] text-white hover:bg-black font-semibold text-sm"
                >
                  <Headphones className="w-4 h-4" />
                  <span>Talk to an Expert</span>
                </Link>
              </div>
            </div>

            {/* Right: Instant Quote Card (collapsible on < lg, always visible on lg+) */}
            <div
              id="mobile-estimate-card"
              className={`${
                showMobileEstimate || selectedPackage ? 'block' : 'hidden lg:block'
              } lg:col-span-5 bg-[#F7F5FF] rounded-2xl border border-[#EAE6F3] p-5 sm:p-6 md:p-8 shadow-sm`}
            >
              <h2 className="text-xl sm:text-2xl font-bold text-[#171525]">{selectedPackage ? 'Start your application' : 'Request a filing estimate'}</h2>
              <p className="text-sm text-[#5A566E] mt-1 mb-5">
                {selectedPackage ? `${selectedPackage.name} · Custom Quote & Checklist` : 'Share your details to request a tailored quote and checklist for this filing.'}
              </p>

              <form onSubmit={handleEstimateSubmit} className="flex flex-col gap-4">
                <div>
                  <label htmlFor="sd-name" className="block text-xs font-semibold text-[#171525] mb-1">
                    Full Name *
                  </label>
                  <input
                    id="sd-name"
                    type="text"
                    required
                    value={estForm.fullName}
                    onChange={(e) => setEstForm((f) => ({ ...f, fullName: e.target.value }))}
                    placeholder="Enter your full name"
                    className="w-full rounded-lg border border-[#D4CCE8] bg-white px-3.5 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                  />
                </div>
                <div>
                  <label htmlFor="sd-phone" className="block text-xs font-semibold text-[#171525] mb-1">
                    Mobile / WhatsApp Number *
                  </label>
                  <div className="flex gap-2">
                    <select
                      aria-label="Country code"
                      value={estForm.countryCode}
                      onChange={(e) => setEstForm((f) => ({ ...f, countryCode: e.target.value }))}
                      className="w-24 rounded-lg border border-[#D4CCE8] bg-white px-2 py-2.5 text-xs text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                    >
                      {COUNTRY_CODES.map((c) => (
                        <option key={c.code} value={c.code}>
                          {c.code}
                        </option>
                      ))}
                    </select>
                    <input
                      id="sd-phone"
                      type="tel"
                      required
                      value={estForm.phone}
                      onChange={(e) => setEstForm((f) => ({ ...f, phone: e.target.value }))}
                      placeholder="98XXX XXXXX"
                      className="flex-1 min-w-0 rounded-lg border border-[#D4CCE8] bg-white px-3.5 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                    />
                  </div>
                </div>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-3.5">
                  <div>
                    <label htmlFor="sd-state" className="block text-xs font-semibold text-[#171525] mb-1">
                      State of Registration
                    </label>
                    <select
                      id="sd-state"
                      value={estForm.state}
                      onChange={(e) => setEstForm((f) => ({ ...f, state: e.target.value }))}
                      className="w-full rounded-lg border border-[#D4CCE8] bg-white px-3 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                    >
                      {INDIAN_STATES.map((st) => (
                        <option key={st}>{st}</option>
                      ))}
                    </select>
                  </div>
                  <div>
                    <label htmlFor="sd-directors" className="block text-xs font-semibold text-[#171525] mb-1">
                      Directors / Partners
                    </label>
                    <select
                      id="sd-directors"
                      value={estForm.directorsCount}
                      onChange={(e) => setEstForm((f) => ({ ...f, directorsCount: e.target.value }))}
                      className="w-full rounded-lg border border-[#D4CCE8] bg-white px-3 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                    >
                      <option>2 Directors</option>
                      <option>3 Directors</option>
                      <option>4+ Directors</option>
                    </select>
                  </div>
                </div>
                {formError && <p role="alert" className="text-sm text-red-700">{formError}</p>}
                {selectedPackage && <button type="button" className="desk-text-link" onClick={() => setSelectedPackage(null)}>Switch to quote request</button>}
                <button
                  type="submit"
                  disabled={estSubmitting || !!startingPkg}
                  className="btn-tactile w-full py-3 rounded-lg bg-[#673EE4] text-white hover:bg-[#4F2BC0] font-semibold text-sm shadow-sm flex items-center justify-center gap-2 disabled:opacity-60"
                >
                  {estSubmitting || startingPkg ? (
                    <>
                      <Loader2 className="w-4 h-4 animate-spin" />
                      <span>Submitting…</span>
                    </>
                  ) : (
                    <span>{selectedPackage ? 'Submit application' : 'Get Free Quote & Checklist'}</span>
                  )}
                </button>

                {estResult && (
                  <div className="p-3.5 rounded-lg bg-[#DCFCE7] border border-[#16A36A] text-xs font-semibold text-[#171525] flex flex-col gap-1">
                    <span>Quote received! Reference ID: {estResult.referenceId}</span>
                    {estResult.linkedApplicationRef && (
                      <Link
                        to={`/dashboard?ref=${encodeURIComponent(estResult.linkedApplicationRef)}`}
                        className="text-[#4F2BC0] underline"
                      >
                        Track Application {estResult.linkedApplicationRef}
                      </Link>
                    )}
                  </div>
                )}
              </form>
            </div>
          </div>
        </div>
      </section>

      {/* STICKY MOBILE TAB SWITCHER (<768px) + DESKTOP SECTION-JUMP BAR (>=768px) */}
      <div className="sticky top-[60px] md:top-[72px] z-20 bg-white/95 backdrop-blur border-b border-[#EAE6F3]">
        <div className="max-w-[1440px] mx-auto px-4 md:px-8 py-2 flex items-center justify-between gap-3">
          {/* Mobile Sub-Tab Switcher: renders ONLY the active section on phone view */}
          <div role="tablist" aria-label="Service sections" className="flex md:hidden items-center gap-1.5 overflow-x-auto whitespace-nowrap no-scrollbar text-xs font-bold w-full">
            {mobileTabs.map((tab) => {
              const active = activeMobileTab === tab.id;
              return (
                <button
                  key={tab.id}
                  type="button"
                  role="tab"
                  aria-selected={active}
                  onClick={() => setMobileTab(tab.id)}
                  className={`shrink-0 px-3.5 py-1.5 rounded-full transition-all active:scale-95 cursor-pointer ${
                    active
                      ? 'bg-[#673EE4] text-white shadow-[0_4px_12px_rgba(103,62,228,0.28)]'
                      : 'bg-[#F7F5FF] text-[#5A566E] hover:bg-[#EEE9FF]'
                  }`}
                >
                  {tab.label}
                </button>
              );
            })}
          </div>

          {/* Desktop Anchor Jump Links */}
          <nav className="hidden md:flex items-center gap-1.5 overflow-x-auto whitespace-nowrap no-scrollbar text-xs font-semibold">
            {[
              { label: 'Packages', href: '#packages' },
              { label: 'Checklist', href: service.documentGroups?.length ? '#documents' : '#preparation' },
              ...(service.processSteps?.length ? [{ label: 'Process', href: '#process' }] : []),
              { label: 'Entity Matrix', href: '#entity-comparison' },
              { label: 'FAQs', href: '#service-faqs' },
            ].map((tab) => (
              <a
                key={tab.href}
                href={tab.href}
                className="shrink-0 px-3 py-1.5 rounded-md text-[#5A566E] hover:bg-[#EEE9FF] hover:text-[#673EE4] transition-colors"
              >
                {tab.label}
              </a>
            ))}
          </nav>
          <div className="hidden md:flex items-center gap-2 text-xs text-[#5A566E]">
            <ShieldCheck className="w-4 h-4 text-[#16A36A]" />
            <span>
              Reviewed by <strong className="text-[#171525]">ICAI / ICSI Qualified Team</strong> · Updated Dec 2026
            </span>
          </div>
        </div>
      </div>

      {/* OVERVIEW & ELIGIBILITY */}
      <div className="hidden md:block">
        <section className="service-decision desk-wrap">
          <div><h2>Before you apply</h2><p>{filingBriefs[slug] || service.shortDescription}</p></div>
          <Link className="plan-button" to={'/planner?service=' + slug}>Plan this filing</Link>
        </section>
      </div>
      {(service.benefits?.length > 0 || service.eligibility?.length > 0) && (
        <section
          id="overview"
          className={`${activeMobileTab === 'overview' ? 'block' : 'hidden md:block'} py-7 sm:py-16 md:py-20 bg-[#F7F5FF]`}
        >
          <div className="max-w-[1440px] mx-auto px-4 md:px-8 grid grid-cols-1 lg:grid-cols-12 gap-7 lg:gap-10">
            <div className="lg:col-span-7 flex flex-col gap-5 sm:gap-6">
              <h2 className="text-2xl sm:text-3xl font-bold text-[#171525]">
                Key Benefits of {service.shortTitle}
              </h2>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                {(service.benefits || []).map((b) => (
                  <div
                    key={b.title}
                    className="bg-white p-5 rounded-xl border border-[#EAE6F3] flex items-start gap-3"
                  >
                    <CheckCircle2 className="w-5 h-5 text-[#16A36A] shrink-0 mt-0.5" />
                    <div>
                      <p className="text-base font-semibold text-[#171525]">{b.title}</p>
                      <p className="text-sm text-[#5A566E] mt-1">{b.description}</p>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            {service.eligibility?.length > 0 && (
              <div className="lg:col-span-5 bg-white rounded-2xl border border-[#EAE6F3] p-6 md:p-8 shadow-sm">
                <h3 className="text-xl font-bold text-[#171525] mb-5">Eligibility Requirements</h3>
                <ul className="flex flex-col gap-4">
                  {service.eligibility.map((el, idx) => (
                    <li
                      key={el.title}
                      className={`flex items-start gap-3 ${
                        idx < service.eligibility.length - 1 ? 'pb-4 border-b border-[#EAE6F3]' : ''
                      }`}
                    >
                      <ServiceIcon
                        name={el.icon || 'group'}
                        className="w-5 h-5 text-[#673EE4] shrink-0 mt-0.5"
                      />
                      <div>
                        <p className="text-base font-semibold text-[#171525]">{el.title}</p>
                        <p className="text-sm text-[#5A566E] mt-0.5">{el.description}</p>
                      </div>
                    </li>
                  ))}
                </ul>
              </div>
            )}
          </div>
        </section>
      )}

      {/* SERVICE PACKAGES & SCOPE TIERS */}
      {service.packages?.length > 0 && (
        <section
          id="packages"
          className={`${activeMobileTab === 'packages' ? 'block' : 'hidden md:block'} py-7 sm:py-16 md:py-20 bg-white border-y border-[#EAE6F3]`}
        >
          <div className="max-w-[1440px] mx-auto px-4 md:px-8">
            <div className="text-center max-w-2xl mx-auto mb-8 sm:mb-12">
              <h2 className="text-2xl sm:text-3xl md:text-4xl font-bold text-[#171525]">
                Service Packages &amp; Scope
              </h2>
              <p className="text-sm sm:text-base text-[#5A566E] mt-2">
                Select a tier matching your deliverables to request an itemized custom quote and statutory fee breakdown.
              </p>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-5 sm:gap-6 items-stretch">
              {service.packages.map((pkg) => (
                <article
                  key={pkg.id}
                  className={`h-full rounded-2xl p-5 sm:p-7 flex flex-col justify-between gap-5 sm:gap-6 ${
                    pkg.popular
                      ? 'bg-white border-2 border-[#673EE4] shadow-lg'
                      : 'bg-[#F7F5FF] border border-[#EAE6F3]'
                  }`}
                >
                  <div>
                    <span
                      className={`inline-flex px-3 py-1 rounded-full text-xs font-bold uppercase ${
                        pkg.popular
                          ? 'bg-[#EEE9FF] text-[#171525]'
                          : 'text-[#673EE4] px-0'
                      }`}
                    >
                      {pkg.tierLabel}
                    </span>
                    <h3 className="text-2xl font-bold text-[#171525] mt-2">{pkg.name}</h3>
                    <p className="text-xs font-semibold text-[#4F2BC0] mt-2">
                      Custom itemized quote sent on request
                    </p>

                    <ul className="mt-6 flex flex-col gap-2.5 border-t border-[#EAE6F3] pt-5">
                      {pkg.features.map((feat) => (
                        <li
                          key={feat.label}
                          className={`flex items-center gap-2 text-sm ${
                            feat.included ? 'text-[#171525]' : 'text-[#5A566E]'
                          }`}
                        >
                          {feat.included ? (
                            <Check className="w-4 h-4 text-[#16A36A] shrink-0" />
                          ) : (
                            <X className="w-4 h-4 text-[#77738A] shrink-0" />
                          )}
                          <span>{feat.label}</span>
                        </li>
                      ))}
                    </ul>
                  </div>

                  <button
                    type="button"
                    disabled={startingPkg === pkg.id}
                    onClick={() => {
                      setSelectedPackage(pkg);
                      setShowMobileEstimate(true);
                      setEstResult(null);
                      setFormError('');
                      setTimeout(() => {
                        document.getElementById('sd-name')?.focus();
                      }, 50);
                    }}
                    className={`btn-tactile w-full py-3 rounded-lg font-semibold text-sm flex items-center justify-center gap-2 ${
                      pkg.popular
                        ? 'bg-[#673EE4] text-white hover:bg-[#4F2BC0] shadow-sm'
                        : 'bg-[#171525] text-white hover:bg-black'
                    }`}
                  >
                    {startingPkg === pkg.id ? (
                      <Loader2 className="w-4 h-4 animate-spin" />
                    ) : (
                      <>
                        <span>Start {pkg.name}</span>
                      </>
                    )}
                  </button>
                </article>
              ))}
            </div>
          </div>
        </section>
      )}

      {/* INTERACTIVE DOCUMENT CHECKLIST */}
      {service.documentGroups?.length > 0 && (
        <section
          id="documents"
          className={`${activeMobileTab === 'checklist' ? 'block' : 'hidden md:block'} py-8 md:py-20 bg-[#F7F5FF]`}
        >
          <div className="max-w-[1440px] mx-auto px-4 md:px-8">
            <div className="max-w-3xl mx-auto">
              <div className="text-center mb-6 sm:mb-8">
                <h2 className="text-2xl sm:text-3xl font-bold text-[#171525]">
                  Required Documents Checklist
                </h2>
                <p className="text-xs sm:text-base text-[#5A566E] mt-1.5">
                  Tap items you have ready ({checkedCount} of {allChecklistItems.length} ready)
                </p>
                <div className="mt-3.5 max-w-sm mx-auto">
                  <div className="h-2 rounded-full bg-[#EAE6F3] overflow-hidden">
                    <div
                      className="h-full rounded-full bg-gradient-to-r from-[#673EE4] to-[#9F85F7] transition-all duration-300"
                      style={{
                        width: `${allChecklistItems.length ? Math.round((checkedCount / allChecklistItems.length) * 100) : 0}%`,
                      }}
                    />
                  </div>
                </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-4 sm:gap-6">
                {service.documentGroups.map((grp) => (
                  <div
                    key={grp.groupTitle}
                    className="bg-white rounded-2xl border border-[#EAE6F3] p-5 sm:p-6 shadow-[0_3px_14px_rgba(23,21,37,0.03)]"
                  >
                    <h3 className="text-base sm:text-lg font-bold text-[#171525] mb-3.5 flex items-center gap-2">
                      <span className="w-8 h-8 rounded-xl bg-[#EEE9FF] text-[#673EE4] inline-flex items-center justify-center shrink-0">
                        <ServiceIcon name={grp.icon} className="w-4 h-4" />
                      </span>
                      <span>{grp.groupTitle}</span>
                    </h3>
                    <div className="flex flex-col gap-2">
                      {grp.items.map((item) => {
                        const isChecked = marked.includes(item.label);
                        return (
                          <label
                            key={item.id}
                            className={`flex items-start gap-2.5 p-2.5 rounded-xl border cursor-pointer transition-colors ${
                              isChecked
                                ? 'bg-[#F7F5FF] border-[#C4B5FD]'
                                : 'bg-white border-transparent hover:bg-[#FAF9FF]'
                            }`}
                          >
                            <input
                              type="checkbox"
                              checked={isChecked}
                              onChange={() => toggle(item.label)}
                              className="mt-0.5 rounded border-[#D4CCE8] text-[#673EE4] focus:ring-[#673EE4] accent-[#673EE4]"
                            />
                            <span className={`text-xs sm:text-sm ${isChecked ? 'font-semibold text-[#171525]' : 'text-[#5A566E]'}`}>
                              {item.label}
                            </span>
                          </label>
                        );
                      })}
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </section>
      )}

      {!allChecklistItems.length && preparation && (
        <section
          id="preparation"
          className={`${activeMobileTab === 'checklist' ? 'block' : 'hidden md:block'} bg-[#F7F5FF] border-y border-[#EAE6F3] py-8 md:py-12`}
        >
          <div className="masthead-inner grid gap-6 md:grid-cols-2">
            <div>
              <h2 className="text-2xl font-bold tracking-tight text-[#171525]">Prepare for your first consultation</h2>
              <p className="text-sm text-[#5A566E] leading-relaxed mt-2 max-w-md">
                Use these notes to brief your advisor. Ask for a document checklist tailored to your application.
              </p>
              <Link to={`/quote?service=${service.slug}`} className="inline-flex items-center gap-2 mt-4 text-sm font-bold text-[#673EE4]">
                Request my checklist
              </Link>
            </div>
            <ul className="grid gap-3 content-center">
              {preparation.map((item) => <li key={item} className="flex items-start gap-3 text-sm leading-relaxed text-[#171525]">
                <Check size={17} className="mt-1 shrink-0 text-[#673EE4]" />{item}
              </li>)}
            </ul>
          </div>
        </section>
      )}

      {/* STEP-BY-STEP REGISTRATION PROCESS */}
      {service.processSteps?.length > 0 && (
        <section
          id="process"
          className={`${activeMobileTab === 'process' ? 'block' : 'hidden md:block'} py-8 md:py-20 bg-white border-t border-[#EAE6F3]`}
        >
          <div className="max-w-[1440px] mx-auto px-4 md:px-8">
            <div className="text-center max-w-2xl mx-auto mb-12">
              <h2 className="text-3xl font-bold text-[#171525]">Step-by-Step Process</h2>
              <p className="text-base text-[#5A566E] mt-2">
                Estimated timeline: {service.timelineDisplay} ({service.timelineNote}).
              </p>
            </div>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-5">
              {service.processSteps.map((step, i) => (
                <div
                  key={step.title}
                  className="p-6 rounded-xl bg-[#F7F5FF] border border-[#EAE6F3] flex flex-col gap-2"
                >
                  <span
                    className={`text-xs font-bold ${
                      i === service.processSteps.length - 1 ? 'text-[#16A36A]' : 'text-[#4F2BC0]'
                    }`}
                  >
                    {step.stepLabel}
                  </span>
                  <h3 className="text-base font-bold text-[#171525]">{step.title}</h3>
                  <p className="text-sm text-[#5A566E] leading-relaxed">{step.description}</p>
                </div>
              ))}
            </div>
          </div>
        </section>
      )}

      {/* 5-ENTITY COMPARISON MATRIX (Desktop only; dedicated /entity-finder page on mobile) */}
      <section id="entity-comparison" className="hidden md:block py-14 md:py-16 bg-slate-50 border-t border-slate-200">
        <div className="max-w-[1440px] mx-auto px-4 md:px-8">
          <div className="flex flex-col md:flex-row md:items-end justify-between gap-4 mb-8">
            <div>
              <span className="inline-flex items-center gap-1.5 text-xs font-bold uppercase tracking-wider text-[#673EE4] mb-1.5">
                <Scale className="w-4 h-4" />
                <span>Side-by-Side Entity Comparison</span>
              </span>
              <h2 className="text-2xl sm:text-3xl font-bold text-[#171525]">
                Compare Business Structures in India
              </h2>
            </div>
            <Link
              to="/tools?tool=cost"
              className="text-xs font-semibold text-[#673EE4] hover:underline inline-flex items-center gap-1 shrink-0"
            >
              <span>Calculate State Stamp Duty &amp; ROC Cost</span>
            </Link>
          </div>

          <div className="bg-white rounded-xl border border-slate-200 overflow-hidden shadow-sm">
            <div className="overflow-x-auto">
              <table className="w-full min-w-[640px] text-left border-collapse text-xs sm:text-sm">
                <thead>
                  <tr className="bg-[#171525] text-white whitespace-nowrap">
                    <th className="py-3.5 px-4 font-bold">Parameter</th>
                    <th className="py-3.5 px-4 font-bold">Private Limited</th>
                    <th className="py-3.5 px-4 font-bold">OPC</th>
                    <th className="py-3.5 px-4 font-bold">LLP</th>
                    <th className="py-3.5 px-4 font-bold">Partnership</th>
                    <th className="py-3.5 px-4 font-bold">Proprietorship</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 text-[#171525]">
                  {[
                    ['Governing Act', 'Companies Act, 2013', 'Companies Act, 2013', 'LLP Act, 2008', 'Partnership Act, 1932', 'No separate Act'],
                    ['Min. Members', '2 Directors / 2 Owners', '1 Director + 1 Nominee', '2 Designated Partners', '2 Partners', '1 Proprietor'],
                    ['Liability', 'Limited to Shares', 'Limited to Shares', 'Limited to Contribution', 'Unlimited', 'Unlimited'],
                    ['VC / Angel Funding', 'Highly Preferred', 'Limited', 'Rare', 'Not Eligible', 'Not Eligible'],
                    ['Annual ROC Filing', 'AOC-4 & MGT-7', 'AOC-4 & MGT-7A', 'Form 8 & Form 11', 'Not Required', 'Not Required'],
                    ['Foreign Ownership', 'Allowed (FDI)', 'Resident Indian Only', 'Allowed (FDI)', 'Restricted', 'Not Allowed'],
                  ].map((row) => (
                    <tr key={row[0]} className="hover:bg-slate-50">
                      <td className="py-3 px-4 font-bold text-[#171525] bg-slate-50/70">{row[0]}</td>
                      <td className="py-3 px-4 text-[#5A566E]">{row[1]}</td>
                      <td className="py-3 px-4 text-[#5A566E]">{row[2]}</td>
                      <td className="py-3 px-4 text-[#5A566E]">{row[3]}</td>
                      <td className="py-3 px-4 text-[#5A566E]">{row[4]}</td>
                      <td className="py-3 px-4 text-[#5A566E]">{row[5]}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </section>

      {/* WHY CHOOSE INSTATAX + VERIFIED REVIEWS (Desktop only; dedicated /how-it-works & /reviews pages on mobile) */}
      <section className="hidden md:block py-14 md:py-16 bg-[#F7F5FF] border-t border-[#EAE6F3]">
        <div className="max-w-[1440px] mx-auto px-4 md:px-8 space-y-12">
          <div>
            <div className="text-center max-w-2xl mx-auto mb-8">
              <h2 className="text-2xl sm:text-3xl font-bold text-[#171525]">
                Why Founders Choose InstaTax.ai
              </h2>
              <p className="text-sm text-[#5A566E] mt-1">
                Built to deliver clear communication, vetted legal drafting, and transparent statutory billing.
              </p>
            </div>
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
              {WHY_INSTATAX_PILLARS.map((pillar) => (
                <div key={pillar.title} className="bg-white rounded-xl border border-[#EAE6F3] p-5 shadow-sm">
                  <p className="text-xs font-bold uppercase tracking-wider text-[#673EE4]">{pillar.metric}</p>
                  <h3 className="text-base font-bold text-[#171525] mt-1">{pillar.title}</h3>
                  <p className="text-xs text-[#5A566E] mt-1.5 leading-relaxed">{pillar.description}</p>
                </div>
              ))}
            </div>
          </div>

          <div>
            <div className="text-center max-w-2xl mx-auto mb-8">
              <h2 className="text-2xl sm:text-3xl font-bold text-[#171525]">
                What Indian Entrepreneurs Say
              </h2>
              <p className="text-sm text-[#5A566E] mt-1">
                Real compliance outcomes from incorporated startups, exporters, and social enterprises across India.
              </p>
            </div>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-5">
              {FOUNDER_REVIEWS.slice(0, 3).map((rev) => (
                <article key={rev.name} className="bg-white rounded-2xl border border-[#EAE6F3] p-6 shadow-sm flex flex-col justify-between gap-4">
                  <div>
                    <div className="flex items-center justify-between text-xs mb-3">
                      <span className="inline-flex items-center gap-1 font-semibold text-amber-600">
                        <Star className="w-3.5 h-3.5 fill-amber-500 text-amber-500" />
                        <span>5.0 Verified</span>
                      </span>
                      <span className="text-[#5A566E]">{rev.city}</span>
                    </div>
                    <p className="text-sm text-[#171525] leading-relaxed">&ldquo;{rev.quote}&rdquo;</p>
                  </div>
                  <div className="pt-3 border-t border-[#EAE6F3]">
                    <p className="text-xs font-bold text-[#171525]">{rev.name}</p>
                    <p className="text-[11px] text-[#5A566E]">{rev.company} · {rev.service}</p>
                  </div>
                </article>
              ))}
            </div>
          </div>
        </div>
      </section>

      {/* EXPANDABLE SERVICE FAQs */}
      <section
        id="service-faqs"
        className={`${activeMobileTab === 'faqs' ? 'block' : 'hidden md:block'} py-8 md:py-16 bg-white border-t border-slate-200`}
      >
        <div className="max-w-4xl mx-auto px-4 md:px-8">
          <div className="text-center mb-8">
            <h2 className="text-2xl sm:text-3xl font-bold text-[#171525]">
              Frequently Asked Questions — {service.shortTitle}
            </h2>
            <p className="text-sm text-[#5A566E] mt-1">
              Clear answers on timelines, government fees, and online filing steps.
            </p>
          </div>
          <div className="space-y-3">
            {(service.faqs?.length
              ? service.faqs
              : [
                  {
                    q: `Is physical presence required for ${service.shortTitle}?`,
                    a: 'No. InstaTax.ai executes the entire filing 100% online. You can upload KYC documents securely from anywhere in India and track every milestone on your client dashboard.',
                  },
                  {
                    q: `What is the typical timeline for ${service.shortTitle}?`,
                    a: `Most applications are processed within ${service.timelineDisplay || '5–10 working days'}, subject to MCA/GST/IP India portal verification timelines.`,
                  },
                  {
                    q: 'Are government fees and stamp duty included in the professional fee?',
                    a: 'Professional facilitation fees are listed separately from statutory government fees and state stamp duties so you always have 100% transparent itemized billing.',
                  },
                  {
                    q: 'Who handles my application after payment?',
                    a: 'A dedicated Chartered Accountant (CA), Company Secretary (CS), or IP Attorney is assigned to verify your documents, draft legal forms, and file directly on the government portal.',
                  },
                ]
            ).map((item, idx) => {
              const isOpen = openFaq === idx;
              return (
                <div
                  key={item.q}
                  className="rounded-xl border border-slate-200 bg-slate-50/50 overflow-hidden"
                >
                  <button
                    type="button"
                    onClick={() => setOpenFaq(isOpen ? -1 : idx)}
                    className="w-full px-5 py-4 text-left flex items-center justify-between gap-4 cursor-pointer"
                  >
                    <span className="text-sm font-bold text-[#171525]">{item.q}</span>
                    <ChevronDown
                      className={`w-4 h-4 text-[#673EE4] shrink-0 transition-transform ${
                        isOpen ? 'rotate-180' : ''
                      }`}
                    />
                  </button>
                  {isOpen && (
                    <div className="px-5 pb-4 text-sm text-[#5A566E] leading-relaxed border-t border-slate-200/70 pt-3 bg-white">
                      {item.a}
                    </div>
                  )}
                </div>
              );
            })}
          </div>
        </div>
      </section>

      {/* COMPACT MOBILE MULTI-PAGE LINKS (<768px) */}
      <section className="md:hidden bg-[#FAF9FF] border-t border-[#EAE6F3] px-4 py-5">
        <p className="text-[11px] font-bold uppercase tracking-wider text-[#5A566E] mb-2.5">
          Related Compliance Pages
        </p>
        <div className="grid grid-cols-3 gap-2">
          <Link
            to={`/planner?service=${slug}`}
            className="rounded-xl bg-white border border-[#EAE6F3] px-2.5 py-2.5 text-center text-xs font-semibold text-[#171525] hover:border-[#673EE4]"
          >
            Filing Plan
          </Link>
          <Link
            to="/entity-finder"
            className="rounded-xl bg-white border border-[#EAE6F3] px-2.5 py-2.5 text-center text-xs font-semibold text-[#171525] hover:border-[#673EE4]"
          >
            Entity Matrix
          </Link>
          <Link
            to="/reviews"
            className="rounded-xl bg-white border border-[#EAE6F3] px-2.5 py-2.5 text-center text-xs font-semibold text-[#171525] hover:border-[#673EE4]"
          >
            Reviews
          </Link>
        </div>
      </section>
    </div>
  );
}

