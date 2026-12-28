import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  BookOpen, Calculator, CalendarDays, Check,
  ChevronRight, ClipboardList, FileCheck2, Headphones, MapPin, Plus, Search, ShieldCheck, Sparkles, Wallet, X,
} from 'lucide-react';
import ServiceIcon from '../components/ui/ServiceIcon';
import CallbackForm from '../components/ui/CallbackForm';
import { useApp } from '../context/AppContext';
import { directoryUrl, matchesService, serviceGroups } from '../data/serviceDirectory';
import { FOUNDER_REVIEWS, FULL_SERVICE_MAP } from '../data/fullServiceCatalog';
import '../discovery.css';

const LIFECYCLE_PILLARS = [
  { label: 'Start Business', to: '/services?category=Start+Business', desc: 'Pvt Ltd, OPC, LLP, Startup India & Section 8 NGO' },
  { label: 'Protect Brand (IPR)', to: '/services?category=IPR+%26+Trademark', desc: 'Trademark Filing, Objection, Renewal & Copyright' },
  { label: 'Manage Compliance', to: '/services?category=Tax+%26+Compliance', desc: 'ROC Annual Filings, DIR-3 KYC, Director & Share Changes' },
  { label: 'Grow & Agreements', to: '/legal-agreements-library', desc: 'GST, MSME Udyam, ISO & 21 Free Legal Agreements' },
];

const PACKAGE_TABS = [
  {
    key: 'all',
    label: 'All Popular',
    slugs: ['private-limited-company', 'one-person-company', 'llp-registration', 'trademark-registration', 'gst-registration', 'annual-roc-tax-compliance'],
  },
  {
    key: 'startup',
    label: 'Startup Registration',
    slugs: ['private-limited-company', 'one-person-company', 'llp-registration', 'public-limited-company', 'section-8-company', 'startup-india-registration'],
  },
  {
    key: 'ipr',
    label: 'Trademark & IPR',
    slugs: ['trademark-registration', 'trademark-objection', 'trademark-renewal', 'trademark-licensing', 'trademark-assignment', 'copyright-registration'],
  },
  {
    key: 'roc',
    label: 'ROC Filing',
    slugs: ['annual-roc-tax-compliance', 'opc-roc-compliance', 'llp-roc-compliance', 'dir3-din-kyc', 'appointment-of-director', 'transfer-of-shares'],
  },
  {
    key: 'gst',
    label: 'GST & Tax',
    slugs: ['gst-registration', 'gst-return-filing', 'income-tax-return', 'tds-return-filing', 'accounting-payroll', 'virtual-cfo-pitch-deck'],
  },
  {
    key: 'grow',
    label: 'ISO, MSME & Legal',
    slugs: ['udyam-registration', 'iso-certification', 'fssai-registration', 'import-export-code', 'legal-agreements', 'virtual-office'],
  },
];

const INSTATAX_METRICS = [
  { metric: '4.8 / 5', label: 'Verified Google Rating Across India' },
  { metric: '85+', label: 'Online Legal, Tax & IPR Modules' },
  { metric: '28 States', label: 'Pan-India Digital ROC & GST Coverage' },
  { metric: 'CA / CS', label: 'Qualified Chartered & Secretarial Desk' },
  { metric: '21 Free', label: 'Downloadable Startup Agreement Outlines' },
  { metric: 'Zero', label: 'Hidden Add-On Government Challans' },
];

const quickTools = [
  { title: 'Filing planner', detail: 'Compare scope & checklists', to: '/planner', Icon: Wallet },
  { title: 'Compliance calendar', detail: 'Plan your next filing', to: '/compliance-calendar', Icon: CalendarDays },
  { title: 'Business calculators', detail: 'Estimate GST and tax', to: '/tools', Icon: Calculator },
  { title: 'Application tracker', detail: 'Check your filing status', to: '/dashboard', Icon: FileCheck2 },
];

const prepGuides = [
  {
    name: 'Company formation', title: 'Before you register a company',
    text: 'Write down who will own the business, who will manage it and whether you plan to bring in investors. These answers help your advisor compare a private limited company, an LLP and an OPC.',
    items: ['Shortlist business names and describe your main activity.', 'List the proposed directors or partners.', 'Check which address and identity records are needed.'],
    link: 'Explore company structures', to: directoryUrl({ category: 'Start Business' }),
  },
  {
    name: 'GST filing', title: 'Prepare for a GST filing review',
    text: 'Start with the period you want to review. Keeping sales, purchases and earlier filing records together makes it easier to spot missing invoices and discuss corrections with your advisor.',
    items: ['Group sales and purchase invoices by filing period.', 'Set aside credit notes, debit notes and adjustments.', 'Keep your GSTIN and previous acknowledgements handy.'],
    link: 'View GST return filing', to: '/services/gst-return-filing',
  },
  {
    name: 'Brand protection', title: 'Prepare a trademark brief',
    text: 'Describe what your brand identifies and how customers encounter it. A clear brief gives your advisor a starting point for a search and a discussion about the scope of your application.',
    items: ['Note the exact spelling of the brand and prepare the logo if applicable.', 'Describe the goods or services sold under the name.', 'Identify the person or business that will own the mark.'],
    link: 'View trademark registration', to: '/services/trademark-registration',
  },
];

const questions = [
  ['How do I choose between a private limited company and an LLP?', 'Start with your ownership plans. Tell your advisor how many people will run the business, how you intend to fund it and what ongoing filings you can manage. The service directory lists the documents and process for each structure.'],
  ['What will my quote include?', 'Your quote identifies the requested service and its professional fee. Ask for government fees, stamp duty and any optional work to be itemised before you proceed.'],
  ['Which documents should I prepare?', 'Open the relevant service page for its checklist or preparation notes. Your advisor can confirm the exact records needed for your entity, address and filing.'],
  ['How do I follow up after submitting a request?', 'Keep the reference ID shown in your confirmation. Open the application tracker and enter the ID to see the recorded milestones and any pending document requests.'],
];

