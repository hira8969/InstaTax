import React, { useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, Check } from 'lucide-react';
import { useApp } from '../context/AppContext';
import { serviceGroups } from '../data/serviceDirectory';

const PRICING_GROUPS = [
  { key: 'All', label: 'All Services' },
  ...serviceGroups.map(group => ({ key: group.category, label: group.title })),
];


export default function PricingPage() {
  const { services, openQuoteModal } = useApp();
  const [activeGroup, setActiveGroup] = useState('All');
  const incorporation = services.find(service => service.slug === 'private-limited-company');

  const filtered = useMemo(() => {
    if (activeGroup === 'All') return services;
    return services.filter((s) => s.category === activeGroup);
  }, [services, activeGroup]);

  return (
    <div className="bg-[#F7F5FF] min-h-screen pb-20">
      {/* Header */}
      <section className="bg-[#171525] text-white py-14 border-b border-white/10">
        <div className="max-w-[1440px] mx-auto px-4 md:px-8 text-center max-w-3xl">
          <span className="inline-flex items-center gap-2.5 text-xs font-bold uppercase tracking-widest text-[#C4B5FD]">
            <span className="w-5 h-0.5 bg-[#673EE4] rounded-full" aria-hidden="true" />
            <span>Transparent Pricing</span>
          </span>
          <h1 className="text-3xl sm:text-5xl font-extrabold text-white mt-2 tracking-tight">
            Simple, Upfront Compliance Pricing
          </h1>
          <p className="text-sm sm:text-base text-[#EEE9FF]/80 mt-3">
            Review professional fees, package inclusions and additional charges before you request a quote.
          </p>
          <Link className="plan-button mt-5" to="/planner">Compare filing costs <ArrowRight size={16} /></Link>
        </div>
      </section>

      <div className="max-w-[1440px] mx-auto px-4 md:px-8 pt-12 flex flex-col gap-16">
        {/* Top 3 Incorporation & Compliance Packages */}
        <section>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6 items-stretch">
            {(incorporation?.packages || []).map((pkg) => (
              <article
                key={pkg.name}
                className={`rounded-2xl p-7 flex flex-col justify-between gap-6 ${
                  pkg.popular
                    ? 'bg-white border-2 border-[#673EE4] shadow-xl'
                    : 'bg-white border border-[#EAE6F3] shadow-sm'
                }`}
              >
                <div>
                  <span
                    className={`inline-flex px-3 py-1 rounded-full text-xs font-bold uppercase ${
                      pkg.popular ? 'bg-[#EEE9FF] text-[#4F2BC0]' : 'text-[#673EE4] px-0'
                    }`}
                  >
                    {pkg.tierLabel}
                  </span>
                  <h2 className="text-2xl font-bold text-[#171525] mt-2">{pkg.name}</h2>
                  <div className="mt-4 flex items-baseline gap-2">
                    <span className="text-4xl font-extrabold text-[#4F2BC0] tabular-nums">
                      {pkg.feeDisplay}
                    </span>
                    <span className="text-xs font-medium text-[#5A566E]">{pkg.disclaimer}</span>
                  </div>

                  <ul className="mt-6 flex flex-col gap-2.5 border-t border-[#EAE6F3] pt-5">
                    {pkg.features.filter(f => f.included).map((f) => (
                      <li key={f.label} className="flex items-center gap-2 text-sm text-[#171525]">
                        <Check className="w-4 h-4 text-[#16A36A] shrink-0" />
                        <span>{f.label}</span>
                      </li>
                    ))}
                  </ul>
                </div>

                <Link
                  to={'/services/' + incorporation.slug + '#pricing'}
                  className={`btn-tactile w-full py-3 rounded-lg font-semibold text-sm flex items-center justify-center gap-2 ${
                    pkg.popular
                      ? 'bg-[#673EE4] text-white hover:bg-[#4F2BC0]'
                      : 'bg-[#171525] text-white hover:bg-black'
                  }`}
                >
                  <span>View Package Details</span>
                  <ArrowRight className="w-4 h-4" />
                </Link>
              </article>
            ))}
          </div>
        </section>

        {/* Full Service Fee Schedule Table */}
        <section className="bg-white rounded-2xl border border-[#EAE6F3] shadow-sm p-6 md:p-8">
          <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-4 pb-6 border-b border-[#EAE6F3]">
            <div>
              <h2 className="text-2xl font-bold text-[#171525]">Complete Service Fee Schedule</h2>
              <p className="text-sm text-[#5A566E] mt-1">
                Standard professional fees across registrations, GST, ITR, IPR, and MCA compliance.
              </p>
            </div>
            <div className="flex flex-wrap gap-2">
              {PRICING_GROUPS.map((g) => (
                <button
                  key={g.key}
                  type="button"
                  onClick={() => setActiveGroup(g.key)}
                  className={`btn-tactile px-3.5 py-1.5 rounded-lg text-xs font-semibold border ${
                    activeGroup === g.key
                      ? 'bg-[#171525] text-white border-[#171525]'
                      : 'bg-[#F7F5FF] text-[#5A566E] border-[#EAE6F3] hover:text-[#171525]'
                  }`}
                >
                  {g.label}
                </button>
              ))}
            </div>
          </div>

          <div className="divide-y divide-[#EAE6F3]">
            {filtered.map((svc) => (
              <div
                key={svc.slug}
                className="py-4 flex flex-col sm:flex-row sm:items-center justify-between gap-4"
              >
                <div>
                  <div className="flex flex-wrap items-center gap-2">
                    <Link
                      to={`/services/${svc.slug}`}
                      className="text-base font-bold text-[#171525] hover:text-[#673EE4]"
                    >
                      {svc.shortTitle}
                    </Link>
                    <span className="text-[11px] font-semibold px-2.5 py-0.5 rounded-full bg-[#F7F5FF] text-[#5A566E] border border-[#EAE6F3]">
                      {svc.category}
                    </span>
                  </div>
                  <p className="text-xs text-[#5A566E] mt-1">{svc.feeFootnote}</p>
                </div>

                <div className="flex items-center gap-4 shrink-0">
                  <span className="text-xl font-extrabold text-[#4F2BC0] tabular-nums">
                    {svc.startingFeeDisplay}
                  </span>
                  <button
                    type="button"
                    onClick={() => openQuoteModal(svc.shortTitle)}
                    className="btn-tactile px-4 py-2 rounded-lg bg-[#673EE4] text-white hover:bg-[#4F2BC0] text-xs font-semibold"
                  >
                    Get Quote
                  </button>
                </div>
              </div>
            ))}
          </div>
        </section>
      </div>
    </div>
  );
}