const clientStories = [
  { name: 'Aarav Mehta', business: 'FinLedger Technologies, Bengaluru', photo: '/images/avatar_1.jpg', quote: 'InstaTax.ai handled our Private Limited incorporation and GST setup smoothly with clear document checklists and timely updates at every stage.' },
  { name: 'Ananya Kulkarni', business: 'CraftRoot Retail, Mumbai', photo: '/images/avatar_2.jpg', quote: 'Their trademark search and filing team explained every class clearly and kept our monthly GST returns completely stress-free.' },
  { name: 'Vikram Nair', business: 'CloudScale Systems, New Delhi', photo: '/images/avatar_3.jpg', quote: 'Having accounting, payroll, and ROC annual compliance under one dedicated team saved us hours every month.' },
];

const QUICK_SEARCH_SUGGESTIONS = [
  { shortTitle: 'Private Limited Company', slug: 'private-limited-company' },
  { shortTitle: 'GST Registration', slug: 'gst-registration' },
  { shortTitle: 'Trademark Registration', slug: 'trademark-registration' },
  { shortTitle: 'LLP Registration', slug: 'llp-registration' },
];

function ServiceSearch() {
  const { services } = useApp();
  const navigate = useNavigate();
  const [query, setQuery] = useState('');
  const [focused, setFocused] = useState(false);
  const matches = query.trim()
    ? services.filter((service) => matchesService(service, query)).slice(0, 5)
    : [];
  const results = query.trim() ? matches : QUICK_SEARCH_SUGGESTIONS;

  return (
    <form className="desk-search" role="search" onSubmit={(event) => {
      event.preventDefault();
      navigate(directoryUrl({ query }));
    }} onBlur={(event) => {
      if (!event.currentTarget.contains(event.relatedTarget)) setFocused(false);
    }} onKeyDown={(event) => { if (event.key === 'Escape') setFocused(false); }}>
      <div className="desk-search-field">
        <Search size={19} aria-hidden="true" />
        <input aria-label="Find a business service" type="search" name="q"
          placeholder="Search GST, Pvt Ltd, trademark" value={query}
          onFocus={() => setFocused(true)} onChange={(event) => { setQuery(event.target.value); setFocused(true); }} />
        <button type="submit">
          <span className="hidden sm:inline">Find service</span>
          <span className="sm:hidden">Search</span>
        </button>
      </div>
      {focused && results.length > 0 && (
        <ul className="desk-suggestions overflow-hidden" aria-label="Matching services">
          {!query.trim() && (
            <li className="px-4 pt-2.5 pb-1 text-[10px] font-bold uppercase tracking-wider text-[#673EE4] bg-[#F7F5FF]">
              Trending Filings
            </li>
          )}
          {results.map((service) => (
            <li key={service.slug} className="border-t border-[#EAE6F3] first:border-t-0">
              <Link to={`/services/${service.slug}`} className="font-semibold text-[#171525]">
                <span>{service.shortTitle}</span>
                <ChevronRight size={14} className="text-[#9F85F7] shrink-0" />
              </Link>
            </li>
          ))}
        </ul>
      )}
    </form>
  );
}

function ServiceGroup({ group }) {
  return (
    <article className="desk-folder">
      <div className="desk-folder-top">
        <span className="desk-icon"><ServiceIcon name={group.icon} /></span>
        <Link className="desk-text-link" to={directoryUrl({ category: group.category })}>Browse</Link>
      </div>
      <h3><Link to={directoryUrl({ category: group.category })}>{group.title}</Link></h3>
      <p>{group.description}</p>
      <ul>{group.links.map(([label, slug]) => (
        <li key={slug}><Link to={`/services/${slug}`}>{label}<ChevronRight size={15} /></Link></li>
      ))}</ul>
    </article>
  );
}

export default function HomePage() {
  const { openQuoteModal } = useApp();
  const [allGroups, setAllGroups] = useState(false);
  const [guideIndex, setGuideIndex] = useState(0);
  const [packageTab, setPackageTab] = useState('all');
  const guide = prepGuides[guideIndex];

  const activeTabConfig = PACKAGE_TABS.find((t) => t.key === packageTab) || PACKAGE_TABS[0];
  const showcasePackages = activeTabConfig.slugs
    .map((slug) => FULL_SERVICE_MAP[slug])
    .filter(Boolean);

  // Interactive Business Structure Recommender
  const [recFounders, setRecFounders] = useState('team'); // 'solo' | 'team'
  const [recFunding, setRecFunding] = useState('vc'); // 'bootstrapped' | 'vc'
  const [recLiability, setRecLiability] = useState('limited'); // 'limited' | 'simple'

  const recommendation = (() => {
    if (recFunding === 'vc') {
      return {
        name: 'Private Limited Company',
        slug: 'private-limited-company',
        reason: 'Best for raising equity funding, issuing ESOPs, and scaling with limited liability.',
        filings: 'MCA SPICe+ · AOC-4 & MGT-7 · Statutory Audit',
      };
    }
    if (recFounders === 'solo') {
      return recLiability === 'limited'
        ? {
            name: 'One Person Company (OPC)',
            slug: 'one-person-company',
            reason: '100% single-owner control with separate legal identity and limited liability.',
            filings: 'MCA SPICe+ · 1 Director + 1 Nominee · AOC-4 & MGT-7A',
          }
        : {
            name: 'Sole Proprietorship',
            slug: 'sole-proprietorship',
            reason: 'Fastest, lowest-cost setup for solo freelancers, traders, and local businesses.',
            filings: 'Udyam MSME / Shop Act / GST · Income Tax Return (ITR-3/4)',
          };
    }
    return recLiability === 'limited'
      ? {
          name: 'Limited Liability Partnership (LLP)',
          slug: 'llp-registration',
          reason: 'Ideal for co-founders, agencies, and consultants wanting limited liability with fewer ROC rules.',
          filings: 'FiLLiP Incorporation · LLP Form 8 & Form 11',
        }
      : {
          name: 'Partnership Firm',
          slug: 'partnership-firm',
          reason: 'Simple deed-based structure for family businesses and traditional co-owned ventures.',
          filings: 'Partnership Deed · Firm PAN · ITR-5',
        };
  })();

  return (
    <div className="service-desk">
      <section className="desk-hero" aria-labelledby="home-heading">
        <div className="desk-wrap desk-hero-grid">
          <div className="desk-hero-copy">
            <p className="desk-kicker"><span /> Business registration &amp; compliance</p>
            <h1 id="home-heading">Find your next<br /><em>business filing.</em></h1>
            <p className="desk-intro hidden sm:block">From your first company registration to your next return, compare the work involved, check the fees and get your documents ready.</p>
            <p className="desk-intro sm:hidden">Online company registration, GST, trademark &amp; ROC compliance in one place.</p>
            <ServiceSearch />
            <div className="desk-popular"><span>Popular</span>
              <Link to="/services/private-limited-company">Private limited</Link>
              <Link to="/services/gst-registration">GST registration</Link>
              <Link to="/services/trademark-registration">Trademark</Link>
            </div>
          </div>
        </div>
      </section>

      {/* ==================== CLEAN & INTERACTIVE MOBILE HOME (< 768px) ==================== */}
      <div className="md:hidden bg-[#F7F5FF] pt-4 pb-6 space-y-5">
        {/* 1. Interactive 2x4 Category Grid */}
        <section className="desk-wrap space-y-3">
          <div className="flex items-center justify-between">
            <h2 className="text-[15px] font-extrabold text-[#171525] tracking-tight">Our Services</h2>
            <Link to="/categories" className="text-xs font-bold text-[#673EE4] inline-flex items-center gap-0.5 active:opacity-70">
              <span>All 8</span>
              <ChevronRight size={14} />
            </Link>
          </div>

          <div className="grid grid-cols-4 gap-x-2 gap-y-3">
            {serviceGroups.map((group) => (
              <Link
                key={group.category}
                to={directoryUrl({ category: group.category })}
                className="group flex flex-col items-center text-center gap-1.5 active:scale-95 transition-transform"
              >
                <span className="w-[54px] h-[54px] rounded-2xl bg-white border border-[#EAE6F3] shadow-[0_6px_16px_rgba(103,62,228,0.08)] group-active:bg-[#EEE9FF] group-active:border-[#C4B5FD] flex items-center justify-center text-[#673EE4] transition-colors">
                  <ServiceIcon name={group.icon} className="w-6 h-6" />
                </span>
                <span className="text-[10.5px] font-semibold text-[#171525] leading-tight line-clamp-2">
                  {group.title}
                </span>
              </Link>
            ))}
          </div>
        </section>

        {/* 2. Quick Interactive Action Strip (all 3 fit cleanly inside 375px) */}
        <div className="desk-wrap">
          <div className="grid grid-cols-3 gap-2">
            <Link
              to="/planner"
              className="inline-flex items-center justify-center gap-1 px-2 py-2.5 rounded-xl bg-white border border-[#EAE6F3] shadow-[0_3px_10px_rgba(23,21,37,0.04)] text-[11px] font-bold text-[#171525] whitespace-nowrap active:scale-95 transition-transform"
            >
              <ClipboardList size={13} className="text-[#673EE4] shrink-0" />
              <span>Planner</span>
            </Link>
            <Link
              to="/entity-finder"
              className="inline-flex items-center justify-center gap-1 px-2 py-2.5 rounded-xl bg-white border border-[#EAE6F3] shadow-[0_3px_10px_rgba(23,21,37,0.04)] text-[11px] font-bold text-[#171525] whitespace-nowrap active:scale-95 transition-transform"
            >
              <Sparkles size={13} className="text-[#673EE4] shrink-0" />
              <span>Entity Match</span>
            </Link>
            <button
              type="button"
              onClick={() => openQuoteModal('private-limited-company')}
              className="inline-flex items-center justify-center gap-1 px-2 py-2.5 rounded-xl bg-[#673EE4] text-white shadow-[0_4px_12px_rgba(103,62,228,0.28)] text-[11px] font-bold whitespace-nowrap active:scale-95 transition-transform cursor-pointer"
            >
              <Headphones size={13} className="shrink-0" />
              <span>Free Call</span>
            </button>
          </div>
        </div>

        {/* 3. Interactive Filterable Popular Filings */}
        <section className="desk-wrap space-y-2.5">
          <div className="flex items-center justify-between">
            <h2 className="text-[15px] font-extrabold text-[#171525] tracking-tight">Popular Filings</h2>
            <Link to="/services" className="text-xs font-bold text-[#673EE4] inline-flex items-center gap-0.5 active:opacity-70">
              <span>View All</span>
              <ChevronRight size={14} />
            </Link>
          </div>

          <div role="tablist" aria-label="Filter popular filings" className="flex gap-1.5 overflow-x-auto no-scrollbar pb-0.5">
            {PACKAGE_TABS.map((tab) => {
              const active = packageTab === tab.key;
              return (
                <button
                  key={tab.key}
                  type="button"
                  role="tab"
                  aria-selected={active}
                  onClick={() => setPackageTab(tab.key)}
                  className={`shrink-0 whitespace-nowrap px-3 py-1.5 rounded-full text-[11px] font-bold border transition-all active:scale-95 cursor-pointer ${
                    active
                      ? 'bg-[#673EE4] text-white border-[#673EE4] shadow-[0_4px_12px_rgba(103,62,228,0.25)]'
                      : 'bg-white text-[#5A566E] border-[#EAE6F3]'
                  }`}
                >
                  {tab.label.replace('All Popular', 'All').replace(' Registration', '').replace('ISO, MSME & Legal', 'MSME & ISO')}
                </button>
              );
            })}
          </div>

          <div key={packageTab} className="space-y-2">
            {showcasePackages.slice(0, 4).map((svc) => (
              <Link
                key={svc.slug}
                to={`/services/${svc.slug}`}
                className="bg-white rounded-2xl border border-[#EAE6F3] px-3.5 py-3 flex items-center justify-between gap-2.5 shadow-[0_4px_14px_rgba(23,21,37,0.04)] active:scale-[0.985] active:border-[#C4B5FD] transition-all"
              >
                <div className="flex items-center gap-3 min-w-0">
                  <span className="w-9 h-9 rounded-xl bg-[#EEE9FF] text-[#673EE4] flex items-center justify-center shrink-0">
                    <FileCheck2 size={17} />
                  </span>
                  <div className="min-w-0">
                    <p className="text-[13px] font-bold text-[#171525] truncate">{svc.shortTitle}</p>
                    <p className="text-[11px] text-[#5A566E] truncate">
                      {svc.timelineDisplay} · 100% Online
                    </p>
                  </div>
                </div>
                <div className="flex items-center gap-1 shrink-0">
                  <span className="px-2 py-1 rounded-lg bg-[#F3EFFF] text-[#4F2BC0] text-[11px] font-extrabold tabular-nums">
                    {svc.startingFeeDisplay || 'Quote'}
                  </span>
                  <ChevronRight size={15} className="text-[#9F85F7]" />
                </div>
              </Link>
            ))}
          </div>
        </section>

        {/* 4. Compact Interactive Advisor CTA Card */}
        <section className="desk-wrap">
          <div className="rounded-2xl bg-[#171525] text-white p-4 relative overflow-hidden shadow-[0_12px_28px_rgba(23,21,37,0.2)]">
            <div
              aria-hidden="true"
              className="pointer-events-none absolute -top-10 -right-10 w-36 h-36 rounded-full bg-[#673EE4]/35 blur-2xl"
            />
            <div className="relative flex items-center justify-between gap-3">
              <div className="min-w-0">
                <p className="text-[10px] font-bold uppercase tracking-wider text-[#C4B5FD]">Not sure which filing?</p>
                <p className="text-sm font-extrabold text-white mt-0.5 leading-snug">Talk to a CA / CS Expert</p>
                <p className="text-[11px] text-slate-300 mt-0.5">Free 15-min entity &amp; fee guidance</p>
              </div>
              <button
                type="button"
                onClick={() => openQuoteModal('private-limited-company')}
                className="shrink-0 px-3.5 py-2.5 rounded-xl bg-[#673EE4] hover:bg-[#5730CE] text-white text-xs font-bold active:scale-95 transition-transform shadow-sm cursor-pointer"
              >
                Book Call
              </button>
            </div>
          </div>
        </section>

        {/* 5. Dedicated Multi-Page Exploration Grid */}
        <section className="desk-wrap space-y-2.5">
          <h2 className="text-[15px] font-extrabold text-[#171525] tracking-tight">Explore Tools &amp; Guides</h2>
          <div className="grid grid-cols-2 gap-2.5">
            <Link
              to="/how-it-works"
              className="rounded-2xl bg-white border border-[#EAE6F3] p-3.5 flex flex-col gap-1.5 shadow-[0_3px_12px_rgba(23,21,37,0.03)] active:scale-[0.97] active:border-[#C4B5FD] transition-all"
            >
              <span className="w-8 h-8 rounded-xl bg-[#EEE9FF] text-[#673EE4] flex items-center justify-center">
                <ClipboardList size={16} />
              </span>
              <span className="text-xs font-bold text-[#171525] mt-0.5">How It Works</span>
              <span className="text-[10.5px] text-[#5A566E]">4 steps &amp; FAQs</span>
            </Link>
            <Link
              to="/tools"
              className="rounded-2xl bg-white border border-[#EAE6F3] p-3.5 flex flex-col gap-1.5 shadow-[0_3px_12px_rgba(23,21,37,0.03)] active:scale-[0.97] active:border-[#C4B5FD] transition-all"
            >
              <span className="w-8 h-8 rounded-xl bg-[#EEE9FF] text-[#673EE4] flex items-center justify-center">
                <Calculator size={16} />
              </span>
              <span className="text-xs font-bold text-[#171525] mt-0.5">Tax Calculators</span>
              <span className="text-[10.5px] text-[#5A566E]">GST, ITR &amp; Duty</span>
            </Link>
            <Link
              to="/legal-agreements-library"
              className="rounded-2xl bg-white border border-[#EAE6F3] p-3.5 flex flex-col gap-1.5 shadow-[0_3px_12px_rgba(23,21,37,0.03)] active:scale-[0.97] active:border-[#C4B5FD] transition-all"
            >
              <span className="w-8 h-8 rounded-xl bg-[#EEE9FF] text-[#673EE4] flex items-center justify-center">
                <BookOpen size={16} />
              </span>
              <span className="text-xs font-bold text-[#171525] mt-0.5">21 Legal Templates</span>
              <span className="text-[10.5px] text-[#5A566E]">Free agreements</span>
            </Link>
            <Link
              to="/compliance-calendar"
              className="rounded-2xl bg-white border border-[#EAE6F3] p-3.5 flex flex-col gap-1.5 shadow-[0_3px_12px_rgba(23,21,37,0.03)] active:scale-[0.97] active:border-[#C4B5FD] transition-all"
            >
              <span className="w-8 h-8 rounded-xl bg-[#EEE9FF] text-[#673EE4] flex items-center justify-center">
                <CalendarDays size={16} />
              </span>
              <span className="text-xs font-bold text-[#171525] mt-0.5">Due Date Calendar</span>
              <span className="text-[10.5px] text-[#5A566E]">GST, TDS &amp; ROC</span>
            </Link>
          </div>
        </section>
      </div>

      {/* ==================== FULL DESKTOP HOME SECTIONS (>= 768px) ==================== */}
      <div className="hidden md:block">
      <nav className="desk-tools" aria-label="Business tools">
        <div className="desk-wrap desk-tools-grid">
          {quickTools.map(({ Icon, title, detail, to }) => (
            <Link to={to} key={to}><Icon size={24} strokeWidth={1.6} /><span><strong>{title}</strong><small>{detail}</small></span></Link>
          ))}
        </div>
      </nav>

      {/* START · PROTECT · MANAGE · GROW LIFECYCLE PILLARS */}
      <section className="bg-[#F7F5FF] border-b border-[#EAE6F3] py-7">
        <div className="desk-wrap grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          {LIFECYCLE_PILLARS.map((pillar) => (
            <Link
              key={pillar.label}
              to={pillar.to}
              className="group rounded-2xl bg-white border border-[#EAE6F3] hover:border-[#C4B5FD] p-4.5 flex flex-col justify-between gap-2 transition-all duration-200 hover:-translate-y-0.5 shadow-[0_2px_10px_rgba(23,21,37,0.03)] hover:shadow-[0_14px_30px_rgba(103,62,228,0.1)]"
            >
              <div className="flex items-center justify-between gap-2">
                <span className="text-sm font-bold text-[#171525] group-hover:text-[#673EE4] transition-colors">{pillar.label}</span>
                <span className="w-6 h-6 rounded-full bg-[#EEE9FF] group-hover:bg-[#673EE4] text-[#673EE4] group-hover:text-white flex items-center justify-center transition-colors shrink-0">
                  <ChevronRight size={14} />
                </span>
              </div>
              <p className="text-xs text-[#5A566E] leading-relaxed">{pillar.desc}</p>
            </Link>
          ))}
        </div>
      </section>

      {/* INTERACTIVE LIFECYCLE PACKAGE TABS (STARTUP, IPR, ROC, GST, ISO/MSME) */}
      <section className="desk-wrap py-9 sm:py-14 border-b border-[#EAE6F3]">
        <div className="flex flex-col md:flex-row md:items-end justify-between gap-4 mb-5 sm:mb-7">
          <div>
            <p className="text-xs font-bold uppercase tracking-wider text-[#673EE4] mb-1">
              Launch, Protect &amp; Comply Faster
            </p>
            <h2 className="text-xl sm:text-3xl font-extrabold text-[#171525] tracking-tight leading-snug">
              Your Digital Desk for Business Legalities &amp; Tax Filings
            </h2>
            <p className="text-xs sm:text-sm text-[#5A566E] mt-1 max-w-2xl">
              Focus on building products and serving customers while qualified CAs, CSs, and legal specialists manage your incorporations, ROC returns, and brand filings.
            </p>
          </div>
          <Link
            to="/legal-agreements-library"
            className="btn-tactile w-full sm:w-fit shrink-0 inline-flex items-center justify-center gap-2 px-4 py-2.5 rounded-xl bg-[#EEE9FF] text-[#4F2BC0] hover:bg-[#673EE4] hover:text-white text-xs font-bold transition-colors"
          >
            <span>Access 21 Free Legal Agreements</span>
          </Link>
        </div>

        <div className="flex overflow-x-auto sm:flex-wrap no-scrollbar gap-2 pb-1 mb-5 sm:mb-7">
          {PACKAGE_TABS.map((tab) => (
            <button
              key={tab.key}
              type="button"
              onClick={() => setPackageTab(tab.key)}
              className={`shrink-0 whitespace-nowrap px-3.5 py-2 rounded-full sm:rounded-lg text-xs font-semibold border transition-colors cursor-pointer ${
                packageTab === tab.key
                  ? 'bg-[#673EE4] text-white border-[#673EE4]'
                  : 'bg-white text-[#171525] border-slate-200 hover:border-[#673EE4]'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4 sm:gap-5">
          {showcasePackages.map((svc) => (
            <article
              key={svc.slug}
              className="group rounded-2xl border border-[#EAE6F3] bg-white p-5 sm:p-6 flex flex-col justify-between gap-4 shadow-[0_2px_10px_rgba(23,21,37,0.03)] hover:border-[#C4B5FD] hover:-translate-y-0.5 hover:shadow-[0_16px_34px_rgba(103,62,228,0.1)] transition-all duration-200"
            >
              <div>
                <div className="flex items-center justify-between gap-2 text-xs mb-2.5">
                  <span className="px-2.5 py-0.5 rounded-full bg-[#EEE9FF] font-bold text-[#4F2BC0]">{svc.category}</span>
                  <span className="text-[#5A566E] font-semibold">{svc.timelineDisplay}</span>
                </div>
                <h3 className="text-lg font-bold text-[#171525] leading-snug">
                  <Link to={`/services/${svc.slug}`} className="group-hover:text-[#673EE4] transition-colors">
                    {svc.shortTitle}
                  </Link>
                </h3>
                <p className="text-xs sm:text-sm text-[#5A566E] mt-2 leading-relaxed">
                  {svc.shortDescription}
                </p>
              </div>
              <div className="pt-4 border-t border-[#EAE6F3] flex items-center justify-between gap-3">
                <span className="text-xs font-semibold text-[#5A566E]">
                  {svc.processType || '100% Online'}
                </span>
                <Link
                  to={`/services/${svc.slug}`}
                  className="btn-tactile inline-flex items-center gap-1 px-4 py-2 rounded-lg bg-[#673EE4] hover:bg-[#4F2BC0] text-white text-xs font-semibold shadow-sm"
                >
                  <span>Get Started</span>
                  <ChevronRight size={14} />
                </Link>
              </div>
            </article>
          ))}
        </div>
      </section>

      <section id="services" className="desk-wrap desk-section">
        <div className="desk-section-head">
          <div>
            <h2>Explore our services</h2>
            <p>
              Start with the task you have in mind, or{' '}
              <Link className="desk-text-link" to="/services">browse the full directory</Link>.
            </p>
          </div>
          <Link
            to="/planner"
            className="group shrink-0 inline-flex items-center gap-3.5 px-4 py-3 rounded-2xl bg-[#F7F5FF] border border-[#EAE6F3] hover:border-[#C4B5FD] hover:bg-white hover:shadow-[0_12px_28px_rgba(103,62,228,0.1)] transition-all"
          >
            <span className="w-10 h-10 rounded-xl bg-[#EEE9FF] group-hover:bg-[#673EE4] text-[#673EE4] group-hover:text-white inline-flex items-center justify-center shrink-0 transition-colors">
              <ClipboardList size={19} />
            </span>
            <span className="min-w-0 text-left">
              <span className="block text-[11px] font-medium text-[#5A566E]">Compare fees and checklists</span>
              <span className="block text-sm font-bold text-[#171525] group-hover:text-[#673EE4] transition-colors">
                Open the filing planner
              </span>
            </span>
            <ChevronRight size={17} className="shrink-0 text-[#673EE4]" aria-hidden="true" />
          </Link>
        </div>
        <div className="desk-folder-grid" id="service-groups">
          {(allGroups ? serviceGroups : serviceGroups.slice(0, 3)).map((group) => <ServiceGroup key={group.category} group={group} />)}
        </div>
        <button type="button" className="desk-expand" aria-controls="service-groups" aria-expanded={allGroups} onClick={() => setAllGroups(!allGroups)}>
          {allGroups ? 'Show fewer categories' : 'Show all service categories'}
        </button>
      </section>

      {/* INTERACTIVE BUSINESS STRUCTURE RECOMMENDER */}
      <section className="bg-[#F7F5FF] border-y border-[#EAE6F3] py-9 sm:py-14">
        <div className="desk-wrap grid grid-cols-1 lg:grid-cols-12 gap-6 sm:gap-8 items-center">
          <div className="lg:col-span-6 space-y-5">
            <div>
              <p className="desk-kicker"><Sparkles size={15} /> Smart Entity Finder</p>
              <h2 className="text-xl sm:text-3xl font-bold text-[#171525] tracking-tight mt-1">
                Not sure which structure fits?
              </h2>
              <p className="text-xs sm:text-sm text-[#5A566E] mt-1">
                Answer 3 quick questions to match your business goals with the right Indian legal entity.
              </p>
            </div>

            <div className="space-y-4">
              <div>
                <p className="text-xs font-bold text-[#171525] mb-2">1. How many founders?</p>
                <div className="flex flex-wrap gap-2">
                  {[
                    { id: 'solo', label: 'Solo Founder (1)' },
                    { id: 'team', label: 'Co-Founders (2+)' },
                  ].map((opt) => (
                    <button
                      key={opt.id}
                      type="button"
                      onClick={() => setRecFounders(opt.id)}
                      className={`px-3.5 py-2 rounded-lg text-xs font-semibold border cursor-pointer transition-colors ${
                        recFounders === opt.id
                          ? 'bg-[#673EE4] text-white border-[#673EE4]'
                          : 'bg-white text-[#171525] border-slate-200 hover:border-[#673EE4]'
                      }`}
                    >
                      {opt.label}
                    </button>
                  ))}
                </div>
              </div>

              <div>
                <p className="text-xs font-bold text-[#171525] mb-2">2. Funding plans?</p>
                <div className="flex flex-wrap gap-2">
                  {[
                    { id: 'vc', label: 'Raising Angel / VC Equity' },
                    { id: 'bootstrapped', label: 'Bootstrapped / Revenue-Funded' },
                  ].map((opt) => (
                    <button
                      key={opt.id}
                      type="button"
                      onClick={() => setRecFunding(opt.id)}
                      className={`px-3.5 py-2 rounded-lg text-xs font-semibold border cursor-pointer transition-colors ${
                        recFunding === opt.id
                          ? 'bg-[#673EE4] text-white border-[#673EE4]'
                          : 'bg-white text-[#171525] border-slate-200 hover:border-[#673EE4]'
                      }`}
                    >
                      {opt.label}
                    </button>
                  ))}
                </div>
              </div>

              <div>
                <p className="text-xs font-bold text-[#171525] mb-2">3. Priority?</p>
                <div className="flex flex-wrap gap-2">
                  {[
                    { id: 'limited', label: 'Limited Liability Protection' },
                    { id: 'simple', label: 'Minimal Compliance & Cost' },
                  ].map((opt) => (
                    <button
                      key={opt.id}
                      type="button"
                      onClick={() => setRecLiability(opt.id)}
                      className={`px-3.5 py-2 rounded-lg text-xs font-semibold border cursor-pointer transition-colors ${
                        recLiability === opt.id
                          ? 'bg-[#673EE4] text-white border-[#673EE4]'
                          : 'bg-white text-[#171525] border-slate-200 hover:border-[#673EE4]'
                      }`}
                    >
                      {opt.label}
                    </button>
                  ))}
                </div>
              </div>
            </div>
          </div>

          <div className="lg:col-span-6 bg-[#171525] text-white rounded-2xl p-5 sm:p-8 flex flex-col justify-between gap-5 sm:gap-6 shadow-sm">
            <div>
              <span className="inline-flex items-center gap-1.5 text-[11px] font-bold uppercase tracking-wider text-[#B49DFF]">
                <ShieldCheck size={14} /> Recommended Structure
              </span>
              <h3 className="text-xl sm:text-2xl font-extrabold text-white mt-2">{recommendation.name}</h3>
              <p className="text-xs sm:text-sm text-slate-300 mt-2 leading-relaxed">{recommendation.reason}</p>
              <div className="mt-4 rounded-xl bg-white/[0.06] border border-white/10 px-3.5 py-3 text-xs text-slate-200">
                <span className="text-slate-400 block mb-0.5">Key Filings &amp; Governance</span>
                <strong>{recommendation.filings}</strong>
              </div>
            </div>
            <div className="flex flex-col sm:flex-row flex-wrap gap-2.5 sm:gap-3">
              <Link
                to={`/services/${recommendation.slug}`}
                className="w-full sm:w-auto justify-center px-5 py-2.5 rounded-lg bg-[#673EE4] hover:bg-[#5730CE] text-white text-xs font-semibold inline-flex items-center gap-1.5"
              >
                <span>Explore {recommendation.name}</span>
              </Link>
              <Link
                to="/tools?tool=cost"
                className="w-full sm:w-auto text-center px-4 py-2.5 rounded-lg bg-white/10 hover:bg-white/20 text-white text-xs font-semibold"
              >
                Estimate Stamp Duty
              </Link>
            </div>
          </div>
        </div>
      </section>

      <section className="desk-prep" id="blog">
        <div className="desk-wrap desk-section">
          <div className="desk-section-head"><div><p className="desk-kicker"><BookOpen size={16} /> Filing guides</p><h2>Get ready for your filing</h2></div></div>
          <div className="desk-guide-layout">
            <div className="desk-guide-menu" aria-label="Choose a filing guide">
              {prepGuides.map((item, index) => <button type="button" key={item.name} aria-pressed={guideIndex === index} aria-controls="filing-guide" onClick={() => setGuideIndex(index)}>{item.name}<ChevronRight size={16} /></button>)}
            </div>
            <article id="filing-guide" className="desk-guide" aria-live="polite">
              <h3>{guide.title}</h3><p>{guide.text}</p>
              <ul>{guide.items.map((item) => <li key={item}><Check size={17} />{item}</li>)}</ul>
              <Link className="desk-text-link" to={guide.to}>{guide.link}</Link>
            </article>
          </div>
        </div>
      </section>

      <section className="desk-wrap desk-section desk-process" id="how-it-works">
        <div className="desk-section-head"><div><h2>How a filing moves forward</h2><p>From your first question to the next update on your application.</p></div></div>
        <ol>{[
          ['Choose a service', 'Review the scope, starting fee and checklist for your filing.'],
          ['Request a quote', 'Share your contact details and discuss any extra work or government charges.'],
          ['Prepare your records', 'Use the checklist for your service to gather the documents your advisor requests.'],
          ['Follow your application', 'Use your reference ID to check milestones and see what needs your attention.'],
        ].map(([title, body], index) => <li key={title}><span>{String(index + 1).padStart(2, '0')}</span><h3>{title}</h3><p>{body}</p></li>)}</ol>

        {/* InstaTax.ai vs Traditional + Live Tracker Preview */}
        <div className="mt-10 grid grid-cols-1 lg:grid-cols-12 gap-6">
          <div className="lg:col-span-7 bg-white rounded-2xl border border-slate-200 p-6">
            <h3 className="text-lg font-bold text-[#171525] mb-1">Why Founders Switch to InstaTax.ai</h3>
            <p className="text-xs text-[#5A566E] mb-4">Structured digital execution vs offline fragmented agencies</p>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div className="rounded-xl bg-[#F7F5FF] border border-[#673EE4]/25 p-4 space-y-2">
                <p className="text-[11px] font-extrabold uppercase tracking-wider text-[#673EE4]">InstaTax.ai Platform</p>
                {['Transparent itemized govt & expert fees', 'Dedicated CA / CS point of contact', 'Live SRN & milestone tracking', 'DPDP-compliant encrypted vault'].map((pt) => (
                  <div key={pt} className="flex items-start gap-2 text-xs text-[#171525]">
                    <Check size={14} className="text-[#16A36A] shrink-0 mt-0.5" />
                    <span>{pt}</span>
                  </div>
                ))}
              </div>
              <div className="rounded-xl bg-slate-50 border border-slate-200 p-4 space-y-2">
                <p className="text-[11px] font-extrabold uppercase tracking-wider text-slate-500">Offline Consultants</p>
                {['Surprise add-on fees mid-filing', 'No single point of accountability', 'Manual email & paper follow-ups', 'No self-serve compliance calendar'].map((pt) => (
                  <div key={pt} className="flex items-start gap-2 text-xs text-[#5A566E]">
                    <X size={14} className="text-rose-500 shrink-0 mt-0.5" />
                    <span>{pt}</span>
                  </div>
                ))}
              </div>
            </div>
          </div>

          <div className="lg:col-span-5 bg-[#171525] text-white rounded-2xl p-6 flex flex-col justify-between gap-4">
            <div>
              <p className="text-[11px] font-bold uppercase tracking-wider text-[#B49DFF]">Live Portal Preview</p>
              <h3 className="text-lg font-bold text-white mt-1">Track Every Filing Milestone</h3>
              <div className="mt-4 space-y-2.5 text-xs">
                {[
                  ['1. DSC & KYC Verified', 'Done', 'text-emerald-300'],
                  ['2. SPICe+ Name Reserved', 'Done', 'text-emerald-300'],
                  ['3. COI, PAN & TAN Allotment', 'In Review', 'text-[#B49DFF]'],
                ].map(([stage, status, color]) => (
                  <div key={stage} className="flex items-center justify-between rounded-lg bg-white/[0.06] px-3 py-2 border border-white/10">
                    <span>{stage}</span>
                    <span className={`font-bold ${color}`}>{status}</span>
                  </div>
                ))}
              </div>
            </div>
            <Link
              to="/dashboard?ref=ITX-2026-8492"
              className="inline-flex items-center justify-center gap-1.5 px-4 py-2.5 rounded-lg bg-[#673EE4] hover:bg-[#5730CE] text-white text-xs font-semibold"
            >
              <span>Open Live Tracker Demo</span>
            </Link>
          </div>
        </div>
      </section>

      <section id="consult" className="desk-contact">
        <div className="desk-wrap desk-section desk-contact-grid">
          <div><p className="desk-kicker"><Headphones size={16} /> Expert consultation</p><h2>Talk through your<br />next filing.</h2>
            <p>Tell us what you’re working on. An advisor can help you identify the service, documents and fees for your situation.</p>
            <div className="desk-contact-meta"><MapPin size={17} /> Bhubaneswar, India <span>·</span> Mon–Sat, 10 am–6 pm IST</div>
          </div>
          <div className="desk-callback"><h3>Request a callback</h3><CallbackForm /></div>
        </div>
      </section>

      <section id="faqs" className="desk-wrap desk-section desk-faq">
        <div><p className="desk-kicker"><ClipboardList size={16} /> Filing help</p><h2>Common questions</h2></div>
        <div>{questions.map(([q, a]) => <details key={q}><summary>{q}<Plus size={18} /></summary><p>{a}</p></details>)}</div>
      </section>
      {/* INSTATAX TRUST METRICS + DIVERSE CLIENTS + 21 AGREEMENTS BANNER */}
      <section className="bg-[#171525] text-white py-10 sm:py-14">
        <div className="desk-wrap space-y-8 sm:space-y-10">
          <div className="flex flex-col md:flex-row md:items-end justify-between gap-3 sm:gap-4">
            <div>
              <p className="text-xs font-bold uppercase tracking-wider text-[#B49DFF]">Why Founders Choose InstaTax.ai</p>
              <h2 className="text-xl sm:text-3xl font-extrabold mt-1 leading-snug">
                Built for Early-Stage Startups, Growing SMEs &amp; Established Corporations
              </h2>
            </div>
            <Link
              to="/reviews"
              className="text-xs font-semibold text-[#D6C8FF] hover:text-white underline underline-offset-4 shrink-0"
            >
              Read Verified Client Reviews
            </Link>
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-6 gap-3 sm:gap-4">
            {INSTATAX_METRICS.map((item) => (
              <div key={item.metric} className="rounded-xl bg-white/[0.06] border border-white/10 p-3.5 sm:p-4">
                <p className="text-lg sm:text-2xl font-extrabold text-[#B49DFF] tabular-nums">{item.metric}</p>
                <p className="text-[11px] sm:text-xs text-slate-300 mt-1 leading-snug">{item.label}</p>
              </div>
            ))}
          </div>

          <div className="rounded-2xl bg-gradient-to-r from-[#673EE4]/25 to-white/[0.04] border border-[#8F6EF2]/35 p-5 sm:p-8 flex flex-col lg:flex-row lg:items-center justify-between gap-4 sm:gap-5">
            <div>
              <h3 className="text-base sm:text-xl font-bold text-white leading-snug">
                Need Founders Agreements, NDAs, or Hiring Contracts?
              </h3>
              <p className="text-xs sm:text-sm text-slate-300 mt-1">
                Download 21 essential Indian startup agreement checklists free or get lawyer-drafted customized agreements delivered in 48 hours.
              </p>
            </div>
            <div className="flex flex-col sm:flex-row flex-wrap gap-2.5 sm:gap-3 shrink-0">
              <Link
                to="/legal-agreements-library"
                className="w-full sm:w-auto text-center px-5 py-2.5 rounded-xl bg-white text-[#171525] hover:bg-[#EEE9FF] text-xs font-bold"
              >
                Get 21 Free Legal Templates
              </Link>
              <Link
                to="/guides"
                className="w-full sm:w-auto text-center px-4 py-2.5 rounded-xl bg-white/10 hover:bg-white/20 text-white text-xs font-semibold"
              >
                Explore Startup Guides
              </Link>
            </div>
          </div>
        </div>
      </section>

      <section className="desk-stories">
        <div className="desk-wrap desk-section">
          <div className="desk-section-head">
            <h2>Client experiences</h2>
            <Link className="desk-text-link" to="/reviews">See all {FOUNDER_REVIEWS.length}+ founder reviews</Link>
          </div>
          <div className="desk-stories-grid">{clientStories.map((story) => <figure key={story.name}>
            <blockquote>“{story.quote}”</blockquote>
            <figcaption><img src={story.photo} alt="" width="40" height="40" loading="lazy" />
              <span><strong>{story.name}</strong><small>{story.business}</small></span>
            </figcaption>
          </figure>)}</div>
        </div>
      </section>
      </div>
    </div>
  );
}
